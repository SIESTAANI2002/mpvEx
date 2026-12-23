package app.marlboroadvance.mpvex.preferences

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.preferences.preference.getEnum
import app.marlboroadvance.mpvex.ui.player.DefaultPlayerButtonStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonCustomMode
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconSize
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonShape
import app.marlboroadvance.mpvex.ui.player.PlayerButtonStyleMode
import app.marlboroadvance.mpvex.ui.player.VerticalSliderStyle
import app.marlboroadvance.mpvex.ui.theme.AppTheme
import app.marlboroadvance.mpvex.ui.theme.DarkMode
import app.marlboroadvance.mpvex.ui.theme.spacing
import kotlinx.collections.immutable.ImmutableList

enum class StartupTab(
  val tabIndex: Int,
  @StringRes val titleRes: Int,
) {
  Home(0, R.string.pref_appearance_startup_tab_home),
  Library(1, R.string.pref_appearance_startup_tab_library),
  Playlists(2, R.string.pref_appearance_startup_tab_playlists),
}

class AppearancePreferences(
  preferenceStore: PreferenceStore,
) {
  val darkMode = preferenceStore.getEnum("dark_mode", DarkMode.System)
  val appTheme = preferenceStore.getEnum("app_theme", AppTheme.Dynamic)
  val amoledMode = preferenceStore.getBoolean("amoled_mode", false)
  val defaultStartupTab = preferenceStore.getEnum("default_startup_tab", StartupTab.Home)
  val unlimitedNameLines = preferenceStore.getBoolean("unlimited_name_lines", false)
  val hidePlayerButtonsBackground = preferenceStore.getBoolean("hide_player_buttons_background", false)
  val playerButtonCustomMode = preferenceStore.getEnum("player_button_custom_mode", PlayerButtonCustomMode.Default)
  val defaultPlayerButtonStyle =
    preferenceStore.getEnum("default_player_button_style", DefaultPlayerButtonStyle.GlassGlow)
  val playerButtonStyleMode = preferenceStore.getEnum("player_button_style_mode", PlayerButtonStyleMode.Glass)
  val playerButtonShape = preferenceStore.getEnum("player_button_shape", PlayerButtonShape.Pill)
  val playerButtonIconStyle = preferenceStore.getEnum("player_button_icon_style", PlayerButtonIconStyle.Classic)
  val playerButtonIconSize = preferenceStore.getEnum("player_button_icon_size", PlayerButtonIconSize.Balanced)
  val playerButtonNeonEnabled = preferenceStore.getBoolean("player_button_neon_enabled", false)
  val playerButtonNeonColor = preferenceStore.getLong("player_button_neon_color", 0L)
  val playerButtonNeonIntensity = preferenceStore.getFloat("player_button_neon_intensity", 0.65f)
  val playerButtonFillColor = preferenceStore.getLong("player_button_fill_color", 0L)
  val playerButtonFillAlpha = preferenceStore.getFloat("player_button_fill_alpha", 0.60f)
  val playerButtonContentColor = preferenceStore.getLong("player_button_content_color", 0L)
  val playerButtonBorderEnabled = preferenceStore.getBoolean("player_button_border_enabled", true)
  val playerButtonBorderWidth = preferenceStore.getFloat("player_button_border_width", 1.0f)
  val playerButtonBorderColor = preferenceStore.getLong("player_button_border_color", 0L)
  val showUnplayedOldVideoLabel = preferenceStore.getBoolean("show_unplayed_old_video_label", true)
  val unplayedOldVideoDays = preferenceStore.getInt("unplayed_old_video_days", 7)
  val seekbarStyle = preferenceStore.getEnum("seekbar_style", SeekbarStyle.Thick)
  val playerSeekbarColor = preferenceStore.getLong("player_seekbar_color", 0L)
  val verticalSliderStyle = preferenceStore.getEnum("vertical_slider_style", VerticalSliderStyle.Classic)
  val playerStatusOverlayEnabled = preferenceStore.getBoolean("player_status_overlay_enabled", false)
  val playerStatusOverlayPosition =
    preferenceStore.getEnum("player_status_overlay_position", app.marlboroadvance.mpvex.ui.player.PlayerStatusOverlayPosition.Top)
  val playerStatusOverlayHorizontalInset = preferenceStore.getFloat("player_status_overlay_horizontal_inset", 0f)
  val playerStatusOverlayVerticalOffset = preferenceStore.getFloat("player_status_overlay_vertical_offset", 0f)
  val playerStatusOverlayTextAlpha = preferenceStore.getFloat("player_status_overlay_text_alpha", 1.0f)
  val playerStatusOverlayTextColor = preferenceStore.getLong("player_status_overlay_text_color", 0L)

  fun resetButtonStyle() {
    hidePlayerButtonsBackground.set(false)
    playerButtonCustomMode.delete()
    defaultPlayerButtonStyle.delete()
    playerButtonStyleMode.delete()
    playerButtonShape.delete()
    playerButtonIconStyle.delete()
    playerButtonIconSize.delete()
    playerButtonNeonEnabled.delete()
    playerButtonNeonColor.delete()
    playerButtonNeonIntensity.delete()
    playerButtonFillColor.delete()
    playerButtonFillAlpha.delete()
    playerButtonContentColor.delete()
    playerButtonBorderEnabled.delete()
    playerButtonBorderWidth.delete()
    playerButtonBorderColor.delete()
    seekbarStyle.delete()
    playerSeekbarColor.delete()
    verticalSliderStyle.delete()
    playerStatusOverlayEnabled.delete()
    playerStatusOverlayPosition.delete()
    playerStatusOverlayHorizontalInset.delete()
    playerStatusOverlayVerticalOffset.delete()
    playerStatusOverlayTextAlpha.delete()
    playerStatusOverlayTextColor.delete()
  }

  val topLeftControls =
    preferenceStore.getString(
      "top_left_controls",
      "BACK_ARROW,VIDEO_TITLE",
    )

  val topRightControls =
    preferenceStore.getString(
      "top_right_controls",
      "CURRENT_CHAPTER,DECODER,HDR_MODE,AUDIO_TRACK,SUBTITLES,MORE_OPTIONS",
    )

  val bottomRightControls =
    preferenceStore.getString(
      "bottom_right_controls",
      "FRAME_NAVIGATION,VIDEO_ZOOM,PICTURE_IN_PICTURE,ASPECT_RATIO",
    )

  val bottomLeftControls =
    preferenceStore.getString(
      "bottom_left_controls",
      "BACKGROUND_PLAYBACK,LOCK_CONTROLS,SCREEN_ROTATION,PLAYBACK_SPEED,REPEAT_MODE,SHUFFLE,AB_LOOP",
    )

  val portraitBottomControls =
    preferenceStore.getString(
      "portrait_bottom_controls",
      NEW_PORTRAIT_BOTTOM_CONTROLS_DEFAULT,
    )

  private val hdrControlMigration = preferenceStore.getBoolean("hdr_control_layout_migrated", false)
  private val quickButtonsLayoutMigration = preferenceStore.getBoolean("quick_buttons_layout_migrated", false)
  private val floatingQuickDockMigration = preferenceStore.getBoolean("floating_quick_dock_migrated", false)

  init {
    if (!hdrControlMigration.get()) {
      val controls = topRightControls.get().split(',').map(String::trim).filter(String::isNotEmpty).toMutableList()
      if ("HDR_MODE" !in controls) {
        val decoderIndex = controls.indexOf("DECODER")
        controls.add(if (decoderIndex >= 0) decoderIndex + 1 else controls.size, "HDR_MODE")
        topRightControls.set(controls.joinToString(","))
      }
      hdrControlMigration.set(true)
    }

    if (!quickButtonsLayoutMigration.get()) {
      quickButtonsLayoutMigration.set(true)
    }

    if (!floatingQuickDockMigration.get()) {
      val dockButtons = setOf("VIDEO_FILTERS", "THEME_CUSTOMIZER")
      listOf(topLeftControls, topRightControls, bottomLeftControls, bottomRightControls).forEach { pref ->
        if (pref.isSet()) {
          val filtered = stripControlTokens(pref.get(), dockButtons)
          if (filtered != pref.get()) {
            pref.set(filtered)
          }
        }
      }

      if (portraitBottomControls.isSet()) {
        val strippedPortrait = stripControlTokens(portraitBottomControls.get(), dockButtons)
        val normalizedLegacy =
          strippedPortrait.split(',').map(String::trim).filter(String::isNotEmpty)
        if (normalizedLegacy == LEGACY_PORTRAIT_BOTTOM_CONTROLS) {
          portraitBottomControls.set(NEW_PORTRAIT_BOTTOM_CONTROLS_DEFAULT)
        } else if (strippedPortrait != portraitBottomControls.get()) {
          portraitBottomControls.set(strippedPortrait)
        }
      }

      if (playerButtonCustomMode.get() == PlayerButtonCustomMode.Default &&
        hidePlayerButtonsBackground.get() &&
        playerButtonStyleMode.get() == PlayerButtonStyleMode.Minimal
      ) {
        hidePlayerButtonsBackground.set(false)
      }

      floatingQuickDockMigration.set(true)
    }
  }

  companion object {
    const val NEW_PORTRAIT_BOTTOM_CONTROLS_DEFAULT =
      "AUDIO_TRACK,SUBTITLES,SCREEN_ROTATION,DECODER,HDR_MODE,PLAYBACK_SPEED,ASPECT_RATIO,BACKGROUND_PLAYBACK,BOOKMARKS_CHAPTERS,REPEAT_MODE,SHUFFLE,VIDEO_ZOOM,FRAME_NAVIGATION,PICTURE_IN_PICTURE,LOCK_CONTROLS,MORE_OPTIONS"

    private val LEGACY_PORTRAIT_BOTTOM_CONTROLS =
      listOf(
        "SCREEN_ROTATION",
        "DECODER",
        "AUDIO_TRACK",
        "SUBTITLES",
        "BOOKMARKS_CHAPTERS",
        "PLAYBACK_SPEED",
        "BACKGROUND_PLAYBACK",
        "REPEAT_MODE",
        "SHUFFLE",
        "VIDEO_ZOOM",
        "FRAME_NAVIGATION",
        "ASPECT_RATIO",
        "PICTURE_IN_PICTURE",
        "LOCK_CONTROLS",
        "MORE_OPTIONS",
      )

    internal fun stripControlTokens(
      csv: String,
      excluded: Set<String>,
    ): String =
      csv
        .split(',')
        .map(String::trim)
        .filter { it.isNotEmpty() && it.uppercase() !in excluded }
        .joinToString(",")
  }

  fun parseButtons(
    csv: String,
    usedButtons: MutableSet<PlayerButton>,
  ): List<PlayerButton> =
    csv
      .splitToSequence(',')
      .map { it.trim().uppercase() }
      .mapNotNull { name ->
        try {
          PlayerButton.valueOf(name)
        } catch (_: IllegalArgumentException) {
          null
        }
      }.filter { it != PlayerButton.NONE }
      .filter { usedButtons.add(it) }
      .toList()
}

@Composable
fun MultiChoiceSegmentedButton(
  choices: ImmutableList<String>,
  selectedIndices: ImmutableList<Int>,
  onClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  MultiChoiceSegmentedButtonRow(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(MaterialTheme.spacing.medium),
  ) {
    choices.forEachIndexed { index, choice ->
      SegmentedButton(
        checked = selectedIndices.contains(index),
        onCheckedChange = { onClick(index) },
        shape = SegmentedButtonDefaults.itemShape(index = index, count = choices.size),
      ) {
        Text(text = choice)
      }
    }
  }
}
