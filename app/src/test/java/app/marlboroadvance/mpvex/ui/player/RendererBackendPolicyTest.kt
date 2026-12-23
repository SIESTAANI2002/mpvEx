package app.marlboroadvance.mpvex.ui.player

import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.PlayerButton
import app.marlboroadvance.mpvex.preferences.PlayerPreferences
import app.marlboroadvance.mpvex.preferences.SeekbarStyle
import app.marlboroadvance.mpvex.preferences.allPlayerButtons
import app.marlboroadvance.mpvex.preferences.preference.Preference
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.ui.player.controls.components.PlayerButtonColorPresets
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.resolvePanelContentAlignment
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.resolvePanelDragBounds
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.resolvePanelMaxHeightFraction
import app.marlboroadvance.mpvex.ui.player.controls.components.resolveFloatingQuickDockTopMarginDp
import app.marlboroadvance.mpvex.ui.player.controls.components.resolvePlayerButtonStyle
import app.marlboroadvance.mpvex.ui.player.controls.components.resolvePortraitPopupTopMarginDp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RendererBackendPolicyTest {
  @Test
  fun `default startup avoids forced gpu-next or vulkan when toggles are off`() {
    val backend = selectRendererBackend(gpuNextEnabled = false, vulkanEnabled = false, vulkanSupported = true)

    assertEquals(RendererBackend("gpu", "opengl", "android"), backend)
  }

  @Test
  fun `gpu-next with Vulkan is selected when both enabled and supported`() {
    val backend = selectRendererBackend(gpuNextEnabled = true, vulkanEnabled = true, vulkanSupported = true)

    assertEquals(RendererBackend("gpu-next", "vulkan", "androidvk"), backend)
  }

  @Test
  fun `user Vulkan preference remains effective with standard gpu vo`() {
    val backend = selectRendererBackend(gpuNextEnabled = false, vulkanEnabled = true, vulkanSupported = true)

    assertEquals(RendererBackend("gpu", "vulkan", "androidvk"), backend)
  }

  @Test
  fun `hardware plus keeps gpu-next setting but forces Android OpenGL`() {
    val backend =
      selectRendererBackend(
        gpuNextEnabled = true,
        vulkanEnabled = true,
        vulkanSupported = true,
        hardwarePlusMode = true,
      )

    assertEquals(RendererBackend("gpu-next", "opengl", "android"), backend)
  }

  @Test
  fun `forceOpenGl override always selects Android OpenGL even when Vulkan is enabled`() {
    val backend =
      selectRendererBackend(
        gpuNextEnabled = true,
        vulkanEnabled = true,
        vulkanSupported = true,
        hardwarePlusMode = false,
        forceOpenGl = true,
      )

    assertEquals(RendererBackend("gpu-next", "opengl", "android"), backend)
  }

  @Test
  fun `safeVulkanCompatOptions enforces conservative Vulkan 1_1 FIFO defaults`() {
    val opts = safeVulkanCompatOptions().toMap()
    assertEquals("no", opts["vulkan-async-transfer"])
    assertEquals("no", opts["vulkan-async-compute"])
    assertEquals("1", opts["vulkan-queue-count"])
    assertEquals("fifo", opts["vulkan-swap-mode"])
  }

  @Test
  fun `isFatalVulkanLogError detects real libmpv Vulkan failures and ignores noise`() {
    assertTrue(isFatalVulkanLogError("vo/gpu-next/vulkan", 20, "Failed (re)creating swapchain!"))
    assertTrue(isFatalVulkanLogError("vo/gpu/androidvk", 10, "Failed creating Android surface"))
    assertTrue(isFatalVulkanLogError("vo/gpu-next", 20, "Failed initializing vulkan device"))
    assertTrue(isFatalVulkanLogError("vo/gpu-next", 30, "VK_ERROR_INCOMPATIBLE_DRIVER"))
    assertTrue(isFatalVulkanLogError("vo/gpu-next", 20, "Failed resizing swapchain: unknown size?"))
    assertTrue(isFatalVulkanLogError("vo/gpu-next", 20, "Failed picking any valid, renderable surface format!"))

    // Non-fatal / verbose / unrelated logs must not trigger fallback
    assertFalse(isFatalVulkanLogError("vo/gpu-next/vulkan", 40, "Failed (re)creating swapchain!"))
    assertFalse(isFatalVulkanLogError("vo/gpu-next/vulkan", 60, "VK_ERROR_OUT_OF_DATE_KHR"))
    assertFalse(isFatalVulkanLogError("ao/opensles", 20, "Audio buffer underrun"))
  }

  @Test
  fun `evaluateVulkanHealthCheck distinguishes wait, healthy, and fallback states`() {
    assertEquals(
      VulkanHealthAction.HEALTHY,
      evaluateVulkanHealthCheck(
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
    assertEquals(
      VulkanHealthAction.FALLBACK,
      evaluateVulkanHealthCheck(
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
    assertEquals(
      VulkanHealthAction.FALLBACK,
      evaluateVulkanHealthCheck(
        vulkanActive = true,
        fileLoaded = true,
        hasVideoTrack = true,
        isPaused = true,
        voConfigured = false,
        currentVo = "null",
        videoOutWidth = 0,
        videoOutHeight = 0,
        alreadyRecovered = false,
      ),
    )
    assertEquals(
      VulkanHealthAction.WAIT,
      evaluateVulkanHealthCheck(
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

  @Test
  fun `decoder override and stored priority map to mpv hwdec values`() {
    assertEquals("mediacodec-copy,no", initialHwdecValue(Decoder.HW, Decoder.priorityModes))
    assertEquals("mediacodec,mediacodec-copy,no", initialHwdecValue(Decoder.HWPlus, Decoder.priorityModes))
    assertEquals("mediacodec-copy", initialHwdecValue(Decoder.HW, Decoder.priorityModes, autoFallbackToSw = false))
    assertEquals("mediacodec", initialHwdecValue(Decoder.HWPlus, Decoder.priorityModes, autoFallbackToSw = false))
    assertEquals("mediacodec,mediacodec-copy,no", initialHwdecValue(null, Decoder.priorityModes))
    assertEquals("mediacodec,mediacodec-copy,no", initialHwdecValue(Decoder.Auto, Decoder.priorityModes))
    assertEquals("no", initialHwdecValue(Decoder.Auto, listOf(Decoder.SW, Decoder.HW, Decoder.HWPlus)))
    assertEquals("no", decoderPriorityHwdecValue(listOf(Decoder.SW, Decoder.HWPlus, Decoder.HW)))
  }

  @Test
  fun `active Vulkan avoids HW+ in Auto priority so hardware decoding keeps Vulkan`() {
    assertEquals(
      Decoder.HW,
      resolveEffectiveDecoder(Decoder.Auto, listOf(Decoder.HWPlus, Decoder.HW, Decoder.SW), vulkanActive = true),
    )
    assertEquals(
      "mediacodec-copy,no",
      initialHwdecValue(Decoder.Auto, listOf(Decoder.HWPlus, Decoder.HW, Decoder.SW), vulkanActive = true),
    )
  }

  @Test
  fun `resolveEffectiveDecoder follows saved priority for Auto`() {
    assertEquals(Decoder.HWPlus, resolveEffectiveDecoder(Decoder.Auto, listOf(Decoder.HWPlus, Decoder.HW, Decoder.SW)))
    assertEquals(Decoder.HW, resolveEffectiveDecoder(Decoder.Auto, listOf(Decoder.HW, Decoder.SW, Decoder.HWPlus)))
    assertEquals(Decoder.SW, resolveEffectiveDecoder(Decoder.Auto, listOf(Decoder.SW, Decoder.HW, Decoder.HWPlus)))
    assertEquals(Decoder.SW, resolveEffectiveDecoder(Decoder.SW, listOf(Decoder.HWPlus, Decoder.HW, Decoder.SW)))
  }

  @Test
  fun `player orientation defaults to Free`() {
    val prefs = PlayerPreferences(InMemoryPreferenceStore())
    assertEquals(PlayerOrientation.Free, prefs.orientation.get())
  }

  @Test
  fun `vulkan capabilities require Vulkan 1_2 API and OpenGL ES 3_0`() {
    assertEquals(0x00402000, VulkanCapabilities.REQUIRED_VULKAN_API_VERSION)
    assertTrue(VulkanCapabilities.hasRequiredVulkanSupport(openGlEsVersion = 0x00030002, hasVulkan12 = true))
    assertFalse(VulkanCapabilities.hasRequiredVulkanSupport(openGlEsVersion = 0x00030002, hasVulkan12 = false))
    assertFalse(VulkanCapabilities.hasRequiredVulkanSupport(openGlEsVersion = 0x00020000, hasVulkan12 = true))
  }

  @Test
  fun `appearance button style defaults and reset restore initial configuration`() {
    val prefs = AppearancePreferences(InMemoryPreferenceStore())
    assertEquals(PlayerButtonCustomMode.Default, prefs.playerButtonCustomMode.get())
    assertEquals(DefaultPlayerButtonStyle.GlassGlow, prefs.defaultPlayerButtonStyle.get())
    assertEquals(PlayerButtonStyleMode.Glass, prefs.playerButtonStyleMode.get())
    assertEquals(PlayerButtonShape.Pill, prefs.playerButtonShape.get())
    assertEquals(PlayerButtonIconStyle.Classic, prefs.playerButtonIconStyle.get())
    assertEquals(PlayerButtonIconSize.Balanced, prefs.playerButtonIconSize.get())
    assertEquals(app.marlboroadvance.mpvex.preferences.SeekbarStyle.Thick, prefs.seekbarStyle.get())
    assertEquals(VerticalSliderStyle.Classic, prefs.verticalSliderStyle.get())
    assertFalse(prefs.playerButtonNeonEnabled.get())
    assertEquals(0L, prefs.playerButtonNeonColor.get())
    assertTrue(prefs.playerButtonBorderEnabled.get())

    prefs.defaultPlayerButtonStyle.set(DefaultPlayerButtonStyle.Classic)
    assertEquals(DefaultPlayerButtonStyle.Classic, prefs.defaultPlayerButtonStyle.get())

    val cyberNeon =
      app.marlboroadvance.mpvex.ui.player.controls.components.PlayerButtonColorPresets.designerPresets.first {
        it.id == "cyber_neon"
      }
    app.marlboroadvance.mpvex.ui.player.controls.components.PlayerButtonColorPresets.applyPreset(prefs, cyberNeon)

    assertEquals(PlayerButtonCustomMode.Custom, prefs.playerButtonCustomMode.get())
    assertEquals(PlayerButtonStyleMode.Neon, prefs.playerButtonStyleMode.get())
    assertEquals(PlayerButtonShape.Squircle, prefs.playerButtonShape.get())
    assertEquals(PlayerButtonIconStyle.Expressive, prefs.playerButtonIconStyle.get())
    assertEquals(app.marlboroadvance.mpvex.preferences.SeekbarStyle.NeonGlow, prefs.seekbarStyle.get())
    assertEquals(VerticalSliderStyle.NeonGlow, prefs.verticalSliderStyle.get())
    assertTrue(prefs.playerButtonNeonEnabled.get())
    assertEquals(0xFF00E5FFL, prefs.playerButtonNeonColor.get())
    assertEquals(0.85f, prefs.playerButtonNeonIntensity.get())

    prefs.resetButtonStyle()

    assertFalse(prefs.hidePlayerButtonsBackground.get())
    assertEquals(PlayerButtonCustomMode.Default, prefs.playerButtonCustomMode.get())
    assertEquals(DefaultPlayerButtonStyle.GlassGlow, prefs.defaultPlayerButtonStyle.get())
    assertEquals(PlayerButtonStyleMode.Glass, prefs.playerButtonStyleMode.get())
    assertEquals(PlayerButtonShape.Pill, prefs.playerButtonShape.get())
    assertEquals(PlayerButtonIconStyle.Classic, prefs.playerButtonIconStyle.get())
    assertEquals(PlayerButtonIconSize.Balanced, prefs.playerButtonIconSize.get())
    assertEquals(app.marlboroadvance.mpvex.preferences.SeekbarStyle.Thick, prefs.seekbarStyle.get())
    assertEquals(VerticalSliderStyle.Classic, prefs.verticalSliderStyle.get())
    assertFalse(prefs.playerButtonNeonEnabled.get())
    assertEquals(0L, prefs.playerButtonNeonColor.get())
    assertEquals(0L, prefs.playerButtonFillColor.get())
    assertEquals(0L, prefs.playerButtonContentColor.get())
    assertTrue(prefs.playerButtonBorderEnabled.get())
  }

  @Test
  fun `unified accent color prioritizes neon and avoids dark ink on seekbar`() {
    val neonColor = androidx.compose.ui.graphics.Color(0xFF00E5FFL)
    val fallbackPrimary = androidx.compose.ui.graphics.Color(0xFF7C9EFFL)

    assertEquals(
      neonColor,
      app.marlboroadvance.mpvex.ui.player.controls.components.resolveUnifiedAccentColor(
        neonEnabled = true,
        neonColor = neonColor,
        contentColorArgb = 0xFF1A202CL,
        borderEnabled = true,
        borderColorArgb = 0xFF90CAF9L,
        fallbackPrimary = fallbackPrimary,
      ),
    )

    assertEquals(
      androidx.compose.ui.graphics.Color(0xFF90CAF9L),
      app.marlboroadvance.mpvex.ui.player.controls.components.resolveUnifiedAccentColor(
        neonEnabled = false,
        neonColor = neonColor,
        contentColorArgb = 0xFF1A202CL,
        borderEnabled = true,
        borderColorArgb = 0xFF90CAF9L,
        fallbackPrimary = fallbackPrimary,
      ),
    )

    assertEquals(
      androidx.compose.ui.graphics.Color(0xFFFFD54FL),
      app.marlboroadvance.mpvex.ui.player.controls.components.resolveUnifiedAccentColor(
        neonEnabled = false,
        neonColor = neonColor,
        contentColorArgb = 0xFFFFD54FL,
        borderEnabled = true,
        borderColorArgb = 0xFFFFC400L,
        fallbackPrimary = fallbackPrimary,
      ),
    )
  }

  @Test
  fun `aesthetic softness softens vibrant hue toward minimalist tone`() {
    val vibrant =
      app.marlboroadvance.mpvex.ui.player.controls.components.composeAestheticColor(
        hue = 210f,
        wheelSaturation = 0.9f,
        brightness = 0.85f,
        minimalistSoftness = 0f,
        warmth = 0f,
      )
    val minimalist =
      app.marlboroadvance.mpvex.ui.player.controls.components.composeAestheticColor(
        hue = 210f,
        wheelSaturation = 0.9f,
        brightness = 0.85f,
        minimalistSoftness = 0.85f,
        warmth = 0f,
      )

    val vibrantMaxDelta = maxOf(vibrant.red, vibrant.green, vibrant.blue) - minOf(vibrant.red, vibrant.green, vibrant.blue)
    val minimalistMaxDelta = maxOf(minimalist.red, minimalist.green, minimalist.blue) - minOf(minimalist.red, minimalist.green, minimalist.blue)
    assertTrue(minimalistMaxDelta < vibrantMaxDelta)
  }

  @Test
  fun `stealth minimal preset does not leak hidden background when switching back to default glass glow`() {
    val prefs = AppearancePreferences(InMemoryPreferenceStore())
    val stealth = PlayerButtonColorPresets.designerPresets.first { it.id == "stealth_minimal" }

    PlayerButtonColorPresets.applyPreset(prefs, stealth)
    assertEquals(PlayerButtonCustomMode.Custom, prefs.playerButtonCustomMode.get())
    assertEquals(PlayerButtonStyleMode.Minimal, prefs.playerButtonStyleMode.get())
    assertFalse(prefs.hidePlayerButtonsBackground.get())

    val customResolved =
      resolvePlayerButtonStyle(
        customMode = prefs.playerButtonCustomMode.get(),
        defaultButtonStyle = prefs.defaultPlayerButtonStyle.get(),
        hideBackground = prefs.hidePlayerButtonsBackground.get(),
        styleMode = prefs.playerButtonStyleMode.get(),
        buttonShape = prefs.playerButtonShape.get(),
        iconStyle = prefs.playerButtonIconStyle.get(),
        iconSize = prefs.playerButtonIconSize.get(),
        neonEnabled = prefs.playerButtonNeonEnabled.get(),
        neonColorArgb = prefs.playerButtonNeonColor.get(),
        neonIntensity = prefs.playerButtonNeonIntensity.get(),
        fillColorArgb = prefs.playerButtonFillColor.get(),
        fillAlpha = prefs.playerButtonFillAlpha.get(),
        contentColorArgb = prefs.playerButtonContentColor.get(),
        borderEnabled = prefs.playerButtonBorderEnabled.get(),
        borderWidth = prefs.playerButtonBorderWidth.get(),
        borderColorArgb = prefs.playerButtonBorderColor.get(),
        seekbarStyle = prefs.seekbarStyle.get(),
        seekbarColorArgb = prefs.playerSeekbarColor.get(),
        sliderStyle = prefs.verticalSliderStyle.get(),
        isDark = true,
        primaryColor = Color(0xFF7C9EFF),
        tertiaryColor = Color(0xFFB388FF),
        errorColor = Color(0xFFFF6B6B),
        onSurfaceColor = Color.White,
        outlineVariantColor = Color.Gray,
        surfaceContainerColor = Color(0xFF1A1E28),
        surfaceContainerHighColor = Color(0xFF232834),
        surfaceContainerHighestColor = Color(0xFF2D3342),
        surfaceContainerLowColor = Color(0xFF12161E),
      )
    assertTrue(customResolved.isMinimal)

    prefs.playerButtonCustomMode.set(PlayerButtonCustomMode.Default)
    val defaultResolved =
      resolvePlayerButtonStyle(
        customMode = prefs.playerButtonCustomMode.get(),
        defaultButtonStyle = prefs.defaultPlayerButtonStyle.get(),
        hideBackground = prefs.hidePlayerButtonsBackground.get(),
        styleMode = prefs.playerButtonStyleMode.get(),
        buttonShape = prefs.playerButtonShape.get(),
        iconStyle = prefs.playerButtonIconStyle.get(),
        iconSize = prefs.playerButtonIconSize.get(),
        neonEnabled = prefs.playerButtonNeonEnabled.get(),
        neonColorArgb = prefs.playerButtonNeonColor.get(),
        neonIntensity = prefs.playerButtonNeonIntensity.get(),
        fillColorArgb = prefs.playerButtonFillColor.get(),
        fillAlpha = prefs.playerButtonFillAlpha.get(),
        contentColorArgb = prefs.playerButtonContentColor.get(),
        borderEnabled = prefs.playerButtonBorderEnabled.get(),
        borderWidth = prefs.playerButtonBorderWidth.get(),
        borderColorArgb = prefs.playerButtonBorderColor.get(),
        seekbarStyle = prefs.seekbarStyle.get(),
        seekbarColorArgb = prefs.playerSeekbarColor.get(),
        sliderStyle = prefs.verticalSliderStyle.get(),
        isDark = true,
        primaryColor = Color(0xFF7C9EFF),
        tertiaryColor = Color(0xFFB388FF),
        errorColor = Color(0xFFFF6B6B),
        onSurfaceColor = Color.White,
        outlineVariantColor = Color.Gray,
        surfaceContainerColor = Color(0xFF1A1E28),
        surfaceContainerHighColor = Color(0xFF232834),
        surfaceContainerHighestColor = Color(0xFF2D3342),
        surfaceContainerLowColor = Color(0xFF12161E),
      )
    assertFalse(defaultResolved.isMinimal)
    assertTrue(defaultResolved.glassGlowEnabled)
    assertNotNull(defaultResolved.border)
  }

  @Test
  fun `custom seekbar color overrides both seekbar and vertical slider fill colors`() {
    val customSeekbar = 0xFFFF4081L
    val resolved =
      resolvePlayerButtonStyle(
        customMode = PlayerButtonCustomMode.Custom,
        defaultButtonStyle = DefaultPlayerButtonStyle.GlassGlow,
        hideBackground = false,
        styleMode = PlayerButtonStyleMode.Glass,
        buttonShape = PlayerButtonShape.Pill,
        iconStyle = PlayerButtonIconStyle.Classic,
        iconSize = PlayerButtonIconSize.Balanced,
        neonEnabled = false,
        neonColorArgb = 0L,
        neonIntensity = 0.65f,
        fillColorArgb = 0xFF10141CL,
        fillAlpha = 0.6f,
        contentColorArgb = 0xFFFFFFFFL,
        borderEnabled = true,
        borderWidth = 1f,
        borderColorArgb = 0xFF00E5FFL,
        seekbarStyle = SeekbarStyle.Thick,
        seekbarColorArgb = customSeekbar,
        sliderStyle = VerticalSliderStyle.Classic,
        isDark = true,
        primaryColor = Color(0xFF7C9EFF),
        tertiaryColor = Color(0xFFB388FF),
        errorColor = Color(0xFFFF6B6B),
        onSurfaceColor = Color.White,
        outlineVariantColor = Color.Gray,
        surfaceContainerColor = Color(0xFF1A1E28),
        surfaceContainerHighColor = Color(0xFF232834),
        surfaceContainerHighestColor = Color(0xFF2D3342),
        surfaceContainerLowColor = Color(0xFF12161E),
      )

    assertEquals(Color(customSeekbar), resolved.seekbarActiveColor)
    assertEquals(Color(customSeekbar), resolved.sliderFillColor)
  }

  @Test
  fun `portrait panels anchor to bottom center with symmetric drag bounds`() {
    assertEquals(Alignment.BottomCenter, resolvePanelContentAlignment(isPortrait = true))
    assertEquals(Alignment.CenterEnd, resolvePanelContentAlignment(isPortrait = false))
    assertEquals(0.48f, resolvePanelMaxHeightFraction(isPortrait = true), 0.001f)
    assertEquals(1f, resolvePanelMaxHeightFraction(isPortrait = false), 0.001f)

    val portraitBounds = resolvePanelDragBounds(freeSpacePx = 200f, isPortrait = true)
    assertEquals(-100f, portraitBounds.start, 0.001f)
    assertEquals(100f, portraitBounds.endInclusive, 0.001f)

    val landscapeBounds = resolvePanelDragBounds(freeSpacePx = 200f, isPortrait = false)
    assertEquals(-200f, landscapeBounds.start, 0.001f)
    assertEquals(0f, landscapeBounds.endInclusive, 0.001f)
  }

  @Test
  fun `portrait floating dock anchors directly below measured status pill`() {
    val topMargin =
      resolveFloatingQuickDockTopMarginDp(
        measuredPillBottomDp = 122f,
        measuredAnchorBottomDp = 88f,
        statusBarTopDp = 24f,
        gapBelowPillDp = 8f,
      )
    assertEquals(130f, topMargin.value, 0.001f)
  }

  @Test
  fun `portrait popup clears status pill when controls shown and clears status bar when hidden`() {
    val shownTop =
      resolvePortraitPopupTopMarginDp(
        measuredPillBottomDp = 122f,
        measuredAnchorBottomDp = 88f,
        statusBarTopDp = 24f,
        controlsShown = true,
        gapBelowPillDp = 8f,
      )
    assertEquals(130f, shownTop.value, 0.001f)

    val hiddenTop =
      resolvePortraitPopupTopMarginDp(
        measuredPillBottomDp = 122f,
        measuredAnchorBottomDp = 88f,
        statusBarTopDp = 24f,
        controlsShown = false,
        gapBelowPillDp = 8f,
      )
    assertEquals(72f, hiddenTop.value, 0.001f)
  }

  @Test
  fun `auto decoder lag tracker triggers SW switch only after 3 consecutive laggy samples`() {
    val tracker = AutoDecoderLagTracker(requiredConsecutiveSamples = 3)
    val baseSample =
      AutoLagSample(
        requestedDecoder = Decoder.Auto,
        activeDecoder = Decoder.HWPlus,
        autoFallbackEnabled = true,
        alreadyTriggered = false,
        isPaused = false,
        isPausedForCache = false,
        isSeeking = false,
        isPreparing = false,
        voConfigured = true,
        hwdecCurrent = "mediacodec",
        elapsedSinceSettleMs = 4_000L,
        containerFps = 24.0,
        estimatedVfFps = 10.0,
      )

    // Baseline sample establishes deltas
    assertFalse(tracker.onSample(baseSample, totalDroppedFrames = 0L, currentPlaybackTimeSec = 5.0, nowMs = 5_000L))
    // 1st & 2nd laggy ticks do not trigger yet
    assertFalse(tracker.onSample(baseSample, totalDroppedFrames = 6L, currentPlaybackTimeSec = 5.4, nowMs = 6_000L))
    assertFalse(tracker.onSample(baseSample, totalDroppedFrames = 12L, currentPlaybackTimeSec = 5.8, nowMs = 7_000L))
    // 3rd consecutive laggy tick triggers auto SW fallback
    assertTrue(tracker.onSample(baseSample, totalDroppedFrames = 18L, currentPlaybackTimeSec = 6.2, nowMs = 8_000L))
  }

  @Test
  fun `auto decoder lag tracker resets on healthy tick, seek, pause, settle grace, or SW mode`() {
    val tracker = AutoDecoderLagTracker(requiredConsecutiveSamples = 3)
    val lagSample =
      AutoLagSample(
        requestedDecoder = Decoder.Auto,
        activeDecoder = Decoder.HW,
        autoFallbackEnabled = true,
        alreadyTriggered = false,
        isPaused = false,
        isPausedForCache = false,
        isSeeking = false,
        isPreparing = false,
        voConfigured = true,
        hwdecCurrent = "mediacodec-copy",
        elapsedSinceSettleMs = 3_000L,
        containerFps = 24.0,
        estimatedVfFps = 11.0,
      )

    assertFalse(tracker.onSample(lagSample, totalDroppedFrames = 0L, currentPlaybackTimeSec = 5.0, nowMs = 5_000L))
    assertFalse(tracker.onSample(lagSample, totalDroppedFrames = 5L, currentPlaybackTimeSec = 5.5, nowMs = 6_000L))
    assertFalse(tracker.onSample(lagSample, totalDroppedFrames = 10L, currentPlaybackTimeSec = 6.0, nowMs = 7_000L))

    // Healthy tick resets consecutive lag counter
    val healthySample = lagSample.copy(estimatedVfFps = 23.9)
    assertFalse(tracker.onSample(healthySample, totalDroppedFrames = 10L, currentPlaybackTimeSec = 7.0, nowMs = 8_000L))
    assertFalse(tracker.onSample(lagSample, totalDroppedFrames = 15L, currentPlaybackTimeSec = 7.5, nowMs = 9_000L))

    // Seeking or pause resets tracker
    assertFalse(tracker.onSample(lagSample.copy(isSeeking = true), totalDroppedFrames = 20L, currentPlaybackTimeSec = 30.0, nowMs = 10_000L))
    assertFalse(tracker.onSample(lagSample.copy(isPaused = true), totalDroppedFrames = 20L, currentPlaybackTimeSec = 30.0, nowMs = 11_000L))

    // Settle grace period & already-SW / manual-HW samples never trigger
    assertFalse(isSeverePlaybackLagSample(lagSample.copy(droppedFramesDelta = 10L, elapsedSinceSettleMs = 1_500L)))
    assertFalse(isSeverePlaybackLagSample(lagSample.copy(droppedFramesDelta = 10L, requestedDecoder = Decoder.HWPlus)))
    assertFalse(isSeverePlaybackLagSample(lagSample.copy(droppedFramesDelta = 10L, activeDecoder = Decoder.SW)))
    assertFalse(isSeverePlaybackLagSample(lagSample.copy(droppedFramesDelta = 10L, hwdecCurrent = "no")))
  }

  @Test
  fun `portrait bottom layout matches 16-button order and excludes floating dock buttons`() {
    val prefs = AppearancePreferences(InMemoryPreferenceStore())
    val expectedPortraitButtons =
      listOf(
        PlayerButton.AUDIO_TRACK,
        PlayerButton.SUBTITLES,
        PlayerButton.SCREEN_ROTATION,
        PlayerButton.DECODER,
        PlayerButton.HDR_MODE,
        PlayerButton.PLAYBACK_SPEED,
        PlayerButton.ASPECT_RATIO,
        PlayerButton.BACKGROUND_PLAYBACK,
        PlayerButton.BOOKMARKS_CHAPTERS,
        PlayerButton.REPEAT_MODE,
        PlayerButton.SHUFFLE,
        PlayerButton.VIDEO_ZOOM,
        PlayerButton.FRAME_NAVIGATION,
        PlayerButton.PICTURE_IN_PICTURE,
        PlayerButton.LOCK_CONTROLS,
        PlayerButton.MORE_OPTIONS,
      )

    val parsedPortrait = prefs.parseButtons(prefs.portraitBottomControls.get(), mutableSetOf())
    assertEquals(expectedPortraitButtons, parsedPortrait)
    assertFalse(PlayerButton.VIDEO_FILTERS in allPlayerButtons)
    assertFalse(PlayerButton.THEME_CUSTOMIZER in allPlayerButtons)
    assertFalse("VIDEO_FILTERS" in prefs.topRightControls.get())
    assertFalse("THEME_CUSTOMIZER" in prefs.topRightControls.get())
  }

  @Test
  fun `floating quick dock migration strips duplicates and recovers stuck minimal default`() {
    val store = InMemoryPreferenceStore()
    store.getBoolean("hdr_control_layout_migrated", false).set(true)
    store.getBoolean("quick_buttons_layout_migrated", false).set(true)
    store.getString(
      "top_right_controls",
      "",
    ).set("CURRENT_CHAPTER,DECODER,HDR_MODE,VIDEO_FILTERS,THEME_CUSTOMIZER,AUDIO_TRACK,SUBTITLES,MORE_OPTIONS")
    store.getString(
      "portrait_bottom_controls",
      "",
    ).set("SCREEN_ROTATION,VIDEO_FILTERS,THEME_CUSTOMIZER,DECODER,AUDIO_TRACK,SUBTITLES,BOOKMARKS_CHAPTERS,PLAYBACK_SPEED,BACKGROUND_PLAYBACK,REPEAT_MODE,SHUFFLE,VIDEO_ZOOM,FRAME_NAVIGATION,ASPECT_RATIO,PICTURE_IN_PICTURE,LOCK_CONTROLS,MORE_OPTIONS")
    store.getBoolean("hide_player_buttons_background", false).set(true)
    store.getString("player_button_style_mode", PlayerButtonStyleMode.Glass.name).set(PlayerButtonStyleMode.Minimal.name)

    val migrated = AppearancePreferences(store)

    assertEquals(
      "CURRENT_CHAPTER,DECODER,HDR_MODE,AUDIO_TRACK,SUBTITLES,MORE_OPTIONS",
      migrated.topRightControls.get(),
    )
    assertEquals(
      AppearancePreferences.NEW_PORTRAIT_BOTTOM_CONTROLS_DEFAULT,
      migrated.portraitBottomControls.get(),
    )
    assertFalse(migrated.hidePlayerButtonsBackground.get())
  }

  private class InMemoryPreferenceStore : PreferenceStore {
    private val map = mutableMapOf<String, Any?>()

    override fun getString(
      key: String,
      defaultValue: String,
    ): Preference<String> = InMemoryPref(key, defaultValue)

    override fun getLong(
      key: String,
      defaultValue: Long,
    ): Preference<Long> = InMemoryPref(key, defaultValue)

    override fun getInt(
      key: String,
      defaultValue: Int,
    ): Preference<Int> = InMemoryPref(key, defaultValue)

    override fun getFloat(
      key: String,
      defaultValue: Float,
    ): Preference<Float> = InMemoryPref(key, defaultValue)

    override fun getBoolean(
      key: String,
      defaultValue: Boolean,
    ): Preference<Boolean> = InMemoryPref(key, defaultValue)

    override fun getStringSet(
      key: String,
      defaultValue: Set<String>,
    ): Preference<Set<String>> = InMemoryPref(key, defaultValue)

    override fun <T> getObject(
      key: String,
      defaultValue: T,
      serializer: (T) -> String,
      deserializer: (String) -> T,
    ): Preference<T> =
      object : Preference<T> {
        private val state = MutableStateFlow(get())

        override fun key(): String = key

        override fun get(): T {
          val raw = map[key] as? String ?: return defaultValue
          return deserializer(raw)
        }

        override fun set(value: T) {
          map[key] = serializer(value)
          state.value = value
        }

        override fun isSet(): Boolean = map.containsKey(key)

        override fun delete() {
          map.remove(key)
          state.value = defaultValue
        }

        override fun defaultValue(): T = defaultValue

        override fun changes(): Flow<T> = state

        override fun stateIn(scope: CoroutineScope): StateFlow<T> = state
      }

    override fun getAll(): Map<String, *> = map.toMap()

    private inner class InMemoryPref<T>(
      private val key: String,
      private val defaultValue: T,
    ) : Preference<T> {
      private val state = MutableStateFlow(defaultValue)

      override fun key(): String = key

      @Suppress("UNCHECKED_CAST")
      override fun get(): T = (map[key] as? T) ?: defaultValue

      override fun set(value: T) {
        map[key] = value
        state.value = value
      }

      override fun isSet(): Boolean = map.containsKey(key)

      override fun delete() {
        map.remove(key)
        state.value = defaultValue
      }

      override fun defaultValue(): T = defaultValue

      override fun changes(): Flow<T> = state

      override fun stateIn(scope: CoroutineScope): StateFlow<T> = state
    }
  }
}
