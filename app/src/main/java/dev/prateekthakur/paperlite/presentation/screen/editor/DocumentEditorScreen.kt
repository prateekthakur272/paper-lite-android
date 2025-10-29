package dev.prateekthakur.paperlite.presentation.screen.editor

import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.prateekthakur.paperlite.R
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.ContentBlockType
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.presentation.composables.ConfirmationDialog
import dev.prateekthakur.paperlite.presentation.screen.editor.composables.BottomToolBar
import dev.prateekthakur.paperlite.presentation.screen.editor.composables.ImageBlock
import dev.prateekthakur.paperlite.presentation.screen.editor.composables.OptionMenu
import dev.prateekthakur.paperlite.presentation.screen.editor.composables.TextBlock
import dev.prateekthakur.paperlite.presentation.screen.editor.composables.TitleBlock
import dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel.DocumentEditIntent
import timber.log.Timber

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

    val filePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            Timber.d(uri.toString())
            documentAction(
                DocumentEditIntent.CreateImageBlock(uri.toString())
            )
        }

    Scaffold(
        topBar = {
            Column {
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
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                BottomToolBar(textClicked = {
                    documentAction(
                        DocumentEditIntent.CreateBlock(
                            document.blocks.size, ContentBlock(
                                ContentBlockType.TEXT, ""
                            )
                        )
                    )
                }, imageClicked = {
                    filePicker.launch("image/*")
                })
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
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

                    ContentBlockType.IMAGE -> {
                        ImageBlock(block.data, onDelete = {
                            documentAction(DocumentEditIntent.DeleteImageBlock(block.id))
                        })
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
