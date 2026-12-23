package app.marlboroadvance.mpvex.ui.browser

import app.marlboroadvance.mpvex.domain.media.model.VideoFolder
import app.marlboroadvance.mpvex.ui.browser.base.BrowserAutoScroll
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserAutoScrollTest {
  private fun sampleFolder(path: String): VideoFolder =
    VideoFolder(
      bucketId = path,
      name = path.substringAfterLast('/'),
      path = path,
      videoCount = 3,
      totalSize = 3072L,
      totalDuration = 180_000L,
      lastModified = 1L,
    )

  @Test
  fun `findFolderIndex locates parent folder and handles file uri prefix`() {
    val folders =
      listOf(
        sampleFolder("/storage/emulated/0/Movies"),
        sampleFolder("/storage/emulated/0/Movies2"),
        sampleFolder("/storage/emulated/0/Anime"),
      )

    assertEquals(2, BrowserAutoScroll.findFolderIndex(folders, "/storage/emulated/0/Anime/ep12.mkv"))
    assertEquals(0, BrowserAutoScroll.findFolderIndex(folders, "file:///storage/emulated/0/Movies/trailer.mp4"))
    assertEquals(-1, BrowserAutoScroll.findFolderIndex(folders, "/storage/emulated/0/Other/clip.mp4"))
  }

  @Test
  fun `findVideoIndexByPaths matches exact video path`() {
    val videoPaths =
      listOf(
        "/storage/emulated/0/Anime/ep01.mkv",
        "/storage/emulated/0/Anime/ep02.mkv",
        "/storage/emulated/0/Anime/ep03.mkv",
      )

    assertEquals(1, BrowserAutoScroll.findVideoIndexByPaths(videoPaths, "/storage/emulated/0/Anime/ep02.mkv"))
    assertEquals(2, BrowserAutoScroll.findVideoIndexByPaths(videoPaths, "file:///storage/emulated/0/Anime/ep03.mkv"))
    assertEquals(-1, BrowserAutoScroll.findVideoIndexByPaths(videoPaths, "/storage/emulated/0/Anime/ep99.mkv"))
  }

  @Test
  fun `findFileSystemIndexByPaths accounts for breadcrumbs, folders before videos, and nested ancestors`() {
    val folderPaths =
      listOf(
        "/storage/emulated/0/Movies",
        "/storage/emulated/0/Anime",
      )
    val videoPaths =
      listOf(
        "/storage/emulated/0/root_clip.mp4",
        "/storage/emulated/0/root_clip2.mp4",
      )

    // With breadcrumbs (offset +1), folder1=1, folder2=2, video1=3, video2=4
    assertEquals(
      4,
      BrowserAutoScroll.findFileSystemIndexByPaths(
        folderPaths = folderPaths,
        videoPaths = videoPaths,
        hasBreadcrumbs = true,
        recentlyPlayedFilePath = "/storage/emulated/0/root_clip2.mp4",
      ),
    )

    // Nested video inside Anime highlights & scrolls to Anime folder
    assertEquals(
      2,
      BrowserAutoScroll.findFileSystemIndexByPaths(
        folderPaths = folderPaths,
        videoPaths = videoPaths,
        hasBreadcrumbs = true,
        recentlyPlayedFilePath = "/storage/emulated/0/Anime/Season1/ep05.mkv",
      ),
    )

    // Without breadcrumbs at root, offset is 0
    assertEquals(
      1,
      BrowserAutoScroll.findFileSystemIndexByPaths(
        folderPaths = folderPaths,
        videoPaths = videoPaths,
        hasBreadcrumbs = false,
        recentlyPlayedFilePath = "/storage/emulated/0/Anime/ep01.mkv",
      ),
    )

    assertTrue(BrowserAutoScroll.isInsideTreeFolder("/storage/emulated/0/Movies", "/storage/emulated/0/Movies/sub/a.mp4"))
    assertFalse(BrowserAutoScroll.isInsideTreeFolder("/storage/emulated/0/Movies", "/storage/emulated/0/Movies2/a.mp4"))
  }
}
