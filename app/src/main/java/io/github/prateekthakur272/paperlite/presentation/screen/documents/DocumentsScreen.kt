package io.github.prateekthakur272.paperlite.presentation.screen.documents

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.presentation.composables.AnimationView
import io.github.prateekthakur272.paperlite.presentation.composables.ConfirmationDialog
import io.github.prateekthakur272.paperlite.presentation.composables.SkeletonBox
import io.github.prateekthakur272.paperlite.presentation.composables.rememberShimmerBrush
import io.github.prateekthakur272.paperlite.presentation.navigation.AppRoute
import io.github.prateekthakur272.paperlite.presentation.screen.documents.composables.DocumentGridView
import io.github.prateekthakur272.paperlite.presentation.screen.documents.composables.NoDocumentsMessage
import io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel.DocumentsAction
import io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel.DocumentsState
import io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel.NoteFilterType
import io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel.NoteSortType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    documentsState: DocumentsState,
    documentsAction: (DocumentsAction) -> Unit,
    navHostController: NavHostController,
    bottomNavBar: @Composable () -> Unit = {}
) {
    val selections = documentsState.selectedDocumentsId
    val allDocuments = documentsState.documents
    val visibleDocuments = documentsState.filteredDocuments

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (selections.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Notes", fontWeight = FontWeight.Bold)
                            if (allDocuments.isNotEmpty()) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${allDocuments.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    } else {
                        Text("Selected ${selections.size} of ${allDocuments.size}")
                    }
                },
                navigationIcon = {
                    if (selections.isNotEmpty()) {
                        IconButton(onClick = {
                            documentsAction(DocumentsAction.ClearSelections)
                        }) {
                            Icon(painterResource(R.drawable.back), contentDescription = "Clear selection")
                        }
                    }
                },
                actions = {
                    if (selections.isEmpty()) {
                        Box {
                            TextButton(onClick = { showSortMenu = true }) {
                                Text(
                                    text = "Sort",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                NoteSortType.entries.forEach { sort ->
                                    DropdownMenuItem(
                                        text = { Text(sort.label) },
                                        trailingIcon = if (documentsState.sortBy == sort) {
                                            {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_check),
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        } else null,
                                        onClick = {
                                            documentsAction(DocumentsAction.SetSort(sort))
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { documentsAction(DocumentsAction.ToggleViewMode) }) {
                            Icon(
                                painter = painterResource(
                                    if (documentsState.isGridView) R.drawable.ic_view_list else R.drawable.ic_view_grid
                                ),
                                contentDescription = if (documentsState.isGridView) "List view" else "Grid view",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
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
                    Icon(painterResource(R.drawable.create), contentDescription = "New note")
                }
            }
        },
        bottomBar = {
            if (selections.isNotEmpty()) {
                BottomAppBar {
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { showDeleteDialog = true }) {
                        Text("Delete (${selections.size})")
                    }
                    Spacer(Modifier.width(16.dp))
                }
            } else {
                bottomNavBar()
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { safePadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
        ) {
            if (allDocuments.isNotEmpty()) {
                // Search bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            BasicTextField(
                                value = documentsState.searchQuery,
                                onValueChange = { documentsAction(DocumentsAction.UpdateSearch(it)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (documentsState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search notes, #tags, checklists…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (documentsState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { documentsAction(DocumentsAction.UpdateSearch("")) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_close),
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Filter pills row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = documentsState.filter == NoteFilterType.ALL && documentsState.selectedTag == null,
                        onClick = {
                            documentsAction(DocumentsAction.SetFilter(NoteFilterType.ALL))
                            documentsAction(DocumentsAction.SelectTag(null))
                        },
                        label = { Text("All (${allDocuments.size})") }
                    )
                    FilterChip(
                        selected = documentsState.filter == NoteFilterType.PINNED,
                        onClick = { documentsAction(DocumentsAction.SetFilter(NoteFilterType.PINNED)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(
                                    if (documentsState.filter == NoteFilterType.PINNED) R.drawable.ic_star
                                    else R.drawable.ic_star_outline
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            val c = documentsState.pinnedCount
                            Text(if (c > 0) "Pinned ($c)" else "Pinned")
                        }
                    )
                    FilterChip(
                        selected = documentsState.filter == NoteFilterType.REMINDERS,
                        onClick = { documentsAction(DocumentsAction.SetFilter(NoteFilterType.REMINDERS)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.reminder),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            val c = documentsState.reminderCount
                            Text(if (c > 0) "Reminders ($c)" else "Reminders")
                        }
                    )
                    FilterChip(
                        selected = documentsState.filter == NoteFilterType.CHECKLIST,
                        onClick = { documentsAction(DocumentsAction.SetFilter(NoteFilterType.CHECKLIST)) },
                        label = {
                            val c = documentsState.checklistCount
                            Text(if (c > 0) "Checklists ($c)" else "Checklists")
                        }
                    )
                    FilterChip(
                        selected = documentsState.filter == NoteFilterType.IMAGES,
                        onClick = { documentsAction(DocumentsAction.SetFilter(NoteFilterType.IMAGES)) },
                        label = {
                            val c = documentsState.imageCount
                            Text(if (c > 0) "Images ($c)" else "Images")
                        }
                    )
                    documentsState.selectedTag?.let { activeTag ->
                        InputChip(
                            selected = true,
                            onClick = { documentsAction(DocumentsAction.SelectTag(null)) },
                            label = { Text(activeTag) },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_close),
                                    contentDescription = "Clear tag",
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }

            // Content area
            when {
                documentsState.isLoading -> {
                    val brush = rememberShimmerBrush()
                    LazyVerticalStaggeredGrid(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        columns = StaggeredGridCells.Adaptive(160.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalItemSpacing = 12.dp,
                        userScrollEnabled = false
                    ) {
                        val heights = listOf(180.dp, 140.dp, 160.dp, 200.dp, 150.dp, 175.dp)
                        items(heights.size) { index ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(18.dp),
                                    brush = brush
                                )
                                SkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((heights[index].value - 90).coerceAtLeast(44f).dp),
                                    brush = brush
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SkeletonBox(
                                        modifier = Modifier
                                            .width(52.dp)
                                            .height(18.dp),
                                        shape = RoundedCornerShape(50),
                                        brush = brush
                                    )
                                    SkeletonBox(
                                        modifier = Modifier
                                            .width(44.dp)
                                            .height(18.dp),
                                        shape = RoundedCornerShape(50),
                                        brush = brush
                                    )
                                }
                            }
                        }
                    }
                }
                allDocuments.isEmpty() -> {
                    NoDocumentsMessage(Modifier.fillMaxSize())
                }
                visibleDocuments.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No matching notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Try adjusting your search or filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = {
                            documentsAction(DocumentsAction.UpdateSearch(""))
                            documentsAction(DocumentsAction.SetFilter(NoteFilterType.ALL))
                            documentsAction(DocumentsAction.SelectTag(null))
                        }) {
                            Text("Reset filters")
                        }
                    }
                }
                documentsState.isGridView -> {
                    LazyVerticalStaggeredGrid(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        columns = StaggeredGridCells.Adaptive(160.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalItemSpacing = 12.dp
                    ) {
                        items(visibleDocuments, key = { it.id }) { doc ->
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
                                onTogglePin = {
                                    documentsAction(DocumentsAction.TogglePin(doc.id, doc.isPinned))
                                },
                                onSelectTag = { tag ->
                                    documentsAction(DocumentsAction.SelectTag(tag))
                                },
                                onToggleTodo = { idx ->
                                    documentsAction(DocumentsAction.ToggleChecklistItem(doc.id, idx))
                                },
                                selected = selections.contains(doc.id)
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visibleDocuments, key = { it.id }) { doc ->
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
                                onTogglePin = {
                                    documentsAction(DocumentsAction.TogglePin(doc.id, doc.isPinned))
                                },
                                onSelectTag = { tag ->
                                    documentsAction(DocumentsAction.SelectTag(tag))
                                },
                                onToggleTodo = { idx ->
                                    documentsAction(DocumentsAction.ToggleChecklistItem(doc.id, idx))
                                },
                                selected = selections.contains(doc.id)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete Documents?",
            subtitle = "This action will permanently delete ${selections.size} selected note(s).",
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
