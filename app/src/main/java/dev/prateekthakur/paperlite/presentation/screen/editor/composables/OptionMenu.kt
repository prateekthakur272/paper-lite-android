package dev.prateekthakur.paperlite.presentation.screen.editor.composables

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable


@Composable
fun OptionMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
) {
    DropdownMenu(onDismissRequest = onDismiss, expanded = expanded) {
        DropdownMenuItem(
            text = { Text("Delete") },
            onClick = {
                onDelete()
                onDismiss()
            }
        )
        DropdownMenuItem(
            text = { Text("Share") },
            onClick = {
                onShare()
                onDismiss()
            }
        )
    }
}