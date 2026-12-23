package app.marlboroadvance.mpvex.ui.browser.smartlibrary

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.marlboroadvance.mpvex.database.repository.VideoMetadataCacheRepository
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.smartlibrary.SmartLibraryClassifier
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryCategory
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySearchResults
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySnapshot
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySortOption
import app.marlboroadvance.mpvex.preferences.MediaLayoutMode
import app.marlboroadvance.mpvex.preferences.SmartLibraryPreferences
import app.marlboroadvance.mpvex.repository.SmartLibraryRepository
import app.marlboroadvance.mpvex.utils.permission.PermissionUtils.StorageOps
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

sealed interface SmartLibraryUiState {
  data object Loading : SmartLibraryUiState
  data class Error(val message: String, val canRetry: Boolean = true) : SmartLibraryUiState
  data class Ready(val snapshot: SmartLibrarySnapshot) : SmartLibraryUiState
}

class SmartLibraryViewModel(application: Application) : AndroidViewModel(application), KoinComponent {
  companion object {
    private const val TAG = "SmartLibraryViewModel"

    fun factory(application: Application): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        SmartLibraryViewModel(application)
      }
    }
  }

  private val repository: SmartLibraryRepository by inject()
  private val smartLibraryPreferences: SmartLibraryPreferences by inject()
  private val metadataCache: VideoMetadataCacheRepository by inject()

  private val _uiState = MutableStateFlow<SmartLibraryUiState>(
    repository.snapshotFlow.value?.let { SmartLibraryUiState.Ready(it) } ?: SmartLibraryUiState.Loading,
  )
  val uiState: StateFlow<SmartLibraryUiState> = _uiState.asStateFlow()

  private val _isManualRefreshing = MutableStateFlow(false)
  val isRefreshing: StateFlow<Boolean> =
    combine(_isManualRefreshing, repository.isBackgroundSyncing) { manual, background ->
      manual || background
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = _isManualRefreshing.value || repository.isBackgroundSyncing.value,
    )

  private val _selectedCategory = MutableStateFlow(SmartLibraryCategory.ALL)
  val selectedCategory: StateFlow<SmartLibraryCategory> = _selectedCategory.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _isSearchSubmitted = MutableStateFlow(false)
  val isSearchSubmitted: StateFlow<Boolean> = _isSearchSubmitted.asStateFlow()

  private var activeLoadJob: Job? = null

  init {
    observeRepositorySnapshot()
    initializeInstantWithSilentSync()
  }

  private fun observeRepositorySnapshot() {
    viewModelScope.launch {
      repository.snapshotFlow
        .filterNotNull()
        .collectLatest { snapshot ->
          _uiState.value = SmartLibraryUiState.Ready(snapshot)
        }
    }
  }

  fun syncPlaybackOnly() {
    viewModelScope.launch {
      runCatching {
        repository.refreshPlaybackOnly()
      }.onFailure { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Resume playback merge skipped: ${error.javaClass.simpleName}")
      }
    }
  }

  private fun initializeInstantWithSilentSync() {
    if (activeLoadJob?.isActive == true) return
    activeLoadJob = viewModelScope.launch {
      var hasReadyContent = _uiState.value is SmartLibraryUiState.Ready
      if (!hasReadyContent) {
        try {
          val cached = repository.loadCachedSnapshot()
          if (cached != null) {
            _uiState.value = SmartLibraryUiState.Ready(cached)
            hasReadyContent = true
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Disk cache load skipped: ${e.javaClass.simpleName}")
        }
      }

      if (!hasReadyContent) {
        _uiState.value = SmartLibraryUiState.Loading
      }

      try {
        val synced = repository.syncOnceOnLaunch()
        if (synced != null) {
          _uiState.value = SmartLibraryUiState.Ready(synced)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (error: Exception) {
        Log.e(TAG, "Background launch sync failed: ${error.javaClass.simpleName}")
        if (!hasReadyContent) {
          val msg = error.message?.takeIf { it.isNotBlank() }
            ?: "Unable to scan device media folders. Check storage access and try again."
          _uiState.value = SmartLibraryUiState.Error(message = msg)
        }
      }
    }
  }

  /**
   * Explicit manual refresh (pull-to-refresh, top bar button, retry, permission grant, or post-file-edit).
   * Never cancels a running scan destructively or surfaces CancellationException to the UI.
   */
  fun refresh(forceRescan: Boolean = true) {
    if (activeLoadJob?.isActive == true && !forceRescan) {
      return
    }
    val previousJob = activeLoadJob
    activeLoadJob = viewModelScope.launch {
      previousJob?.join()
      val hasReadyContent = _uiState.value is SmartLibraryUiState.Ready
      if (hasReadyContent) {
        _isManualRefreshing.value = true
      } else {
        _uiState.value = SmartLibraryUiState.Loading
      }

      try {
        val snapshot = repository.loadSnapshot(forceRescan = forceRescan)
        _uiState.value = SmartLibraryUiState.Ready(snapshot)
      } catch (e: CancellationException) {
        throw e
      } catch (error: Exception) {
        Log.e(TAG, "Smart library load failed: ${error.javaClass.simpleName}")
        if (!hasReadyContent) {
          val msg = error.message?.takeIf { it.isNotBlank() }
            ?: "Unable to scan device media folders. Check storage access and try again."
          _uiState.value = SmartLibraryUiState.Error(message = msg)
        }
      } finally {
        _isManualRefreshing.value = false
      }
    }
  }

  suspend fun deleteVideos(videos: List<Video>): Pair<Int, Int> {
    val result = StorageOps.deleteVideos(getApplication(), videos)
    metadataCache.invalidateVideos(videos.map { it.path })
    return result
  }

  suspend fun renameVideo(
    video: Video,
    newDisplayName: String,
  ): Result<Unit> {
    val oldPath = video.path
    val result = StorageOps.renameVideo(getApplication(), video, newDisplayName)
    result.onSuccess {
      metadataCache.invalidateVideo(oldPath)
    }
    return result
  }

  fun selectCategory(category: SmartLibraryCategory) {
    _selectedCategory.value = category
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
    if (query.isBlank()) {
      _isSearchSubmitted.value = false
    }
  }

  fun submitSearch() {
    if (_searchQuery.value.isNotBlank()) {
      _isSearchSubmitted.value = true
    }
  }

  fun clearSearch() {
    _searchQuery.value = ""
    _isSearchSubmitted.value = false
  }

  fun setLayoutMode(mode: MediaLayoutMode) {
    smartLibraryPreferences.layoutMode.set(mode)
  }

  fun toggleLayoutMode(current: MediaLayoutMode) {
    val next = if (current == MediaLayoutMode.GRID) MediaLayoutMode.LIST else MediaLayoutMode.GRID
    smartLibraryPreferences.layoutMode.set(next)
  }

  fun setSortOption(option: SmartLibrarySortOption) {
    smartLibraryPreferences.sortOption.set(option)
  }

  fun catalogEntries(
    snapshot: SmartLibrarySnapshot,
    category: SmartLibraryCategory,
    sortOption: SmartLibrarySortOption,
  ): List<SmartLibraryEntry> =
    SmartLibraryClassifier.sortEntries(
      entries = snapshot.entriesForCategory(category),
      sortOption = sortOption,
    )

  fun searchResults(
    snapshot: SmartLibrarySnapshot,
    query: String,
  ): SmartLibrarySearchResults = SmartLibraryClassifier.search(snapshot, query)
}
