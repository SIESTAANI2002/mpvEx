package app.marlboroadvance.mpvex.preferences

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.twotone.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.HdrOff
import androidx.compose.material.icons.filled.HdrOn
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOn
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.ShuffleOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.HdrOff
import androidx.compose.material.icons.outlined.HdrOn
import androidx.compose.material.icons.outlined.Headset
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOn
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.ShuffleOn
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Title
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
import androidx.compose.material.icons.twotone.AspectRatio
import androidx.compose.material.icons.twotone.Audiotrack
import androidx.compose.material.icons.twotone.Autorenew
import androidx.compose.material.icons.twotone.Bookmarks
import androidx.compose.material.icons.twotone.Camera
import androidx.compose.material.icons.twotone.CameraAlt
import androidx.compose.material.icons.twotone.Close
import androidx.compose.material.icons.twotone.FastForward
import androidx.compose.material.icons.twotone.FastRewind
import androidx.compose.material.icons.twotone.FitScreen
import androidx.compose.material.icons.twotone.Flip
import androidx.compose.material.icons.twotone.HdrOff
import androidx.compose.material.icons.twotone.HdrOn
import androidx.compose.material.icons.twotone.Headset
import androidx.compose.material.icons.twotone.LockOpen
import androidx.compose.material.icons.twotone.Memory
import androidx.compose.material.icons.twotone.MoreVert
import androidx.compose.material.icons.twotone.PictureInPictureAlt
import androidx.compose.material.icons.twotone.Repeat
import androidx.compose.material.icons.twotone.RepeatOn
import androidx.compose.material.icons.twotone.RepeatOne
import androidx.compose.material.icons.twotone.ScreenRotation
import androidx.compose.material.icons.twotone.Shuffle
import androidx.compose.material.icons.twotone.ShuffleOn
import androidx.compose.material.icons.twotone.Speed
import androidx.compose.material.icons.twotone.Subtitles
import androidx.compose.material.icons.twotone.Title
import androidx.compose.material.icons.twotone.ZoomIn
import androidx.compose.material.icons.twotone.ZoomOutMap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconStyle
import app.marlboroadvance.mpvex.ui.player.RepeatMode
import app.marlboroadvance.mpvex.ui.player.VideoAspect

/**
 * Represents a customizable button in the player controls.
 * Now includes an icon for the preference UI.
 */
enum class PlayerButton(
  val icon: ImageVector,
) {
  BACK_ARROW(Icons.AutoMirrored.Outlined.ArrowBack),
  VIDEO_TITLE(Icons.Outlined.Title),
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
  NONE(Icons.Outlined.Bookmarks),
}

object PlayerButtonIcons {
  fun backArrow(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.AutoMirrored.Rounded.ArrowBack
      PlayerButtonIconStyle.Filled -> Icons.AutoMirrored.Filled.ArrowBack
      PlayerButtonIconStyle.Outlined -> Icons.AutoMirrored.Outlined.ArrowBack
      PlayerButtonIconStyle.TwoTone -> Icons.AutoMirrored.TwoTone.ArrowBack
    }

  fun bookmarks(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Bookmarks
      PlayerButtonIconStyle.Filled -> Icons.Filled.Bookmarks
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Bookmarks
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Bookmarks
    }

  fun speed(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Speed
      PlayerButtonIconStyle.Filled -> Icons.Filled.Speed
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Speed
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Speed
    }

  fun decoder(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Memory
      PlayerButtonIconStyle.Filled -> Icons.Filled.Memory
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Memory
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Memory
    }

  fun hdr(style: PlayerButtonIconStyle, active: Boolean): ImageVector =
    if (active) {
      when (style) {
        PlayerButtonIconStyle.Rounded -> Icons.Rounded.HdrOn
        PlayerButtonIconStyle.Filled -> Icons.Filled.HdrOn
        PlayerButtonIconStyle.Outlined -> Icons.Outlined.HdrOn
        PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.HdrOn
      }
    } else {
      when (style) {
        PlayerButtonIconStyle.Rounded -> Icons.Rounded.HdrOff
        PlayerButtonIconStyle.Filled -> Icons.Filled.HdrOff
        PlayerButtonIconStyle.Outlined -> Icons.Outlined.HdrOff
        PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.HdrOff
      }
    }

  fun screenRotation(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.ScreenRotation
      PlayerButtonIconStyle.Filled -> Icons.Filled.ScreenRotation
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.ScreenRotation
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.ScreenRotation
    }

  fun camera(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Camera
      PlayerButtonIconStyle.Filled -> Icons.Filled.Camera
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Camera
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Camera
    }

  fun cameraAlt(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.CameraAlt
      PlayerButtonIconStyle.Filled -> Icons.Filled.CameraAlt
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.CameraAlt
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.CameraAlt
    }

  fun fastRewind(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.FastRewind
      PlayerButtonIconStyle.Filled -> Icons.Filled.FastRewind
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.FastRewind
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.FastRewind
    }

  fun fastForward(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.FastForward
      PlayerButtonIconStyle.Filled -> Icons.Filled.FastForward
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.FastForward
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.FastForward
    }

  fun zoomIn(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.ZoomIn
      PlayerButtonIconStyle.Filled -> Icons.Filled.ZoomIn
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.ZoomIn
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.ZoomIn
    }

  fun pictureInPicture(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.PictureInPictureAlt
      PlayerButtonIconStyle.Filled -> Icons.Filled.PictureInPictureAlt
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.PictureInPictureAlt
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.PictureInPictureAlt
    }

  fun aspectRatio(style: PlayerButtonIconStyle, aspect: VideoAspect): ImageVector =
    when (aspect) {
      VideoAspect.Fit ->
        when (style) {
          PlayerButtonIconStyle.Rounded -> Icons.Rounded.AspectRatio
          PlayerButtonIconStyle.Filled -> Icons.Filled.AspectRatio
          PlayerButtonIconStyle.Outlined -> Icons.Outlined.AspectRatio
          PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.AspectRatio
        }
      VideoAspect.Stretch ->
        when (style) {
          PlayerButtonIconStyle.Rounded -> Icons.Rounded.ZoomOutMap
          PlayerButtonIconStyle.Filled -> Icons.Filled.ZoomOutMap
          PlayerButtonIconStyle.Outlined -> Icons.Outlined.ZoomOutMap
          PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.ZoomOutMap
        }
      VideoAspect.Crop ->
        when (style) {
          PlayerButtonIconStyle.Rounded -> Icons.Rounded.FitScreen
          PlayerButtonIconStyle.Filled -> Icons.Filled.FitScreen
          PlayerButtonIconStyle.Outlined -> Icons.Outlined.FitScreen
          PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.FitScreen
        }
    }

  fun lockOpen(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.LockOpen
      PlayerButtonIconStyle.Filled -> Icons.Filled.LockOpen
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.LockOpen
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.LockOpen
    }

  fun audioTrack(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Audiotrack
      PlayerButtonIconStyle.Filled -> Icons.Filled.Audiotrack
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Audiotrack
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Audiotrack
    }

  fun subtitles(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Subtitles
      PlayerButtonIconStyle.Filled -> Icons.Filled.Subtitles
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Subtitles
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Subtitles
    }

  fun moreOptions(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.MoreVert
      PlayerButtonIconStyle.Filled -> Icons.Filled.MoreVert
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.MoreVert
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.MoreVert
    }

  fun repeat(style: PlayerButtonIconStyle, mode: RepeatMode): ImageVector =
    when (mode) {
      RepeatMode.OFF ->
        when (style) {
          PlayerButtonIconStyle.Rounded -> Icons.Rounded.Repeat
          PlayerButtonIconStyle.Filled -> Icons.Filled.Repeat
          PlayerButtonIconStyle.Outlined -> Icons.Outlined.Repeat
          PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Repeat
        }
      RepeatMode.ONE ->
        when (style) {
          PlayerButtonIconStyle.Rounded -> Icons.Rounded.RepeatOne
          PlayerButtonIconStyle.Filled -> Icons.Filled.RepeatOne
          PlayerButtonIconStyle.Outlined -> Icons.Outlined.RepeatOne
          PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.RepeatOne
        }
      RepeatMode.ALL ->
        when (style) {
          PlayerButtonIconStyle.Rounded -> Icons.Rounded.RepeatOn
          PlayerButtonIconStyle.Filled -> Icons.Filled.RepeatOn
          PlayerButtonIconStyle.Outlined -> Icons.Outlined.RepeatOn
          PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.RepeatOn
        }
    }

  fun shuffle(style: PlayerButtonIconStyle, enabled: Boolean): ImageVector =
    if (enabled) {
      when (style) {
        PlayerButtonIconStyle.Rounded -> Icons.Rounded.ShuffleOn
        PlayerButtonIconStyle.Filled -> Icons.Filled.ShuffleOn
        PlayerButtonIconStyle.Outlined -> Icons.Outlined.ShuffleOn
        PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.ShuffleOn
      }
    } else {
      when (style) {
        PlayerButtonIconStyle.Rounded -> Icons.Rounded.Shuffle
        PlayerButtonIconStyle.Filled -> Icons.Filled.Shuffle
        PlayerButtonIconStyle.Outlined -> Icons.Outlined.Shuffle
        PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Shuffle
      }
    }

  fun flip(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Flip
      PlayerButtonIconStyle.Filled -> Icons.Filled.Flip
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Flip
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Flip
    }

  fun abLoop(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Autorenew
      PlayerButtonIconStyle.Filled -> Icons.Filled.Autorenew
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Autorenew
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Autorenew
    }

  fun close(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Close
      PlayerButtonIconStyle.Filled -> Icons.Filled.Close
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Close
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Close
    }

  fun backgroundPlayback(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Headset
      PlayerButtonIconStyle.Filled -> Icons.Filled.Headset
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Headset
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Headset
    }

  fun title(style: PlayerButtonIconStyle): ImageVector =
    when (style) {
      PlayerButtonIconStyle.Rounded -> Icons.Rounded.Title
      PlayerButtonIconStyle.Filled -> Icons.Filled.Title
      PlayerButtonIconStyle.Outlined -> Icons.Outlined.Title
      PlayerButtonIconStyle.TwoTone -> Icons.TwoTone.Title
    }
}

/**
 * A list of all buttons that the user can choose from in the customization menu.
 * Excludes NONE (placeholder) and constant buttons (BACK_ARROW, VIDEO_TITLE).
 */
val allPlayerButtons =
  PlayerButton.values().filter {
    it != PlayerButton.NONE &&
      it != PlayerButton.BACK_ARROW &&
      it != PlayerButton.VIDEO_TITLE
  }

/**
 * Gets the localized, human-readable label for a player button.
 */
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
    PlayerButton.NONE -> stringResource(R.string.player_button_none)
  }
