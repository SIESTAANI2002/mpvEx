package app.marlboroadvance.mpvex.ui.browser.smartlibrary

import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.smartlibrary.model.NetworkStreamItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryCategory
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySearchResults
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySnapshot
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySortOption
import app.marlboroadvance.mpvex.preferences.MediaLayoutMode
import app.marlboroadvance.mpvex.preferences.SmartLibraryPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.presentation.Screen
import app.marlboroadvance.mpvex.presentation.components.pullrefresh.PullRefreshBox
import app.marlboroadvance.mpvex.ui.browser.LocalNavigationBarHeight
import app.marlboroadvance.mpvex.ui.browser.MainScreen
import app.marlboroadvance.mpvex.ui.browser.components.BrowserBottomBar
import app.marlboroadvance.mpvex.ui.browser.components.BrowserTopBar
import app.marlboroadvance.mpvex.ui.browser.dialogs.AddToPlaylistDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.DeleteConfirmationDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.FileOperationProgressDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.FolderPickerDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.RenameDialog
import app.marlboroadvance.mpvex.ui.browser.sheets.PlayLinkSheet
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.ContinueWatchingRow
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.HeroCarouselSection
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.NetworkStreamBannerCard
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.RecentMediaRow
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.SmartListRowCard
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.SmartPosterCard
import app.marlboroadvance.mpvex.ui.browser.states.PermissionDeniedState
import app.marlboroadvance.mpvex.domain.thumbnail.ThumbnailRepository
import app.marlboroadvance.mpvex.ui.mediainfo.MediaInfoActivity
import app.marlboroadvance.mpvex.ui.player.PlayerActivity
import app.marlboroadvance.mpvex.ui.utils.LocalBackStack
import app.marlboroadvance.mpvex.utils.media.CopyPasteOps
import app.marlboroadvance.mpvex.utils.media.MediaUtils
import app.marlboroadvance.mpvex.utils.media.OpenDocumentTreeContract
import app.marlboroadvance.mpvex.utils.permission.PermissionUtils
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import java.io.File

@Serializable
object SmartLibraryScreen : Screen {
  @OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
  @Composable
  override fun Content() {
    val context = LocalContext.current
    val backStack = LocalBackStack.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    val navigationBarHeight = LocalNavigationBarHeight.current

    val smartLibraryPreferences = koinInject<SmartLibraryPreferences>()
    val thumbnailRepository = koinInject<ThumbnailRepository>()
    val layoutMode by smartLibraryPreferences.layoutMode.collectAsState()
    val sortOption by smartLibraryPreferences.sortOption.collectAsState()

    val viewModel: SmartLibraryViewModel =
      viewModel(factory = SmartLibraryViewModel.factory(context.applicationContext as android.app.Application))

    val uiState by viewModel.uiState.collectAsState()
    val isRefreshingFlow by viewModel.isRefreshing.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearchSubmitted by viewModel.isSearchSubmitted.collectAsState()

    val isPullRefreshing = remember { mutableStateOf(false) }
    LaunchedEffect(isRefreshingFlow) {
      isPullRefreshing.value = isRefreshingFlow
    }

    var showPlayLinkSheet by rememberSaveable { mutableStateOf(false) }
    var selectedKeys by remember { mutableStateOf(emptySet<String>()) }
    var deleteDialogOpen by rememberSaveable { mutableStateOf(false) }
    var renameDialogOpen by rememberSaveable { mutableStateOf(false) }
    var addToPlaylistDialogOpen by rememberSaveable { mutableStateOf(false) }
    var folderPickerOpen by rememberSaveable { mutableStateOf(false) }
    var progressDialogOpen by rememberSaveable { mutableStateOf(false) }
    var operationType by remember { mutableStateOf<CopyPasteOps.OperationType?>(null) }
    val operationProgress by CopyPasteOps.operationProgress.collectAsState()

    val readySnapshot = (uiState as? SmartLibraryUiState.Ready)?.snapshot
    val isSearchActive = searchQuery.isNotBlank() || isSearchSubmitted

    val sortedCatalog = remember(readySnapshot, selectedCategory, sortOption) {
      readySnapshot?.let { viewModel.catalogEntries(it, selectedCategory, sortOption) }.orEmpty()
    }
    val activeSearchResults = remember(readySnapshot, searchQuery, isSearchActive) {
      if (readySnapshot != null && isSearchActive) {
        viewModel.searchResults(readySnapshot, searchQuery)
      } else {
        SmartLibrarySearchResults(query = "")
      }
    }
    val selectableEntries = remember(isSearchActive, activeSearchResults, sortedCatalog) {
      if (isSearchActive) {
        activeSearchResults.movies + activeSearchResults.series + activeSearchResults.anime + activeSearchResults.videos
      } else {
        sortedCatalog
      }
    }

    val selectedEntries = remember(readySnapshot, selectedKeys) {
      readySnapshot?.allEntries?.filter { it.stableKey in selectedKeys }.orEmpty()
    }
    val selectedVideos = remember(selectedEntries) {
      extractVideosFromEntries(selectedEntries)
    }
    val singleSelectedVideo = remember(selectedEntries, selectedVideos) {
      if (selectedEntries.size == 1 && selectedVideos.size == 1) selectedVideos.first() else null
    }
    val isInSelectionMode = selectedKeys.isNotEmpty()

    LaunchedEffect(readySnapshot) {
      if (readySnapshot != null && selectedKeys.isNotEmpty()) {
        val validKeys = readySnapshot.allEntries.mapTo(HashSet()) { it.stableKey }
        val filtered = selectedKeys.intersect(validKeys)
        if (filtered.size != selectedKeys.size) {
          selectedKeys = filtered
        }
      }
    }

    LaunchedEffect(isInSelectionMode) {
      MainScreen.updateSelectionState(
        isInSelectionMode = isInSelectionMode,
        isOnlyVideosSelected = isInSelectionMode,
        selectionManager = null,
      )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
      val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
          viewModel.syncPlaybackOnly()
        }
      }
      lifecycleOwner.lifecycle.addObserver(observer)
      onDispose {
        lifecycleOwner.lifecycle.removeObserver(observer)
        MainScreen.updateSelectionState(
          isInSelectionMode = false,
          isOnlyVideosSelected = false,
          selectionManager = null,
        )
      }
    }

    val treePickerLauncher =
      rememberLauncherForActivityResult(OpenDocumentTreeContract()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (selectedVideos.isEmpty() || operationType == null) return@rememberLauncherForActivityResult

        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
          )
        }

        progressDialogOpen = true
        coroutineScope.launch {
          when (operationType) {
            is CopyPasteOps.OperationType.Copy -> {
              CopyPasteOps.copyFilesToTreeUri(context, selectedVideos, uri)
            }
            is CopyPasteOps.OperationType.Move -> {
              CopyPasteOps.moveFilesToTreeUri(context, selectedVideos, uri)
            }
            else -> Unit
          }
        }
      }

    var previousPermissionGranted by remember { mutableStateOf<Boolean?>(null) }
    val permissionState = PermissionUtils.handleStoragePermission(
      onPermissionGranted = {
        if (previousPermissionGranted == false) {
          viewModel.refresh(forceRescan = true)
        }
      },
    )
    LaunchedEffect(permissionState.status) {
      val denied = permissionState.status is PermissionStatus.Denied
      previousPermissionGranted = !denied
      MainScreen.updatePermissionState(isDenied = denied)
    }

    BackHandler(enabled = isInSelectionMode) {
      selectedKeys = emptySet()
    }
    BackHandler(enabled = !isInSelectionMode && isSearchActive) {
      keyboardController?.hide()
      viewModel.clearSearch()
    }

    val toggleSelection: (SmartLibraryEntry) -> Unit = { entry ->
      selectedKeys = if (entry.stableKey in selectedKeys) {
        selectedKeys - entry.stableKey
      } else {
        selectedKeys + entry.stableKey
      }
    }

    val onEntryClick: (SmartLibraryEntry) -> Unit = { entry ->
      if (isInSelectionMode) {
        toggleSelection(entry)
      } else {
        when (entry) {
          is SmartLibraryEntry.SeriesEntry -> {
            backStack.add(SmartSeriesDetailScreen(seriesId = entry.seriesId))
          }
          is SmartLibraryEntry.StandaloneEntry -> {
            entry.primaryVideo?.let { MediaUtils.playFile(it, context, "smart_library") }
          }
        }
      }
    }

    val onStreamClick: (NetworkStreamItem) -> Unit = { stream ->
      MediaUtils.playFile(stream.url, context, "play_link")
    }

    val playSelectedVideos: () -> Unit = {
      if (selectedVideos.size == 1) {
        MediaUtils.playFile(selectedVideos.first(), context, "smart_library")
        selectedKeys = emptySet()
      } else if (selectedVideos.size > 1) {
        val intent = Intent(Intent.ACTION_VIEW, selectedVideos.first().uri).apply {
          setClass(context, PlayerActivity::class.java)
          putExtra("internal_launch", true)
          putParcelableArrayListExtra("playlist", ArrayList(selectedVideos.map { it.uri }))
          putExtra("playlist_index", 0)
          putExtra("launch_source", "playlist")
        }
        context.startActivity(intent)
        selectedKeys = emptySet()
      }
    }

    Scaffold(
      topBar = {
        if (isInSelectionMode) {
          BrowserTopBar(
            title = stringResource(R.string.smart_library_title),
            isInSelectionMode = true,
            selectedCount = selectedEntries.size,
            totalCount = selectableEntries.size.coerceAtLeast(selectedEntries.size),
            onCancelSelection = { selectedKeys = emptySet() },
            isSingleSelection = singleSelectedVideo != null,
            onPlayClick = if (selectedVideos.isNotEmpty()) playSelectedVideos else null,
            onAddToPlaylistClick = if (selectedVideos.isNotEmpty()) {
              { addToPlaylistDialogOpen = true }
            } else null,
            onRenameClick = {
              if (singleSelectedVideo != null) {
                renameDialogOpen = true
              }
            },
            onInfoClick = {
              val video = singleSelectedVideo
              if (video != null) {
                val intent = Intent(context, MediaInfoActivity::class.java).apply {
                  action = Intent.ACTION_VIEW
                  data = video.uri
                }
                context.startActivity(intent)
                selectedKeys = emptySet()
              }
            },
            onShareClick = if (selectedVideos.isNotEmpty()) {
              { MediaUtils.shareVideos(context, selectedVideos) }
            } else null,
            onDeleteClick = if (selectedVideos.isNotEmpty()) {
              { deleteDialogOpen = true }
            } else null,
            onSelectAll = {
              selectedKeys = selectableEntries.map { it.stableKey }.toSet()
            },
            onInvertSelection = {
              val allKeys = selectableEntries.map { it.stableKey }
              selectedKeys = allKeys.filter { it !in selectedKeys }.toSet()
            },
            onDeselectAll = { selectedKeys = emptySet() },
          )
        } else {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = if (MaterialTheme.colorScheme.background == Color.Black) {
                Color.Black
              } else {
                MaterialTheme.colorScheme.surfaceContainer
              },
            ),
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.VideoLibrary,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(26.dp),
                )
                Text(
                  text = stringResource(R.string.smart_library_title),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            },
            actions = {
              IconButton(
                onClick = { viewModel.refresh(forceRescan = true) },
                modifier = Modifier.testTag("smart_library_refresh_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = stringResource(R.string.smart_library_refresh),
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
              IconButton(
                onClick = { showPlayLinkSheet = true },
                modifier = Modifier.testTag("smart_library_stream_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Language,
                  contentDescription = stringResource(R.string.smart_library_network_stream),
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
            },
          )
        }
      },
    ) { paddingValues ->
      if (permissionState.status is PermissionStatus.Denied) {
        PermissionDeniedState(
          onRequestPermission = { permissionState.launchPermissionRequest() },
          modifier = Modifier.padding(paddingValues),
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            SmartLibrarySearchBar(
              query = searchQuery,
              onQueryChange = { viewModel.updateSearchQuery(it) },
              onSubmit = {
                keyboardController?.hide()
                viewModel.submitSearch()
              },
              onClear = {
                keyboardController?.hide()
                viewModel.clearSearch()
              },
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (!isSearchActive) {
              CategoryFilterChipsRow(
                selectedCategory = selectedCategory,
                onSelectCategory = { viewModel.selectCategory(it) },
              )
            }

            when (val state = uiState) {
              is SmartLibraryUiState.Loading -> {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = navigationBarHeight),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                  ) {
                    CircularProgressIndicator(modifier = Modifier.size(44.dp))
                    Text(
                      text = stringResource(R.string.smart_library_loading),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }

              is SmartLibraryUiState.Error -> {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp)
                    .padding(bottom = navigationBarHeight),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(24.dp),
                      color = MaterialTheme.colorScheme.errorContainer,
                      modifier = Modifier.size(72.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = Icons.Filled.ErrorOutline,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.onErrorContainer,
                          modifier = Modifier.size(36.dp),
                        )
                      }
                    }
                    Text(
                      text = stringResource(R.string.smart_library_error_title),
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.SemiBold,
                      textAlign = TextAlign.Center,
                    )
                    Text(
                      text = state.message,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textAlign = TextAlign.Center,
                    )
                    Button(
                      onClick = { viewModel.refresh(forceRescan = true) },
                      modifier = Modifier.testTag("smart_library_retry_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(text = stringResource(R.string.smart_library_retry))
                    }
                  }
                }
              }

              is SmartLibraryUiState.Ready -> {
                val snapshot = state.snapshot
                val bottomPad = if (isInSelectionMode) 96.dp else navigationBarHeight + 16.dp
                if (isSearchActive) {
                  SmartLibrarySearchContent(
                    results = activeSearchResults,
                    selectedKeys = selectedKeys,
                    bottomPadding = bottomPad,
                    thumbnailRepository = thumbnailRepository,
                    onEntryClick = onEntryClick,
                    onEntryLongClick = toggleSelection,
                    onStreamClick = onStreamClick,
                    onClearSearch = {
                      keyboardController?.hide()
                      viewModel.clearSearch()
                    },
                  )
                } else {
                  SmartLibraryCatalogBody(
                    snapshot = snapshot,
                    selectedCategory = selectedCategory,
                    catalogEntries = sortedCatalog,
                    selectedKeys = selectedKeys,
                    layoutMode = layoutMode,
                    sortOption = sortOption,
                    isRefreshing = isPullRefreshing,
                    bottomPadding = bottomPad,
                    thumbnailRepository = thumbnailRepository,
                    onRefresh = { viewModel.refresh(forceRescan = true) },
                    onScanClick = { viewModel.refresh(forceRescan = true) },
                    onToggleLayout = { viewModel.toggleLayoutMode(layoutMode) },
                    onSelectSort = { viewModel.setSortOption(it) },
                    onEntryClick = onEntryClick,
                    onEntryLongClick = toggleSelection,
                    onContinueWatchingClick = { item ->
                      item.video?.let { MediaUtils.playFile(it, context, "smart_library") }
                    },
                    onHeroClick = { hero ->
                      onEntryClick(hero.targetEntry)
                    },
                    onHeroLongClick = { hero ->
                      toggleSelection(hero.targetEntry)
                    },
                    onOpenStreamDialog = { showPlayLinkSheet = true },
                    onStreamClick = onStreamClick,
                  )
                }
              }
            }
          }

          AnimatedVisibility(
            visible = isInSelectionMode,
            enter = slideInVertically(
              animationSpec = tween(durationMillis = 280),
              initialOffsetY = { fullHeight -> fullHeight },
            ),
            exit = slideOutVertically(
              animationSpec = tween(durationMillis = 240),
              targetOffsetY = { fullHeight -> fullHeight },
            ),
            modifier = Modifier.align(Alignment.BottomCenter),
          ) {
            BrowserBottomBar(
              isSelectionMode = true,
              onCopyClick = {
                operationType = CopyPasteOps.OperationType.Copy
                if (CopyPasteOps.canUseDirectFileOperations()) {
                  folderPickerOpen = true
                } else {
                  treePickerLauncher.launch(null)
                }
              },
              onMoveClick = {
                operationType = CopyPasteOps.OperationType.Move
                if (CopyPasteOps.canUseDirectFileOperations()) {
                  folderPickerOpen = true
                } else {
                  treePickerLauncher.launch(null)
                }
              },
              onRenameClick = {
                if (singleSelectedVideo != null) {
                  renameDialogOpen = true
                }
              },
              onDeleteClick = {
                if (selectedVideos.isNotEmpty()) {
                  deleteDialogOpen = true
                }
              },
              onAddToPlaylistClick = {
                if (selectedVideos.isNotEmpty()) {
                  addToPlaylistDialogOpen = true
                }
              },
              showCopy = selectedVideos.isNotEmpty(),
              showMove = selectedVideos.isNotEmpty(),
              showRename = singleSelectedVideo != null,
              showDelete = selectedVideos.isNotEmpty(),
              showAddToPlaylist = selectedVideos.isNotEmpty(),
            )
          }
        }
      }

      PlayLinkSheet(
        isOpen = showPlayLinkSheet,
        onDismiss = { showPlayLinkSheet = false },
        onPlayLink = { url ->
          MediaUtils.playFile(url, context, "play_link")
        },
      )

      DeleteConfirmationDialog(
        isOpen = deleteDialogOpen && selectedVideos.isNotEmpty(),
        onDismiss = { deleteDialogOpen = false },
        onConfirm = {
          val targets = selectedVideos.toList()
          selectedKeys = emptySet()
          coroutineScope.launch {
            runCatching {
              val (deleted, failed) = viewModel.deleteVideos(targets)
              if (deleted > 0) {
                Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show()
              } else if (failed > 0) {
                Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show()
              }
            }.onFailure { error ->
              Toast.makeText(context, "Failed to delete: ${error.message}", Toast.LENGTH_SHORT).show()
            }
            viewModel.refresh(forceRescan = true)
          }
        },
        itemType = "video",
        itemCount = selectedVideos.size,
        itemNames = selectedVideos.map { it.displayName },
      )

      val videoToRename = singleSelectedVideo
      if (renameDialogOpen && videoToRename != null) {
        val baseName = videoToRename.displayName.substringBeforeLast('.')
        val ext = videoToRename.displayName.substringAfterLast('.', "")
        val extension = if (ext.isNotEmpty() && ext != videoToRename.displayName) ".$ext" else null
        RenameDialog(
          isOpen = true,
          onDismiss = { renameDialogOpen = false },
          onConfirm = { newName ->
            selectedKeys = emptySet()
            coroutineScope.launch {
              runCatching {
                val result = viewModel.renameVideo(videoToRename, newName)
                result.onSuccess {
                  Toast.makeText(context, "Renamed successfully", Toast.LENGTH_SHORT).show()
                }.onFailure { error ->
                  Toast.makeText(context, "Failed to rename: ${error.message}", Toast.LENGTH_SHORT).show()
                }
              }.onFailure { error ->
                Toast.makeText(context, "Failed to rename: ${error.message}", Toast.LENGTH_SHORT).show()
              }
              viewModel.refresh(forceRescan = true)
            }
          },
          currentName = baseName,
          itemType = "file",
          extension = extension,
        )
      }

      FolderPickerDialog(
        isOpen = folderPickerOpen,
        currentPath =
          selectedVideos.firstOrNull()?.let { File(it.path).parent }
            ?: Environment.getExternalStorageDirectory().absolutePath,
        onDismiss = { folderPickerOpen = false },
        onFolderSelected = { destinationPath ->
          folderPickerOpen = false
          val targets = selectedVideos.toList()
          val op = operationType
          if (targets.isNotEmpty() && op != null) {
            progressDialogOpen = true
            coroutineScope.launch {
              when (op) {
                is CopyPasteOps.OperationType.Copy -> {
                  CopyPasteOps.copyFiles(context, targets, destinationPath)
                }
                is CopyPasteOps.OperationType.Move -> {
                  CopyPasteOps.moveFiles(context, targets, destinationPath)
                }
                else -> Unit
              }
            }
          }
        },
      )

      operationType?.let { currentOp ->
        FileOperationProgressDialog(
          isOpen = progressDialogOpen,
          operationType = currentOp,
          progress = operationProgress,
          onCancel = { CopyPasteOps.cancelOperation() },
          onDismiss = {
            progressDialogOpen = false
            operationType = null
            selectedKeys = emptySet()
            viewModel.refresh(forceRescan = true)
          },
        )
      }

      AddToPlaylistDialog(
        isOpen = addToPlaylistDialogOpen && selectedVideos.isNotEmpty(),
        videos = selectedVideos,
        onDismiss = { addToPlaylistDialogOpen = false },
        onSuccess = {
          selectedKeys = emptySet()
        },
      )
    }
  }
}

private fun extractVideosFromEntries(entries: List<SmartLibraryEntry>): List<Video> {
  val seen = HashSet<String>()
  val result = ArrayList<Video>()
  entries.forEach { entry ->
    when (entry) {
      is SmartLibraryEntry.StandaloneEntry -> {
        entry.primaryVideo?.let { video ->
          if (seen.add(video.path)) {
            result.add(video)
          }
        }
      }
      is SmartLibraryEntry.SeriesEntry -> {
        entry.episodes.forEach { ep ->
          ep.video?.let { video ->
            if (seen.add(video.path)) {
              result.add(video)
            }
          }
        }
      }
    }
  }
  return result
}

@Composable
private fun SmartLibrarySearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    singleLine = true,
    shape = RoundedCornerShape(28.dp),
    placeholder = {
      Text(
        text = stringResource(R.string.smart_library_search_placeholder),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Filled.Search,
        contentDescription = stringResource(R.string.smart_library_search_placeholder),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(
          onClick = onClear,
          modifier = Modifier.testTag("smart_library_search_clear"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(R.string.smart_library_clear_search),
          )
        }
      }
    },
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
      focusedBorderColor = MaterialTheme.colorScheme.primary,
      unfocusedBorderColor = Color.Transparent,
    ),
    modifier = modifier.testTag("smart_library_search_field"),
  )
}

@Composable
private fun CategoryFilterChipsRow(
  selectedCategory: SmartLibraryCategory,
  onSelectCategory: (SmartLibraryCategory) -> Unit,
) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    items(
      items = SmartLibraryCategory.entries,
      key = { it.name },
    ) { category ->
      val selected = category == selectedCategory
      FilterChip(
        selected = selected,
        onClick = { onSelectCategory(category) },
        label = {
          Text(
            text = category.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
          )
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier
          .padding(vertical = 2.dp)
          .testTag("smart_library_chip_${category.name.lowercase()}"),
      )
    }
  }
}

@Composable
private fun SmartLibraryCatalogBody(
  snapshot: SmartLibrarySnapshot,
  selectedCategory: SmartLibraryCategory,
  catalogEntries: List<SmartLibraryEntry>,
  selectedKeys: Set<String>,
  layoutMode: MediaLayoutMode,
  sortOption: SmartLibrarySortOption,
  isRefreshing: androidx.compose.runtime.MutableState<Boolean>,
  bottomPadding: androidx.compose.ui.unit.Dp,
  thumbnailRepository: ThumbnailRepository,
  onRefresh: suspend () -> Unit,
  onScanClick: () -> Unit,
  onToggleLayout: () -> Unit,
  onSelectSort: (SmartLibrarySortOption) -> Unit,
  onEntryClick: (SmartLibraryEntry) -> Unit,
  onEntryLongClick: (SmartLibraryEntry) -> Unit,
  onContinueWatchingClick: (app.marlboroadvance.mpvex.domain.smartlibrary.model.ContinueWatchingItem) -> Unit,
  onHeroClick: (app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartHeroItem) -> Unit,
  onHeroLongClick: (app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartHeroItem) -> Unit,
  onOpenStreamDialog: () -> Unit,
  onStreamClick: (NetworkStreamItem) -> Unit,
) {
  val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
  val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }

  val isAll = selectedCategory == SmartLibraryCategory.ALL
  val categoryRecentItems = remember(snapshot, selectedCategory, isAll) {
    if (isAll) emptyList() else snapshot.recentForCategory(selectedCategory)
  }

  val headerItemCount = remember(
    isAll,
    snapshot.heroItems.size,
    snapshot.continueWatching.size,
    categoryRecentItems.size,
  ) {
    var count = 0
    if (isAll && snapshot.heroItems.isNotEmpty()) count++
    if (isAll) count++
    if (isAll && snapshot.continueWatching.isNotEmpty()) count++
    if (!isAll && categoryRecentItems.isNotEmpty()) count++
    count++
    count
  }

  var previousLayoutMode by remember { mutableStateOf(layoutMode) }
  var preservedRelativeCatalogIndex by remember { mutableIntStateOf(0) }

  LaunchedEffect(layoutMode) {
    if (previousLayoutMode != layoutMode) {
      val prevFirst = if (previousLayoutMode == MediaLayoutMode.GRID) {
        gridState.firstVisibleItemIndex
      } else {
        listState.firstVisibleItemIndex
      }
      preservedRelativeCatalogIndex = if (prevFirst >= headerItemCount) {
        prevFirst - headerItemCount
      } else {
        0
      }
      val targetIndex = if (prevFirst == 0) 0 else headerItemCount + preservedRelativeCatalogIndex
      if (layoutMode == MediaLayoutMode.GRID) {
        gridState.scrollToItem(targetIndex.coerceAtLeast(0))
      } else {
        listState.scrollToItem(targetIndex.coerceAtLeast(0))
      }
      previousLayoutMode = layoutMode
    }
  }

  val isGlobalEmpty = snapshot.allEntries.isEmpty() && snapshot.streamHistory.isEmpty()
  val isCategoryEmpty = !isGlobalEmpty && catalogEntries.isEmpty()
  val isSelectionMode = selectedKeys.isNotEmpty()

  val isGridAtTop by remember(gridState) {
    derivedStateOf {
      gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
    }
  }

  PullRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = onRefresh,
    enabled = !isSelectionMode && if (layoutMode == MediaLayoutMode.GRID) isGridAtTop else true,
    listState = if (layoutMode == MediaLayoutMode.LIST) listState else null,
    modifier = Modifier.fillMaxSize(),
  ) {
    when {
      isGlobalEmpty -> {
        SmartLibraryEmptyView(
          title = stringResource(R.string.smart_library_empty_global_title),
          message = stringResource(R.string.smart_library_empty_global_message),
          primaryActionLabel = stringResource(R.string.smart_library_scan_library),
          onPrimaryAction = onScanClick,
          secondaryActionLabel = stringResource(R.string.smart_library_network_stream),
          onSecondaryAction = onOpenStreamDialog,
          bottomPadding = bottomPadding,
        )
      }

      isCategoryEmpty -> {
        SmartLibraryEmptyView(
          title = stringResource(R.string.smart_library_empty_category_title, selectedCategory.label),
          message = stringResource(R.string.smart_library_empty_category_message),
          primaryActionLabel = stringResource(R.string.smart_library_scan_library),
          onPrimaryAction = onScanClick,
          secondaryActionLabel = null,
          onSecondaryAction = null,
          bottomPadding = bottomPadding,
        )
      }

      layoutMode == MediaLayoutMode.GRID -> {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val columns = when {
            maxWidth >= 960.dp -> 5
            maxWidth >= 680.dp -> 4
            else -> 3
          }
          val columnPaddings = remember(columns) {
            val outer = 16f
            val gap = 12f
            val reduction = (outer * 2f + gap * (columns - 1)) / columns
            List(columns) { col ->
              val start = (outer - col * (reduction - gap)).coerceAtLeast(0f)
              val end = (reduction - start).coerceAtLeast(0f)
              PaddingValues(start = start.dp, end = end.dp)
            }
          }

          LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier
              .fillMaxSize()
              .testTag("smart_library_grid"),
          ) {
            if (isAll && snapshot.heroItems.isNotEmpty()) {
              item(key = "section_hero", contentType = "hero", span = { GridItemSpan(maxLineSpan) }) {
                HeroCarouselSection(
                  heroItems = snapshot.heroItems,
                  onHeroClick = onHeroClick,
                  onHeroLongClick = onHeroLongClick,
                  autoAnimate = !isSelectionMode,
                  isScanning = isRefreshing.value,
                  selectedKeys = selectedKeys,
                  thumbnailRepository = thumbnailRepository,
                )
              }
            }

            if (isAll) {
              item(key = "section_network", contentType = "network_banner", span = { GridItemSpan(maxLineSpan) }) {
                NetworkStreamBannerCard(
                  recentStreams = snapshot.streamHistory,
                  onOpenStreamDialog = onOpenStreamDialog,
                  onPlayStreamUrl = onStreamClick,
                )
              }
            }

            if (isAll && snapshot.continueWatching.isNotEmpty()) {
              item(key = "section_continue", contentType = "continue_watching", span = { GridItemSpan(maxLineSpan) }) {
                ContinueWatchingRow(
                  items = snapshot.continueWatching,
                  onItemClick = onContinueWatchingClick,
                  thumbnailRepository = thumbnailRepository,
                )
              }
            }

            if (!isAll && categoryRecentItems.isNotEmpty()) {
              item(key = "section_recent", contentType = "recent_row", span = { GridItemSpan(maxLineSpan) }) {
                RecentMediaRow(
                  heading = recentHeadingFor(selectedCategory),
                  items = categoryRecentItems,
                  selectedKeys = selectedKeys,
                  onEntryClick = onEntryClick,
                  onEntryLongClick = onEntryLongClick,
                  thumbnailRepository = thumbnailRepository,
                )
              }
            }

            item(key = "section_catalog_header", contentType = "catalog_header", span = { GridItemSpan(maxLineSpan) }) {
              CatalogHeaderControls(
                category = selectedCategory,
                itemCount = catalogEntries.size,
                layoutMode = layoutMode,
                sortOption = sortOption,
                onToggleLayout = onToggleLayout,
                onSelectSort = onSelectSort,
              )
            }

            itemsIndexed(
              items = catalogEntries,
              key = { _, entry -> entry.stableKey },
              contentType = { _, _ -> "poster_card" },
            ) { index, entry ->
              val col = index % columns
              SmartPosterCard(
                entry = entry,
                onClick = { onEntryClick(entry) },
                onLongClick = { onEntryLongClick(entry) },
                isSelected = entry.stableKey in selectedKeys,
                isSelectionMode = isSelectionMode,
                compact = true,
                thumbnailRepository = thumbnailRepository,
                modifier = Modifier.padding(columnPaddings[col]),
              )
            }
          }
        }
      }

      else -> {
        LazyColumn(
          state = listState,
          contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier
            .fillMaxSize()
            .testTag("smart_library_list"),
        ) {
          if (isAll && snapshot.heroItems.isNotEmpty()) {
            item(key = "section_hero", contentType = "hero") {
              HeroCarouselSection(
                heroItems = snapshot.heroItems,
                onHeroClick = onHeroClick,
                onHeroLongClick = onHeroLongClick,
                autoAnimate = !isSelectionMode,
                isScanning = isRefreshing.value,
                selectedKeys = selectedKeys,
                thumbnailRepository = thumbnailRepository,
              )
            }
          }

          if (isAll) {
            item(key = "section_network", contentType = "network_banner") {
              NetworkStreamBannerCard(
                recentStreams = snapshot.streamHistory,
                onOpenStreamDialog = onOpenStreamDialog,
                onPlayStreamUrl = onStreamClick,
              )
            }
          }

          if (isAll && snapshot.continueWatching.isNotEmpty()) {
            item(key = "section_continue", contentType = "continue_watching") {
              ContinueWatchingRow(
                items = snapshot.continueWatching,
                onItemClick = onContinueWatchingClick,
                thumbnailRepository = thumbnailRepository,
              )
            }
          }

          if (!isAll && categoryRecentItems.isNotEmpty()) {
            item(key = "section_recent", contentType = "recent_row") {
              RecentMediaRow(
                heading = recentHeadingFor(selectedCategory),
                items = categoryRecentItems,
                selectedKeys = selectedKeys,
                onEntryClick = onEntryClick,
                onEntryLongClick = onEntryLongClick,
                thumbnailRepository = thumbnailRepository,
              )
            }
          }

          item(key = "section_catalog_header", contentType = "catalog_header") {
            CatalogHeaderControls(
              category = selectedCategory,
              itemCount = catalogEntries.size,
              layoutMode = layoutMode,
              sortOption = sortOption,
              onToggleLayout = onToggleLayout,
              onSelectSort = onSelectSort,
            )
          }

          items(
            items = catalogEntries,
            key = { it.stableKey },
            contentType = { "list_row" },
          ) { entry ->
            SmartListRowCard(
              entry = entry,
              onClick = { onEntryClick(entry) },
              onLongClick = { onEntryLongClick(entry) },
              isSelected = entry.stableKey in selectedKeys,
              isSelectionMode = isSelectionMode,
              thumbnailRepository = thumbnailRepository,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CatalogHeaderControls(
  category: SmartLibraryCategory,
  itemCount: Int,
  layoutMode: MediaLayoutMode,
  sortOption: SmartLibrarySortOption,
  onToggleLayout: () -> Unit,
  onSelectSort: (SmartLibrarySortOption) -> Unit,
) {
  var sortMenuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = when (category) {
          SmartLibraryCategory.ALL -> "All Media"
          SmartLibraryCategory.MOVIES -> "Movies"
          SmartLibraryCategory.TV_SHOWS -> "TV Shows"
          SmartLibraryCategory.ANIME -> "Anime"
        },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "$itemCount ${if (itemCount == 1) "item" else "items"} · ${sortOption.label}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      Box {
        FilledTonalButton(
          onClick = { sortMenuExpanded = true },
          shape = RoundedCornerShape(50),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier.testTag("smart_library_sort_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Sort,
            contentDescription = stringResource(R.string.smart_library_sort_by),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.smart_library_sort_by),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        DropdownMenu(
          expanded = sortMenuExpanded,
          onDismissRequest = { sortMenuExpanded = false },
        ) {
          SmartLibrarySortOption.entries.forEach { option ->
            val selected = option == sortOption
            DropdownMenuItem(
              text = {
                Text(
                  text = option.label,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                )
              },
              trailingIcon = {
                if (selected) {
                  Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              },
              onClick = {
                onSelectSort(option)
                sortMenuExpanded = false
              },
            )
          }
        }
      }

      IconButton(
        onClick = onToggleLayout,
        modifier = Modifier.testTag("smart_library_layout_toggle"),
      ) {
        Icon(
          imageVector = if (layoutMode == MediaLayoutMode.GRID) {
            Icons.AutoMirrored.Filled.ViewList
          } else {
            Icons.Filled.GridView
          },
          contentDescription = stringResource(
            if (layoutMode == MediaLayoutMode.GRID) {
              R.string.smart_library_layout_list
            } else {
              R.string.smart_library_layout_grid
            },
          ),
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun SmartLibrarySearchContent(
  results: SmartLibrarySearchResults,
  selectedKeys: Set<String>,
  bottomPadding: androidx.compose.ui.unit.Dp,
  thumbnailRepository: ThumbnailRepository,
  onEntryClick: (SmartLibraryEntry) -> Unit,
  onEntryLongClick: (SmartLibraryEntry) -> Unit,
  onStreamClick: (NetworkStreamItem) -> Unit,
  onClearSearch: () -> Unit,
) {
  if (results.isEmpty) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 32.dp)
        .padding(bottom = bottomPadding),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Search,
          contentDescription = null,
          modifier = Modifier.size(56.dp),
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Text(
          text = stringResource(R.string.smart_library_search_empty_title, results.query),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.smart_library_search_empty_message),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onClearSearch) {
          Text(text = stringResource(R.string.smart_library_clear_search))
        }
      }
    }
    return
  }

  val isSelectionMode = selectedKeys.isNotEmpty()
  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier
      .fillMaxSize()
      .testTag("smart_library_search_results"),
  ) {
    if (results.movies.isNotEmpty()) {
      item(key = "search_header_movies") {
        SearchSectionTitle("Movies (${results.movies.size})")
      }
      items(results.movies, key = { "search_movie_${it.stableKey}" }) { entry ->
        SmartListRowCard(
          entry = entry,
          onClick = { onEntryClick(entry) },
          onLongClick = { onEntryLongClick(entry) },
          isSelected = entry.stableKey in selectedKeys,
          isSelectionMode = isSelectionMode,
          thumbnailRepository = thumbnailRepository,
        )
      }
    }

    if (results.series.isNotEmpty()) {
      item(key = "search_header_series") {
        SearchSectionTitle("TV Shows (${results.series.size})")
      }
      items(results.series, key = { "search_series_${it.stableKey}" }) { entry ->
        SmartListRowCard(
          entry = entry,
          onClick = { onEntryClick(entry) },
          onLongClick = { onEntryLongClick(entry) },
          isSelected = entry.stableKey in selectedKeys,
          isSelectionMode = isSelectionMode,
          thumbnailRepository = thumbnailRepository,
        )
      }
    }

    if (results.anime.isNotEmpty()) {
      item(key = "search_header_anime") {
        SearchSectionTitle("Anime (${results.anime.size})")
      }
      items(results.anime, key = { "search_anime_${it.stableKey}" }) { entry ->
        SmartListRowCard(
          entry = entry,
          onClick = { onEntryClick(entry) },
          onLongClick = { onEntryLongClick(entry) },
          isSelected = entry.stableKey in selectedKeys,
          isSelectionMode = isSelectionMode,
          thumbnailRepository = thumbnailRepository,
        )
      }
    }

    if (results.videos.isNotEmpty()) {
      item(key = "search_header_videos") {
        SearchSectionTitle("Videos (${results.videos.size})")
      }
      items(results.videos, key = { "search_video_${it.stableKey}" }) { entry ->
        SmartListRowCard(
          entry = entry,
          onClick = { onEntryClick(entry) },
          onLongClick = { onEntryLongClick(entry) },
          isSelected = entry.stableKey in selectedKeys,
          isSelectionMode = isSelectionMode,
          thumbnailRepository = thumbnailRepository,
        )
      }
    }

    if (results.streams.isNotEmpty()) {
      item(key = "search_header_streams") {
        SearchSectionTitle("Network Streams (${results.streams.size})")
      }
      items(results.streams, key = { "search_stream_${it.url}" }) { stream ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          onClick = { onStreamClick(stream) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Language,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stream.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = stream.hostLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = "Play stream",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SearchSectionTitle(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
  )
}

@Composable
private fun SmartLibraryEmptyView(
  title: String,
  message: String,
  primaryActionLabel: String,
  onPrimaryAction: () -> Unit,
  secondaryActionLabel: String?,
  onSecondaryAction: (() -> Unit)?,
  bottomPadding: androidx.compose.ui.unit.Dp,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 32.dp)
      .padding(bottom = bottomPadding),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier.size(84.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onPrimaryAction,
          modifier = Modifier.testTag("smart_library_empty_scan_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = primaryActionLabel)
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
          OutlinedButton(
            onClick = onSecondaryAction,
            modifier = Modifier.testTag("smart_library_empty_stream_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Language,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = secondaryActionLabel)
          }
        }
      }
    }
  }
}

@Composable
private fun recentHeadingFor(category: SmartLibraryCategory): String =
  when (category) {
    SmartLibraryCategory.ALL -> stringResource(R.string.smart_library_recently_added)
    SmartLibraryCategory.MOVIES -> stringResource(R.string.smart_library_latest_movies)
    SmartLibraryCategory.TV_SHOWS -> stringResource(R.string.smart_library_popular_tv_shows)
    SmartLibraryCategory.ANIME -> stringResource(R.string.smart_library_trending_anime)
  }
