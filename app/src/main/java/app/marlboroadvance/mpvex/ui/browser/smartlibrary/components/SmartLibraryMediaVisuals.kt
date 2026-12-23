package app.marlboroadvance.mpvex.ui.browser.smartlibrary.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.smartlibrary.model.ContinueWatchingItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.NetworkStreamItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartHeroItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartMediaType
import app.marlboroadvance.mpvex.domain.thumbnail.ThumbnailRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.util.Locale
import kotlin.math.roundToInt

private val HeroGradientBrush = Brush.verticalGradient(
  colors = listOf(
    Color.Black.copy(alpha = 0.14f),
    Color.Black.copy(alpha = 0.45f),
    Color.Black.copy(alpha = 0.88f),
  ),
)

private val ContinueWatchingGradientBrush = Brush.verticalGradient(
  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
)

private val PosterCardGradientBrush = Brush.verticalGradient(
  colors = listOf(Color.Black.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.56f)),
)

@Composable
fun mediaTypeIcon(type: SmartMediaType): ImageVector =
  when (type) {
    SmartMediaType.MOVIE -> Icons.Filled.Movie
    SmartMediaType.TV_SHOW -> Icons.Filled.Tv
    SmartMediaType.ANIME -> Icons.Filled.AutoAwesome
    SmartMediaType.VIDEO -> Icons.Filled.VideoLibrary
  }

@Composable
fun SmartVideoThumbnail(
  video: Video?,
  mediaType: SmartMediaType,
  contentDescription: String,
  modifier: Modifier = Modifier,
  widthHintDp: Dp = 200.dp,
  aspectRatioHint: Float = 16f / 9f,
  thumbnailRepository: ThumbnailRepository = koinInject(),
) {
  if (video == null) {
    Box(
      modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = mediaTypeIcon(mediaType),
        contentDescription = contentDescription,
        modifier = Modifier.size(32.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
      )
    }
    return
  }

  val density = LocalDensity.current
  val widthPx = with(density) { widthHintDp.roundToPx().coerceAtLeast(160) }
  val heightPx = (widthPx / aspectRatioHint).roundToInt().coerceAtLeast(120)

  val thumbKey = remember(video.id, video.dateModified, video.size, widthPx, heightPx) {
    thumbnailRepository.thumbnailKey(video, widthPx, heightPx)
  }

  var bitmap by remember(thumbKey) {
    mutableStateOf(thumbnailRepository.getThumbnailFromMemory(video, widthPx, heightPx))
  }

  LaunchedEffect(thumbKey) {
    if (bitmap == null) {
      bitmap = withContext(Dispatchers.IO) {
        thumbnailRepository.getThumbnail(video, widthPx, heightPx)
      }
    }
  }

  Box(
    modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
    contentAlignment = Alignment.Center,
  ) {
    val loaded = bitmap
    if (loaded == null) {
      Icon(
        imageVector = mediaTypeIcon(mediaType),
        contentDescription = contentDescription,
        modifier = Modifier.size(32.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
      )
    } else {
      Image(
        bitmap = loaded.asImageBitmap(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HeroCarouselSection(
  heroItems: List<SmartHeroItem>,
  onHeroClick: (SmartHeroItem) -> Unit,
  modifier: Modifier = Modifier,
  autoAnimate: Boolean = true,
  isScanning: Boolean = false,
  selectedKeys: Set<String> = emptySet(),
  onHeroLongClick: ((SmartHeroItem) -> Unit)? = null,
  thumbnailRepository: ThumbnailRepository = koinInject(),
) {
  if (heroItems.isEmpty()) return
  val pagerState = rememberPagerState(pageCount = { heroItems.size })
  val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
  val haptic = LocalHapticFeedback.current
  var pendingPostScanSlide by remember { mutableStateOf(false) }

  LaunchedEffect(isScanning) {
    if (isScanning) {
      pendingPostScanSlide = true
    }
  }

  LaunchedEffect(heroItems.size, autoAnimate, isDragged, isScanning) {
    if (heroItems.size > 1 && autoAnimate && !isDragged && !isScanning) {
      if (pendingPostScanSlide) {
        delay(1000L)
        pendingPostScanSlide = false
        if (!pagerState.isScrollInProgress) {
          val nextPage = (pagerState.currentPage + 1) % heroItems.size
          pagerState.animateScrollToPage(
            page = nextPage,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
          )
        }
      }
      while (true) {
        delay(3500L)
        if (!pagerState.isScrollInProgress) {
          val nextPage = (pagerState.currentPage + 1) % heroItems.size
          pagerState.animateScrollToPage(
            page = nextPage,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
          )
        }
      }
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 16.dp),
      pageSpacing = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) { page ->
      val item = heroItems[page]
      val isSelected = item.targetEntry.stableKey in selectedKeys
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .height(216.dp)
          .clip(RoundedCornerShape(20.dp))
          .combinedClickable(
            onClick = { onHeroClick(item) },
            onLongClick = onHeroLongClick?.let { longClick ->
              {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                longClick(item)
              }
            },
          )
          .testTag("smart_library_hero_card_$page"),
        shape = RoundedCornerShape(20.dp),
        border = if (isSelected) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          SmartVideoThumbnail(
            video = item.targetVideo,
            mediaType = item.mediaType,
            contentDescription = item.title,
            widthHintDp = 360.dp,
            aspectRatioHint = 16f / 9f,
            thumbnailRepository = thumbnailRepository,
            modifier = Modifier.fillMaxSize(),
          )

          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(HeroGradientBrush),
          )

          Row(
            modifier = Modifier
              .align(Alignment.TopStart)
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = mediaTypeIcon(item.mediaType),
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = item.mediaType.badgeLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }

            if (isSelected) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
              )
            } else {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.58f),
              ) {
                Text(
                  text = stringResource(R.string.smart_library_recently_added),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Medium,
                  color = Color.White.copy(alpha = 0.92f),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
              }
            }
          }

          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = item.title,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = item.metadataLabel.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
              )

              Button(
                onClick = { onHeroClick(item) },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.testTag("smart_library_hero_cta_$page"),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(
                    if (item.isResume) R.string.smart_library_resume else R.string.smart_library_watch_now,
                  ),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
    }

    if (heroItems.size > 1) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(heroItems.size) { index ->
          val selected = pagerState.currentPage == index
          Box(
            modifier = Modifier
              .padding(horizontal = 2.5.dp)
              .height(5.dp)
              .width(if (selected) 18.dp else 5.dp)
              .clip(CircleShape)
              .background(
                if (selected) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                },
              ),
          )
        }
      }
    }
  }
}

@Composable
fun NetworkStreamBannerCard(
  recentStreams: List<NetworkStreamItem>,
  onOpenStreamDialog: () -> Unit,
  onPlayStreamUrl: (NetworkStreamItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onOpenStreamDialog,
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp)
      .testTag("smart_library_network_banner"),
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(
      width = 1.dp,
      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
    ),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.horizontalGradient(
            colors = listOf(
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f),
              Color.Transparent,
            ),
          ),
        )
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(46.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Link,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.smart_library_network_card_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = stringResource(R.string.smart_library_network_card_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        FilledTonalIconButton(
          onClick = onOpenStreamDialog,
          colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
          modifier = Modifier.testTag("smart_library_open_url_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Language,
            contentDescription = stringResource(R.string.smart_library_play_url),
            modifier = Modifier.size(22.dp),
          )
        }
      }

      if (recentStreams.isNotEmpty()) {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(
            items = recentStreams.take(5),
            key = { it.url },
          ) { stream ->
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceContainer,
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onPlayStreamUrl(stream) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = stream.title,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ContinueWatchingRow(
  items: List<ContinueWatchingItem>,
  onItemClick: (ContinueWatchingItem) -> Unit,
  modifier: Modifier = Modifier,
  thumbnailRepository: ThumbnailRepository = koinInject(),
) {
  if (items.isEmpty()) return

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = stringResource(R.string.smart_library_continue_watching),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 16.dp),
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(
        items = items,
        key = { it.stableKey },
      ) { item ->
        Card(
          modifier = Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onItemClick(item) },
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            ) {
              SmartVideoThumbnail(
                video = item.video,
                mediaType = item.mediaType,
                contentDescription = item.title,
                widthHintDp = 240.dp,
                aspectRatioHint = 16f / 9f,
                thumbnailRepository = thumbnailRepository,
                modifier = Modifier.fillMaxSize(),
              )

              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(ContinueWatchingGradientBrush),
              )

              Surface(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(8.dp),
                shape = RoundedCornerShape(6.dp),
                color = Color.Black.copy(alpha = 0.74f),
              ) {
                Text(
                  text = formatRemainingTime(item.timeRemainingSeconds),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                )
              }

              item.subtitleLabel?.let { sub ->
                Surface(
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                  shape = RoundedCornerShape(6.dp),
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                ) {
                  Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  )
                }
              }

              Box(
                modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .height(4.dp)
                  .background(Color.White.copy(alpha = 0.25f)),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(item.progressPercentage.coerceIn(0f, 1f))
                    .background(MaterialTheme.colorScheme.primary),
                )
              }
            }

            Text(
              text = item.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun RecentMediaRow(
  heading: String,
  items: List<SmartLibraryEntry>,
  onEntryClick: (SmartLibraryEntry) -> Unit,
  modifier: Modifier = Modifier,
  selectedKeys: Set<String> = emptySet(),
  onEntryLongClick: ((SmartLibraryEntry) -> Unit)? = null,
  thumbnailRepository: ThumbnailRepository = koinInject(),
) {
  if (items.isEmpty()) return

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = heading,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 16.dp),
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(
        items = items,
        key = { "recent_${it.stableKey}" },
      ) { entry ->
        SmartPosterCard(
          entry = entry,
          onClick = { onEntryClick(entry) },
          onLongClick = onEntryLongClick?.let { longClick -> { longClick(entry) } },
          isSelected = entry.stableKey in selectedKeys,
          isSelectionMode = selectedKeys.isNotEmpty(),
          thumbnailRepository = thumbnailRepository,
          modifier = Modifier.width(120.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmartPosterCard(
  entry: SmartLibraryEntry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  isSelected: Boolean = false,
  isSelectionMode: Boolean = false,
  compact: Boolean = true,
  thumbnailRepository: ThumbnailRepository = koinInject(),
) {
  val haptic = LocalHapticFeedback.current
  val cornerRadius = if (compact) 12.dp else 14.dp
  val badgeShape = remember(compact) { RoundedCornerShape(if (compact) 5.dp else 6.dp) }
  Card(
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .combinedClickable(
        onClick = onClick,
        onLongClick = onLongClick?.let { longClick ->
          {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            longClick()
          }
        },
      )
      .testTag("smart_library_card_${entry.stableKey}"),
    shape = RoundedCornerShape(cornerRadius),
    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
      } else {
        MaterialTheme.colorScheme.surfaceContainer
      },
    ),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(if (compact) 2f / 2.75f else 2f / 3f),
      ) {
        SmartVideoThumbnail(
          video = entry.primaryVideo,
          mediaType = entry.mediaType,
          contentDescription = entry.title,
          widthHintDp = if (compact) 124.dp else 156.dp,
          aspectRatioHint = if (compact) 2f / 2.75f else 2f / 3f,
          thumbnailRepository = thumbnailRepository,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(PosterCardGradientBrush),
        )

        if (isSelected) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
          )
        }

        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(if (compact) 5.dp else 8.dp)
            .background(Color.Black.copy(alpha = 0.68f), badgeShape)
            .padding(horizontal = if (compact) 5.dp else 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = entry.mediaType.badgeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 10.sp else 11.sp),
            fontWeight = FontWeight.Medium,
            color = Color.White,
          )
        }

        when {
          isSelected -> {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = "Selected",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(if (compact) 5.dp else 8.dp)
                .size(if (compact) 18.dp else 20.dp),
            )
          }

          isSelectionMode -> {
            Icon(
              imageVector = Icons.Filled.RadioButtonUnchecked,
              contentDescription = null,
              tint = Color.White.copy(alpha = 0.85f),
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(if (compact) 5.dp else 8.dp)
                .size(if (compact) 18.dp else 20.dp),
            )
          }

          entry.isWatched -> {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = "Watched",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(if (compact) 5.dp else 8.dp)
                .size(if (compact) 16.dp else 20.dp),
            )
          }
        }

        val badgeMeta = formatEntryShortMeta(entry)
        if (badgeMeta.isNotBlank()) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(if (compact) 5.dp else 8.dp)
              .background(Color.Black.copy(alpha = 0.72f), badgeShape)
              .padding(horizontal = if (compact) 5.dp else 6.dp, vertical = 2.dp),
          ) {
            Text(
              text = badgeMeta,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 10.sp else 11.sp),
              color = Color.White,
            )
          }
        }

        entry.progressPercentage?.let { progress ->
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(if (compact) 3.dp else 4.dp)
              .background(Color.White.copy(alpha = 0.28f)),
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
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 6.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = entry.title,
          style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        val sub = formatEntrySecondaryMeta(entry)
        if (sub.isNotBlank()) {
          Text(
            text = sub,
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmartListRowCard(
  entry: SmartLibraryEntry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
  isSelected: Boolean = false,
  isSelectionMode: Boolean = false,
  thumbnailRepository: ThumbnailRepository = koinInject(),
) {
  val haptic = LocalHapticFeedback.current
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .combinedClickable(
        onClick = onClick,
        onLongClick = onLongClick?.let { longClick ->
          {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            longClick()
          }
        },
      )
      .testTag("smart_library_card_${entry.stableKey}"),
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
          .width(116.dp)
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(10.dp)),
      ) {
        SmartVideoThumbnail(
          video = entry.primaryVideo,
          mediaType = entry.mediaType,
          contentDescription = entry.title,
          widthHintDp = 120.dp,
          aspectRatioHint = 16f / 9f,
          thumbnailRepository = thumbnailRepository,
          modifier = Modifier.fillMaxSize(),
        )

        entry.progressPercentage?.let { progress ->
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
        Text(
          text = entry.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = entry.mediaType.badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }

          val meta = formatEntryListMeta(entry)
          if (meta.isNotBlank()) {
            Text(
              text = meta,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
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

        entry.isWatched -> {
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

fun formatRemainingTime(seconds: Long): String {
  if (seconds <= 0L) return "Resume"
  val mins = (seconds / 60L).toInt()
  val hours = mins / 60
  val remMins = mins % 60
  return when {
    hours > 0 -> "${hours}h ${remMins}m left"
    mins > 0 -> "${mins}m left"
    else -> "${seconds}s left"
  }
}

private fun formatEntryShortMeta(entry: SmartLibraryEntry): String =
  when (entry) {
    is SmartLibraryEntry.SeriesEntry -> "${entry.episodeCount} Ep"
    is SmartLibraryEntry.StandaloneEntry ->
      entry.primaryVideo?.durationFormatted?.takeIf { it != "0s" && it != "--" }
        ?: entry.durationFormatted.takeIf { it != "0s" && it != "--" }.orEmpty()
  }

private fun formatEntrySecondaryMeta(entry: SmartLibraryEntry): String {
  val parts = mutableListOf<String>()
  entry.year?.let { parts += it.toString() }
  when (entry) {
    is SmartLibraryEntry.SeriesEntry -> {
      if (entry.seasonCount > 1) parts += "${entry.seasonCount}S"
      else parts += "${entry.episodeCount} Ep"
    }
    is SmartLibraryEntry.StandaloneEntry -> {
      entry.timeRemainingSeconds?.let { parts += formatRemainingTime(it) }
        ?: entry.primaryVideo?.resolution?.takeIf { it != "--" }?.let { parts += it }
        ?: entry.resolution.takeIf { it != "--" && it.isNotBlank() }?.let { parts += it }
    }
  }
  return parts.joinToString(" · ")
}

private fun formatEntryListMeta(entry: SmartLibraryEntry): String {
  val parts = mutableListOf<String>()
  entry.year?.let { parts += it.toString() }
  when (entry) {
    is SmartLibraryEntry.SeriesEntry -> {
      if (entry.seasonCount > 1) parts += "${entry.seasonCount}S"
      parts += "${entry.episodeCount} Ep"
      entry.resumeEpisode.episodeLabel?.let { parts += it }
    }
    is SmartLibraryEntry.StandaloneEntry -> {
      entry.primaryVideo?.durationFormatted?.takeIf { it != "0s" && it != "--" }?.let { parts += it }
      entry.timeRemainingSeconds?.let { parts += formatRemainingTime(it) }
    }
  }
  return parts.joinToString(" · ")
}

fun formatDurationHoursMinutes(durationMs: Long): String {
  if (durationMs <= 0L) return ""
  val totalSec = durationMs / 1000L
  val hours = totalSec / 3600L
  val mins = (totalSec % 3600L) / 60L
  val secs = totalSec % 60L
  return when {
    hours > 0 -> String.format(Locale.US, "%dh %02dm", hours, mins)
    mins > 0 -> String.format(Locale.US, "%dm", mins)
    else -> "${secs}s"
  }
}
