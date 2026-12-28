package io.github.prateekthakur272.paperlite.presentation.screen.reminders

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.domain.model.Document
import io.github.prateekthakur272.paperlite.domain.model.Reminder
import io.github.prateekthakur272.paperlite.presentation.composables.SkeletonBox
import io.github.prateekthakur272.paperlite.presentation.composables.rememberShimmerBrush
import io.github.prateekthakur272.paperlite.presentation.navigation.AppRoute
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.ReminderBottomSheet
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.formatReminderBadge
import io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel.ReminderFilterType
import io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel.RemindersAction
import io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel.RemindersState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    state: RemindersState,
    onAction: (RemindersAction) -> Unit,
    navHostController: NavHostController,
    bottomBar: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val visibleReminders = state.filteredReminders

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            onAction(RemindersAction.OpenCreateSheet)
        }

    fun openCreate() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onAction(RemindersAction.OpenCreateSheet)
        }
    }

    val now = System.currentTimeMillis()
    val filteredNoteReminders = state.documents.filter { doc ->
        val at = doc.reminderAt ?: return@filter false
        when (state.filter) {
            ReminderFilterType.ALL -> true
            ReminderFilterType.UPCOMING -> at > now
            ReminderFilterType.OVERDUE -> at <= now
            ReminderFilterType.COMPLETED -> false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Reminders", fontWeight = FontWeight.Bold)
                        val total = state.reminders.size + state.documents.count { it.reminderAt != null }
                        if (total > 0) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = ::openCreate) {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = "New reminder"
                )
            }
        },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.surface
    ) { safePadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.filter == ReminderFilterType.ALL,
                    onClick = { onAction(RemindersAction.SetFilter(ReminderFilterType.ALL)) },
                    label = { Text("All (${state.reminders.size + state.documents.count { it.reminderAt != null }})") }
                )
                FilterChip(
                    selected = state.filter == ReminderFilterType.UPCOMING,
                    onClick = { onAction(RemindersAction.SetFilter(ReminderFilterType.UPCOMING)) },
                    label = {
                        val c = state.upcomingCount + state.documents.count { (it.reminderAt ?: 0L) > now }
                        Text(if (c > 0) "Upcoming ($c)" else "Upcoming")
                    }
                )
                FilterChip(
                    selected = state.filter == ReminderFilterType.OVERDUE,
                    onClick = { onAction(RemindersAction.SetFilter(ReminderFilterType.OVERDUE)) },
                    label = {
                        val c = state.overdueCount + state.documents.count { it.reminderAt != null && it.reminderAt <= now }
                        Text(if (c > 0) "Overdue ($c)" else "Overdue")
                    }
                )
                FilterChip(
                    selected = state.filter == ReminderFilterType.COMPLETED,
                    onClick = { onAction(RemindersAction.SetFilter(ReminderFilterType.COMPLETED)) },
                    label = {
                        val c = state.completedCount
                        Text(if (c > 0) "Done ($c)" else "Done")
                    }
                )
            }

            if (state.isLoading) {
                val brush = rememberShimmerBrush()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = false
                ) {
                    items(5) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            SkeletonBox(
                                modifier = Modifier.size(22.dp),
                                shape = RoundedCornerShape(6.dp),
                                brush = brush
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.62f)
                                        .height(16.dp),
                                    brush = brush
                                )
                                SkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(12.dp),
                                    brush = brush
                                )
                                SkeletonBox(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(20.dp),
                                    shape = RoundedCornerShape(50),
                                    brush = brush
                                )
                            }
                        }
                    }
                }
            } else if (visibleReminders.isEmpty() && filteredNoteReminders.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.reminder),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "No reminders yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Create a standalone reminder or link one to a note.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = ::openCreate) {
                        Text("Create reminder")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleReminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            linkedNote = reminder.documentId?.let { state.documentsById[it] },
                            onClick = { onAction(RemindersAction.OpenEditSheet(reminder)) },
                            onToggleComplete = { onAction(RemindersAction.ToggleComplete(reminder)) },
                            onDelete = { onAction(RemindersAction.DeleteReminder(reminder.id)) },
                            onOpenNote = { docId ->
                                navHostController.navigate(AppRoute.Document(docId))
                            }
                        )
                    }

                    if (filteredNoteReminders.isNotEmpty()) {
                        item(key = "note_reminders_header") {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "From notes",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(filteredNoteReminders, key = { "note_${it.id}" }) { doc ->
                            NoteReminderCard(
                                document = doc,
                                onClick = { navHostController.navigate(AppRoute.Document(doc.id)) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showSheet) {
        val editing = state.editingReminder
        ReminderBottomSheet(
            noteTitle = editing?.title ?: "",
            currentReminderAt = editing?.triggerAt,
            currentReminderTitle = editing?.title,
            currentReminderDescription = editing?.description,
            availableNotes = state.documents,
            initialDocumentId = editing?.documentId,
            onSetReminder = { triggerMs, title, description ->
                onAction(
                    RemindersAction.SaveReminder(
                        triggerAtMillis = triggerMs,
                        title = title,
                        description = description,
                        documentId = editing?.documentId
                    )
                )
            },
            onSetReminderWithNote = { triggerMs, title, description, docId ->
                onAction(
                    RemindersAction.SaveReminder(
                        triggerAtMillis = triggerMs,
                        title = title,
                        description = description,
                        documentId = docId
                    )
                )
            },
            onClearReminder = {
                editing?.let { onAction(RemindersAction.DeleteReminder(it.id)) }
            },
            onDismiss = { onAction(RemindersAction.DismissSheet) }
        )
    }
}

@Composable
private fun ReminderCard(
    reminder: Reminder,
    linkedNote: Document?,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onOpenNote: (String) -> Unit
) {
    val isOverdue = !reminder.isCompleted && reminder.triggerAt <= System.currentTimeMillis()
    val accent = when {
        reminder.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
        isOverdue -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (reminder.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        width = 1.6.dp,
                        color = if (reminder.isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable(onClick = onToggleComplete),
                contentAlignment = Alignment.Center
            ) {
                if (reminder.isCompleted) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = if (reminder.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                reminder.description?.takeIf { it.isNotBlank() }?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_schedule),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = formatReminderBadge(reminder.triggerAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    linkedNote?.let { doc ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                                .clickable { onOpenNote(doc.id) }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.text),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = doc.title.ifBlank { "Untitled" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.delete),
                    contentDescription = "Delete reminder",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun NoteReminderCard(
    document: Document,
    onClick: () -> Unit
) {
    val reminderAt = document.reminderAt ?: return
    val isOverdue = reminderAt <= System.currentTimeMillis()
    val accent = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.reminder),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.reminderTitle?.ifBlank { null } ?: document.title.ifBlank { "Untitled note" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "In note: ${document.title.ifBlank { "Untitled" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = formatReminderBadge(reminderAt),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
