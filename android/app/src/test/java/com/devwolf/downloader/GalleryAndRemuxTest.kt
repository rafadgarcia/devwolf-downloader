package com.devwolf.downloader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicLong

class GalleryAndRemuxTest {

    private fun tempDir(): File = File.createTempFile("devwolf-remux-", "").apply {
        delete()
        mkdirs()
    }

    private fun ftyp(brand: String): ByteArray = ByteBuffer.allocate(24)
        .putInt(24)
        .put("ftyp".toByteArray())
        .put(brand.toByteArray())
        .putInt(0x200)
        .put(brand.toByteArray())
        .put("mp41".toByteArray())
        .array()

    // ---- TwitterVideoRemuxer -------------------------------------------------------------------

    @Test
    fun remuxSkipsFilesThatAreNotTheXIso5Variant() {
        val dir = tempDir()
        try {
            val image = File(dir, "photo.jpg").apply { writeBytes(ftyp("iso5")) }
            assertSame(image, TwitterVideoRemuxer.remuxIfNeeded(image))

            val tiny = File(dir, "tiny.mp4").apply { writeBytes(ByteArray(8)) }
            assertSame(tiny, TwitterVideoRemuxer.remuxIfNeeded(tiny))

            val regular = File(dir, "regular.mp4").apply { writeBytes(ftyp("isom") + ByteArray(32)) }
            assertSame(regular, TwitterVideoRemuxer.remuxIfNeeded(regular))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun brokenIso5FileFailsWithoutLeavingTemporaryOutput() {
        val dir = tempDir()
        try {
            val broken = File(dir, "x.mp4").apply { writeBytes(ftyp("iso5") + ByteArray(64)) }
            try {
                TwitterVideoRemuxer.remuxIfNeeded(broken)
                fail("An iso5 MP4 without a video track must not be accepted")
            } catch (_: Exception) {
                // expected: the download is reported as failed instead of saving an unplayable file
            }
            val leftovers = dir.listFiles().orEmpty().filter { it.name.startsWith("x-remux-") }
            assertTrue("temporary remux output must be deleted", leftovers.isEmpty())
            assertTrue(broken.exists())
        } finally {
            dir.deleteRecursively()
        }
    }

    // ---- Gallery publication timeout ------------------------------------------------------------

    @Test
    fun stallTimeoutReturnsResultWhenWorkFinishes() {
        val done = CompletableFuture.completedFuture("ok")
        assertEquals("ok", MediaStoreHelper.awaitWithStallTimeout(done, AtomicLong(0L), stallMs = 10L, pollMs = 5L))
    }

    @Test
    fun stallTimeoutFiresOnlyWhenProgressStops() {
        // No progress at all: gives up and cancels the work.
        val stuck = CompletableFuture<String>()
        try {
            MediaStoreHelper.awaitWithStallTimeout(stuck, AtomicLong(0L), stallMs = 50L, pollMs = 10L, clock = { 1_000L })
            fail("Expected a stall timeout")
        } catch (_: MediaStoreHelper.StallTimeoutException) {
            assertTrue(stuck.isCancelled)
        }

        // Slow but steadily progressing work (longer than the stall limit) must succeed.
        val slow = CompletableFuture<String>()
        val progress = AtomicLong(System.currentTimeMillis())
        val worker = Thread {
            repeat(10) {
                Thread.sleep(20)
                progress.set(System.currentTimeMillis())
            }
            slow.complete("copied")
        }
        worker.start()
        assertEquals("copied", MediaStoreHelper.awaitWithStallTimeout(slow, progress, stallMs = 80L, pollMs = 10L))
        worker.join()
    }

    // ---- Video preview time limit ---------------------------------------------------------------

    @Test
    fun videoPreviewReturnsValueOrNullOnFailureAndTimeout() {
        assertEquals(42, MediaStoreHelper.readVideoPreview { 42 })
        assertNull(MediaStoreHelper.readVideoPreview<Int> { throw IllegalStateException("decoder failed") })
        val started = System.currentTimeMillis()
        assertNull(MediaStoreHelper.readVideoPreview { Thread.sleep(5_000); 1 })
        assertTrue("must give up after ~3 s", System.currentTimeMillis() - started < 4_500)
    }
}
