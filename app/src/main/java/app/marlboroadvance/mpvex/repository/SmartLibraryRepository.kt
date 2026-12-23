package app.marlboroadvance.mpvex.repository

import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.util.Log
import app.marlboroadvance.mpvex.database.MpvExDatabase
import app.marlboroadvance.mpvex.database.entities.PlaybackStateEntity
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.recentlyplayed.repository.RecentlyPlayedRepository
import app.marlboroadvance.mpvex.domain.smartlibrary.SmartLibraryClassifier
import app.marlboroadvance.mpvex.domain.smartlibrary.VideoPlaybackSnapshot
import app.marlboroadvance.mpvex.domain.smartlibrary.model.NetworkStreamItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySnapshot
import app.marlboroadvance.mpvex.preferences.BrowserPreferences
import app.marlboroadvance.mpvex.preferences.FoldersPreferences
import app.marlboroadvance.mpvex.utils.storage.VideoScanUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@OptIn(FlowPreview::class)
class SmartLibraryRepository(
  private val context: Context,
  private val database: MpvExDatabase,
  private val recentlyPlayedRepository: RecentlyPlayedRepository,
  private val foldersPreferences: FoldersPreferences,
  private val browserPreferences: BrowserPreferences,
) {
  companion object {
    private const val TAG = "SmartLibraryRepository"
    private const val CACHE_FILE_NAME = "smart_library_cache_v1.json"
  }

  @Serializable
  private data class CachedVideoRecord(
    val id: Long,
    val title: String,
    val displayName: String,
    val path: String,
    val uriString: String,
    val duration: Long,
    val durationFormatted: String,
    val size: Long,
    val sizeFormatted: String,
    val dateModified: Long,
    val dateAdded: Long,
    val mimeType: String,
    val bucketId: String,
    val bucketDisplayName: String,
    val width: Int,
    val height: Int,
    val fps: Float,
    val resolution: String,
    val hasEmbeddedSubtitles: Boolean = false,
    val subtitleCodec: String = "",
  )

  @Serializable
  private data class CachedStreamRecord(
    val title: String,
    val url: String,
    val timestamp: Long,
    val hostLabel: String,
  )

  @Serializable
  private data class CachedSmartLibraryPayload(
    val videos: List<CachedVideoRecord> = emptyList(),
    val streamHistory: List<CachedStreamRecord> = emptyList(),
  )

  private val cacheJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val scanMutex = Mutex()
  private val playbackMutex = Mutex()
  private val cacheWriteMutex = Mutex()

  @Volatile
  private var hasPerformedSessionSync = false

  @Volatile
  private var cachedVideos: List<Video> = emptyList()

  @Volatile
  private var cachedStreams: List<NetworkStreamItem> = emptyList()

  private val _isBackgroundSyncing = MutableStateFlow(false)
  val isBackgroundSyncing: StateFlow<Boolean> = _isBackgroundSyncing.asStateFlow()

  private val _snapshotFlow = MutableStateFlow<SmartLibrarySnapshot?>(null)
  val snapshotFlow: StateFlow<SmartLibrarySnapshot?> = _snapshotFlow.asStateFlow()

  init {
    observePlaybackChanges()
  }

  private fun observePlaybackChanges() {
    repositoryScope.launch {
      merge(
        database.videoDataDao().observeAllPlaybackStates().drop(1),
        recentlyPlayedRepository.observeRecentlyPlayed(limit = 150).drop(1),
      )
        .debounce(30L)
        .collectLatest {
          runCatching {
            refreshPlaybackOnly()
          }.onFailure { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Instant playback merge skipped: ${error.javaClass.simpleName}")
          }
        }
    }
  }

  /**
   * Synchronously hydrates the in-memory snapshot from disk cache + Room during Application.onCreate()
   * so that even when Library is the Default Startup Tab, the first composed frame renders immediately
   * with zero loading spinner flash.
   */
  fun hydrateCacheSync(): SmartLibrarySnapshot? {
    _snapshotFlow.value?.let { return it }
    return runBlocking(Dispatchers.IO) {
      runCatching {
        loadCachedSnapshot()
      }.getOrNull()
    }
  }

  /**
   * Called from App.onCreate() so disk cache is already hydrated before the user switches to
   * the Library tab, and background sync begins silently.
   */
  suspend fun preloadOnAppLaunch() {
    runCatching {
      loadCachedSnapshot()
    }.onFailure { error ->
      if (error is CancellationException) throw error
      Log.w(TAG, "Preload disk cache skipped: ${error.javaClass.simpleName}")
    }
    syncOnceOnLaunch()
  }

  /**
   * Loads the last persisted library catalog immediately from local disk cache and pairs it
   * with fresh local playback states so the Library tab opens instantaneously without a spinner.
   */
  suspend fun loadCachedSnapshot(): SmartLibrarySnapshot? =
    withContext(Dispatchers.IO) {
      _snapshotFlow.value?.let { return@withContext it }
      readDiskCacheSnapshotLocked()
    }

  private suspend fun readDiskCacheSnapshotLocked(): SmartLibrarySnapshot? {
    val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
    if (!cacheFile.exists() || !cacheFile.canRead()) {
      return null
    }

    val payload = runCatching {
      cacheJson.decodeFromString<CachedSmartLibraryPayload>(cacheFile.readText())
    }.getOrElse { error ->
      if (error is CancellationException) throw error
      Log.w(TAG, "Failed reading library disk cache: ${error.javaClass.simpleName}")
      return null
    }

    if (payload.videos.isEmpty() && payload.streamHistory.isEmpty()) {
      return null
    }

    val blacklisted = foldersPreferences.blacklistedFolders.get()
    val videos = payload.videos.mapNotNull { rec ->
      val parentPath = File(rec.path).parent.orEmpty()
      if (parentPath in blacklisted) {
        null
      } else {
        val parsedUri = runCatching { Uri.parse(rec.uriString) }.getOrNull() ?: Uri.fromFile(File(rec.path))
        Video(
          id = rec.id,
          title = rec.title,
          displayName = rec.displayName,
          path = rec.path,
          uri = parsedUri,
          duration = rec.duration,
          durationFormatted = rec.durationFormatted,
          size = rec.size,
          sizeFormatted = rec.sizeFormatted,
          dateModified = rec.dateModified,
          dateAdded = rec.dateAdded,
          mimeType = rec.mimeType,
          bucketId = rec.bucketId,
          bucketDisplayName = rec.bucketDisplayName,
          width = rec.width,
          height = rec.height,
          fps = rec.fps,
          resolution = rec.resolution,
          hasEmbeddedSubtitles = rec.hasEmbeddedSubtitles,
          subtitleCodec = rec.subtitleCodec,
        )
      }
    }

    val loadedStreams = payload.streamHistory.map { stream ->
      NetworkStreamItem(
        title = stream.title,
        url = stream.url,
        timestamp = stream.timestamp,
        hostLabel = stream.hostLabel,
      )
    }

    cachedVideos = videos
    cachedStreams = loadedStreams
    val snapshot = buildSnapshotWithLocalPlayback(videos, fallbackStreams = loadedStreams)
    if (_snapshotFlow.value == null) {
      _snapshotFlow.value = snapshot
    }
    return _snapshotFlow.value
  }

  /**
   * Performs a single silent background refresh per app session so cached startups stay up to date
   * without re-running on every playback return or cancelling in-flight work.
   */
  suspend fun syncOnceOnLaunch(): SmartLibrarySnapshot? {
    if (hasPerformedSessionSync) {
      return _snapshotFlow.value
    }
    return withContext(Dispatchers.IO) {
      _isBackgroundSyncing.value = true
      try {
        scanMutex.withLock {
          if (hasPerformedSessionSync) {
            return@withLock _snapshotFlow.value
          }
          val snapshot = scanAndBuildSnapshotLocked(forceRescan = false)
          hasPerformedSessionSync = true
          snapshot
        }
      } finally {
        _isBackgroundSyncing.value = false
      }
    }
  }

  suspend fun loadSnapshot(forceRescan: Boolean = false): SmartLibrarySnapshot =
    withContext(Dispatchers.IO) {
      scanMutex.withLock {
        val snapshot = scanAndBuildSnapshotLocked(forceRescan = forceRescan)
        hasPerformedSessionSync = true
        snapshot
      }
    }

  fun requestAsyncPlaybackRefresh() {
    repositoryScope.launch {
      runCatching {
        refreshPlaybackOnly()
      }.onFailure { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Async playback refresh skipped: ${error.javaClass.simpleName}")
      }
    }
  }

  /**
   * Ultra-fast in-memory merge of updated Room playback states & recent history into the
   * already-scanned video list. Never touches MediaStore or files and never waits on storage scans.
   */
  suspend fun refreshPlaybackOnly(): SmartLibrarySnapshot? =
    withContext(Dispatchers.IO) {
      val snapshot = playbackMutex.withLock {
        if (cachedVideos.isEmpty()) {
          readDiskCacheSnapshotLocked()
        }
        val videos = cachedVideos
        if (videos.isEmpty() && cachedStreams.isEmpty()) {
          return@withLock _snapshotFlow.value
        }
        val updated = buildSnapshotWithLocalPlayback(videos, fallbackStreams = cachedStreams)
        _snapshotFlow.value = updated
        updated
      }
      if (snapshot != null) {
        val videosCopy = cachedVideos
        repositoryScope.launch {
          cacheWriteMutex.withLock {
            persistCacheLocked(videosCopy, snapshot.streamHistory)
          }
        }
      }
      snapshot
    }

  fun findSeries(seriesId: String): SmartLibraryEntry.SeriesEntry? =
    _snapshotFlow.value?.seriesById?.get(seriesId)

  private suspend fun scanAndBuildSnapshotLocked(forceRescan: Boolean): SmartLibrarySnapshot {
    if (forceRescan) {
      MediaFileRepository.clearCache()
      runCatching {
        val storageRoot = Environment.getExternalStorageDirectory()
        if (storageRoot.exists() && storageRoot.canRead()) {
          MediaScannerConnection.scanFile(
            context,
            arrayOf(storageRoot.absolutePath),
            arrayOf("video/*"),
            null,
          )
        }
      }.onFailure { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "MediaScanner trigger failed: ${error.javaClass.simpleName}")
      }
    }

    val blacklisted = foldersPreferences.blacklistedFolders.get()
    val collectedVideos = VideoScanUtils.getAllMediaStoreVideosFast(context, blacklisted)

    val snapshot = playbackMutex.withLock {
      val built = buildSnapshotWithLocalPlayback(collectedVideos, fallbackStreams = emptyList())
      cachedVideos = collectedVideos
      cachedStreams = built.streamHistory
      _snapshotFlow.value = built
      built
    }
    cacheWriteMutex.withLock {
      persistCacheLocked(collectedVideos, snapshot.streamHistory)
    }
    return snapshot
  }

  private suspend fun buildSnapshotWithLocalPlayback(
    collectedVideos: List<Video>,
    fallbackStreams: List<NetworkStreamItem>,
  ): SmartLibrarySnapshot {
    val playbackStates = runCatching {
      database.videoDataDao().getAllPlaybackStates()
    }.getOrElse { error ->
      if (error is CancellationException) throw error
      Log.e(TAG, "Failed reading playback states: ${error.javaClass.simpleName}")
      emptyList()
    }

    val recentEntities = runCatching {
      recentlyPlayedRepository.getRecentlyPlayed(limit = 150)
    }.getOrElse { error ->
      if (error is CancellationException) throw error
      Log.e(TAG, "Failed reading recent history: ${error.javaClass.simpleName}")
      emptyList()
    }

    val stateByTitle = HashMap<String, PlaybackStateEntity>(playbackStates.size * 2)
    playbackStates.forEach { state ->
      stateByTitle[state.mediaTitle] = state
      val noExt = state.mediaTitle.substringBeforeLast('.')
      if (noExt.isNotBlank() && noExt != state.mediaTitle && !stateByTitle.containsKey(noExt)) {
        stateByTitle[noExt] = state
      }
    }

    val recentTimestampByKey = HashMap<String, Long>(recentEntities.size * 2)
    val streamHistory = mutableListOf<NetworkStreamItem>()

    recentEntities.forEach { entity ->
      if (isNetworkUrl(entity.filePath)) {
        val hostLabel = runCatching { Uri.parse(entity.filePath).host }.getOrNull()
          ?.takeIf { it.isNotBlank() }
          ?: "Network Stream"
        val title = entity.videoTitle?.takeIf { it.isNotBlank() }
          ?: entity.fileName.takeIf { it.isNotBlank() }
          ?: hostLabel
        if (streamHistory.none { it.url == entity.filePath }) {
          streamHistory += NetworkStreamItem(
            title = title,
            url = entity.filePath,
            timestamp = entity.timestamp,
            hostLabel = hostLabel,
          )
        }
      } else {
        val fileNameKey = entity.fileName.ifBlank { File(entity.filePath).name }
        if (fileNameKey.isNotBlank()) {
          val prev = recentTimestampByKey[fileNameKey] ?: 0L
          if (entity.timestamp > prev) {
            recentTimestampByKey[fileNameKey] = entity.timestamp
          }
        }
        val noExt = fileNameKey.substringBeforeLast('.')
        if (noExt.isNotBlank()) {
          val prev = recentTimestampByKey[noExt] ?: 0L
          if (entity.timestamp > prev) {
            recentTimestampByKey[noExt] = entity.timestamp
          }
        }
      }
    }

    val resolvedStreams = if (streamHistory.isNotEmpty()) streamHistory else fallbackStreams
    val playbackSnapshots = HashMap<String, VideoPlaybackSnapshot>(collectedVideos.size)
    collectedVideos.forEach { video ->
      val state = stateByTitle[video.displayName] ?: stateByTitle[video.title]
      val timestamp = recentTimestampByKey[video.displayName] ?: recentTimestampByKey[video.title]
      if (state != null || timestamp != null) {
        playbackSnapshots[video.displayName] = VideoPlaybackSnapshot(
          playbackState = state,
          lastPlayedTimestamp = timestamp,
        )
      }
    }

    val watchedThreshold = browserPreferences.watchedThreshold.get()
    return SmartLibraryClassifier.buildSnapshot(
      videos = collectedVideos,
      playbackSnapshots = playbackSnapshots,
      streamHistory = resolvedStreams,
      watchedThresholdPercent = watchedThreshold,
    )
  }

  private fun persistCacheLocked(
    videos: List<Video>,
    streamHistory: List<NetworkStreamItem>,
  ) {
    runCatching {
      val payload = CachedSmartLibraryPayload(
        videos = videos.map { v ->
          CachedVideoRecord(
            id = v.id,
            title = v.title,
            displayName = v.displayName,
            path = v.path,
            uriString = v.uri.toString(),
            duration = v.duration,
            durationFormatted = v.durationFormatted,
            size = v.size,
            sizeFormatted = v.sizeFormatted,
            dateModified = v.dateModified,
            dateAdded = v.dateAdded,
            mimeType = v.mimeType,
            bucketId = v.bucketId,
            bucketDisplayName = v.bucketDisplayName,
            width = v.width,
            height = v.height,
            fps = v.fps,
            resolution = v.resolution,
            hasEmbeddedSubtitles = v.hasEmbeddedSubtitles,
            subtitleCodec = v.subtitleCodec,
          )
        },
        streamHistory = streamHistory.map { s ->
          CachedStreamRecord(
            title = s.title,
            url = s.url,
            timestamp = s.timestamp,
            hostLabel = s.hostLabel,
          )
        },
      )
      val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
      cacheFile.writeText(cacheJson.encodeToString(payload))
    }.onFailure { error ->
      Log.w(TAG, "Failed persisting library disk cache: ${error.javaClass.simpleName}")
    }
  }

  private fun isVideoAccessible(video: Video): Boolean {
    if (video.path.isBlank()) return false
    if (video.path.startsWith("content://")) return true
    return runCatching {
      val file = File(video.path)
      file.exists() && file.canRead()
    }.getOrDefault(true)
  }

  private fun isNetworkUrl(path: String): Boolean =
    path.startsWith("http://", ignoreCase = true) ||
      path.startsWith("https://", ignoreCase = true) ||
      path.startsWith("rtmp://", ignoreCase = true) ||
      path.startsWith("rtsp://", ignoreCase = true) ||
      path.startsWith("udp://", ignoreCase = true)
}
