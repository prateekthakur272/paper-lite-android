package dev.prateekthakur.paperlite.presentation.screen.documents

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.prateekthakur.paperlite.R
import dev.prateekthakur.paperlite.presentation.composables.AnimationView
import dev.prateekthakur.paperlite.presentation.composables.ConfirmationDialog
import dev.prateekthakur.paperlite.presentation.navigation.AppRoute
import dev.prateekthakur.paperlite.presentation.screen.documents.composables.DocumentGridView
import dev.prateekthakur.paperlite.presentation.screen.documents.composables.NoDocumentsMessage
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
                    navHostController.navigate(AppRoute.Document())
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
                                navHostController.navigate(AppRoute.Document(doc.id))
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
