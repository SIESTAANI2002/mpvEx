package app.marlboroadvance.mpvex.preferences

import androidx.annotation.StringRes
import app.marlboroadvance.mpvex.R

enum class SeekbarStyle(
    @StringRes val titleRes: Int,
) {
    Standard(R.string.seekbar_style_standard),
    Wavy(R.string.seekbar_style_wavy),
    Thick(R.string.seekbar_style_thick),
    SleekPill(R.string.seekbar_style_sleek_pill),
    Segmented(R.string.seekbar_style_segmented),
    Minimal(R.string.seekbar_style_minimal),
    NeonGlow(R.string.seekbar_style_neon_glow),
}
