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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.database.repository.VideoMetadataCacheRepository
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartEpisode
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.thumbnail.ThumbnailRepository
import app.marlboroadvance.mpvex.presentation.Screen
import app.marlboroadvance.mpvex.repository.SmartLibraryRepository
import app.marlboroadvance.mpvex.ui.browser.components.BrowserBottomBar
import app.marlboroadvance.mpvex.ui.browser.components.BrowserTopBar
import app.marlboroadvance.mpvex.ui.browser.dialogs.AddToPlaylistDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.DeleteConfirmationDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.FileOperationProgressDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.FolderPickerDialog
import app.marlboroadvance.mpvex.ui.browser.dialogs.RenameDialog
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.SmartVideoThumbnail
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.formatDurationHoursMinutes
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.formatRemainingTime
import app.marlboroadvance.mpvex.ui.browser.smartlibrary.components.mediaTypeIcon
import app.marlboroadvance.mpvex.ui.mediainfo.MediaInfoActivity
import app.marlboroadvance.mpvex.ui.player.PlayerActivity
import app.marlboroadvance.mpvex.ui.utils.LocalBackStack
import app.marlboroadvance.mpvex.utils.media.CopyPasteOps
import app.marlboroadvance.mpvex.utils.media.MediaUtils
import app.marlboroadvance.mpvex.utils.media.OpenDocumentTreeContract
import app.marlboroadvance.mpvex.utils.permission.PermissionUtils.StorageOps
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import java.io.File

@Serializable
data class SmartSeriesDetailScreen(val seriesId: String) : Screen {
  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val context = LocalContext.current
    val backStack = LocalBackStack.current
    val coroutineScope = rememberCoroutineScope()
    val repository = koinInject<SmartLibraryRepository>()
    val metadataCache = koinInject<VideoMetadataCacheRepository>()
    val thumbnailRepository = koinInject<ThumbnailRepository>()

    val snapshot by repository.snapshotFlow.collectAsState()
    var isLoading by remember { mutableStateOf(snapshot == null) }

    LaunchedEffect(seriesId) {
      if (repository.snapshotFlow.value == null) {
        isLoading = true
        runCatching { repository.loadCachedSnapshot() ?: repository.loadSnapshot(forceRescan = false) }
        isLoading = false
      }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
      val observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
          coroutineScope.launch {
            runCatching { repository.refreshPlaybackOnly() }
          }
        }
      }
      lifecycleOwner.lifecycle.addObserver(observer)
      onDispose {
        lifecycleOwner.lifecycle.removeObserver(observer)
      }
    }

    val series: SmartLibraryEntry.SeriesEntry? = snapshot?.seriesById?.get(seriesId)
    var selectedSeasonNumber by rememberSaveable(seriesId) {
      mutableIntStateOf(-1)
    }

    LaunchedEffect(series?.seriesId) {
      if (series != null && selectedSeasonNumber == -1) {
        selectedSeasonNumber = if (series.seasons.size > 1) {
          series.resumeEpisode.seasonNumber
        } else {
          series.seasons.firstOrNull()?.seasonNumber ?: -1
        }
      }
    }

    val displayedEpisodes = remember(series, selectedSeasonNumber) {
      if (series == null) {
        emptyList()
      } else if (selectedSeasonNumber == -1 || series.seasons.size <= 1) {
        series.episodes
      } else {
        series.seasons.firstOrNull { it.seasonNumber == selectedSeasonNumber }?.episodes ?: series.episodes
      }
    }

    var selectedEpisodeKeys by remember { mutableStateOf(emptySet<String>()) }
    var deleteDialogOpen by rememberSaveable { mutableStateOf(false) }
    var renameDialogOpen by rememberSaveable { mutableStateOf(false) }
    var addToPlaylistDialogOpen by rememberSaveable { mutableStateOf(false) }
    var folderPickerOpen by rememberSaveable { mutableStateOf(false) }
    var progressDialogOpen by rememberSaveable { mutableStateOf(false) }
    var operationType by remember { mutableStateOf<CopyPasteOps.OperationType?>(null) }
    val operationProgress by CopyPasteOps.operationProgress.collectAsState()

    val selectedEpisodes = remember(displayedEpisodes, selectedEpisodeKeys) {
      displayedEpisodes.filter { episodeKey(it) in selectedEpisodeKeys }
    }
    val selectedVideos = remember(selectedEpisodes) {
      selectedEpisodes.mapNotNull { it.video }
    }
    val singleSelectedVideo = remember(selectedEpisodes, selectedVideos) {
      if (selectedEpisodes.size == 1 && selectedVideos.size == 1) selectedVideos.first() else null
    }
    val isInSelectionMode = selectedEpisodeKeys.isNotEmpty()

    LaunchedEffect(displayedEpisodes) {
      if (selectedEpisodeKeys.isNotEmpty()) {
        val valid = displayedEpisodes.mapTo(HashSet()) { episodeKey(it) }
        val filtered = selectedEpisodeKeys.intersect(valid)
        if (filtered.size != selectedEpisodeKeys.size) {
          selectedEpisodeKeys = filtered
        }
      }
    }

    BackHandler(enabled = isInSelectionMode) {
      selectedEpisodeKeys = emptySet()
    }

    val treePickerLauncher =
      rememberLauncherForActivityResult(OpenDocumentTreeContract()) { uri ->
        if (uri == null || selectedVideos.isEmpty() || operationType == null) {
          return@rememberLauncherForActivityResult
        }
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
          )
        }
        progressDialogOpen = true
        coroutineScope.launch {
          when (operationType) {
            is CopyPasteOps.OperationType.Copy -> CopyPasteOps.copyFilesToTreeUri(context, selectedVideos, uri)
            is CopyPasteOps.OperationType.Move -> CopyPasteOps.moveFilesToTreeUri(context, selectedVideos, uri)
            else -> Unit
          }
        }
      }

    val toggleEpisodeSelection: (SmartEpisode) -> Unit = { episode ->
      val key = episodeKey(episode)
      selectedEpisodeKeys = if (key in selectedEpisodeKeys) {
        selectedEpisodeKeys - key
      } else {
        selectedEpisodeKeys + key
      }
    }

    Scaffold(
      topBar = {
        if (isInSelectionMode) {
          BrowserTopBar(
            title = series?.title ?: stringResource(R.string.smart_library_title),
            isInSelectionMode = true,
            selectedCount = selectedEpisodes.size,
            totalCount = displayedEpisodes.size.coerceAtLeast(selectedEpisodes.size),
            onCancelSelection = { selectedEpisodeKeys = emptySet() },
            isSingleSelection = singleSelectedVideo != null,
            onPlayClick = if (selectedVideos.isNotEmpty()) {
              {
                if (selectedVideos.size == 1) {
                  MediaUtils.playFile(selectedVideos.first(), context, "smart_library_series")
                } else {
                  val intent = Intent(Intent.ACTION_VIEW, selectedVideos.first().uri).apply {
                    setClass(context, PlayerActivity::class.java)
                    putExtra("internal_launch", true)
                    putParcelableArrayListExtra("playlist", ArrayList(selectedVideos.map { it.uri }))
                    putExtra("playlist_index", 0)
                    putExtra("launch_source", "playlist")
                  }
                  context.startActivity(intent)
                }
                selectedEpisodeKeys = emptySet()
              }
            } else null,
            onAddToPlaylistClick = if (selectedVideos.isNotEmpty()) {
              { addToPlaylistDialogOpen = true }
            } else null,
            onRenameClick = {
              if (singleSelectedVideo != null) renameDialogOpen = true
            },
            onInfoClick = {
              val video = singleSelectedVideo
              if (video != null) {
                val intent = Intent(context, MediaInfoActivity::class.java).apply {
                  action = Intent.ACTION_VIEW
                  data = video.uri
                }
                context.startActivity(intent)
                selectedEpisodeKeys = emptySet()
              }
            },
            onShareClick = if (selectedVideos.isNotEmpty()) {
              { MediaUtils.shareVideos(context, selectedVideos) }
            } else null,
            onDeleteClick = if (selectedVideos.isNotEmpty()) {
              { deleteDialogOpen = true }
            } else null,
            onSelectAll = {
              selectedEpisodeKeys = displayedEpisodes.map(::episodeKey).toSet()
            },
            onInvertSelection = {
              selectedEpisodeKeys = displayedEpisodes.map(::episodeKey).filter { it !in selectedEpisodeKeys }.toSet()
            },
            onDeselectAll = { selectedEpisodeKeys = emptySet() },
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
            navigationIcon = {
              IconButton(
                onClick = { backStack.removeLastOrNull() },
                modifier = Modifier.testTag("series_detail_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.back),
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
            },
            title = {
              Text(
                text = series?.title ?: stringResource(R.string.smart_library_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.primary,
              )
            },
            actions = {
              IconButton(
                onClick = {
                  coroutineScope.launch {
                    isLoading = true
                    runCatching { repository.loadSnapshot(forceRescan = true) }
                    isLoading = false
                  }
                },
                modifier = Modifier.testTag("series_detail_refresh_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = stringResource(R.string.smart_library_refresh),
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
            },
          )
        }
      },
    ) { paddingValues ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
      ) {
        when {
          isLoading && series == null -> {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator()
            }
          }

          series == null -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.VideoLibrary,
                  contentDescription = null,
                  modifier = Modifier.size(56.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = stringResource(R.string.smart_library_series_not_found),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                OutlinedButton(onClick = { backStack.removeLastOrNull() }) {
                  Text(text = stringResource(R.string.back))
                }
              }
            }
          }

          else -> {
            LazyColumn(
              modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
              contentPadding = PaddingValues(bottom = if (isInSelectionMode) 96.dp else 24.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              item(key = "series_header") {
                SeriesDetailHeader(
                  series = series,
                  thumbnailRepository = thumbnailRepository,
                  onPlayResume = {
                    series.resumeEpisode.video?.let {
                      MediaUtils.playFile(it, context, "smart_library_series")
                    }
                  },
                )
              }

              if (series.seasons.size > 1) {
                item(key = "series_seasons") {
                  LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    item(key = "season_all") {
                      FilterChip(
                        selected = selectedSeasonNumber == -1,
                        onClick = { selectedSeasonNumber = -1 },
                        label = { Text("All (${series.episodeCount})") },
                        shape = RoundedCornerShape(50),
                      )
                    }
                    items(
                      items = series.seasons,
                      key = { it.seasonNumber },
                    ) { season ->
                      FilterChip(
                        selected = selectedSeasonNumber == season.seasonNumber,
                        onClick = { selectedSeasonNumber = season.seasonNumber },
                        label = { Text("${season.label} (${season.episodes.size})") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                      )
                    }
                  }
                }
              }

              items(
                items = displayedEpisodes,
                key = { episodeKey(it) },
              ) { episode ->
                EpisodeRowCard(
                  episode = episode,
                  series = series,
                  thumbnailRepository = thumbnailRepository,
                  isSelected = episodeKey(episode) in selectedEpisodeKeys,
                  isSelectionMode = isInSelectionMode,
                  onClick = {
                    if (isInSelectionMode) {
                      toggleEpisodeSelection(episode)
                    } else {
                      episode.video?.let {
                        MediaUtils.playFile(it, context, "smart_library_series")
                      }
                    }
                  },
                  onLongClick = { toggleEpisodeSelection(episode) },
                  modifier = Modifier.padding(horizontal = 16.dp),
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
              if (singleSelectedVideo != null) renameDialogOpen = true
            },
            onDeleteClick = {
              if (selectedVideos.isNotEmpty()) deleteDialogOpen = true
            },
            onAddToPlaylistClick = {
              if (selectedVideos.isNotEmpty()) addToPlaylistDialogOpen = true
            },
            showCopy = selectedVideos.isNotEmpty(),
            showMove = selectedVideos.isNotEmpty(),
            showRename = singleSelectedVideo != null,
            showDelete = selectedVideos.isNotEmpty(),
            showAddToPlaylist = selectedVideos.isNotEmpty(),
          )
        }
      }

      DeleteConfirmationDialog(
        isOpen = deleteDialogOpen && selectedVideos.isNotEmpty(),
        onDismiss = { deleteDialogOpen = false },
        onConfirm = {
          val targets = selectedVideos.toList()
          selectedEpisodeKeys = emptySet()
          coroutineScope.launch {
            runCatching {
              val (deleted, failed) = StorageOps.deleteVideos(context, targets)
              metadataCache.invalidateVideos(targets.map { it.path })
              if (deleted > 0) {
                Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show()
              } else if (failed > 0) {
                Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show()
              }
            }.onFailure { error ->
              Toast.makeText(context, "Failed to delete: ${error.message}", Toast.LENGTH_SHORT).show()
            }
            runCatching { repository.loadSnapshot(forceRescan = true) }
          }
        },
        itemType = "episode",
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
            selectedEpisodeKeys = emptySet()
            coroutineScope.launch {
              runCatching {
                val oldPath = videoToRename.path
                val result = StorageOps.renameVideo(context, videoToRename, newName)
                result.onSuccess {
                  metadataCache.invalidateVideo(oldPath)
                  Toast.makeText(context, "Renamed successfully", Toast.LENGTH_SHORT).show()
                }.onFailure { error ->
                  Toast.makeText(context, "Failed to rename: ${error.message}", Toast.LENGTH_SHORT).show()
                }
              }.onFailure { error ->
                Toast.makeText(context, "Failed to rename: ${error.message}", Toast.LENGTH_SHORT).show()
              }
              runCatching { repository.loadSnapshot(forceRescan = true) }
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
                is CopyPasteOps.OperationType.Copy -> CopyPasteOps.copyFiles(context, targets, destinationPath)
                is CopyPasteOps.OperationType.Move -> CopyPasteOps.moveFiles(context, targets, destinationPath)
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
            selectedEpisodeKeys = emptySet()
            coroutineScope.launch {
              runCatching { repository.loadSnapshot(forceRescan = true) }
            }
          },
        )
      }

      AddToPlaylistDialog(
        isOpen = addToPlaylistDialogOpen && selectedVideos.isNotEmpty(),
        videos = selectedVideos,
        onDismiss = { addToPlaylistDialogOpen = false },
        onSuccess = {
          selectedEpisodeKeys = emptySet()
        },
      )
    }
  }
}

private fun episodeKey(episode: SmartEpisode): String =
  "${episode.path}_${episode.video?.id ?: episode.displayTitle}"

@Composable
private fun SeriesDetailHeader(
  series: SmartLibraryEntry.SeriesEntry,
  thumbnailRepository: ThumbnailRepository,
  onPlayResume: () -> Unit,
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(210.dp),
      ) {
        SmartVideoThumbnail(
          video = series.resumeEpisode.video,
          mediaType = series.mediaType,
          contentDescription = series.title,
          widthHintDp = 360.dp,
          aspectRatioHint = 16f / 9f,
          thumbnailRepository = thumbnailRepository,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.86f)),
              ),
            ),
        )

        Surface(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(14.dp),
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = mediaTypeIcon(series.mediaType),
              contentDescription = null,
              modifier = Modifier.size(14.dp),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = series.mediaType.badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = series.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )

          val metaParts = buildList {
            series.year?.let { add(it.toString()) }
            if (series.seasonCount > 1) add("${series.seasonCount} Seasons")
            add("${series.episodeCount} ${if (series.episodeCount == 1) "Episode" else "Episodes"}")
            if (series.watchedCount > 0) add("${series.watchedCount} watched")
            val totalTime = formatDurationHoursMinutes(series.durationMs)
            if (totalTime.isNotBlank()) add(totalTime)
          }
          Text(
            text = metaParts.joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        val hasProgress = series.resumeEpisode.progressPercentage != null || series.watchedCount > 0
        val ctaLabel = buildString {
          append(if (hasProgress) "Resume" else "Watch")
          series.resumeEpisode.episodeLabel?.let { append(" $it") }
        }
        Button(
          onClick = onPlayResume,
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("series_detail_play_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = ctaLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EpisodeRowCard(
  episode: SmartEpisode,
  series: SmartLibraryEntry.SeriesEntry,
  thumbnailRepository: ThumbnailRepository,
  isSelected: Boolean,
  isSelectionMode: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .combinedClickable(
        onClick = onClick,
        onLongClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
      )
      .testTag("series_episode_${episode.video?.id ?: episode.episodeNumber ?: 0}"),
    shape = RoundedCornerShape(14.dp),
    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
      } else {
        MaterialTheme.colorScheme.surfaceContainer
      },
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .width(120.dp)
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(10.dp)),
      ) {
        SmartVideoThumbnail(
          video = episode.video,
          mediaType = series.mediaType,
          contentDescription = episode.displayTitle,
          widthHintDp = 124.dp,
          aspectRatioHint = 16f / 9f,
          thumbnailRepository = thumbnailRepository,
          modifier = Modifier.fillMaxSize(),
        )

        if (episode.durationFormatted.isNotBlank() && episode.durationFormatted != "0s" && episode.durationFormatted != "--") {
          Surface(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(6.dp),
            shape = RoundedCornerShape(4.dp),
            color = Color.Black.copy(alpha = 0.72f),
          ) {
            Text(
              text = episode.durationFormatted,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            )
          }
        }

        episode.progressPercentage?.let { progress ->
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(3.dp)
              .background(Color.Black.copy(alpha = 0.55f)),
          ) {
            Box(
              modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(MaterialTheme.colorScheme.primary),
            )
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        episode.episodeLabel?.let { label ->
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Text(
          text = episode.episodeTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        episode.timeRemainingSeconds?.let { remaining ->
          Text(
            text = formatRemainingTime(remaining),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      when {
        isSelected -> {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Selected",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }

        isSelectionMode -> {
          Icon(
            imageVector = Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(22.dp),
          )
        }

        episode.isWatched -> {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Watched",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
