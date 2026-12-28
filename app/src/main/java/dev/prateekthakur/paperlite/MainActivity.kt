package dev.prateekthakur.paperlite

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import dagger.hilt.android.AndroidEntryPoint
import dev.prateekthakur.paperlite.data.reminder.ReminderReceiver
import dev.prateekthakur.paperlite.presentation.navigation.AppNavHost
import dev.prateekthakur.paperlite.presentation.theme.AppTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val openDocumentIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openDocumentIdState.value = intent?.getStringExtra(ReminderReceiver.EXTRA_DOCUMENT_ID)
        enableEdgeToEdge()
        setContent {
            AppTheme {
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
