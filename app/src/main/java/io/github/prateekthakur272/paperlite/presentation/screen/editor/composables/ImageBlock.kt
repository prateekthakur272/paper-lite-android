package io.github.prateekthakur272.paperlite.presentation.screen.editor.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.prateekthakur272.paperlite.R

@Composable
fun ImageBlock(data: String, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Box {
        AsyncImage(model = data, contentDescription = null, modifier = modifier)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd).padding(8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            IconButton(onDelete) {
                Icon(painterResource(R.drawable.delete), contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}