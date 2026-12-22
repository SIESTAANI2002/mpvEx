package app.marlboroadvance.mpvex.ui.player.controls

import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.preferences.PlayerButton
import app.marlboroadvance.mpvex.preferences.PlayerButtonIcons
import app.marlboroadvance.mpvex.ui.player.Panels
import app.marlboroadvance.mpvex.ui.player.PlayerActivity
import app.marlboroadvance.mpvex.ui.player.PlayerRotationMode
import app.marlboroadvance.mpvex.ui.player.PlayerViewModel
import app.marlboroadvance.mpvex.ui.player.RepeatMode
import app.marlboroadvance.mpvex.ui.player.Sheets
import app.marlboroadvance.mpvex.ui.player.VideoAspect
import app.marlboroadvance.mpvex.ui.player.VideoDynamicRange
import app.marlboroadvance.mpvex.ui.player.controls.components.ControlsButton
import app.marlboroadvance.mpvex.ui.player.controls.components.CurrentChapter
import app.marlboroadvance.mpvex.ui.player.controls.components.playerButtonNeonGlow
import app.marlboroadvance.mpvex.ui.player.controls.components.rememberPlayerButtonStyle
import app.marlboroadvance.mpvex.ui.theme.spacing
import dev.vivvvek.seeker.Segment

@Composable
fun RenderPlayerButton(
  button: PlayerButton,
  chapters: List<Segment>,
  currentChapter: Int?,
  isPortrait: Boolean,
  isSpeedNonOne: Boolean,
  currentZoom: Float,
  aspect: VideoAspect,
  mediaTitle: String?,
  hideBackground: Boolean,
  decoder: app.marlboroadvance.mpvex.ui.player.Decoder,
  playbackSpeed: Float,
  onBackPress: () -> Unit,
  onOpenSheet: (Sheets) -> Unit,
  onOpenPanel: (Panels) -> Unit,
  viewModel: PlayerViewModel,
  activity: PlayerActivity,
  buttonSize: Dp = 40.dp,
  customSkipDuration: Int = 10,
) {
  val clickEvent = LocalPlayerButtonsClickEvent.current
  val buttonStyle = rememberPlayerButtonStyle()
  val iconStyle = buttonStyle.iconStyle

  when (button) {
    PlayerButton.BACK_ARROW -> {
      ControlsButton(
        icon = PlayerButtonIcons.backArrow(iconStyle),
        onClick = onBackPress,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.VIDEO_TITLE -> {
      val playlistModeEnabled = viewModel.hasPlaylistSupport()

      Surface(
        modifier =
          Modifier
            .height(buttonSize)
            .widthIn(max = 220.dp)
            .playerButtonNeonGlow(buttonStyle)
            .clip(buttonStyle.shape)
            .clickable(
              enabled = playlistModeEnabled,
              onClick = {
                clickEvent()
                onOpenSheet(Sheets.Playlist)
              },
            ),
        shape = buttonStyle.shape,
        color = buttonStyle.containerColor,
        contentColor = buttonStyle.contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = buttonStyle.border,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
          modifier =
            Modifier.padding(
              horizontal = MaterialTheme.spacing.medium,
              vertical = MaterialTheme.spacing.small,
            ),
        ) {
          viewModel.getPlaylistInfo()?.let { playlistInfo ->
            Text(
              text = playlistInfo,
              textAlign = TextAlign.Center,
              style = MaterialTheme.typography.bodyMedium,
              maxLines = 1,
              overflow = TextOverflow.Visible,
              fontFamily = FontFamily.Monospace,
              color = buttonStyle.accentColor,
            )
            Text(
              text = Typography.bullet.toString(),
              textAlign = TextAlign.Center,
              style = MaterialTheme.typography.bodyMedium,
              maxLines = 1,
              color = buttonStyle.contentColor,
              overflow = TextOverflow.Clip,
            )
          }
          Text(
            text = mediaTitle ?: "",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = buttonStyle.contentColor,
            modifier = Modifier.weight(1f, fill = false),
          )
        }
      }
    }

    PlayerButton.BOOKMARKS_CHAPTERS -> {
      if (chapters.isNotEmpty()) {
        ControlsButton(
          PlayerButtonIcons.bookmarks(iconStyle),
          onClick = { onOpenSheet(Sheets.Chapters) },
          modifier = Modifier.size(buttonSize),
        )
      }
    }

    PlayerButton.PLAYBACK_SPEED -> {
      if (isSpeedNonOne) {
        Surface(
          shape = buttonStyle.shape,
          color = buttonStyle.containerColor,
          contentColor = buttonStyle.contentColor,
          tonalElevation = 0.dp,
          shadowElevation = 0.dp,
          border = buttonStyle.border,
          modifier = Modifier
            .height(buttonSize)
            .playerButtonNeonGlow(buttonStyle)
            .clip(buttonStyle.shape)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(bounded = true),
              onClick = {
                clickEvent()
                onOpenSheet(Sheets.PlaybackSpeed)
              },
            ),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            modifier = Modifier.padding(
              horizontal = MaterialTheme.spacing.small,
              vertical = MaterialTheme.spacing.small,
            ),
          ) {
            Icon(
              imageVector = PlayerButtonIcons.speed(iconStyle),
              contentDescription = "Playback speed",
              tint = buttonStyle.accentColor,
              modifier = Modifier.size(buttonStyle.iconDp),
            )
            Text(
              text = String.format("%.2fx", playbackSpeed),
              maxLines = 1,
              style = MaterialTheme.typography.bodyMedium,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
      } else {
        ControlsButton(
          icon = PlayerButtonIcons.speed(iconStyle),
          onClick = { onOpenSheet(Sheets.PlaybackSpeed) },
          modifier = Modifier.size(buttonSize),
        )
      }
    }

    PlayerButton.DECODER -> {
      Surface(
        shape = buttonStyle.shape,
        color = buttonStyle.containerColor,
        contentColor = buttonStyle.contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = buttonStyle.border,
        modifier = Modifier
          .height(buttonSize)
          .playerButtonNeonGlow(buttonStyle)
          .clip(buttonStyle.shape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true),
            onClick = {
              clickEvent()
              onOpenSheet(Sheets.Decoders)
            },
          ),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier
              .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small,
              ),
        ) {
          Text(
            text = stringResource(decoder.titleRes),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
          )
        }
      }
    }

    PlayerButton.HDR_MODE -> {
      val dynamicRange by viewModel.videoDynamicRange.collectAsState()
      val sdrBoostEnabled by viewModel.sdrHdrBoostEnabled.collectAsState()
      val active =
        dynamicRange == VideoDynamicRange.HDR ||
          (dynamicRange != VideoDynamicRange.HDR && sdrBoostEnabled)
      ControlsButton(
        icon = PlayerButtonIcons.hdr(iconStyle, active),
        onClick = viewModel::toggleHdrPlayback,
        color = if (active) buttonStyle.accentColor else null,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.SCREEN_ROTATION -> {
      val rotationMode by viewModel.rotationMode.collectAsState()
      val isLandscape = LocalConfiguration.current.orientation == ORIENTATION_LANDSCAPE
      val targetRotation =
        when (rotationMode) {
          PlayerRotationMode.Auto -> if (isLandscape) 90f else 0f
          PlayerRotationMode.Portrait -> 0f
          PlayerRotationMode.Landscape -> -90f
        }
      val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "screen_rotation_icon_spin",
      )
      ControlsButton(
        icon = PlayerButtonIcons.screenRotation(iconStyle, rotationMode),
        onClick = viewModel::cycleScreenRotations,
        color = if (rotationMode != PlayerRotationMode.Auto) buttonStyle.accentColor else null,
        iconModifier = Modifier.rotate(animatedRotation),
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.FRAME_NAVIGATION -> {
      val isExpanded by viewModel.isFrameNavigationExpanded.collectAsState()
      val isSnapshotLoading by viewModel.isSnapshotLoading.collectAsState()
      val context = LocalContext.current

      AnimatedContent(
        targetState = isExpanded,
        transitionSpec = {
          (fadeIn(animationSpec = tween(200)) + expandHorizontally(animationSpec = tween(250)))
            .togetherWith(fadeOut(animationSpec = tween(200)) + shrinkHorizontally(animationSpec = tween(250)))
            .using(SizeTransform(clip = false))
        },
        label = "FrameNavExpandCollapse",
      ) { expanded ->
        if (expanded) {
          Surface(
            shape = buttonStyle.shape,
            color = buttonStyle.containerColor,
            border = buttonStyle.border,
            modifier = Modifier
              .height(buttonSize)
              .playerButtonNeonGlow(buttonStyle),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 4.dp),
            ) {
              Surface(
                shape = buttonStyle.shape,
                color = Color.Transparent,
                modifier = Modifier
                  .size(buttonSize - 4.dp)
                  .clip(buttonStyle.shape)
                  .clickable(onClick = {
                    viewModel.frameStepBackward()
                    viewModel.resetFrameNavigationTimer()
                  }),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = PlayerButtonIcons.fastRewind(iconStyle),
                    contentDescription = "Previous frame",
                    tint = buttonStyle.contentColor,
                    modifier = Modifier.size(buttonStyle.iconDp),
                  )
                }
              }

              if (isSnapshotLoading) {
                Surface(
                  shape = buttonStyle.shape,
                  color = buttonStyle.containerColor,
                  border = buttonStyle.border,
                  modifier = Modifier.size(buttonSize - 4.dp),
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(16.dp),
                      strokeWidth = 2.dp,
                      color = buttonStyle.accentColor,
                    )
                  }
                }
              } else {
                @OptIn(ExperimentalFoundationApi::class)
                Surface(
                  shape = buttonStyle.shape,
                  color = buttonStyle.containerColor,
                  border = buttonStyle.border,
                  modifier = Modifier
                    .size(buttonSize - 4.dp)
                    .clip(buttonStyle.shape)
                    .combinedClickable(
                      onClick = {
                        viewModel.takeSnapshot(context)
                        viewModel.resetFrameNavigationTimer()
                      },
                      onLongClick = { onOpenSheet(Sheets.FrameNavigation) },
                    ),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = PlayerButtonIcons.cameraAlt(iconStyle),
                      contentDescription = "Take snapshot",
                      tint = buttonStyle.contentColor,
                      modifier = Modifier.size(buttonStyle.iconDp),
                    )
                  }
                }
              }

              Surface(
                shape = buttonStyle.shape,
                color = Color.Transparent,
                modifier = Modifier
                  .size(buttonSize - 4.dp)
                  .clip(buttonStyle.shape)
                  .clickable(onClick = {
                    viewModel.frameStepForward()
                    viewModel.resetFrameNavigationTimer()
                  }),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = PlayerButtonIcons.fastForward(iconStyle),
                    contentDescription = "Next frame",
                    tint = buttonStyle.contentColor,
                    modifier = Modifier.size(buttonStyle.iconDp),
                  )
                }
              }
            }
          }
        } else {
          ControlsButton(
            icon = PlayerButtonIcons.camera(iconStyle),
            onClick = viewModel::toggleFrameNavigationExpanded,
            onLongClick = { onOpenSheet(Sheets.FrameNavigation) },
            modifier = Modifier.size(buttonSize),
          )
        }
      }
    }

    PlayerButton.VIDEO_ZOOM -> {
      if (kotlin.math.abs(currentZoom) >= 0.005f) {
        @OptIn(ExperimentalFoundationApi::class)
        Surface(
          shape = buttonStyle.shape,
          color = buttonStyle.containerColor,
          contentColor = buttonStyle.contentColor,
          tonalElevation = 0.dp,
          shadowElevation = 0.dp,
          border = buttonStyle.border,
          modifier = Modifier
            .height(buttonSize)
            .playerButtonNeonGlow(buttonStyle)
            .clip(buttonStyle.shape)
            .combinedClickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(bounded = true),
              onClick = {
                clickEvent()
                onOpenSheet(Sheets.VideoZoom)
              },
              onLongClick = {
                clickEvent()
                viewModel.resetVideoZoom()
              },
            ),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            modifier = Modifier.padding(
              horizontal = MaterialTheme.spacing.small,
              vertical = MaterialTheme.spacing.small,
            ),
          ) {
            Icon(
              imageVector = PlayerButtonIcons.zoomIn(iconStyle),
              contentDescription = "Video zoom",
              tint = buttonStyle.accentColor,
              modifier = Modifier.size(buttonStyle.iconDp),
            )
            Text(
              text = String.format("%.0f%%", currentZoom * 100),
              maxLines = 1,
              style = MaterialTheme.typography.bodyMedium,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
      } else {
        ControlsButton(
          PlayerButtonIcons.zoomIn(iconStyle),
          onClick = {
            clickEvent()
            onOpenSheet(Sheets.VideoZoom)
          },
          onLongClick = { viewModel.resetVideoZoom() },
          modifier = Modifier.size(buttonSize),
        )
      }
    }

    PlayerButton.PICTURE_IN_PICTURE -> {
      ControlsButton(
        PlayerButtonIcons.pictureInPicture(iconStyle),
        onClick = { activity.enterPipModeHidingOverlay() },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.ASPECT_RATIO -> {
      ControlsButton(
        icon = PlayerButtonIcons.aspectRatio(iconStyle, aspect),
        onClick = {
          when (aspect) {
            VideoAspect.Fit -> viewModel.changeVideoAspect(VideoAspect.Stretch)
            VideoAspect.Stretch -> viewModel.changeVideoAspect(VideoAspect.Crop)
            VideoAspect.Crop -> viewModel.changeVideoAspect(VideoAspect.Fit)
          }
        },
        onLongClick = { onOpenSheet(Sheets.AspectRatios) },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.LOCK_CONTROLS -> {
      ControlsButton(
        PlayerButtonIcons.lockOpen(iconStyle),
        onClick = viewModel::lockControls,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.AUDIO_TRACK -> {
      ControlsButton(
        PlayerButtonIcons.audioTrack(iconStyle),
        onClick = { onOpenSheet(Sheets.AudioTracks) },
        onLongClick = { onOpenPanel(Panels.AudioDelay) },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.SUBTITLES -> {
      ControlsButton(
        PlayerButtonIcons.subtitles(iconStyle),
        onClick = { onOpenSheet(Sheets.SubtitleTracks) },
        onLongClick = { onOpenPanel(Panels.SubtitleDelay) },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.MORE_OPTIONS -> {
      ControlsButton(
        PlayerButtonIcons.moreOptions(iconStyle),
        onClick = { onOpenSheet(Sheets.More) },
        onLongClick = { onOpenPanel(Panels.VideoFilters) },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.CURRENT_CHAPTER -> {
      if (!isPortrait) {
        AnimatedVisibility(
          chapters.getOrNull(currentChapter ?: 0) != null,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          chapters.getOrNull(currentChapter ?: 0)?.let { chapter ->
            CurrentChapter(
              chapter = chapter,
              onClick = { onOpenSheet(Sheets.Chapters) },
            )
          }
        }
      }
    }

    PlayerButton.REPEAT_MODE -> {
      val repeatMode by viewModel.repeatMode.collectAsState()
      ControlsButton(
        icon = PlayerButtonIcons.repeat(iconStyle, repeatMode),
        onClick = viewModel::cycleRepeatMode,
        color = if (repeatMode == RepeatMode.OFF) null else buttonStyle.accentColor,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.CUSTOM_SKIP -> {
      ControlsButton(
        icon = PlayerButtonIcons.fastForward(iconStyle),
        onClick = { viewModel.seekBy(customSkipDuration) },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.SHUFFLE -> {
      if (viewModel.hasPlaylistSupport()) {
        val shuffleEnabled by viewModel.shuffleEnabled.collectAsState()
        ControlsButton(
          icon = PlayerButtonIcons.shuffle(iconStyle, shuffleEnabled),
          onClick = viewModel::toggleShuffle,
          color = if (shuffleEnabled) buttonStyle.accentColor else null,
          modifier = Modifier.size(buttonSize),
        )
      }
    }

    PlayerButton.MIRROR -> {
      val isMirrored by viewModel.isMirrored.collectAsState()
      ControlsButton(
        icon = PlayerButtonIcons.flip(iconStyle),
        onClick = viewModel::toggleMirroring,
        color = if (isMirrored) buttonStyle.accentColor else null,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.VERTICAL_FLIP -> {
      val isVerticalFlipped by viewModel.isVerticalFlipped.collectAsState()
      val vFlipColor = if (isVerticalFlipped) buttonStyle.accentColor else buttonStyle.contentColor
      Surface(
        shape = buttonStyle.shape,
        color = buttonStyle.containerColor,
        contentColor = vFlipColor,
        border = buttonStyle.border,
        modifier = Modifier
          .size(buttonSize)
          .playerButtonNeonGlow(buttonStyle)
          .clip(buttonStyle.shape)
          .clickable(onClick = viewModel::toggleVerticalFlip),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = PlayerButtonIcons.flip(iconStyle),
            contentDescription = "Vertical flip",
            tint = vFlipColor,
            modifier = Modifier
              .padding(MaterialTheme.spacing.small)
              .size(buttonStyle.iconDp)
              .rotate(90f),
          )
        }
      }
    }

    PlayerButton.AB_LOOP -> {
      val isExpanded by viewModel.isABLoopExpanded.collectAsState()
      val loopA by viewModel.abLoopA.collectAsState()
      val loopB by viewModel.abLoopB.collectAsState()

      AnimatedContent(
        targetState = isExpanded,
        transitionSpec = {
          (fadeIn(animationSpec = tween(200)) + expandHorizontally(animationSpec = tween(250)))
            .togetherWith(fadeOut(animationSpec = tween(200)) + shrinkHorizontally(animationSpec = tween(250)))
            .using(SizeTransform(clip = false))
        },
        label = "ABLoopExpandCollapse",
      ) { expanded ->
        if (expanded) {
          Surface(
            shape = buttonStyle.shape,
            color = buttonStyle.containerColor,
            border = buttonStyle.border,
            modifier = Modifier
              .height(buttonSize)
              .playerButtonNeonGlow(buttonStyle),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 4.dp),
            ) {
              Surface(
                shape = buttonStyle.shape,
                color = if (loopA != null) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent,
                modifier = Modifier
                  .height(buttonSize - 4.dp)
                  .widthIn(min = buttonSize - 4.dp)
                  .clip(buttonStyle.shape)
                  .clickable(onClick = { viewModel.setLoopA() }),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = if (loopA != null) viewModel.formatTimestamp(loopA!!) else "A",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    color = if (loopA != null) {
                      MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                      buttonStyle.contentColor
                    },
                    modifier = Modifier.padding(horizontal = if (loopA != null) 8.dp else 0.dp),
                  )
                }
              }

              Surface(
                shape = buttonStyle.shape,
                color = buttonStyle.containerColor,
                border = buttonStyle.border,
                modifier = Modifier
                  .size(buttonSize - 4.dp)
                  .clip(buttonStyle.shape)
                  .clickable(onClick = {
                    viewModel.clearABLoop()
                    viewModel.toggleABLoopExpanded()
                  }),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = PlayerButtonIcons.close(iconStyle),
                    contentDescription = "Clear loop",
                    tint = buttonStyle.contentColor,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }

              Surface(
                shape = buttonStyle.shape,
                color = if (loopB != null) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent,
                modifier = Modifier
                  .height(buttonSize - 4.dp)
                  .widthIn(min = buttonSize - 4.dp)
                  .clip(buttonStyle.shape)
                  .clickable(onClick = { viewModel.setLoopB() }),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = if (loopB != null) viewModel.formatTimestamp(loopB!!) else "B",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    color = if (loopB != null) {
                      MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                      buttonStyle.contentColor
                    },
                    modifier = Modifier.padding(horizontal = if (loopB != null) 8.dp else 0.dp),
                  )
                }
              }
            }
          }
        } else {
          Surface(
            shape = buttonStyle.shape,
            color = buttonStyle.containerColor,
            border = buttonStyle.border,
            modifier = Modifier
              .size(buttonSize)
              .playerButtonNeonGlow(buttonStyle)
              .clip(buttonStyle.shape)
              .clickable(onClick = viewModel::toggleABLoopExpanded),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = PlayerButtonIcons.abLoop(iconStyle),
                contentDescription = "A-B loop",
                tint = if (loopA != null && loopB != null) {
                  buttonStyle.accentColor
                } else {
                  buttonStyle.contentColor
                },
                modifier = Modifier.size(buttonStyle.iconDp),
              )
            }
          }
        }
      }
    }

    PlayerButton.BACKGROUND_PLAYBACK -> {
      val backgroundArmed by viewModel.isBackgroundPlaybackArmed.collectAsState()
      ControlsButton(
        icon = PlayerButtonIcons.backgroundPlayback(iconStyle),
        onClick = viewModel::toggleBackgroundPlaybackArmed,
        color = if (backgroundArmed) buttonStyle.accentColor else null,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.VIDEO_FILTERS -> {
      ControlsButton(
        icon = PlayerButtonIcons.videoFilters(iconStyle),
        onClick = { onOpenPanel(Panels.VideoFilters) },
        color = buttonStyle.accentColor,
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.THEME_CUSTOMIZER -> {
      ControlsButton(
        icon = PlayerButtonIcons.themeCustomizer(iconStyle),
        onClick = { onOpenSheet(Sheets.CustomizeControls) },
        modifier = Modifier.size(buttonSize),
      )
    }

    PlayerButton.NONE -> { /* Do nothing */ }
  }
}
