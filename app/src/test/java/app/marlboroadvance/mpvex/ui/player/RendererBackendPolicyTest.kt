package app.marlboroadvance.mpvex.ui.player

import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.PlayerPreferences
import app.marlboroadvance.mpvex.preferences.preference.Preference
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
  fun `decoder override and stored priority map to mpv hwdec values`() {
    assertEquals("mediacodec-copy", initialHwdecValue(Decoder.HW, Decoder.priorityModes))
    assertEquals("mediacodec", initialHwdecValue(Decoder.HWPlus, Decoder.priorityModes))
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
  fun `appearance button style defaults and reset restore initial configuration`() {
    val prefs = AppearancePreferences(InMemoryPreferenceStore())
    assertEquals(PlayerButtonCustomMode.Default, prefs.playerButtonCustomMode.get())
    assertEquals(PlayerButtonStyleMode.Glass, prefs.playerButtonStyleMode.get())
    assertEquals(PlayerButtonShape.Pill, prefs.playerButtonShape.get())
    assertEquals(PlayerButtonIconStyle.Rounded, prefs.playerButtonIconStyle.get())
    assertEquals(PlayerButtonIconSize.Balanced, prefs.playerButtonIconSize.get())
    assertFalse(prefs.playerButtonNeonEnabled.get())
    assertEquals(0L, prefs.playerButtonNeonColor.get())
    assertTrue(prefs.playerButtonBorderEnabled.get())

    val cyberNeon =
      app.marlboroadvance.mpvex.ui.player.controls.components.PlayerButtonColorPresets.designerPresets.first {
        it.id == "cyber_neon"
      }
    app.marlboroadvance.mpvex.ui.player.controls.components.PlayerButtonColorPresets.applyPreset(prefs, cyberNeon)

    assertEquals(PlayerButtonCustomMode.Custom, prefs.playerButtonCustomMode.get())
    assertEquals(PlayerButtonStyleMode.Neon, prefs.playerButtonStyleMode.get())
    assertEquals(PlayerButtonShape.Squircle, prefs.playerButtonShape.get())
    assertEquals(PlayerButtonIconStyle.Outlined, prefs.playerButtonIconStyle.get())
    assertTrue(prefs.playerButtonNeonEnabled.get())
    assertEquals(0xFF00E5FFL, prefs.playerButtonNeonColor.get())
    assertEquals(0.85f, prefs.playerButtonNeonIntensity.get())

    prefs.resetButtonStyle()

    assertFalse(prefs.hidePlayerButtonsBackground.get())
    assertEquals(PlayerButtonCustomMode.Default, prefs.playerButtonCustomMode.get())
    assertEquals(PlayerButtonStyleMode.Glass, prefs.playerButtonStyleMode.get())
    assertEquals(PlayerButtonShape.Pill, prefs.playerButtonShape.get())
    assertEquals(PlayerButtonIconStyle.Rounded, prefs.playerButtonIconStyle.get())
    assertEquals(PlayerButtonIconSize.Balanced, prefs.playerButtonIconSize.get())
    assertFalse(prefs.playerButtonNeonEnabled.get())
    assertEquals(0L, prefs.playerButtonNeonColor.get())
    assertEquals(0L, prefs.playerButtonFillColor.get())
    assertEquals(0L, prefs.playerButtonContentColor.get())
    assertTrue(prefs.playerButtonBorderEnabled.get())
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
    ): Preference<T> = InMemoryPref(key, defaultValue)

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
