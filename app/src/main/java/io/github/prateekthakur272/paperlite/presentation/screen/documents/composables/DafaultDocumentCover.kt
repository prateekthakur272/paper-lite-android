package io.github.prateekthakur272.paperlite.presentation.screen.documents.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DefaultDocumentCover(title: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(8.dp)) {
        Text(
            text = title.take(60),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
