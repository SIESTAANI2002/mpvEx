package app.marlboroadvance.mpvex.ui.player

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

object VulkanCapabilities {
  internal const val REQUIRED_VULKAN_API_VERSION = 0x00402000 // Vulkan 1.2.0

  internal fun hasRequiredVulkanSupport(
    openGlEsVersion: Int,
    hasVulkan12: Boolean,
  ): Boolean = openGlEsVersion >= 0x00030000 && hasVulkan12

  fun isDeviceSupported(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false

    return runCatching {
      val packageManager = context.packageManager
      val openGlVersion =
        packageManager.systemAvailableFeatures
          .firstOrNull { it.name == null }
          ?.reqGlEsVersion ?: 0
      val hasVulkan12 =
        packageManager.hasSystemFeature(
          PackageManager.FEATURE_VULKAN_HARDWARE_VERSION,
          REQUIRED_VULKAN_API_VERSION,
        )
      hasRequiredVulkanSupport(
        openGlEsVersion = openGlVersion,
        hasVulkan12 = hasVulkan12,
      )
    }.getOrDefault(false)
  }
}
