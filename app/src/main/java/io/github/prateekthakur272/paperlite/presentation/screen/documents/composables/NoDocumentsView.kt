package io.github.prateekthakur272.paperlite.presentation.screen.documents.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.presentation.composables.AnimationView


@Composable
fun NoDocumentsMessage(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimationView(R.raw.empty_list_animation, modifier = Modifier.size(250.dp))
            Spacer(Modifier.height(8.dp))
            Text("No documents yet", style = MaterialTheme.typography.titleMedium)
            Text(
                "Tap the + button to create your first document.",
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
