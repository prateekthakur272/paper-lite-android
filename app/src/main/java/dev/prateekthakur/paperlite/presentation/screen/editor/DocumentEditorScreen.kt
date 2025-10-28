package dev.prateekthakur.paperlite.presentation.screen.editor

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.prateekthakur.paperlite.R
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.ContentBlockType
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.presentation.composables.ConfirmationDialog
import dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel.DocumentEditIntent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentEditorScreen(
    document: Document,
    documentAction: (DocumentEditIntent) -> Unit,
    navHostController: NavHostController
) {

    val listState = rememberLazyListState()
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text("Editing", style = MaterialTheme.typography.labelSmall)
                    Text(document.title.takeIf { it.isNotEmpty() } ?: "Untitled Document",
                        style = MaterialTheme.typography.titleMedium)
                }
            }, actions = {
                Box {
                    IconButton({ showMenu = true }) {
                        Icon(painterResource(R.drawable.menu), contentDescription = null)
                    }
                    if (showMenu) {
                        OptionMenu(
                            expanded = true,
                            onDismiss = { showMenu = false },
                            onDelete = {
                                showDeleteDialog = true
                                documentAction(DocumentEditIntent.Delete)
                            },
                            onShare = {})
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            }, navigationIcon = {
                IconButton(onClick = {
                    if (navHostController.previousBackStackEntry != null) {
                        navHostController.popBackStack()
                    }
                }) {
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
                val block = document.blocks[it]
                when (block.type) {
                    ContentBlockType.TEXT -> {
                        TextBlock(
                            value = block.data,
                            onValueChange = { value ->
                                documentAction(DocumentEditIntent.UpdateBlock(block.copy(data = value)))
                            },
                            onDeleteBlock = {
                                documentAction(DocumentEditIntent.DeleteBlock(block.id))
                            })
                    }

                    ContentBlockType.IMAGE -> {}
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

    if (showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete Document?",
            subtitle = "This will delete \"${document.title}\".",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                navHostController.popBackStack()
            }
        )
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
            modifier = modifier,
            value = value,
            onValueChange = onValueChange,
            textStyle = textStyle.copy(color = MaterialTheme.colorScheme.primary)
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
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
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
