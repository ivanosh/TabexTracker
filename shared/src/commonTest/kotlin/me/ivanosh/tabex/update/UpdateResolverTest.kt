package me.ivanosh.tabex.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdateResolverTest {
    private fun release(tag: String, apk: Boolean = true, draft: Boolean = false, prerelease: Boolean = false) = GithubRelease(
        tagName = tag,
        body = "Notes $tag",
        draft = draft,
        prerelease = prerelease,
        htmlUrl = "https://github.com/o/r/releases/tag/$tag",
        assets = if (apk) listOf(GithubAsset("app-$tag.apk", "https://example.com/$tag.apk", 100)) else emptyList()
    )

    @Test
    fun versionsCompareNumerically() {
        assertTrue(AppVersion.parse("1.10")!! > AppVersion.parse("1.9")!!)
        assertTrue(AppVersion.parse("1.2.1")!! > AppVersion.parse("1.2")!!)
        assertEquals(AppVersion.parse("1.2"), AppVersion.parse("1.2.0"))
        assertEquals(AppVersion.parse("1.2"), AppVersion.parse("v1.2-debug"))
        assertNull(AppVersion.parse("nightly"))
        assertNull(AppVersion.parse(""))
    }

    @Test
    fun picksNewestPublishedReleaseWithApk() {
        val update = UpdateResolver.pick(
            "1.2-debug",
            listOf(
                release("1.5", draft = true),
                release("1.4", prerelease = true),
                release("1.3.1", apk = false),
                release("1.3"),
                release("1.2"),
                release("not-a-version")
            )
        )
        assertEquals("1.3", update?.version)
        assertEquals("https://example.com/1.3.apk", update?.apkUrl)
        assertEquals("Notes 1.3", update?.notes)
    }

    @Test
    fun noUpdateWhenUpToDate() {
        assertNull(UpdateResolver.pick("1.3", listOf(release("1.3"), release("1.2"))))
        assertNull(UpdateResolver.pick("1.3", emptyList()))
    }

    @Test
    fun parsesGithubJsonAndDigest() {
        val body = """
            [{"tag_name":"1.3","body":"Fixes","draft":false,"prerelease":false,"html_url":"https://x/1.3","id":1,
              "assets":[{"name":"checksums.txt","browser_download_url":"https://x/c","size":1},
                        {"name":"CytisineTracker-1.3.apk","browser_download_url":"https://x/a.apk","size":42,
                         "digest":"sha256:ABCDEF","uploader":{}}]}]
        """.trimIndent()
        val update = UpdateResolver.pick("1.2", UpdateResolver.parseReleases(body))
        assertEquals("https://x/a.apk", update?.apkUrl)
        assertEquals(42, update?.apkSize)
        assertEquals("abcdef", update?.sha256)
    }

    @Test
    fun checksAtMostDaily() {
        val day = UpdateResolver.CHECK_INTERVAL_MILLIS
        assertTrue(UpdateResolver.isCheckDue(0, day))
        assertFalse(UpdateResolver.isCheckDue(day, day + 1000))
        assertTrue(UpdateResolver.isCheckDue(day * 5, day))
    }

    @Test
    fun releaseNotesDropTechnicalFooter() {
        val body = "New name: Cytisine Tracker.\r\n\r\n---\r\n**Install:** download the APK.\r\nAPK SHA-256: `abc`"
        assertEquals("New name: Cytisine Tracker.", UpdateResolver.releaseNotes(body))
        assertEquals("Fixes", UpdateResolver.releaseNotes("Fixes"))
    }
}
