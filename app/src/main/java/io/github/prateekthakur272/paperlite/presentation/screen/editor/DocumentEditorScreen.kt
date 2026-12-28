package io.github.prateekthakur272.paperlite.presentation.screen.editor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import io.github.prateekthakur272.paperlite.presentation.theme.LocalIsDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import io.github.prateekthakur272.paperlite.R
import io.github.prateekthakur272.paperlite.data.backup.NoteExportFormat
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.domain.model.NoteColorThemes
import io.github.prateekthakur272.paperlite.presentation.composables.ConfirmationDialog
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.BottomToolBar
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.ExportNoteBottomSheet
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.ImageBlock
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.OptionMenu
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.ReminderBottomSheet
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.RichTextBlock
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.TitleBlock
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.UrlPreviewCard
import io.github.prateekthakur272.paperlite.presentation.screen.editor.composables.formatReminderBadge
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.AttrTextOps
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.DocumentEditorState
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.EditorBlock
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.SaveStatus
import io.github.prateekthakur272.paperlite.presentation.screen.editor.viewmodel.DocumentEditIntent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentEditorScreen(
    state: DocumentEditorState,
    onIntent: (DocumentEditIntent) -> Unit,
    navHostController: NavHostController
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val noteTheme = NoteColorThemes.byKey(state.colorKey)
    val accent = noteTheme?.accent ?: MaterialTheme.colorScheme.primary
    val canvasBg by animateColorAsState(
        targetValue = noteTheme?.surface(isDark) ?: MaterialTheme.colorScheme.surface,
        label = "editorBg"
    )

    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.exportStatusMessage) {
        state.exportStatusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onIntent(DocumentEditIntent.ClearExportStatus)
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) onIntent(DocumentEditIntent.ExportNote(NoteExportFormat.PDF, uri))
    }
    val exportMdLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) onIntent(DocumentEditIntent.ExportNote(NoteExportFormat.MARKDOWN, uri))
    }
    val exportHtmlLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) onIntent(DocumentEditIntent.ExportNote(NoteExportFormat.HTML, uri))
    }
    val exportTxtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) onIntent(DocumentEditIntent.ExportNote(NoteExportFormat.PLAIN_TEXT, uri))
    }

    val filePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                onIntent(DocumentEditIntent.CreateImageBlock(uri.toString()))
            }
        }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            onIntent(DocumentEditIntent.ToggleReminderDialog)
        }

    fun openReminderPicker() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onIntent(DocumentEditIntent.ToggleReminderDialog)
        }
    }

    fun navigateBack() {
        onIntent(DocumentEditIntent.FlushSave)
        if (navHostController.previousBackStackEntry != null) {
            navHostController.popBackStack()
        }
    }

    BackHandler { navigateBack() }

    Scaffold(
        modifier = Modifier.imePadding(),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 72.dp)
            )
        },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = canvasBg),
                    title = {
                        val statusText = when (state.saveStatus) {
                            SaveStatus.SAVING -> "Saving…"
                            SaveStatus.SAVED -> "Saved"
                            SaveStatus.IDLE -> if (state.isExistingDocument) "Saved" else "New note"
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = ::navigateBack) {
                            Icon(painterResource(R.drawable.back), contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { onIntent(DocumentEditIntent.Undo) },
                            enabled = state.canUndo
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_undo),
                                contentDescription = "Undo",
                                tint = if (state.canUndo) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { onIntent(DocumentEditIntent.Redo) },
                            enabled = state.canRedo
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_redo),
                                contentDescription = "Redo",
                                tint = if (state.canRedo) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = ::openReminderPicker) {
                            Icon(
                                painter = painterResource(R.drawable.reminder),
                                contentDescription = "Set reminder",
                                tint = if (state.reminderAt != null) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = { onIntent(DocumentEditIntent.TogglePin) }) {
                            Icon(
                                painter = painterResource(
                                    if (state.isPinned) R.drawable.ic_star else R.drawable.ic_star_outline
                                ),
                                contentDescription = if (state.isPinned) "Unpin" else "Pin",
                                tint = if (state.isPinned) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = { onIntent(DocumentEditIntent.ToggleColorPicker) }) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            )
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(painterResource(R.drawable.menu), contentDescription = "More options")
                            }
                            OptionMenu(
                                expanded = showMenu,
                                onDismiss = { showMenu = false },
                                onFind = { onIntent(DocumentEditIntent.ToggleFindBar) },
                                onIncreaseFont = { onIntent(DocumentEditIntent.AdjustFontSize(+2f)) },
                                onDecreaseFont = { onIntent(DocumentEditIntent.AdjustFontSize(-2f)) },
                                onExport = { onIntent(DocumentEditIntent.ToggleExportSheet) },
                                onShare = {
                                    val md = state.toShareMarkdown()
                                    if (md.isNotBlank()) {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, state.title.ifBlank { "Note" })
                                            putExtra(Intent.EXTRA_TEXT, md)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share note"))
                                    }
                                },
                                onDelete = {
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                )

                // Color theme strip
                AnimatedVisibility(visible = state.showColorPicker) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(canvasBg)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ColorDot(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            selected = state.colorKey == null,
                            onClick = { onIntent(DocumentEditIntent.SetColorTheme(null)) }
                        )
                        NoteColorThemes.all.forEach { theme ->
                            ColorDot(
                                color = theme.accent,
                                selected = state.colorKey == theme.key,
                                onClick = { onIntent(DocumentEditIntent.SetColorTheme(theme.key)) }
                            )
                        }
                    }
                }

                // Find & Replace bar
                AnimatedVisibility(visible = state.showFindBar) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(
                                value = state.findQuery,
                                onValueChange = { onIntent(DocumentEditIntent.UpdateFindQuery(it)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                decorationBox = { inner ->
                                    if (state.findQuery.isEmpty()) {
                                        Text(
                                            "Find in note…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    inner()
                                }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.matchCount > 0) "${state.activeMatchGlobalIndex + 1}/${state.matchCount}" else "0",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { onIntent(DocumentEditIntent.FindPrevious) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_up),
                                    contentDescription = "Previous match",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onIntent(DocumentEditIntent.FindNext) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_down),
                                    contentDescription = "Next match",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onIntent(DocumentEditIntent.ToggleFindBar) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_close),
                                    contentDescription = "Close find",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(
                                value = state.replaceQuery,
                                onValueChange = { onIntent(DocumentEditIntent.UpdateReplaceQuery(it)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                decorationBox = { inner ->
                                    if (state.replaceQuery.isEmpty()) {
                                        Text(
                                            "Replace with…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    inner()
                                }
                            )
                            TextButton(
                                onClick = { onIntent(DocumentEditIntent.ReplaceCurrent) },
                                enabled = state.matchCount > 0
                            ) { Text("Replace") }
                            TextButton(
                                onClick = { onIntent(DocumentEditIntent.ReplaceAll) },
                                enabled = state.matchCount > 0
                            ) { Text("All") }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }
        },
        containerColor = canvasBg
    ) { safePadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
        ) {
        // Precompute active find match offset per block & numbered list counters
        val matchOffsets = remember(state.blocks, state.findQuery, state.activeMatchGlobalIndex) {
            var seen = 0
            state.blocks.associate { block ->
                if (block is EditorBlock.Text && state.findQuery.isNotEmpty()) {
                    val count = AttrTextOps.findMatches(block.value.text, state.findQuery).size
                    val local = state.activeMatchGlobalIndex - seen
                    seen += count
                    block.id to if (local in 0 until count) local else -1
                } else {
                    block.id to -1
                }
            }
        }
        val numberLabels = remember(state.blocks) {
            val counters = IntArray(4)
            state.blocks.associate { block ->
                if (block is EditorBlock.Text && block.type == RichBlockType.NUMBER) {
                    val lvl = block.indent.coerceIn(0, 3)
                    counters[lvl]++
                    for (k in (lvl + 1)..3) counters[k] = 0
                    block.id to counters[lvl]
                } else {
                    for (k in 0..3) counters[k] = 0
                    block.id to 0
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "header") {
                TitleBlock(
                    value = state.title,
                    onValueChange = { onIntent(DocumentEditIntent.UpdateTitle(it)) },
                    placeholder = "Title",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = DateFormat.format("dd MMM yyyy", state.createdAt).toString(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "·  ${state.wordCount} words",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                    if (state.tags.isNotEmpty()) {
                        Text(
                            text = "·  ${state.tags.take(3).joinToString(" ")}",
                            color = accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                state.reminderAt?.let { reminderMs ->
                    val isOverdue = reminderMs <= System.currentTimeMillis()
                    val badgeColor = if (isOverdue) MaterialTheme.colorScheme.error else accent
                    val badgeText = buildString {
                        state.reminderTitle?.takeIf { it.isNotBlank() }?.let {
                            append(it)
                            append(" · ")
                        }
                        append(formatReminderBadge(reminderMs))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .clickable(onClick = ::openReminderPicker)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.reminder),
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Remove reminder",
                            tint = badgeColor,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onIntent(DocumentEditIntent.ClearReminder) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            val isSingleEmptyBlock = state.blocks.size == 1 &&
                (state.blocks.firstOrNull() as? EditorBlock.Text)?.value?.text.isNullOrEmpty()

            itemsIndexed(
                items = state.blocks,
                key = { _, block -> block.id }
            ) { _, block ->
                when (block) {
                    is EditorBlock.Text -> {
                        RichTextBlock(
                            block = block,
                            numberLabel = numberLabels[block.id] ?: 1,
                            accent = accent,
                            fontSizeSp = state.fontSizeSp,
                            findQuery = state.findQuery,
                            activeLocalMatch = matchOffsets[block.id] ?: -1,
                            shouldFocus = block.id == state.focusedBlockId,
                            focusRequestToken = state.focusRequestToken,
                            showHint = isSingleEmptyBlock || block.id == state.focusedBlockId,
                            onFocus = { onIntent(DocumentEditIntent.FocusBlock(block.id)) },
                            onValueChange = { value ->
                                onIntent(DocumentEditIntent.UpdateTextValue(block.id, value))
                            },
                            onToggleTodo = { onIntent(DocumentEditIntent.ToggleTodoChecked(block.id)) },
                            onEnterPressed = { onIntent(DocumentEditIntent.SplitBlockOnEnter(block.id)) },
                            onBackspaceAtStart = {
                                onIntent(DocumentEditIntent.MergeOrDeleteOnBackspace(block.id))
                            }
                        )
                    }

                    is EditorBlock.Image -> {
                        Spacer(Modifier.height(8.dp))
                        ImageBlock(
                            data = block.path,
                            onDelete = { onIntent(DocumentEditIntent.DeleteBlock(block.id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            if (state.urlPreviewsEnabled && state.urls.isNotEmpty()) {
                item(key = "url_previews_section") {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Links",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.urls.forEach { url ->
                            val preview = state.urlPreviews[url]
                                ?: io.github.prateekthakur272.paperlite.domain.model.UrlPreview(url = url, isLoading = true)
                            UrlPreviewCard(
                                preview = preview,
                                accent = accent,
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        context.startActivity(intent)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(40.dp))
            }
        }

        BottomToolBar(
            activeFormatMask = state.activeFormatMask,
            activeBlockType = state.focusedTextBlock?.type ?: RichBlockType.PARAGRAPH,
            accent = accent,
            onToggleFormat = { onIntent(DocumentEditIntent.ToggleFormatMark(it)) },
            onSetBlockType = { onIntent(DocumentEditIntent.SetBlockType(it)) },
            onIndent = { onIntent(DocumentEditIntent.IndentBlock(it)) },
            onImageClicked = { filePicker.launch("image/*") },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
        }
    }

    if (state.showExportSheet) {
        ExportNoteBottomSheet(
            onSelectFormat = { format ->
                onIntent(DocumentEditIntent.ToggleExportSheet)
                val safeName = state.title.trim()
                    .replace(Regex("[^a-zA-Z0-9\\-_ ]"), "")
                    .replace(Regex("\\s+"), "-")
                    .ifBlank { "note" }
                val fileName = "$safeName.${format.extension}"
                when (format) {
                    NoteExportFormat.PDF -> exportPdfLauncher.launch(fileName)
                    NoteExportFormat.MARKDOWN -> exportMdLauncher.launch(fileName)
                    NoteExportFormat.HTML -> exportHtmlLauncher.launch(fileName)
                    NoteExportFormat.PLAIN_TEXT -> exportTxtLauncher.launch(fileName)
                }
            },
            onDismiss = { onIntent(DocumentEditIntent.ToggleExportSheet) }
        )
    }

    if (state.showReminderDialog) {
        ReminderBottomSheet(
            noteTitle = state.title,
            currentReminderAt = state.reminderAt,
            currentReminderTitle = state.reminderTitle,
            currentReminderDescription = state.reminderDescription,
            onSetReminder = { triggerMs, title, description ->
                onIntent(DocumentEditIntent.SetReminder(triggerMs, title, description))
            },
            onClearReminder = {
                onIntent(DocumentEditIntent.ClearReminder)
            },
            onDismiss = {
                onIntent(DocumentEditIntent.ToggleReminderDialog)
            }
        )
    }

    if (showDeleteDialog) {
        ConfirmationDialog(
            title = "Delete Note?",
            subtitle = "This will permanently delete \"${state.title.ifBlank { "Untitled" }}\".",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                onIntent(DocumentEditIntent.DeleteDocument)
                if (navHostController.previousBackStackEntry != null) {
                    navHostController.popBackStack()
                }
            }
        )
    }
}

@Composable
private fun ColorDot(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}
