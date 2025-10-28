package dev.prateekthakur.paperlite.presentation.screen.documents

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.prateekthakur.paperlite.R
import dev.prateekthakur.paperlite.domain.model.ContentBlockType
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.presentation.composables.AnimationView
import dev.prateekthakur.paperlite.presentation.composables.ConfirmationDialog
import dev.prateekthakur.paperlite.presentation.screen.documents.viewmodel.DocumentsAction
import dev.prateekthakur.paperlite.presentation.screen.documents.viewmodel.DocumentsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    documentsState: DocumentsState,
    documentsAction: (DocumentsAction) -> Unit,
    navHostController: NavHostController
) {
    val selections = documentsState.selectedDocumentsId
    val documents = documentsState.documents

    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        documentsAction(DocumentsAction.Load)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (selections.isEmpty()) {
                        Text("Documents")
                    } else {
                        Text("Selected ${selections.size} of ${documents.size}")
                    }
                },
                navigationIcon = {
                    if (selections.isNotEmpty()) {
                        IconButton(onClick = {
                            documentsAction(DocumentsAction.ClearSelections)
                        }) {
                            Icon(painterResource(R.drawable.back), contentDescription = null)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (selections.isEmpty()) {
                FloatingActionButton(onClick = {
                    navHostController.navigate("/document")
                }) {
                    Icon(painterResource(R.drawable.create), contentDescription = null)
                }
            }
        },
        bottomBar = {
            if (selections.isNotEmpty()) {
                BottomAppBar {
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { showDeleteDialog = true }) {
                        Text("Delete")
                    }
                    Spacer(Modifier.width(16.dp))
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { safePadding ->
        if (documents.isEmpty()) {
            NoDocumentsMessage(Modifier.padding(safePadding))
        } else {
            LazyVerticalGrid(
                modifier = Modifier
                    .padding(safePadding)
                    .padding(16.dp),
                columns = GridCells.Adaptive(100.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(documents) { doc ->
                    DocumentGridView(
                        document = doc,
                        onClick = {
                            if (selections.isEmpty()) {
                                navHostController.navigate("/document?id=${doc.id}")
                            } else {
                                documentsAction(DocumentsAction.ToggleSelection(doc.id))
                            }
                        },
                        onLongClick = {
                            documentsAction(DocumentsAction.ToggleSelection(doc.id))
                        },
                        selected = selections.contains(doc.id)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete Documents?",
            subtitle = "This action will permanently delete the selected documents.",
            onConfirm = {
                showDeleteDialog = false
                documentsAction(DocumentsAction.DeleteSelections)
            },
            onDismiss = { showDeleteDialog = false }
        ) {
            AnimationView(R.raw.delete_animation, modifier = Modifier.size(120.dp))
        }
    }
}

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

@Composable
fun DocumentGridView(
    document: Document,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit = {},
    selected: Boolean = false,
) {
    val createdDate = DateFormat.format("dd MMM yyyy", document.createdAt).toString()

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .aspectRatio(3 / 4f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        ) {
            DefaultDocumentCover(
                document.blocks.firstOrNull { it.type == ContentBlockType.TEXT }?.data ?: "",
                modifier = Modifier.fillMaxSize()
            )

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(4.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.select),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        contentDescription = null
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = document.title.ifEmpty { "Untitled" },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
        Spacer(Modifier.height(4.dp))
        Text(createdDate, style = MaterialTheme.typography.labelSmall)
    }
}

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
