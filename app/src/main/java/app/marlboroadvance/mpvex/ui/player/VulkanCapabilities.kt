package app.marlboroadvance.mpvex.ui.player

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

object VulkanCapabilities {
  fun isDeviceSupported(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false

    return runCatching {
      val packageManager = context.packageManager
      val openGlVersion =
        packageManager.systemAvailableFeatures
          .firstOrNull { it.name == null }
          ?.reqGlEsVersion ?: 0
      val hasVulkan =
        packageManager.hasSystemFeature(
          PackageManager.FEATURE_VULKAN_HARDWARE_VERSION,
          0x00401000,
        ) ||
          packageManager.hasSystemFeature(
            PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL,
            1,
          )
      openGlVersion >= 0x00030000 && hasVulkan
    }.getOrDefault(false)
  }
}
