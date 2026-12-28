package io.github.prateekthakur272.paperlite.presentation.screen.settings.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.paperlite.data.backup.NoteTransferManager
import io.github.prateekthakur272.paperlite.data.preferences.AppPreferences
import io.github.prateekthakur272.paperlite.data.preferences.ThemeMode
import io.github.prateekthakur272.paperlite.data.preferences.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val appPreferences: AppPreferences,
    private val noteTransferManager: NoteTransferManager
) : ViewModel() {

    val settings: StateFlow<UserSettings> = appPreferences.settings

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setThemeMode(mode: ThemeMode) = appPreferences.setThemeMode(mode)
    fun setDefaultFontSize(sizeSp: Float) = appPreferences.setDefaultFontSize(sizeSp)
    fun setDefaultGridView(grid: Boolean) = appPreferences.setDefaultGridView(grid)
    fun setUrlPreviewsEnabled(enabled: Boolean) = appPreferences.setUrlPreviewsEnabled(enabled)

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _statusMessage.value = "Exporting backup…"
            val result = noteTransferManager.exportPaperliteArchive(uri)
            _statusMessage.value = result.message
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            _statusMessage.value = "Restoring backup…"
            val result = noteTransferManager.importPaperliteArchive(uri)
            _statusMessage.value = result.message
        }
    }

    fun importMarkdownFiles(uris: List<Uri>) {
        viewModelScope.launch {
            _statusMessage.value = "Importing notes…"
            val result = noteTransferManager.importMarkdownFiles(uris)
            _statusMessage.value = result.message
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
