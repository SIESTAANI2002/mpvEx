package app.marlboroadvance.mpvex.preferences

import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySortOption
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.preferences.preference.getEnum

class SmartLibraryPreferences(
  preferenceStore: PreferenceStore,
) {
  val layoutMode = preferenceStore.getEnum("smart_library_layout_mode", MediaLayoutMode.GRID)
  val sortOption = preferenceStore.getEnum("smart_library_sort_option", SmartLibrarySortOption.RECENTLY_ADDED)
}
