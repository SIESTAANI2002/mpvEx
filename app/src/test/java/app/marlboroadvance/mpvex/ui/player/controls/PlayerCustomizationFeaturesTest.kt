package app.marlboroadvance.mpvex.ui.player.controls

import androidx.compose.ui.graphics.Color
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.PlayerButton
import app.marlboroadvance.mpvex.preferences.allPlayerButtons
import app.marlboroadvance.mpvex.preferences.preference.Preference
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.ui.player.Decoder
import app.marlboroadvance.mpvex.ui.player.FilterPreset
import app.marlboroadvance.mpvex.ui.player.HdrRenderStrategy
import app.marlboroadvance.mpvex.ui.player.OLED_HDR_BRIGHTNESS_OFFSET
import app.marlboroadvance.mpvex.ui.player.OLED_HDR_CONTRAST_OFFSET
import app.marlboroadvance.mpvex.ui.player.OLED_HDR_GAMMA_OFFSET
import app.marlboroadvance.mpvex.ui.player.OLED_HDR_SATURATION_OFFSET
import app.marlboroadvance.mpvex.ui.player.OLED_HDR_SHARPNESS_OFFSET
import app.marlboroadvance.mpvex.ui.player.PlayerOrientation
import app.marlboroadvance.mpvex.ui.player.PlayerRotationMode
import app.marlboroadvance.mpvex.ui.player.PlayerStatusOverlayPosition
import app.marlboroadvance.mpvex.ui.player.RendererBackend
import app.marlboroadvance.mpvex.ui.player.VideoHdrType
import app.marlboroadvance.mpvex.ui.player.computeEffectiveVideoFilters
import app.marlboroadvance.mpvex.ui.player.computeNextRotationCycle
import app.marlboroadvance.mpvex.ui.player.controls.components.boostSeekbarAccent
import app.marlboroadvance.mpvex.ui.player.controls.components.computeOverlayHorizontalPaddingDp
import app.marlboroadvance.mpvex.ui.player.controls.components.computeOverlayVerticalMarginDp
import app.marlboroadvance.mpvex.ui.player.controls.components.formatVideoTimeProgress
import app.marlboroadvance.mpvex.ui.player.controls.components.isUsingFixedControlsSlot
import app.marlboroadvance.mpvex.ui.player.controls.components.resolveFixedControlsEndPaddingDp
import app.marlboroadvance.mpvex.ui.player.controls.components.resolveFixedControlsTopMarginDp
import app.marlboroadvance.mpvex.ui.player.controls.components.resolveStatusOverlayBaseColor
import app.marlboroadvance.mpvex.ui.player.controls.components.resolveStatusOverlayTextAlpha
import app.marlboroadvance.mpvex.ui.player.controls.components.shouldShowStatusOverlay
import app.marlboroadvance.mpvex.ui.player.controls.components.shouldShowVideoTimeOverlay
import app.marlboroadvance.mpvex.ui.player.hardwarePlusHdrSettings
import app.marlboroadvance.mpvex.ui.player.initialHwdecValue
import app.marlboroadvance.mpvex.ui.player.linearHdrSettings
import app.marlboroadvance.mpvex.ui.player.optimalSwDecoderThreads
import app.marlboroadvance.mpvex.ui.player.requiresRendererRestart
import app.marlboroadvance.mpvex.ui.player.rotationModeForOrientationPreference
import app.marlboroadvance.mpvex.ui.player.selectAutoHdrStrategy
import app.marlboroadvance.mpvex.ui.player.shouldApplyYuv420pFilter
import app.marlboroadvance.mpvex.ui.player.shouldDispatchSeekPreview
import app.marlboroadvance.mpvex.ui.player.shouldTriggerVulkanFallbackToOpenGl
import app.marlboroadvance.mpvex.ui.player.smoothFramedropMode
import app.marlboroadvance.mpvex.ui.player.swSkipLoopFilterMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerCustomizationFeaturesTest {
  @Test
  fun `boostSeekbarAccent lifts muted dark primary colors for clear seekbar visibility`() {
    val mutedDarkBlue = Color(red = 0.16f, green = 0.22f, blue = 0.34f, alpha = 1f)
    val darkBoosted = boostSeekbarAccent(mutedDarkBlue, isDark = true)
    val lightBoosted = boostSeekbarAccent(mutedDarkBlue, isDark = false)

    val darkPeak = maxOf(darkBoosted.red, darkBoosted.green, darkBoosted.blue)
    val darkMin = minOf(darkBoosted.red, darkBoosted.green, darkBoosted.blue)
    val darkSat = (darkPeak - darkMin) / darkPeak

    val lightPeak = maxOf(lightBoosted.red, lightBoosted.green, lightBoosted.blue)

    assertTrue("Expected boosted dark value >= 0.87f, was $darkPeak", darkPeak >= 0.87f)
    assertTrue("Expected boosted saturation >= 0.73f, was $darkSat", darkSat >= 0.73f)
    assertTrue("Expected boosted light value >= 0.77f, was $lightPeak", lightPeak >= 0.77f)
  }

  @Test
  fun `boostSeekbarAccent keeps neutral grays achromatic while brightening them`() {
    val darkGray = Color(red = 0.25f, green = 0.25f, blue = 0.25f, alpha = 1f)
    val boosted = boostSeekbarAccent(darkGray, isDark = true)

    assertEquals(boosted.red, boosted.green, 0.001f)
    assertEquals(boosted.green, boosted.blue, 0.001f)
    assertTrue(boosted.red >= 0.90f)
  }

  @Test
  fun `rotationModeForOrientationPreference maps orientation settings accurately`() {
    assertEquals(PlayerRotationMode.Auto, rotationModeForOrientationPreference(PlayerOrientation.Free))
    assertEquals(PlayerRotationMode.Auto, rotationModeForOrientationPreference(PlayerOrientation.Video))
    assertEquals(PlayerRotationMode.Portrait, rotationModeForOrientationPreference(PlayerOrientation.Portrait))
    assertEquals(PlayerRotationMode.Portrait, rotationModeForOrientationPreference(PlayerOrientation.ReversePortrait))
    assertEquals(PlayerRotationMode.Portrait, rotationModeForOrientationPreference(PlayerOrientation.SensorPortrait))
    assertEquals(PlayerRotationMode.Landscape, rotationModeForOrientationPreference(PlayerOrientation.Landscape))
    assertEquals(PlayerRotationMode.Landscape, rotationModeForOrientationPreference(PlayerOrientation.ReverseLandscape))
    assertEquals(PlayerRotationMode.Landscape, rotationModeForOrientationPreference(PlayerOrientation.SensorLandscape))
  }

  @Test
  fun `computeNextRotationCycle cycles portrait, landscape, and auto starting from portrait`() {
    val (step1, anchor1) =
      computeNextRotationCycle(
        currentMode = PlayerRotationMode.Auto,
        isCurrentlyLandscape = false,
        anchorStartedInLandscape = null,
      )
    assertEquals(PlayerRotationMode.Landscape, step1)
    assertEquals(false, anchor1)

    val (step2, anchor2) =
      computeNextRotationCycle(
        currentMode = step1,
        isCurrentlyLandscape = true,
        anchorStartedInLandscape = anchor1,
      )
    assertEquals(PlayerRotationMode.Portrait, step2)
    assertEquals(false, anchor2)

    val (step3, anchor3) =
      computeNextRotationCycle(
        currentMode = step2,
        isCurrentlyLandscape = false,
        anchorStartedInLandscape = anchor2,
      )
    assertEquals(PlayerRotationMode.Auto, step3)
    assertNull(anchor3)
  }

  @Test
  fun `computeNextRotationCycle cycles portrait, landscape, and auto starting from landscape`() {
    val (step1, anchor1) =
      computeNextRotationCycle(
        currentMode = PlayerRotationMode.Auto,
        isCurrentlyLandscape = true,
        anchorStartedInLandscape = null,
      )
    assertEquals(PlayerRotationMode.Portrait, step1)
    assertEquals(true, anchor1)

    val (step2, anchor2) =
      computeNextRotationCycle(
        currentMode = step1,
        isCurrentlyLandscape = false,
        anchorStartedInLandscape = anchor1,
      )
    assertEquals(PlayerRotationMode.Landscape, step2)
    assertEquals(true, anchor2)

    val (step3, anchor3) =
      computeNextRotationCycle(
        currentMode = step2,
        isCurrentlyLandscape = true,
        anchorStartedInLandscape = anchor2,
      )
    assertEquals(PlayerRotationMode.Auto, step3)
    assertNull(anchor3)
  }

  @Test
  fun `shouldShowStatusOverlay keeps clock and battery visible when controls are shown and unlocked`() {
    assertTrue(
      shouldShowStatusOverlay(
        enabled = false,
        controlsShown = true,
        areControlsLocked = false,
      ),
    )
    assertFalse(
      shouldShowStatusOverlay(
        enabled = false,
        controlsShown = false,
        areControlsLocked = false,
      ),
    )
    assertFalse(
      shouldShowStatusOverlay(
        enabled = false,
        controlsShown = true,
        areControlsLocked = true,
      ),
    )
    assertTrue(
      shouldShowStatusOverlay(
        enabled = false,
        controlsShown = false,
        areControlsLocked = false,
        isPreviewing = true,
      ),
    )
    assertTrue(
      shouldShowStatusOverlay(
        enabled = true,
        controlsShown = false,
        areControlsLocked = false,
      ),
    )
    assertTrue(
      shouldShowStatusOverlay(
        enabled = true,
        controlsShown = true,
        areControlsLocked = true,
      ),
    )
  }

  @Test
  fun `shouldShowVideoTimeOverlay respects enabled flag and hides while controls are unlocked and visible`() {
    assertFalse(
      shouldShowVideoTimeOverlay(
        enabled = true,
        controlsShown = true,
        areControlsLocked = false,
        isPreviewing = false,
      ),
    )
    assertTrue(
      shouldShowVideoTimeOverlay(
        enabled = true,
        controlsShown = false,
        areControlsLocked = false,
        isPreviewing = false,
      ),
    )
    assertFalse(
      shouldShowVideoTimeOverlay(
        enabled = false,
        controlsShown = false,
        areControlsLocked = false,
        isPreviewing = false,
      ),
    )
    assertTrue(
      shouldShowVideoTimeOverlay(
        enabled = true,
        controlsShown = true,
        areControlsLocked = true,
        isPreviewing = false,
      ),
    )
    assertTrue(
      shouldShowVideoTimeOverlay(
        enabled = false,
        controlsShown = true,
        areControlsLocked = false,
        isPreviewing = true,
      ),
    )
  }

  @Test
  fun `isUsingFixedControlsSlot locks clock and battery to fixed slot only when controls are visible and unlocked`() {
    assertTrue(isUsingFixedControlsSlot(controlsShown = true, areControlsLocked = false, isPreviewing = false))
    assertFalse(isUsingFixedControlsSlot(controlsShown = false, areControlsLocked = false, isPreviewing = false))
    assertFalse(isUsingFixedControlsSlot(controlsShown = true, areControlsLocked = true, isPreviewing = false))
    assertFalse(isUsingFixedControlsSlot(controlsShown = true, areControlsLocked = false, isPreviewing = true))
  }

  @Test
  fun `formatVideoTimeProgress syncs with invertDuration remaining vs total toggle`() {
    assertEquals("05:00 / -15:00", formatVideoTimeProgress(300f, 1200f, invertDuration = true))
    assertEquals("05:00 / 20:00", formatVideoTimeProgress(300f, 1200f, invertDuration = false))
    assertEquals("05:00", formatVideoTimeProgress(300f, 0f, invertDuration = true))
  }

  @Test
  fun `overlay vertical and horizontal margin helpers clamp ranges accurately`() {
    assertEquals(16f, computeOverlayHorizontalPaddingDp(400f, 0f).value, 0.01f)
    assertEquals(96f, computeOverlayHorizontalPaddingDp(400f, 0.20f).value, 0.01f)
    assertEquals(156f, computeOverlayHorizontalPaddingDp(400f, 0.99f).value, 0.01f)

    assertEquals(4f, computeOverlayVerticalMarginDp(400f, 16f, -0.10f).value, 0.01f)
    assertEquals(216f, computeOverlayVerticalMarginDp(400f, 16f, 0.50f).value, 0.01f)
    assertEquals(216f, computeOverlayVerticalMarginDp(400f, 16f, 0.90f).value, 0.01f)
  }

  @Test
  fun `allPlayerButtons excludes static and floating dock buttons`() {
    assertFalse(PlayerButton.VIDEO_FILTERS in allPlayerButtons)
    assertFalse(PlayerButton.THEME_CUSTOMIZER in allPlayerButtons)
    assertFalse(PlayerButton.NONE in allPlayerButtons)
    assertFalse(PlayerButton.BACK_ARROW in allPlayerButtons)
    assertFalse(PlayerButton.VIDEO_TITLE in allPlayerButtons)
  }

  @Test
  fun `AppearancePreferences defaults exclude floating dock buttons and resetButtonStyle restores overlay settings`() {
    val prefs = AppearancePreferences(InMemoryPreferenceStore())
    assertFalse(prefs.topRightControls.get().contains("VIDEO_FILTERS"))
    assertFalse(prefs.topRightControls.get().contains("THEME_CUSTOMIZER"))
    assertFalse(prefs.portraitBottomControls.get().contains("VIDEO_FILTERS"))
    assertFalse(prefs.portraitBottomControls.get().contains("THEME_CUSTOMIZER"))
    assertEquals(AppearancePreferences.NEW_PORTRAIT_BOTTOM_CONTROLS_DEFAULT, prefs.portraitBottomControls.get())

    assertFalse(prefs.playerStatusOverlayEnabled.get())
    assertEquals(PlayerStatusOverlayPosition.Top, prefs.playerStatusOverlayPosition.get())
    assertEquals(0f, prefs.playerStatusOverlayHorizontalInset.get(), 0.001f)
    assertEquals(0f, prefs.playerStatusOverlayVerticalOffset.get(), 0.001f)
    assertEquals(1.0f, prefs.playerStatusOverlayTextAlpha.get(), 0.001f)
    assertEquals(0L, prefs.playerStatusOverlayTextColor.get())

    prefs.playerStatusOverlayEnabled.set(true)
    prefs.playerStatusOverlayPosition.set(PlayerStatusOverlayPosition.Bottom)
    prefs.playerStatusOverlayHorizontalInset.set(0.22f)
    prefs.playerStatusOverlayVerticalOffset.set(0.35f)
    prefs.playerStatusOverlayTextAlpha.set(0.45f)
    prefs.playerStatusOverlayTextColor.set(0xFFAAFF00L)
    prefs.playerSeekbarColor.set(0xFFFF4081L)

    prefs.resetButtonStyle()

    assertFalse(prefs.playerStatusOverlayEnabled.get())
    assertEquals(PlayerStatusOverlayPosition.Top, prefs.playerStatusOverlayPosition.get())
    assertEquals(0f, prefs.playerStatusOverlayHorizontalInset.get(), 0.001f)
    assertEquals(0f, prefs.playerStatusOverlayVerticalOffset.get(), 0.001f)
    assertEquals(1.0f, prefs.playerStatusOverlayTextAlpha.get(), 0.001f)
    assertEquals(0L, prefs.playerStatusOverlayTextColor.get())
    assertEquals(0L, prefs.playerSeekbarColor.get())
  }

  @Test
  fun `AppearancePreferences strips duplicate quick dock buttons while preserving custom bar order`() {
    val store = InMemoryPreferenceStore()
    store.getString("top_right_controls", "").set("DECODER,VIDEO_FILTERS,SUBTITLES,THEME_CUSTOMIZER,MORE_OPTIONS")
    store.getString("portrait_bottom_controls", "").set("SCREEN_ROTATION,VIDEO_FILTERS,AUDIO_TRACK,THEME_CUSTOMIZER")

    val prefs = AppearancePreferences(store)
    val topRight = prefs.topRightControls.get().split(',')
    val portrait = prefs.portraitBottomControls.get().split(',')

    assertFalse("VIDEO_FILTERS" in topRight)
    assertFalse("THEME_CUSTOMIZER" in topRight)
    assertEquals(listOf("DECODER", "HDR_MODE", "SUBTITLES", "MORE_OPTIONS"), topRight)
    assertFalse("VIDEO_FILTERS" in portrait)
    assertFalse("THEME_CUSTOMIZER" in portrait)
    assertEquals(listOf("SCREEN_ROTATION", "AUDIO_TRACK"), portrait)
  }

  @Test
  fun `initialHwdecValue builds MX-style fallback chains and respects strict toggle`() {
    val priority = listOf(Decoder.HWPlus, Decoder.HW, Decoder.SW)
    assertEquals(
      "mediacodec,mediacodec-copy,no",
      initialHwdecValue(Decoder.HWPlus, priority, vulkanActive = false, autoFallbackToSw = true),
    )
    assertEquals(
      "mediacodec",
      initialHwdecValue(Decoder.HWPlus, priority, vulkanActive = false, autoFallbackToSw = false),
    )
    assertEquals(
      "mediacodec-copy,no",
      initialHwdecValue(Decoder.HW, priority, vulkanActive = false, autoFallbackToSw = true),
    )
    assertEquals(
      "mediacodec-copy",
      initialHwdecValue(Decoder.HW, priority, vulkanActive = false, autoFallbackToSw = false),
    )
    assertEquals(
      "no",
      initialHwdecValue(Decoder.SW, priority, vulkanActive = false, autoFallbackToSw = true),
    )
    assertEquals(
      "mediacodec-copy,no",
      initialHwdecValue(Decoder.HWPlus, priority, vulkanActive = true, autoFallbackToSw = true),
    )
  }

  @Test
  fun `requiresRendererRestart avoids unnecessary activity recreation on shared OpenGL backend`() {
    val gl = RendererBackend("gpu-next", "opengl", "android")
    val vk = RendererBackend("gpu-next", "vulkan", "androidvk")
    val glLegacy = RendererBackend("gpu", "opengl", "android")

    assertFalse(requiresRendererRestart(gl, gl))
    assertTrue(requiresRendererRestart(gl, vk))
    assertTrue(requiresRendererRestart(vk, gl))
    assertTrue(requiresRendererRestart(gl, glLegacy))
  }

  @Test
  fun `selectAutoHdrStrategy picks real HDR path per source, Vulkan, and HW+ state`() {
    assertEquals(
      HdrRenderStrategy.Standard,
      selectAutoHdrStrategy(
        sourceType = VideoHdrType.SDR,
        boostSdrToHdr = false,
        vulkanSupported = true,
        vulkanActive = true,
        hardwarePlusActive = false,
      ),
    )
    assertEquals(
      HdrRenderStrategy.LinearVulkan,
      selectAutoHdrStrategy(
        sourceType = VideoHdrType.PQ,
        boostSdrToHdr = false,
        vulkanSupported = true,
        vulkanActive = true,
        hardwarePlusActive = false,
      ),
    )
    assertEquals(
      HdrRenderStrategy.HardwarePlusColorspaceHint,
      selectAutoHdrStrategy(
        sourceType = VideoHdrType.SDR,
        boostSdrToHdr = true,
        vulkanSupported = true,
        vulkanActive = false,
        hardwarePlusActive = true,
      ),
    )
    assertEquals(
      HdrRenderStrategy.HardwarePlusColorspaceHint,
      selectAutoHdrStrategy(
        sourceType = VideoHdrType.HLG,
        boostSdrToHdr = false,
        vulkanSupported = false,
        vulkanActive = false,
        hardwarePlusActive = false,
      ),
    )
  }

  @Test
  fun `shouldDispatchSeekPreview suppresses duplicate seconds and enforces throttle window`() {
    assertFalse(shouldDispatchSeekPreview(nowMs = 100L, lastDispatchMs = 0L, targetSec = 10, lastTargetSec = 10))
    assertFalse(shouldDispatchSeekPreview(nowMs = 40L, lastDispatchMs = 0L, targetSec = 11, lastTargetSec = 10))
    assertTrue(shouldDispatchSeekPreview(nowMs = 60L, lastDispatchMs = 0L, targetSec = 11, lastTargetSec = 10))
    assertTrue(shouldDispatchSeekPreview(nowMs = 200L, lastDispatchMs = 100L, targetSec = 15, lastTargetSec = 14))
  }

  @Test
  fun `fixed controls slot locks overlay opacity to 100 percent, color to white, and anchors beneath top bar`() {
    assertEquals(1.0f, resolveStatusOverlayTextAlpha(useFixedSlot = true, configuredTextAlpha = 0.25f), 0.001f)
    assertEquals(0.25f, resolveStatusOverlayTextAlpha(useFixedSlot = false, configuredTextAlpha = 0.25f), 0.001f)
    assertEquals(0.10f, resolveStatusOverlayTextAlpha(useFixedSlot = false, configuredTextAlpha = 0.01f), 0.001f)

    assertEquals(Color.White, resolveStatusOverlayBaseColor(useFixedSlot = true, configuredTextColorArgb = 0xFF00FF00L))
    assertEquals(Color(0xFF00FF00L), resolveStatusOverlayBaseColor(useFixedSlot = false, configuredTextColorArgb = 0xFF00FF00L))
    assertEquals(Color.White, resolveStatusOverlayBaseColor(useFixedSlot = false, configuredTextColorArgb = 0L))

    assertEquals(114f, resolveFixedControlsTopMarginDp(measuredAnchorBottomDp = 108f, statusBarTopDp = 0f, isPortrait = true).value, 0.01f)
    assertEquals(144f, resolveFixedControlsTopMarginDp(measuredAnchorBottomDp = null, statusBarTopDp = 36f, isPortrait = true).value, 0.01f)
    assertEquals(68f, resolveFixedControlsTopMarginDp(measuredAnchorBottomDp = null, statusBarTopDp = 0f, isPortrait = false).value, 0.01f)
  }

  @Test
  fun `computeEffectiveVideoFilters layers reversible OLED HDR-look offsets and avoids raw PQ on SDR`() {
    val normal = computeEffectiveVideoFilters(5, 10, -5, 2, 3, 1, sdrHdrLookActive = false)
    assertEquals(5, normal.brightness)
    assertEquals(10, normal.saturation)
    assertEquals(-5, normal.contrast)
    assertEquals(2, normal.gamma)
    assertEquals(3, normal.hue)
    assertEquals(1.0, normal.sharpness, 0.001)

    val hdrLook = computeEffectiveVideoFilters(5, 10, -5, 2, 3, 1, sdrHdrLookActive = true)
    assertEquals(5 + OLED_HDR_BRIGHTNESS_OFFSET, hdrLook.brightness)
    assertEquals(10 + OLED_HDR_SATURATION_OFFSET, hdrLook.saturation)
    assertEquals(-5 + OLED_HDR_CONTRAST_OFFSET, hdrLook.contrast)
    assertEquals(2 + OLED_HDR_GAMMA_OFFSET, hdrLook.gamma)
    assertEquals(3, hdrLook.hue)
    assertEquals(1.0 + OLED_HDR_SHARPNESS_OFFSET, hdrLook.sharpness, 0.001)

    val clamped = computeEffectiveVideoFilters(99, 95, 95, -99, 0, 5, sdrHdrLookActive = true)
    assertEquals(100, clamped.brightness)
    assertEquals(100, clamped.saturation)
    assertEquals(100, clamped.contrast)
    assertEquals(-100, clamped.gamma)
    assertEquals(5.0, clamped.sharpness, 0.001)

    val sdrHwPlus = hardwarePlusHdrSettings(VideoHdrType.SDR, boostSdrToHdr = true).toMap()
    assertEquals("no", sdrHwPlus["target-colorspace-hint"])
    assertEquals("auto", sdrHwPlus["target-prim"])
    assertEquals("auto", sdrHwPlus["target-trc"])
    assertEquals("no", sdrHwPlus["inverse-tone-mapping"])

    val sdrLinear = linearHdrSettings(pipelineReady = true, boostSdrToHdr = true).toMap()
    assertEquals("auto", sdrLinear["target-prim"])
    assertEquals("auto", sdrLinear["target-trc"])
    assertEquals("no", sdrLinear["inverse-tone-mapping"])

    val realHdr = hardwarePlusHdrSettings(VideoHdrType.PQ, boostSdrToHdr = false).toMap()
    assertEquals("yes", realHdr["target-colorspace-hint"])
    assertEquals("pq", realHdr["target-trc"])
  }

  @Test
  fun `FilterPreset places unique Anime presets first right after None`() {
    val entries = FilterPreset.entries
    assertEquals(FilterPreset.NONE, entries[0])
    assertEquals(
      listOf(
        FilterPreset.ANIME_VIVID,
        FilterPreset.ANIME_CRISP,
        FilterPreset.GHIBLI_STYLE,
        FilterPreset.ANIME_OLED,
        FilterPreset.ANIME_NIGHT,
      ),
      entries.subList(1, 6),
    )
    assertEquals(entries.size, entries.map { it.displayName }.distinct().size)
    assertEquals(1, entries.count { it == FilterPreset.GHIBLI_STYLE })
  }

  @Test
  fun `fixed controls overlay end padding aligns flush with Spacing large plus navigation inset`() {
    assertEquals(24f, resolveFixedControlsEndPaddingDp(0f).value, 0.01f)
    assertEquals(42f, resolveFixedControlsEndPaddingDp(18f).value, 0.01f)
  }

  @Test
  fun `SW multi-core tuning, yuv420p safety, and Vulkan watchdog policies behave accurately`() {
    assertEquals(2, optimalSwDecoderThreads(1))
    assertEquals(8, optimalSwDecoderThreads(8))
    assertEquals(8, optimalSwDecoderThreads(16))

    assertFalse(shouldApplyYuv420pFilter(useYuv420pPref = true, activeDecoder = Decoder.HW, vulkanActive = true))
    assertFalse(shouldApplyYuv420pFilter(useYuv420pPref = true, activeDecoder = Decoder.SW, vulkanActive = false))
    assertTrue(shouldApplyYuv420pFilter(useYuv420pPref = true, activeDecoder = Decoder.HW, vulkanActive = false))

    assertEquals("decoder+vo", smoothFramedropMode(Decoder.SW))
    assertEquals("vo", smoothFramedropMode(Decoder.HWPlus))
    assertEquals("nonref", swSkipLoopFilterMode(Decoder.SW))
    assertEquals("default", swSkipLoopFilterMode(Decoder.HW))

    assertTrue(
      shouldTriggerVulkanFallbackToOpenGl(
        vulkanActive = true,
        fileLoaded = true,
        hasVideoTrack = true,
        isPaused = false,
        voConfigured = false,
        currentVo = "gpu-next",
        videoOutWidth = 0,
        videoOutHeight = 0,
        alreadyRecovered = false,
      ),
    )
    assertFalse(
      shouldTriggerVulkanFallbackToOpenGl(
        vulkanActive = true,
        fileLoaded = true,
        hasVideoTrack = true,
        isPaused = false,
        voConfigured = true,
        currentVo = "gpu-next",
        videoOutWidth = 1920,
        videoOutHeight = 1080,
        alreadyRecovered = false,
      ),
    )
    assertFalse(
      shouldTriggerVulkanFallbackToOpenGl(
        vulkanActive = true,
        fileLoaded = true,
        hasVideoTrack = true,
        isPaused = true,
        voConfigured = false,
        currentVo = "gpu-next",
        videoOutWidth = 0,
        videoOutHeight = 0,
        alreadyRecovered = false,
      ),
    )
  }
}

private class InMemoryPreferenceStore : PreferenceStore {
  private val values = mutableMapOf<String, Any?>()

  override fun getString(key: String, defaultValue: String): Preference<String> =
    InMemoryPreference(key, defaultValue, values)

  override fun getLong(key: String, defaultValue: Long): Preference<Long> =
    InMemoryPreference(key, defaultValue, values)

  override fun getInt(key: String, defaultValue: Int): Preference<Int> =
    InMemoryPreference(key, defaultValue, values)

  override fun getFloat(key: String, defaultValue: Float): Preference<Float> =
    InMemoryPreference(key, defaultValue, values)

  override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> =
    InMemoryPreference(key, defaultValue, values)

  override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> =
    InMemoryPreference(key, defaultValue, values)

  override fun <T> getObject(
    key: String,
    defaultValue: T,
    serializer: (T) -> String,
    deserializer: (String) -> T,
  ): Preference<T> =
    object : Preference<T> {
      private val flow = MutableStateFlow(get())

      override fun key(): String = key

      override fun get(): T {
        val raw = values[key] as? String ?: return defaultValue
        return deserializer(raw)
      }

      override fun set(value: T) {
        values[key] = serializer(value)
        flow.value = value
      }

      override fun isSet(): Boolean = values.containsKey(key)

      override fun delete() {
        values.remove(key)
        flow.value = defaultValue
      }

      override fun defaultValue(): T = defaultValue

      override fun changes(): Flow<T> = flow

      override fun stateIn(scope: CoroutineScope): StateFlow<T> =
        flow.stateIn(scope, SharingStarted.Eagerly, get())
    }

  override fun getAll(): Map<String, *> = values.toMap()
}

private class InMemoryPreference<T>(
  private val prefKey: String,
  private val default: T,
  private val store: MutableMap<String, Any?>,
) : Preference<T> {
  private val flow = MutableStateFlow(get())

  override fun key(): String = prefKey

  @Suppress("UNCHECKED_CAST")
  override fun get(): T = (store[prefKey] as? T) ?: default

  override fun set(value: T) {
    store[prefKey] = value
    flow.value = value
  }

  override fun isSet(): Boolean = store.containsKey(prefKey)

  override fun delete() {
    store.remove(prefKey)
    flow.value = default
  }

  override fun defaultValue(): T = default

  override fun changes(): Flow<T> = flow

  override fun stateIn(scope: CoroutineScope): StateFlow<T> =
    flow.stateIn(scope, SharingStarted.Eagerly, get())
}
