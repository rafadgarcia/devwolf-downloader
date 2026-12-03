package com.devwolf.downloader

import com.devwolf.downloader.resolvers.GalleryDlLocalResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class JobWorkspacesTest {

    private fun tempCache(): File = File.createTempFile("devwolf-cache-", "").apply {
        delete()
        mkdirs()
    }

    @Test
    fun removesOrphanWorkspacesButKeepsActiveJobs() {
        val cache = tempCache()
        try {
            val root = JobWorkspaces.jobsRoot(cache)
            val active = File(root, "job-active").apply { mkdirs() }
            File(active, "media.part").writeBytes(ByteArray(10))
            val orphan = File(root, "job-orphan/sub").apply { mkdirs() }
            File(orphan, "media.mp4").writeBytes(ByteArray(30))
            File(root, "stray.tmp").writeBytes(ByteArray(5))

            val result = JobWorkspaces.cleanupOrphans(root) { it == "job-active" }

            assertEquals(2, result.filesRemoved)
            assertEquals(35L, result.bytesFreed)
            assertTrue(File(active, "media.part").exists())
            assertFalse(File(root, "job-orphan").exists())
            assertFalse(File(root, "stray.tmp").exists())
        } finally {
            cache.deleteRecursively()
        }
    }

    @Test
    fun missingJobsRootIsANoOp() {
        val cache = tempCache()
        try {
            val result = JobWorkspaces.cleanupOrphans(JobWorkspaces.jobsRoot(cache)) { false }
            assertEquals(0, result.filesRemoved)
            assertEquals(0L, result.bytesFreed)
        } finally {
            cache.deleteRecursively()
        }
    }

    @Test
    fun redditUserAgentUsesTheGivenVersion() {
        assertEquals(
            "android:com.devwolf.downloader:v3.1.0 (by /u/alice)",
            GalleryDlLocalResolver.buildRedditApiUserAgent("u/alice", versionName = "3.1.0"),
        )
        assertEquals(
            "android:com.devwolf.downloader:v3.1.0",
            GalleryDlLocalResolver.buildRedditApiUserAgent(null, versionName = "3.1.0"),
        )
        assertTrue(GalleryDlLocalResolver.buildRedditApiUserAgent(null).contains(BuildConfig.VERSION_NAME))
    }
}
