package com.example.data.local

import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity

object SeedDataProvider {
    fun initialDeals(now: Long = System.currentTimeMillis()): List<DealEntity> = listOf(
        DealEntity(
            title = "Gratis Espresso & Pflege-Set per Post anfordern",
            summary = "Kostenlose Produktproben von Premium-Marken direkt nach Hause – solange der Vorrat reicht.",
            description = "So funktioniert es:\n1. Aktionsseite über den Button öffnen.\n2. Kurzes Teilnahmeformular mit deutscher Lieferadresse ausfüllen.\n3. Bestätigungs-Link in deiner E-Mail anklicken.\n4. Kostenloses Testpaket (Kaffeekapseln + Serum-Probe) in 5–7 Werktagen erhalten.",
            category = DealCategory.GRATISPROBEN.name,
            badge = DealBadge.GRATIS.name,
            brandName = "Aroma & Care DE",
            promoCode = "YAHALYAVA26",
            targetUrl = "https://www.google.com/search?q=gratisproben+deutschland",
            imageUri = "drawable:img_deal_samples",
            expiresAtLabel = "Solange der Vorrat reicht",
            isFeatured = true,
            isPublished = true,
            viewsCount = 418,
            createdAt = now - 3600_000L
        ),
        DealEntity(
            title = "Großes Technik-Gewinnspiel: Smartphone & Kopfhörer gewinnen",
            summary = "Mitmachen und mit etwas Glück ein aktuelles 5G-Smartphone oder ANC-Kopfhörer abstauben.",
            description = "Teilnahmebedingungen:\n1. Mindestalter 18 Jahre, Wohnsitz in Deutschland, Österreich oder der Schweiz.\n2. Gewinnspiel-Frage beantworten und mit E-Mail registrieren.\n3. Zusätzliche Lose durch Teilen der Aktion sichern.\n4. Auslosung findet am Ende des Monats statt.",
            category = DealCategory.GEWINNSPIELE.name,
            badge = DealBadge.HOT.name,
            brandName = "TechClub Deutschland",
            promoCode = "",
            targetUrl = "https://www.google.com/search?q=gewinnspiel+technik+deutschland",
            imageUri = "drawable:img_deal_prizes",
            expiresAtLabel = "Bis 31.12.2026",
            isFeatured = true,
            isPublished = true,
            viewsCount = 892,
            createdAt = now - 7200_000L
        ),
        DealEntity(
            title = "Produkttest: Neue Haushalts- & Pflegeprodukte kostenlos testen",
            summary = "Jetzt als Produkttester bewerben, Neuheiten gratis erhalten und ehrliche Bewertung abgeben.",
            description = "Ablauf des Produkttests:\n1. Kostenlos im Tester-Portal bewerben.\n2. Profil vervollständigen und Kategorie auswählen.\n3. Ausgewählte Tester erhalten das Originalprodukt gratis per DHL.\n4. Nach 14 Tagen kurzes Feedback im Portal teilen.",
            category = DealCategory.PRODUKTTESTS.name,
            badge = DealBadge.NEU.name,
            brandName = "KonsumTest DE",
            promoCode = "TESTER100",
            targetUrl = "https://www.google.com/search?q=produkttest+deutschland",
            imageUri = "drawable:img_hero_promo",
            expiresAtLabel = "Bewerbung bis 20.12.2026",
            isFeatured = false,
            isPublished = true,
            viewsCount = 264,
            createdAt = now - 14_400_000L
        ),
        DealEntity(
            title = "15 € Willkommens-Gutschein + 10 % Cashback auf Online-Bestellungen",
            summary = "Exklusiver Gutscheincode für Neukunden und Bestandskunden – sofort im Warenkorb einlösbar.",
            description = "So löst du den Gutschein ein:\n1. Code kopieren (Tippen zum Kopieren).\n2. Partner-Shop über den Aktionslink besuchen.\n3. Im Warenkorb Gutscheinfeld öffnen und Code einfügen.\n4. Rabatt wird sofort vom Gesamtbetrag abgezogen.",
            category = DealCategory.GUTSCHEINE.name,
            badge = DealBadge.TOP.name,
            brandName = "SparFuchs Shop",
            promoCode = "HALYAVA15",
            targetUrl = "https://www.google.com/search?q=gutscheine+cashback+deutschland",
            imageUri = "drawable:img_ad_banner_de",
            expiresAtLabel = "Gültig bis 30.12.2026",
            isFeatured = false,
            isPublished = true,
            viewsCount = 531,
            createdAt = now - 28_800_000L
        )
    )

    fun initialAds(now: Long = System.currentTimeMillis()): List<AdPlacementEntity> = listOf(
        AdPlacementEntity(
            title = "DE Top-Sparangebot Banner (Bild)",
            adType = AdType.IMAGE_BANNER.name,
            slot = AdPlacementSlot.HEADER_BANNER.name,
            imageUri = "drawable:img_ad_banner_de",
            targetUrl = "https://www.google.com/search?q=spar+deals+deutschland",
            htmlCode = "",
            heightDp = 116,
            isActive = true,
            clicksCount = 47,
            createdAt = now - 1000L
        ),
        AdPlacementEntity(
            title = "Deutscher Partner HTML-Banner (Awin/AdSense Demo)",
            adType = AdType.HTML_CODE.name,
            slot = AdPlacementSlot.FEED_INLINE.name,
            imageUri = "",
            targetUrl = "",
            htmlCode = """
                <!DOCTYPE html>
                <html lang="de">
                <head>
                  <meta charset="utf-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <style>
                    * { box-sizing: border-box; margin: 0; padding: 0; font-family: sans-serif; }
                    body { background: transparent; padding: 2px; }
                    .ad-box {
                      display: flex; align-items: center; justify-content: space-between;
                      background: linear-gradient(135deg, #0F766E 0%, #0D9488 55%, #14B8A6 100%);
                      color: #FFFFFF; border-radius: 14px; padding: 14px 16px;
                      text-decoration: none; box-shadow: 0 4px 14px rgba(15, 118, 110, 0.22);
                    }
                    .tag {
                      display: inline-block; font-size: 10px; font-weight: 700;
                      background: rgba(255,255,255,0.22); padding: 2px 7px;
                      border-radius: 99px; letter-spacing: 0.6px; margin-bottom: 5px;
                    }
                    .title { font-size: 15px; font-weight: 800; line-height: 1.25; }
                    .sub { font-size: 12px; opacity: 0.92; margin-top: 3px; }
                    .cta {
                      background: #FFB300; color: #1A1C1E; font-weight: 800;
                      font-size: 12px; padding: 9px 13px; border-radius: 10px;
                      white-space: nowrap; margin-left: 12px;
                    }
                  </style>
                </head>
                <body>
                  <a class="ad-box" href="https://www.google.com/search?q=cashback+deutschland" target="_blank">
                    <div>
                      <span class="tag">ANZEIGE • DEUTSCHLAND</span>
                      <div class="title">Bis zu 20 % Cashback sichern!</div>
                      <div class="sub">Exklusive Partner-Deals bei YaHalyava</div>
                    </div>
                    <div class="cta">Jetzt sparen →</div>
                  </a>
                </body>
                </html>
            """.trimIndent(),
            heightDp = 112,
            isActive = true,
            clicksCount = 32,
            createdAt = now - 2000L
        )
    )
}
