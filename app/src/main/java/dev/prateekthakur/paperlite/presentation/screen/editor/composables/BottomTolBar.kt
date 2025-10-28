package dev.prateekthakur.paperlite.presentation.screen.editor.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.prateekthakur.paperlite.R

@Composable
fun BottomToolBar(
    textClicked: () -> Unit,
    imageClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(8.dp)) {
            IconButton(textClicked) {
                Icon(painterResource(R.drawable.text), contentDescription = null)
            }

            IconButton(imageClicked) {
                Icon(painterResource(R.drawable.image), contentDescription = null)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BottomToolBarPreview() {
    BottomToolBar(textClicked = {}, imageClicked = {})
}