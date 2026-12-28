package io.github.prateekthakur272.paperlite.data.preferences

import android.app.Application
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultFontSizeSp: Float = 15f,
    val defaultGridView: Boolean = true,
    val urlPreviewsEnabled: Boolean = true
)

@Singleton
class AppPreferences @Inject constructor(
    context: Application
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun load(): UserSettings {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
        return UserSettings(
            themeMode = themeMode,
            defaultFontSizeSp = prefs.getFloat(KEY_FONT_SIZE, 15f),
            defaultGridView = prefs.getBoolean(KEY_GRID_VIEW, true),
            urlPreviewsEnabled = prefs.getBoolean(KEY_URL_PREVIEWS, true)
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.update { it.copy(themeMode = mode) }
    }

    fun setDefaultFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(12f, 22f)
        prefs.edit().putFloat(KEY_FONT_SIZE, clamped).apply()
        _settings.update { it.copy(defaultFontSizeSp = clamped) }
    }

    fun setDefaultGridView(grid: Boolean) {
        prefs.edit().putBoolean(KEY_GRID_VIEW, grid).apply()
        _settings.update { it.copy(defaultGridView = grid) }
    }

    fun setUrlPreviewsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_URL_PREVIEWS, enabled).apply()
        _settings.update { it.copy(urlPreviewsEnabled = enabled) }
    }

    companion object {
        private const val PREFS_NAME = "paperlite_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FONT_SIZE = "default_font_size"
        private const val KEY_GRID_VIEW = "default_grid_view"
        private const val KEY_URL_PREVIEWS = "url_previews_enabled"
    }
}
