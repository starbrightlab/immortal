package com.immortal.launcher

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure geometry behind the screensaver's video fill mode (no Context). */
class PhotoFrameControllerTest {

  @Test
  fun videoCoverSize_widerClipCoversByHeight() {
    // 16:9 clip on a 4:3 screen: match the screen height, overflow horizontally.
    val (w, h) = PhotoFrameController.videoCoverSize(1920, 1080, 1280, 960)!!
    assertEquals(960, h)
    assertTrue("width $w must cover 1280", w >= 1280)
    // Aspect preserved: w/h == 1920/1080 (within rounding).
    assertEquals(1707, w)
  }

  @Test
  fun videoCoverSize_tallerClipCoversByWidth() {
    // Portrait phone clip on a landscape screen: match the width, overflow vertically.
    val (w, h) = PhotoFrameController.videoCoverSize(1080, 1920, 1920, 1080)!!
    assertEquals(1920, w)
    assertTrue("height $h must cover 1080", h >= 1080)
    assertEquals(3413, h)
  }

  @Test
  fun videoCoverSize_matchingAspectIsExactlyTheScreen() {
    assertEquals(Pair(1920, 1080), PhotoFrameController.videoCoverSize(3840, 2160, 1920, 1080))
  }

  @Test
  fun videoCoverSize_unknownDimensionsFallBack() {
    // Audio-only / not-yet-reported sizes and an unlaid-out host all mean "letterbox instead".
    assertNull(PhotoFrameController.videoCoverSize(0, 0, 1920, 1080))
    assertNull(PhotoFrameController.videoCoverSize(1920, 1080, 0, 0))
    assertNull(PhotoFrameController.videoCoverSize(-1, 1080, 1920, 1080))
  }

  @Test
  fun reshuffleForNextCycle_preservesItemsAndAvoidsImmediateRepeat() {
    val items = (1..10).map { "photo$it" }
    val previous = "photo7"
    for (seed in 0 until 100) {
      val shuffled = PhotoFrameController.reshuffleForNextCycle(items, previous, Random(seed))
      assertEquals(items.size, shuffled.size)
      assertEquals(items.toSet(), shuffled.toSet())
      assertNotEquals("seed=$seed repeated the last photo", previous, shuffled.first())
    }
  }

  @Test
  fun reshuffleForNextCycle_handlesEmptyAndSingleItem() {
    assertEquals(emptyList<String>(), PhotoFrameController.reshuffleForNextCycle(emptyList(), null))
    assertEquals(
        listOf("only"),
        PhotoFrameController.reshuffleForNextCycle(listOf("only"), "only", Random(1)))
  }

  @Test
  fun smbDefaultImageCap_allowsLargeNestedLibraries() {
    assertTrue(SmbSource.DEFAULT_IMAGE_CAP >= 10_000)
  }

  // Work queued after stop() must be dropped, not thrown on the main thread.
  @Test
  fun singleThread_dropsWorkAfterShutdownInsteadOfThrowing() {
    val ex = PhotoFrameController.singleThread()
    val ran = CountDownLatch(1)
    ex.execute { ran.countDown() }
    assertTrue(ran.await(5, TimeUnit.SECONDS))
    ex.shutdownNow()
    var lateRan = false
    ex.execute { lateRan = true }
    assertTrue(ex.awaitTermination(5, TimeUnit.SECONDS))
    assertFalse(lateRan)
  }
}
