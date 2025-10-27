package dev.prateekthakur.paperlite.presentation.screen

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.prateekthakur.paperlite.R
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.ContentBlockType
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.presentation.viewmodel.DocumentEditIntent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentEditorScreen(document: Document, documentAction: (DocumentEditIntent) -> Unit) {

    val focusRequesters = List(document.blocks.size) { FocusRequester() }
    val listState = rememberLazyListState()

    LaunchedEffect(document.blocks.size) {
        if (document.blocks.isNotEmpty()) {
            focusRequesters.last().requestFocus()
        } else {
            documentAction(
                DocumentEditIntent.CreateBlock(
                    document.blocks.size, ContentBlock(
                        ContentBlockType.TEXT, ""
                    )
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text("Editing", style = MaterialTheme.typography.labelSmall)
                    Text(document.title.takeIf { it.isNotEmpty() } ?: "Untitled Document",
                        style = MaterialTheme.typography.titleMedium)
                }
            }, actions = {
                Button(onClick = {
                    documentAction(DocumentEditIntent.Save)
                }) {
                    Text("Save")
                }
                Spacer(modifier = Modifier.width(8.dp))
            }, navigationIcon = {
                IconButton(onClick = {}) {
                    Icon(painterResource(R.drawable.back), contentDescription = null)
                }
            })
        }, containerColor = MaterialTheme.colorScheme.surface
    ) { safePadding ->
        LazyColumn(
            state = listState, modifier = Modifier
                .padding(safePadding)
                .padding(16.dp)
        ) {
            item {
                TitleBlock(value = document.title, onValueChange = {
                    documentAction(DocumentEditIntent.UpdateTitle(it))
                }, placeholder = "Add Title", modifier = Modifier.fillMaxWidth())
                Text(
                    DateFormat.format("dd MMM yyyy", document.createdAt).toString(),
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            items(document.blocks.size) {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 16.dp)
                ) {
                    val block = document.blocks[it]
                    when (block.type) {
                        ContentBlockType.TEXT -> {
                            TextBlock(
                                value = block.data,
                                onValueChange = {
                                    documentAction(DocumentEditIntent.UpdateBlock(block.copy(data = it)))
                                },
                                modifier = Modifier.focusRequester(focusRequesters[it]),
                                onDeleteBlock = {
                                    documentAction(DocumentEditIntent.DeleteBlock(block.id))
                                })
                        }

                        ContentBlockType.IMAGE -> {}
                    }
                }
            }
            item {
                Row(
                    horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()
                ) {
                    IconButton(onClick = {
                        documentAction(
                            DocumentEditIntent.CreateBlock(
                                document.blocks.size, ContentBlock(
                                    ContentBlockType.TEXT, ""
                                )
                            )
                        )
                    }) {
                        Icon(painterResource(R.drawable.add), contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun TitleBlock(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val textStyle = MaterialTheme.typography.headlineMedium
    Box {
        BasicTextField(
            modifier = modifier, value = value, onValueChange = onValueChange, textStyle = textStyle
        )
        if (value.isEmpty()) {
            Text(
                placeholder, style = textStyle, color = Color.Gray
            )
        }
    }
}

@Composable
fun TextBlock(
    value: String,
    onValueChange: (String) -> Unit,
    onDeleteBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        BasicTextField(
            modifier = modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace) {
                        if (value.isEmpty()) {
                            onDeleteBlock()
                            true
                        }
                    }
                    return@onPreviewKeyEvent false
                },
            value = value,
            onValueChange = onValueChange,
            textStyle = MaterialTheme.typography.bodyMedium
        )
    }
}