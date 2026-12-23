package app.marlboroadvance.mpvex.ui.browser.base

import app.marlboroadvance.mpvex.domain.browser.FileSystemItem
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.media.model.VideoFolder
import java.io.File

internal object BrowserAutoScroll {
  fun normalizeLocalPath(path: String?): String? {
    val raw = path?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return if (raw.startsWith("file://")) {
      raw.removePrefix("file://")
    } else {
      raw
    }
  }

  fun isSameMediaPath(itemPath: String, recentlyPlayedFilePath: String?): Boolean {
    val normalizedTarget = normalizeLocalPath(recentlyPlayedFilePath) ?: return false
    val normalizedItem = normalizeLocalPath(itemPath) ?: return false
    return normalizedItem == normalizedTarget
  }

  fun isDirectChildOfFolder(folderPath: String, recentlyPlayedFilePath: String?): Boolean {
    val normalizedTarget = normalizeLocalPath(recentlyPlayedFilePath) ?: return false
    val normalizedFolder = normalizeLocalPath(folderPath)?.trimEnd('/') ?: return false
    val parentPath = runCatching { File(normalizedTarget).parent?.trimEnd('/') }.getOrNull() ?: return false
    return parentPath == normalizedFolder
  }

  fun isInsideTreeFolder(folderPath: String, recentlyPlayedFilePath: String?): Boolean {
    val normalizedTarget = normalizeLocalPath(recentlyPlayedFilePath) ?: return false
    val normalizedFolder = normalizeLocalPath(folderPath)?.trimEnd('/') ?: return false
    if (normalizedFolder.isEmpty()) return false
    return normalizedTarget.startsWith("$normalizedFolder/")
  }

  fun findFolderIndex(
    folders: List<VideoFolder>,
    recentlyPlayedFilePath: String?,
  ): Int {
    if (folders.isEmpty() || recentlyPlayedFilePath.isNullOrBlank()) return -1
    return folders.indexOfFirst { folder ->
      isDirectChildOfFolder(folder.path, recentlyPlayedFilePath)
    }
  }

  fun findVideoIndex(
    videos: List<Video>,
    recentlyPlayedFilePath: String?,
  ): Int = findVideoIndexByPaths(videos.map { it.path }, recentlyPlayedFilePath)

  fun findVideoIndexByPaths(
    videoPaths: List<String>,
    recentlyPlayedFilePath: String?,
  ): Int {
    if (videoPaths.isEmpty() || recentlyPlayedFilePath.isNullOrBlank()) return -1
    return videoPaths.indexOfFirst { path ->
      isSameMediaPath(path, recentlyPlayedFilePath)
    }
  }

  fun findFileSystemIndex(
    items: List<FileSystemItem>,
    hasBreadcrumbs: Boolean,
    recentlyPlayedFilePath: String?,
  ): Int {
    if (items.isEmpty() || recentlyPlayedFilePath.isNullOrBlank()) return -1
    val folders = items.filterIsInstance<FileSystemItem.Folder>().map { it.path }
    val videos = items.filterIsInstance<FileSystemItem.VideoFile>().map { it.video.path }
    return findFileSystemIndexByPaths(
      folderPaths = folders,
      videoPaths = videos,
      hasBreadcrumbs = hasBreadcrumbs,
      recentlyPlayedFilePath = recentlyPlayedFilePath,
    )
  }

  fun findFileSystemIndexByPaths(
    folderPaths: List<String>,
    videoPaths: List<String>,
    hasBreadcrumbs: Boolean,
    recentlyPlayedFilePath: String?,
  ): Int {
    if ((folderPaths.isEmpty() && videoPaths.isEmpty()) || recentlyPlayedFilePath.isNullOrBlank()) return -1
    val headerOffset = if (hasBreadcrumbs) 1 else 0

    val videoIndex = videoPaths.indexOfFirst { isSameMediaPath(it, recentlyPlayedFilePath) }
    if (videoIndex >= 0) {
      return headerOffset + folderPaths.size + videoIndex
    }

    val directFolderIndex = folderPaths.indexOfFirst { isDirectChildOfFolder(it, recentlyPlayedFilePath) }
    if (directFolderIndex >= 0) {
      return headerOffset + directFolderIndex
    }

    val ancestorFolderIndex = folderPaths.indexOfFirst { isInsideTreeFolder(it, recentlyPlayedFilePath) }
    if (ancestorFolderIndex >= 0) {
      return headerOffset + ancestorFolderIndex
    }

    return -1
  }
}
