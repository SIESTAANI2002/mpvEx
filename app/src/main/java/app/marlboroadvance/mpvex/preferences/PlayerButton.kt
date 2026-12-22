package app.marlboroadvance.mpvex.preferences

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardBackspace
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LooksOne
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RepeatOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WebAsset
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.AvTimer
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.BrandingWatermark
import androidx.compose.material.icons.outlined.BrightnessLow
import androidx.compose.material.icons.outlined.BurstMode
import androidx.compose.material.icons.outlined.Cached
import androidx.compose.material.icons.outlined.CallSplit
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.CropLandscape
import androidx.compose.material.icons.outlined.CropRotate
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.EnhancedEncryption
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FilterCenterFocus
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HdrOn
import androidx.compose.material.icons.outlined.HdrStrong
import androidx.compose.material.icons.outlined.HdrWeak
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.HighlightOff
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOneOn
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.ScreenshotMonitor
import androidx.compose.material.icons.outlined.Sd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShortText
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.ShutterSpeed
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.StayCurrentLandscape
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.HdrOff
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOn
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.ShuffleOn
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.StayCurrentPortrait
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Tune
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconStyle
import app.marlboroadvance.mpvex.ui.player.PlayerRotationMode
import app.marlboroadvance.mpvex.ui.player.RepeatMode
import app.marlboroadvance.mpvex.ui.player.VideoAspect

enum class PlayerButton(
  val icon: ImageVector,
) {
  BACK_ARROW(Icons.Rounded.Close),
  VIDEO_TITLE(Icons.Rounded.Title),
  BOOKMARKS_CHAPTERS(Icons.Outlined.Bookmarks),
  PLAYBACK_SPEED(Icons.Outlined.Speed),
  DECODER(Icons.Outlined.Memory),
  HDR_MODE(Icons.Outlined.HdrOn),
  SCREEN_ROTATION(Icons.Outlined.ScreenRotation),
  FRAME_NAVIGATION(Icons.Outlined.Camera),
  VIDEO_ZOOM(Icons.Outlined.ZoomIn),
  PICTURE_IN_PICTURE(Icons.Outlined.PictureInPictureAlt),
  ASPECT_RATIO(Icons.Outlined.AspectRatio),
  LOCK_CONTROLS(Icons.Outlined.LockOpen),
  AUDIO_TRACK(Icons.Outlined.Audiotrack),
  SUBTITLES(Icons.Outlined.Subtitles),
  MORE_OPTIONS(Icons.Outlined.MoreVert),
  CURRENT_CHAPTER(Icons.Outlined.Bookmarks),
  REPEAT_MODE(Icons.Outlined.Repeat),
  SHUFFLE(Icons.Outlined.Shuffle),
  MIRROR(Icons.Outlined.Flip),
  VERTICAL_FLIP(Icons.Outlined.Flip),
  AB_LOOP(Icons.Outlined.Autorenew),
  CUSTOM_SKIP(Icons.Outlined.FastForward),
  BACKGROUND_PLAYBACK(Icons.Outlined.Headset),
  VIDEO_FILTERS(Icons.Outlined.AutoFixHigh),
  THEME_CUSTOMIZER(Icons.Outlined.Palette),
  NONE(Icons.Outlined.Bookmarks),
}

object PlayerButtonIcons {
  fun backArrow(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.AutoMirrored.Rounded.ArrowBack
      PlayerButtonIconStyle.Minimal -> Icons.AutoMirrored.Outlined.KeyboardArrowLeft
      PlayerButtonIconStyle.Expressive -> Icons.AutoMirrored.Filled.ArrowBackIos
      PlayerButtonIconStyle.Studio -> Icons.AutoMirrored.Outlined.KeyboardBackspace
    }

  fun bookmarks(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Bookmarks
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.BookmarkBorder
      PlayerButtonIconStyle.Expressive -> Icons.Filled.AutoAwesome
      PlayerButtonIconStyle.Studio -> Icons.Outlined.MenuBook
    }

  fun speed(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Speed
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.ShutterSpeed
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Bolt
      PlayerButtonIconStyle.Studio -> Icons.Outlined.AvTimer
    }

  fun decoder(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Memory
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.DeveloperBoard
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Layers
      PlayerButtonIconStyle.Studio -> Icons.Outlined.SettingsInputComponent
    }

  fun hdr(style: PlayerButtonIconStyle, active: Boolean): ImageVector =
    if (active) {
      when (style) {
        PlayerButtonIconStyle.Classic -> Icons.Rounded.HdrOn
        PlayerButtonIconStyle.Minimal -> Icons.Outlined.HdrStrong
        PlayerButtonIconStyle.Expressive -> Icons.Filled.Flare
        PlayerButtonIconStyle.Studio -> Icons.Outlined.HighQuality
      }
    } else {
      when (style) {
        PlayerButtonIconStyle.Classic -> Icons.Rounded.HdrOff
        PlayerButtonIconStyle.Minimal -> Icons.Outlined.HdrWeak
        PlayerButtonIconStyle.Expressive -> Icons.Outlined.BrightnessLow
        PlayerButtonIconStyle.Studio -> Icons.Outlined.Sd
      }
    }

  fun screenRotation(
    style: PlayerButtonIconStyle,
    mode: PlayerRotationMode = PlayerRotationMode.Auto,
  ): ImageVector =
    when (mode) {
      PlayerRotationMode.Auto ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.ScreenRotation
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.CropRotate
          PlayerButtonIconStyle.Expressive -> Icons.Filled.Sync
          PlayerButtonIconStyle.Studio -> Icons.Outlined.ScreenRotation
        }
      PlayerRotationMode.Portrait ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.ScreenLockPortrait
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.StayCurrentPortrait
          PlayerButtonIconStyle.Expressive -> Icons.Filled.StayCurrentPortrait
          PlayerButtonIconStyle.Studio -> Icons.Outlined.StayCurrentPortrait
        }
      PlayerRotationMode.Landscape ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.ScreenLockLandscape
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.StayCurrentLandscape
          PlayerButtonIconStyle.Expressive -> Icons.Filled.StayCurrentLandscape
          PlayerButtonIconStyle.Studio -> Icons.Outlined.StayCurrentLandscape
        }
    }

  fun camera(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Camera
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.CenterFocusWeak
      PlayerButtonIconStyle.Expressive -> Icons.Filled.PhotoCamera
      PlayerButtonIconStyle.Studio -> Icons.Outlined.BurstMode
    }

  fun cameraAlt(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.CameraAlt
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.AddAPhoto
      PlayerButtonIconStyle.Expressive -> Icons.Filled.CenterFocusStrong
      PlayerButtonIconStyle.Studio -> Icons.Outlined.FilterCenterFocus
    }

  fun fastRewind(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.FastRewind
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Replay10
      PlayerButtonIconStyle.Expressive -> Icons.Filled.KeyboardDoubleArrowLeft
      PlayerButtonIconStyle.Studio -> Icons.Outlined.ChevronLeft
    }

  fun fastForward(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.FastForward
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Forward10
      PlayerButtonIconStyle.Expressive -> Icons.Filled.KeyboardDoubleArrowRight
      PlayerButtonIconStyle.Studio -> Icons.Outlined.ChevronRight
    }

  fun zoomIn(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.ZoomIn
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Search
      PlayerButtonIconStyle.Expressive -> Icons.Filled.OpenInFull
      PlayerButtonIconStyle.Studio -> Icons.Outlined.ZoomOutMap
    }

  fun pictureInPicture(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.PictureInPictureAlt
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.BrandingWatermark
      PlayerButtonIconStyle.Expressive -> Icons.Filled.WebAsset
      PlayerButtonIconStyle.Studio -> Icons.Outlined.PictureInPicture
    }

  fun aspectRatio(style: PlayerButtonIconStyle, aspect: VideoAspect): ImageVector =
    when (aspect) {
      VideoAspect.Fit ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.AspectRatio
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.CropLandscape
          PlayerButtonIconStyle.Expressive -> Icons.Filled.ViewCompact
          PlayerButtonIconStyle.Studio -> Icons.Outlined.Tv
        }
      VideoAspect.Stretch ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.ZoomOutMap
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.CropFree
          PlayerButtonIconStyle.Expressive -> Icons.Filled.Fullscreen
          PlayerButtonIconStyle.Studio -> Icons.Outlined.DesktopWindows
        }
      VideoAspect.Crop ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.FitScreen
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.CropSquare
          PlayerButtonIconStyle.Expressive -> Icons.Filled.FullscreenExit
          PlayerButtonIconStyle.Studio -> Icons.Outlined.ScreenshotMonitor
        }
    }

  fun lockOpen(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.LockOpen
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Shield
      PlayerButtonIconStyle.Expressive -> Icons.Filled.VpnKey
      PlayerButtonIconStyle.Studio -> Icons.Outlined.EnhancedEncryption
    }

  fun audioTrack(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Audiotrack
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.GraphicEq
      PlayerButtonIconStyle.Expressive -> Icons.Filled.MusicNote
      PlayerButtonIconStyle.Studio -> Icons.Outlined.Equalizer
    }

  fun subtitles(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Subtitles
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.ClosedCaption
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Forum
      PlayerButtonIconStyle.Studio -> Icons.Outlined.Lyrics
    }

  fun moreOptions(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.MoreVert
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.MoreHoriz
      PlayerButtonIconStyle.Expressive -> Icons.Filled.DashboardCustomize
      PlayerButtonIconStyle.Studio -> Icons.Outlined.Tune
    }

  fun repeat(style: PlayerButtonIconStyle, mode: RepeatMode): ImageVector =
    when (mode) {
      RepeatMode.OFF ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.Repeat
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.Loop
          PlayerButtonIconStyle.Expressive -> Icons.Filled.Loop
          PlayerButtonIconStyle.Studio -> Icons.Outlined.Cached
        }
      RepeatMode.ONE ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.RepeatOne
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.Replay
          PlayerButtonIconStyle.Expressive -> Icons.Filled.LooksOne
          PlayerButtonIconStyle.Studio -> Icons.Outlined.RepeatOneOn
        }
      RepeatMode.ALL ->
        when (style) {
          PlayerButtonIconStyle.Classic -> Icons.Rounded.RepeatOn
          PlayerButtonIconStyle.Minimal -> Icons.Outlined.AllInclusive
          PlayerButtonIconStyle.Expressive -> Icons.Filled.RepeatOn
          PlayerButtonIconStyle.Studio -> Icons.Outlined.Sync
        }
    }

  fun shuffle(style: PlayerButtonIconStyle, enabled: Boolean): ImageVector =
    if (enabled) {
      when (style) {
        PlayerButtonIconStyle.Classic -> Icons.Rounded.ShuffleOn
        PlayerButtonIconStyle.Minimal -> Icons.Outlined.CompareArrows
        PlayerButtonIconStyle.Expressive -> Icons.Filled.AutoAwesome
        PlayerButtonIconStyle.Studio -> Icons.Outlined.AltRoute
      }
    } else {
      when (style) {
        PlayerButtonIconStyle.Classic -> Icons.Rounded.Shuffle
        PlayerButtonIconStyle.Minimal -> Icons.Outlined.SwapHoriz
        PlayerButtonIconStyle.Expressive -> Icons.Filled.Casino
        PlayerButtonIconStyle.Studio -> Icons.Outlined.CallSplit
      }
    }

  fun flip(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Flip
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.SwapHoriz
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Compare
      PlayerButtonIconStyle.Studio -> Icons.Outlined.FlipCameraAndroid
    }

  fun abLoop(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Autorenew
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.AllInclusive
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Loop
      PlayerButtonIconStyle.Studio -> Icons.Outlined.SyncAlt
    }

  fun close(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Close
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Clear
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Cancel
      PlayerButtonIconStyle.Studio -> Icons.Outlined.HighlightOff
    }

  fun backgroundPlayback(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Headset
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Headphones
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Radio
      PlayerButtonIconStyle.Studio -> Icons.Outlined.Speaker
    }

  fun title(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Title
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.ShortText
      PlayerButtonIconStyle.Expressive -> Icons.Filled.Label
      PlayerButtonIconStyle.Studio -> Icons.Outlined.TextFields
    }

  fun videoFilters(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.AutoFixHigh
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.AutoFixHigh
      PlayerButtonIconStyle.Expressive -> Icons.Filled.AutoFixHigh
      PlayerButtonIconStyle.Studio -> Icons.Outlined.FilterAlt
    }

  fun themeCustomizer(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Classic -> Icons.Rounded.Palette
      PlayerButtonIconStyle.Minimal -> Icons.Outlined.Brush
      PlayerButtonIconStyle.Expressive -> Icons.Filled.ColorLens
      PlayerButtonIconStyle.Studio -> Icons.Outlined.Style
    }
}

val allPlayerButtons =
  PlayerButton.values().filter {
    it != PlayerButton.NONE &&
      it != PlayerButton.BACK_ARROW &&
      it != PlayerButton.VIDEO_TITLE &&
      it != PlayerButton.VIDEO_FILTERS &&
      it != PlayerButton.THEME_CUSTOMIZER
  }

@Composable
fun getPlayerButtonLabel(button: PlayerButton): String =
  when (button) {
    PlayerButton.BACK_ARROW -> stringResource(R.string.player_button_back)
    PlayerButton.VIDEO_TITLE -> stringResource(R.string.player_button_video_title)
    PlayerButton.BOOKMARKS_CHAPTERS -> stringResource(R.string.player_button_chapters_bookmarks)
    PlayerButton.PLAYBACK_SPEED -> stringResource(R.string.player_button_playback_speed)
    PlayerButton.DECODER -> stringResource(R.string.player_button_decoder)
    PlayerButton.HDR_MODE -> stringResource(R.string.player_button_hdr)
    PlayerButton.SCREEN_ROTATION -> stringResource(R.string.player_button_screen_rotation)
    PlayerButton.FRAME_NAVIGATION -> stringResource(R.string.player_button_frame_navigation)
    PlayerButton.VIDEO_ZOOM -> stringResource(R.string.player_button_video_zoom)
    PlayerButton.PICTURE_IN_PICTURE -> stringResource(R.string.player_button_picture_in_picture)
    PlayerButton.ASPECT_RATIO -> stringResource(R.string.player_button_aspect_ratio)
    PlayerButton.LOCK_CONTROLS -> stringResource(R.string.player_button_lock_controls)
    PlayerButton.AUDIO_TRACK -> stringResource(R.string.player_button_audio_track)
    PlayerButton.SUBTITLES -> stringResource(R.string.player_button_subtitles)
    PlayerButton.MORE_OPTIONS -> stringResource(R.string.player_button_more_options)
    PlayerButton.CURRENT_CHAPTER -> stringResource(R.string.player_button_current_chapter)
    PlayerButton.REPEAT_MODE -> stringResource(R.string.player_button_repeat_mode)
    PlayerButton.SHUFFLE -> stringResource(R.string.player_button_shuffle)
    PlayerButton.MIRROR -> stringResource(R.string.player_button_horizontal_flip)
    PlayerButton.VERTICAL_FLIP -> stringResource(R.string.player_button_vertical_flip)
    PlayerButton.AB_LOOP -> stringResource(R.string.player_button_ab_loop)
    PlayerButton.CUSTOM_SKIP -> stringResource(R.string.player_button_custom_skip)
    PlayerButton.BACKGROUND_PLAYBACK -> stringResource(R.string.player_button_background_playback)
    PlayerButton.VIDEO_FILTERS -> stringResource(R.string.player_button_video_filters)
    PlayerButton.THEME_CUSTOMIZER -> stringResource(R.string.player_button_theme_customizer)
    PlayerButton.NONE -> stringResource(R.string.player_button_none)
  }
