package com.example.data.local

import com.example.BuildConfig
import com.example.data.local.SimpleJsonParser.optBoolean
import com.example.data.local.SimpleJsonParser.optInt
import com.example.data.local.SimpleJsonParser.optLong
import com.example.data.local.SimpleJsonParser.optLongOrNull
import com.example.data.local.SimpleJsonParser.optObject
import com.example.data.local.SimpleJsonParser.optObjectList
import com.example.data.local.SimpleJsonParser.optString
import com.example.data.model.AdDurationUnit
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.GiveawayEntity
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class GitHubAnnouncement(
    val id: String,
    val title: String,
    val message: String,
    val targetUrl: String = "",
    val isActive: Boolean = true
)

data class GitHubFeedPayload(
    val feedVersion: Int,
    val updatedAt: String,
    val announcement: GitHubAnnouncement?,
    val deals: List<DealEntity>,
    val ads: List<AdPlacementEntity>,
    val giveaways: List<GiveawayEntity>
)

data class GitHubReleaseInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String = "",
    val commitSha: String = ""
)

data class GitHubSyncFetchResult(
    val feed: GitHubFeedPayload?,
    val latestRelease: GitHubReleaseInfo?,
    val feedError: String? = null,
    val releaseError: String? = null
)

enum class ApkDownloadStatus {
    IDLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    NEEDS_INSTALL_PERMISSION,
    INSTALLER_OPENED,
    FAILED
}

data class GitHubSyncUiState(
    val isSyncing: Boolean = false,
    val lastSyncMillis: Long = 0L,
    val lastFeedVersion: Int = 0,
    val syncedDealsCount: Int = 0,
    val syncedAdsCount: Int = 0,
    val syncedGiveawaysCount: Int = 0,
    val liveAnnouncement: GitHubAnnouncement? = null,
    val availableUpdate: GitHubReleaseInfo? = null,
    val apkDownloadStatus: ApkDownloadStatus = ApkDownloadStatus.IDLE,
    val apkDownloadProgress: Int = 0,
    val downloadedApkPath: String? = null,
    val apkDownloadError: String? = null,
    val lastError: String? = null
)

object GitHubAutoSyncManager {

    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 8_000

    fun feedUrl(): String =
        "https://raw.githubusercontent.com/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/${BuildConfig.GITHUB_BRANCH}/portal-feed.json"

    fun releaseManifestUrl(): String =
        "https://github.com/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases/latest/download/release-manifest.json"

    fun latestReleaseApiUrl(): String =
        "https://api.github.com/repos/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases/latest"

    fun latestApkDownloadUrl(): String =
        "https://github.com/${BuildConfig.GITHUB_OWNER}/${BuildConfig.GITHUB_REPO}/releases/latest/download/YaHalyava.apk"

    suspend fun fetchUpdates(): GitHubSyncFetchResult = withContext(Dispatchers.IO) {
        var feedPayload: GitHubFeedPayload? = null
        var feedErr: String? = null
        try {
            val rawFeed = httpGet(feedUrl())
            feedPayload = parsePortalFeedJson(rawFeed)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            feedErr = t.message ?: "FEED_SYNC_FAILED"
        }

        var releaseInfo: GitHubReleaseInfo? = null
        var releaseErr: String? = null
        try {
            val rawManifest = httpGet(releaseManifestUrl())
            releaseInfo = parseReleaseManifestJson(rawManifest)
        } catch (ce: CancellationException) {
            throw ce
        } catch (manifestErr: Throwable) {
            try {
                val rawApi = httpGet(latestReleaseApiUrl())
                releaseInfo = parseGitHubReleaseApiJson(rawApi)
            } catch (ce: CancellationException) {
                throw ce
            } catch (apiErr: Throwable) {
                releaseErr = apiErr.message ?: manifestErr.message ?: "RELEASE_CHECK_FAILED"
            }
        }

        GitHubSyncFetchResult(
            feed = feedPayload,
            latestRelease = releaseInfo,
            feedError = feedErr,
            releaseError = releaseErr
        )
    }

    fun isUpdateAvailable(
        release: GitHubReleaseInfo?,
        installedVersionCode: Int = BuildConfig.VERSION_CODE,
        installedVersionName: String = BuildConfig.VERSION_NAME
    ): Boolean {
        if (release == null) return false
        if (release.versionCode > installedVersionCode) return true
        return compareSemVer(release.versionName, installedVersionName) > 0
    }

    internal fun compareSemVer(remoteName: String, localName: String): Int {
        val remoteParts = remoteName.trim().removePrefix("v").split('.').mapNotNull { it.toIntOrNull() }
        val localParts = localName.trim().removePrefix("v").split('.').mapNotNull { it.toIntOrNull() }
        if (remoteParts.isEmpty() || localParts.isEmpty()) return 0
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    fun parsePortalFeedJson(rawJson: String): GitHubFeedPayload {
        val root = SimpleJsonParser.parseObject(rawJson)
        val feedVersion = root.optInt("feedVersion", 1)
        val updatedAt = root.optString("updatedAt", "")

        val announcement = root.optObject("announcement")?.let { obj ->
            val title = obj.optString("title", "").trim()
            val message = obj.optString("message", "").trim()
            if (title.isBlank() && message.isBlank()) {
                null
            } else {
                GitHubAnnouncement(
                    id = obj.optString("id", "ann_$feedVersion").trim(),
                    title = title,
                    message = message,
                    targetUrl = obj.optString("targetUrl", "").trim(),
                    isActive = obj.optBoolean("isActive", true)
                )
            }
        }

        val dealsList = parseDeals(root.optObjectList("deals"))
        val adsList = parseAds(root.optObjectList("ads"))
        val giveawaysList = parseGiveaways(root.optObjectList("giveaways"))

        return GitHubFeedPayload(
            feedVersion = feedVersion,
            updatedAt = updatedAt,
            announcement = announcement,
            deals = dealsList,
            ads = adsList,
            giveaways = giveawaysList
        )
    }

    private fun parseDeals(items: List<Map<String, Any?>>): List<DealEntity> {
        val result = ArrayList<DealEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            val categoryName = obj.optString("category", DealCategory.GRATISPROBEN.name).trim()
            val normalizedCategory = DealCategory.fromName(categoryName).name
            val badgeName = obj.optString("badge", DealBadge.NEU.name).trim()
            val normalizedBadge = DealBadge.entries.firstOrNull {
                it.name.equals(badgeName, ignoreCase = true)
            }?.name ?: DealBadge.NEU.name

            result += DealEntity(
                syncKey = syncKey,
                title = title,
                summary = obj.optString("summary", "").trim(),
                description = obj.optString("description", "").trim(),
                category = normalizedCategory,
                badge = normalizedBadge,
                brandName = obj.optString("brandName", "YaHalyava").trim(),
                promoCode = obj.optString("promoCode", "").trim(),
                targetUrl = obj.optString("targetUrl", "").trim(),
                imageUri = obj.optString("imageUri", "drawable:img_deal_samples").trim()
                    .ifBlank { "drawable:img_deal_samples" },
                expiresAtLabel = obj.optString("expiresAtLabel", "").trim(),
                isFeatured = obj.optBoolean("isFeatured", false),
                isPublished = obj.optBoolean("isPublished", true),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
        return result
    }

    private fun parseAds(items: List<Map<String, Any?>>): List<AdPlacementEntity> {
        val result = ArrayList<AdPlacementEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            val adType = AdType.fromName(obj.optString("adType", AdType.TEXT_AD.name)).name
            val slot = AdPlacementSlot.fromName(obj.optString("slot", AdPlacementSlot.FEED_INLINE.name)).name
            val durationUnit = AdDurationUnit.fromName(obj.optString("durationUnit", AdDurationUnit.UNLIMITED.name)).name

            result += AdPlacementEntity(
                syncKey = syncKey,
                title = title,
                adType = adType,
                slot = slot,
                imageUri = obj.optString("imageUri", "").trim(),
                targetUrl = obj.optString("targetUrl", "").trim(),
                htmlCode = obj.optString("htmlCode", "").trim(),
                textHeadline = obj.optString("textHeadline", title).trim(),
                textBody = obj.optString("textBody", "").trim(),
                textCtaLabel = obj.optString("textCtaLabel", "Детальніше →").trim(),
                textAccentColor = obj.optString("textAccentColor", "CORAL").trim(),
                heightDp = obj.optInt("heightDp", 120).coerceIn(72, 260),
                isActive = obj.optBoolean("isActive", true),
                durationValue = obj.optInt("durationValue", 0).coerceAtLeast(0),
                durationUnit = durationUnit,
                expiresAtMillis = obj.optLongOrNull("expiresAtMillis"),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
        return result
    }

    private fun parseGiveaways(items: List<Map<String, Any?>>): List<GiveawayEntity> {
        val result = ArrayList<GiveawayEntity>(items.size)
        for (obj in items) {
            val syncKey = obj.optString("syncKey", "").trim()
            val title = obj.optString("title", "").trim()
            if (syncKey.isBlank() || title.isBlank()) continue

            result += GiveawayEntity(
                syncKey = syncKey,
                title = title,
                prizeDescription = obj.optString("prizeDescription", "").trim(),
                emoji = obj.optString("emoji", "🎁").ifBlank { "🎁" },
                drawDateLabel = obj.optString("drawDateLabel", "").trim(),
                minPointsRequired = obj.optInt("minPointsRequired", 0).coerceAtLeast(0),
                isActive = obj.optBoolean("isActive", true),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
        return result
    }

    fun parseReleaseManifestJson(rawJson: String): GitHubReleaseInfo {
        val root = SimpleJsonParser.parseObject(rawJson)
        val versionCode = root.optInt("versionCode", 0)
        val versionName = root.optString("versionName", "").trim()
            .ifBlank { if (versionCode > 0) "1.0.$versionCode" else "" }
        val apkUrl = root.optString("apkUrl", "").trim()
            .ifBlank { latestApkDownloadUrl() }
        val releaseNotes = root.optString("releaseNotes", "").trim()
        val commitSha = root.optString("commitSha", "").trim()
        return GitHubReleaseInfo(
            versionCode = versionCode,
            versionName = versionName,
            apkUrl = apkUrl,
            releaseNotes = releaseNotes,
            commitSha = commitSha
        )
    }

    fun parseGitHubReleaseApiJson(rawJson: String): GitHubReleaseInfo? {
        val root = SimpleJsonParser.parseObject(rawJson)
        val releaseName = root.optString("name", "").trim()
        val tagName = root.optString("tag_name", "").trim()
        val body = root.optString("body", "").trim()

        val versionMatch = Regex("""v?(\d+\.\d+\.(\d+))""").find("$releaseName $body $tagName")
        val versionName = versionMatch?.groupValues?.getOrNull(1) ?: ""
        val buildNumber = versionMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
        if (buildNumber <= 0 && versionName.isBlank()) return null

        var apkDownloadUrl = latestApkDownloadUrl()
        for (asset in root.optObjectList("assets")) {
            val assetName = asset.optString("name", "")
            val downloadUrl = asset.optString("browser_download_url", "")
            if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                apkDownloadUrl = downloadUrl
                break
            }
        }

        return GitHubReleaseInfo(
            versionCode = buildNumber,
            versionName = versionName.ifBlank { "1.0.$buildNumber" },
            apkUrl = apkDownloadUrl,
            releaseNotes = releaseName.ifBlank { body.take(180) }
        )
    }

    private fun httpGet(url: String): String {
        val separator = if (url.contains("?")) "&" else "?"
        val cacheBustedUrl = "$url${separator}t=${System.currentTimeMillis() / 30_000L}"
        val connection = (URL(cacheBustedUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            instanceFollowRedirects = true
            useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "YaHalyava-Android/${BuildConfig.VERSION_NAME}")
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP_$code")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
