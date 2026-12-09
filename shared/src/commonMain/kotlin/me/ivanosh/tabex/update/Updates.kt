package me.ivanosh.tabex.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Релиз из GitHub API `GET /repos/{owner}/{repo}/releases`; лишние поля игнорируются. */
@Serializable
data class GithubRelease(
    @SerialName("tag_name") val tagName: String,
    val body: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GithubAsset> = emptyList()
)

@Serializable
data class GithubAsset(
    val name: String,
    @SerialName("browser_download_url") val downloadUrl: String,
    val size: Long = 0,
    /** `sha256:<hex>`; GitHub отдаёт его для ассетов, загруженных после середины 2025 года. */
    val digest: String? = null
)

/** Обновление, которое можно скачать и поставить. */
data class AvailableUpdate(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
    /** Ожидаемый SHA-256 APK в нижнем регистре; `null`, если GitHub его не прислал. */
    val sha256: String?,
    val pageUrl: String
)

/** Чистая логика апдейтера: разбор ответа GitHub и выбор релиза новее установленного. */
object UpdateResolver {
    private val json = Json { ignoreUnknownKeys = true }

    /** Как часто проверять обновления в фоне при запуске приложения. */
    const val CHECK_INTERVAL_MILLIS: Long = 24L * 60 * 60 * 1000

    fun parseReleases(body: String): List<GithubRelease> = json.decodeFromString(body)

    /**
     * Текст для окна обновления: только описание изменений. Всё после строки `---`
     * (инструкция по установке, SHA-256 APK и сертификата) — для страницы релиза.
     */
    fun releaseNotes(body: String): String = body.replace("\r\n", "\n").split(Regex("(?m)^---\\s*$")).first().trim()

    /**
     * Самый новый опубликованный (не черновик, не пре-релиз) релиз с APK,
     * если его версия выше [currentVersion]; иначе `null`.
     */
    fun pick(currentVersion: String, releases: List<GithubRelease>): AvailableUpdate? {
        val current = AppVersion.parse(currentVersion) ?: return null
        return releases
            .asSequence()
            .filter { !it.draft && !it.prerelease }
            .mapNotNull { release ->
                val version = AppVersion.parse(release.tagName) ?: return@mapNotNull null
                val apk = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) } ?: return@mapNotNull null
                Triple(version, release, apk)
            }
            .filter { (version) -> version > current }
            .maxByOrNull { (version) -> version }
            ?.let { (version, release, apk) ->
                AvailableUpdate(
                    version = version.toString(),
                    notes = releaseNotes(release.body.orEmpty()),
                    apkUrl = apk.downloadUrl,
                    apkSize = apk.size,
                    sha256 = apk.digest?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase(),
                    pageUrl = release.htmlUrl
                )
            }
    }

    /** Пора ли проверить снова; часы, переведённые назад, тоже дают повод проверить. */
    fun isCheckDue(lastCheckMillis: Long, nowMillis: Long): Boolean =
        nowMillis < lastCheckMillis || nowMillis - lastCheckMillis >= CHECK_INTERVAL_MILLIS
}

/** Версия вида `1.2` / `v1.2.3`; суффиксы вроде `-debug` отбрасываются. */
data class AppVersion(val parts: List<Int>) : Comparable<AppVersion> {
    override fun compareTo(other: AppVersion): Int {
        for (i in 0 until maxOf(parts.size, other.parts.size)) {
            val diff = parts.getOrElse(i) { 0 } - other.parts.getOrElse(i) { 0 }
            if (diff != 0) return diff
        }
        return 0
    }

    override fun equals(other: Any?): Boolean = other is AppVersion && compareTo(other) == 0

    override fun hashCode(): Int = parts.dropLastWhile { it == 0 }.hashCode()

    override fun toString(): String = parts.joinToString(".")

    companion object {
        fun parse(raw: String): AppVersion? {
            val core = raw.trim().removePrefix("v").removePrefix("V").substringBefore('-').substringBefore('+')
            val parts = core.split('.').map { it.toIntOrNull() ?: return null }
            return AppVersion(parts)
        }
    }
}
