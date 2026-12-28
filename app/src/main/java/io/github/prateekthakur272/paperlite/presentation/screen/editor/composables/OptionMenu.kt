package io.github.prateekthakur272.paperlite.presentation.screen.editor.composables

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun OptionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onFind: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onExport: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    DropdownMenu(onDismissRequest = onDismiss, expanded = expanded) {
        DropdownMenuItem(
            text = { Text("Find & replace") },
            onClick = {
                onFind()
                onDismiss()
            }
        )
        DropdownMenuItem(
            text = { Text("Larger text  A+") },
            onClick = {
                onIncreaseFont()
                onDismiss()
            }
        )
        DropdownMenuItem(
            text = { Text("Smaller text  A-") },
            onClick = {
                onDecreaseFont()
                onDismiss()
            }
        )
        DropdownMenuItem(
            text = { Text("Export note…") },
            onClick = {
                onExport()
                onDismiss()
            }
        )
        DropdownMenuItem(
            text = { Text("Share as Markdown") },
            onClick = {
                onShare()
                onDismiss()
            }
        )
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Delete note", color = MaterialTheme.colorScheme.error) },
            onClick = {
                onDelete()
                onDismiss()
            }
        )
    }
}
