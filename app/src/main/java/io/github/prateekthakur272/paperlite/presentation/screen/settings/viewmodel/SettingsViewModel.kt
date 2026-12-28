package io.github.prateekthakur272.paperlite.presentation.screen.settings.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.paperlite.data.preferences.AppPreferences
import io.github.prateekthakur272.paperlite.data.preferences.ThemeMode
import io.github.prateekthakur272.paperlite.data.preferences.UserSettings
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appPreferences: AppPreferences
) : ViewModel() {

    val settings: StateFlow<UserSettings> = appPreferences.settings

    fun setThemeMode(mode: ThemeMode) = appPreferences.setThemeMode(mode)
    fun setDefaultFontSize(sizeSp: Float) = appPreferences.setDefaultFontSize(sizeSp)
    fun setDefaultGridView(grid: Boolean) = appPreferences.setDefaultGridView(grid)
    fun setUrlPreviewsEnabled(enabled: Boolean) = appPreferences.setUrlPreviewsEnabled(enabled)
}
