package dev.prateekthakur.paperlite

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.prateekthakur.paperlite.data.preferences.AppPreferences
import dev.prateekthakur.paperlite.data.preferences.ThemeMode
import dev.prateekthakur.paperlite.data.reminder.ReminderReceiver
import dev.prateekthakur.paperlite.presentation.navigation.AppNavHost
import dev.prateekthakur.paperlite.presentation.theme.AppTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appPreferences: AppPreferences

    private val openDocumentIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openDocumentIdState.value = intent?.getStringExtra(ReminderReceiver.EXTRA_DOCUMENT_ID)
        enableEdgeToEdge()
        setContent {
            val userSettings by appPreferences.settings.collectAsStateWithLifecycle()
            val darkTheme = when (userSettings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                val style = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            AppTheme(darkTheme = darkTheme) {
                AppNavHost(
                    deepLinkDocumentId = openDocumentIdState.value,
                    onDeepLinkConsumed = { openDocumentIdState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(ReminderReceiver.EXTRA_DOCUMENT_ID)?.let { docId ->
            openDocumentIdState.value = docId
        }
    }
}
