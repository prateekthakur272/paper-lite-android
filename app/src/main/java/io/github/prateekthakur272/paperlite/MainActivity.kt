package io.github.prateekthakur272.paperlite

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
import io.github.prateekthakur272.paperlite.data.preferences.AppPreferences
import io.github.prateekthakur272.paperlite.data.preferences.ThemeMode
import io.github.prateekthakur272.paperlite.data.reminder.ReminderReceiver
import io.github.prateekthakur272.paperlite.presentation.navigation.AppNavHost
import io.github.prateekthakur272.paperlite.presentation.theme.AppTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appPreferences: AppPreferences

    private val openDocumentIdState = mutableStateOf<String?>(null)
    private val openRemindersState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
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
                    openRemindersDeepLink = openRemindersState.value,
                    onDeepLinkConsumed = {
                        openDocumentIdState.value = null
                        openRemindersState.value = false
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val docId = intent?.getStringExtra(ReminderReceiver.EXTRA_DOCUMENT_ID)
        if (!docId.isNullOrBlank()) {
            openDocumentIdState.value = docId
        } else if (intent?.getBooleanExtra(ReminderReceiver.EXTRA_OPEN_REMINDERS, false) == true) {
            openRemindersState.value = true
        }
    }
}
