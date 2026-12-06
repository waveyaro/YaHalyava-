const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertFails(unauthDb.collection("site_alerts").where("published", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      fcmToken: "tok_123",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: valid FCM subscription create & partial update succeed; cross-user PII and spoofing fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Mirror Kotlin create payload (NO @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      fcmToken: "fcm_token_alice_v1",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      giftInterests: "Coffee, Stickers",
      birthdayDayMonth: "19.12",
      postalHint: "Kyiv NP #12",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "fcm_token_alice_v2",
      topicSiteUpdates: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or list Alice's PII subscription doc
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      fcmToken: "tok",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      fcmToken: "tok",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      createdAt: created,
      updatedAt: created,
    });
  });

  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "waveyaro@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofedAdminDb.collection("users").doc(ALICE_UID).get());

  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(verifiedAdminDb.collection("users").doc(ALICE_UID).get());
});

test("User-scoped personalized gift alerts: owner reads/acknowledges, admin dispatches, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Admin creates personalized gift alert for Alice
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("alerts").doc("gift_alert_1").set({
      userId: ALICE_UID,
      senderUid: ADMIN_UID,
      category: "GIFT_INFO",
      title: "You won a New Year Coffee Box!",
      body: "Shipping to Kyiv NP #12 is scheduled.",
      dealId: 0,
      promoCode: "GIFT2026",
      giftTag: "Giveaway Winner",
      acknowledged: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice lists her own alerts and marks acknowledged
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("gift_alert_1").update({
      acknowledged: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice cannot tamper with alert title/giftTag (only acknowledged/updatedAt allowed for non-admin owner)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("gift_alert_1").update({
      title: "Give me 100 iPhones",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or write Alice's alerts
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("alerts").doc("fake_1").set({
      userId: ALICE_UID,
      senderUid: BOB_UID,
      category: "GIFT_INFO",
      title: "Fake",
      body: "Fake",
      acknowledged: false,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Site broadcast alerts: filtered published query succeeds, unfiltered fails, author isolation holds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("site_alerts").doc("site_alert_1").set({
      authorUid: ALICE_UID,
      category: "NEW_CONTENT",
      title: "Fresh yarprint.pp.ua Freebies",
      body: "New promo codes added today!",
      dealId: 3,
      promoCode: "YARFREE",
      targetUrl: "https://yarprint.pp.ua",
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bobDb.collection("site_alerts").where("published", "==", true).get()
  );

  // Unfiltered list query fails
  await assertFails(bobDb.collection("site_alerts").get());

  // Bob cannot overwrite Alice's site alert
  await assertFails(
    bobDb.collection("site_alerts").doc("site_alert_1").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update her own alert
  await assertSucceeds(
    aliceDb.collection("site_alerts").doc("site_alert_1").update({
      title: "Updated Freebies Alert",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
