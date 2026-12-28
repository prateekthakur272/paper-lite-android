package io.github.prateekthakur272.paperlite.presentation.screen.editor.viewmodel

import android.net.Uri
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.paperlite.data.backup.NoteExportFormat
import io.github.prateekthakur272.paperlite.data.backup.NoteTransferManager
import io.github.prateekthakur272.paperlite.data.network.UrlPreviewFetcher
import io.github.prateekthakur272.paperlite.data.preferences.AppPreferences
import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.domain.markdown.ParsedBlock
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.domain.model.ContentBlock
import io.github.prateekthakur272.paperlite.domain.model.ContentBlockType
import io.github.prateekthakur272.paperlite.domain.model.Document
import io.github.prateekthakur272.paperlite.domain.model.UrlPreview
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import io.github.prateekthakur272.paperlite.domain.repository.DocumentRepository
import io.github.prateekthakur272.paperlite.domain.repository.FileRepository
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.AttrTextOps
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.DocumentEditorState
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.EditorBlock
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.EditorSnapshot
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.SaveStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentEditViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val fileRepository: FileRepository,
    private val reminderScheduler: ReminderScheduler,
    private val urlPreviewFetcher: UrlPreviewFetcher,
    private val appPreferences: AppPreferences,
    private val noteTransferManager: NoteTransferManager
) : ViewModel() {

    private val _state = MutableStateFlow(
        DocumentEditorState(
            fontSizeSp = appPreferences.settings.value.defaultFontSizeSp,
            urlPreviewsEnabled = appPreferences.settings.value.urlPreviewsEnabled
        )
    )
    val state = _state.asStateFlow()

    private var loadedId: String? = null
    private var autoSaveJob: Job? = null
    private var historyJob: Job? = null
    private var dirty = false
    private var deleted = false

    private val undoStack = mutableListOf<EditorSnapshot>()
    private var historyIndex = -1

    init {
        pushSnapshotNow(_state.value)
    }

    operator fun invoke(intent: DocumentEditIntent) {
        Timber.d("EditorIntent: $intent")
        when (intent) {
            is DocumentEditIntent.OpenDocument -> openDocument(intent.id)
            is DocumentEditIntent.UpdateTitle -> updateTitle(intent.title)
            is DocumentEditIntent.FocusBlock -> _state.update { it.copy(focusedBlockId = intent.blockId) }
            is DocumentEditIntent.UpdateTextValue -> updateTextValue(intent.blockId, intent.value)
            is DocumentEditIntent.ToggleFormatMark -> toggleFormatMark(intent.bit)
            DocumentEditIntent.ClearFormatMarks -> clearFormatMarks()
            is DocumentEditIntent.SetBlockType -> setFocusedBlockType(intent.type)
            is DocumentEditIntent.ToggleTodoChecked -> toggleTodoChecked(intent.blockId)
            is DocumentEditIntent.IndentBlock -> indentFocusedBlock(intent.delta)
            is DocumentEditIntent.SplitBlockOnEnter -> splitBlockOnEnter(intent.blockId)
            is DocumentEditIntent.MergeOrDeleteOnBackspace -> mergeOrDeleteOnBackspace(intent.blockId)
            is DocumentEditIntent.AddBlockAfter -> addBlockAfter(intent.type)
            is DocumentEditIntent.CreateImageBlock -> createImageBlock(intent.imagePath)
            is DocumentEditIntent.DeleteBlock -> deleteBlock(intent.blockId)
            DocumentEditIntent.TogglePin -> togglePin()
            is DocumentEditIntent.SetColorTheme -> setColorTheme(intent.colorKey)
            DocumentEditIntent.ToggleColorPicker -> _state.update {
                it.copy(showColorPicker = !it.showColorPicker)
            }
            DocumentEditIntent.ToggleReminderDialog -> _state.update {
                it.copy(showReminderDialog = !it.showReminderDialog)
            }
            DocumentEditIntent.ToggleExportSheet -> _state.update {
                it.copy(showExportSheet = !it.showExportSheet)
            }
            is DocumentEditIntent.ExportNote -> exportNote(intent.format, intent.targetUri)
            DocumentEditIntent.ClearExportStatus -> _state.update {
                it.copy(exportStatusMessage = null)
            }
            is DocumentEditIntent.SetReminder -> setReminder(
                intent.triggerAtMillis,
                intent.title,
                intent.description
            )
            DocumentEditIntent.ClearReminder -> clearReminder()
            DocumentEditIntent.ToggleFindBar -> toggleFindBar()
            is DocumentEditIntent.UpdateFindQuery -> updateFindQuery(intent.query)
            is DocumentEditIntent.UpdateReplaceQuery -> _state.update {
                it.copy(replaceQuery = intent.query)
            }
            DocumentEditIntent.FindNext -> stepMatch(+1)
            DocumentEditIntent.FindPrevious -> stepMatch(-1)
            DocumentEditIntent.ReplaceCurrent -> replaceCurrentMatch()
            DocumentEditIntent.ReplaceAll -> replaceAllMatches()
            is DocumentEditIntent.AdjustFontSize -> _state.update {
                it.copy(fontSizeSp = (it.fontSizeSp + intent.delta).coerceIn(12f, 24f))
            }
            DocumentEditIntent.Undo -> undo()
            DocumentEditIntent.Redo -> redo()
            DocumentEditIntent.FlushSave -> flushSave()
            DocumentEditIntent.DeleteDocument -> deleteDocument()
        }
    }

    private fun openDocument(id: String) {
        if (loadedId == id) return
        loadedId = id
        viewModelScope.launch {
            val doc = documentRepository.getDocumentById(id).filterNotNull().first()
            val editorBlocks = convertDomainToEditorBlocks(doc)
            val newState = DocumentEditorState(
                documentId = doc.id,
                title = doc.title,
                blocks = editorBlocks,
                isPinned = doc.isPinned,
                colorKey = doc.colorKey,
                reminderAt = doc.reminderAt,
                reminderTitle = doc.reminderTitle,
                reminderDescription = doc.reminderDescription,
                createdAt = doc.createdAt,
                updatedAt = doc.updatedAt,
                focusedBlockId = editorBlocks.firstOrNull { it is EditorBlock.Text }?.id,
                fontSizeSp = appPreferences.settings.value.defaultFontSizeSp,
                urlPreviewsEnabled = appPreferences.settings.value.urlPreviewsEnabled,
                isExistingDocument = true
            )
            _state.value = newState
            undoStack.clear()
            historyIndex = -1
            pushSnapshotNow(newState)
            dirty = false
            refreshUrlPreviews(newState.urls)
        }
    }

    private fun convertDomainToEditorBlocks(doc: Document): List<EditorBlock> {
        val out = mutableListOf<EditorBlock>()
        doc.blocks.forEach { block ->
            when (block.type) {
                ContentBlockType.TEXT -> {
                    val parsed = NoteMarkdownCodec.parse(block.data)
                    parsed.forEach { pb ->
                        out.add(
                            EditorBlock.Text(
                                type = pb.type,
                                indent = pb.indent,
                                checked = pb.checked,
                                value = TextFieldValue(pb.text, TextRange(pb.text.length)),
                                marks = pb.marks
                            )
                        )
                    }
                }
                ContentBlockType.IMAGE -> {
                    out.add(EditorBlock.Image(id = block.id, path = block.data))
                }
            }
        }
        if (out.isEmpty()) {
            out.add(EditorBlock.Text())
        }
        return out
    }

    private fun convertEditorToDomainDocument(s: DocumentEditorState): Document {
        val contentBlocks = mutableListOf<ContentBlock>()
        val textBuffer = mutableListOf<ParsedBlock>()

        fun flushTextBuffer() {
            if (textBuffer.isNotEmpty()) {
                val serialized = NoteMarkdownCodec.serialize(textBuffer)
                contentBlocks.add(
                    ContentBlock(
                        type = ContentBlockType.TEXT,
                        data = serialized,
                        orderIndex = contentBlocks.size
                    )
                )
                textBuffer.clear()
            }
        }

        s.blocks.forEach { block ->
            when (block) {
                is EditorBlock.Text -> textBuffer.add(block.toParsedBlock())
                is EditorBlock.Image -> {
                    flushTextBuffer()
                    contentBlocks.add(
                        ContentBlock(
                            id = block.id,
                            type = ContentBlockType.IMAGE,
                            data = block.path,
                            orderIndex = contentBlocks.size
                        )
                    )
                }
            }
        }
        flushTextBuffer()

        return Document(
            id = s.documentId,
            title = s.title,
            blocks = contentBlocks,
            isPinned = s.isPinned,
            colorKey = s.colorKey,
            reminderAt = s.reminderAt,
            reminderTitle = s.reminderTitle,
            reminderDescription = s.reminderDescription,
            createdAt = s.createdAt,
            updatedAt = System.currentTimeMillis()
        )
    }

    // ---------------------------------------------------------------------------
    // Editing
    // ---------------------------------------------------------------------------

    private fun updateTitle(title: String) {
        _state.update { it.copy(title = title) }
        markDirty()
        scheduleSnapshot()
    }

    private fun updateTextValue(blockId: String, newValue: TextFieldValue) {
        _state.update { s ->
            var newBlocks = s.blocks.map { block ->
                if (block !is EditorBlock.Text || block.id != blockId) return@map block
                val textChanged = newValue.text != block.value.text
                if (textChanged) {
                    // Check markdown-style typing shortcuts on paragraph start
                    if (block.type == RichBlockType.PARAGRAPH && !block.value.text.contains("\n")) {
                        val shortcut = NoteMarkdownCodec.matchTypingShortcut(newValue.text)
                        if (shortcut != null) {
                            val (newType, rest) = shortcut
                            return@map block.copy(
                                type = newType,
                                value = TextFieldValue(rest, TextRange(rest.length)),
                                marks = IntArray(rest.length),
                                pendingMark = null
                            )
                        }
                    }

                    val remarked = if (block.pendingMark != null && newValue.text.length > block.value.text.length) {
                        applyPendingMark(block.value.text, block.marks, newValue.text, block.pendingMark)
                    } else {
                        AttrTextOps.remark(block.value.text, block.marks, newValue.text)
                    }
                    block.copy(value = newValue, marks = remarked)
                } else {
                    val movedCaret = newValue.selection != block.value.selection
                    block.copy(
                        value = newValue,
                        pendingMark = if (movedCaret) null else block.pendingMark
                    )
                }
            }
            if (s.findQuery.isNotEmpty()) {
                val count = totalMatches(newBlocks, s.findQuery)
                s.copy(
                    blocks = newBlocks,
                    focusedBlockId = blockId,
                    matchCount = count,
                    activeMatchGlobalIndex = if (count == 0) -1 else s.activeMatchGlobalIndex.coerceIn(0, count - 1)
                )
            } else {
                s.copy(blocks = newBlocks, focusedBlockId = blockId)
            }
        }
        markDirty()
        scheduleSnapshot()
    }

    private fun applyPendingMark(old: String, oldMarks: IntArray, newText: String, pending: Int): IntArray {
        val safeOldMarks = if (oldMarks.size == old.length) oldMarks else IntArray(old.length)
        var prefix = 0
        val maxPrefix = minOf(old.length, newText.length)
        while (prefix < maxPrefix && old[prefix] == newText[prefix]) prefix++
        var suffix = 0
        while (
            suffix < old.length - prefix &&
            suffix < newText.length - prefix &&
            old[old.length - 1 - suffix] == newText[newText.length - 1 - suffix]
        ) suffix++
        val removedEnd = old.length - suffix
        val insertCount = (newText.length - prefix - suffix).coerceAtLeast(0)
        val result = IntArray(newText.length)
        safeOldMarks.copyInto(result, 0, 0, prefix)
        for (i in prefix until prefix + insertCount) result[i] = pending
        if (removedEnd < safeOldMarks.size) {
            safeOldMarks.copyInto(result, prefix + insertCount, removedEnd, safeOldMarks.size)
        }
        return result
    }

    private fun toggleFormatMark(bit: Int) {
        val targetId = _state.value.focusedTextBlock?.id ?: return
        _state.update { s ->
            val updated = s.blocks.map { block ->
                if (block !is EditorBlock.Text || block.id != targetId) return@map block
                val (newMarks, newPending) = AttrTextOps.toggleMark(
                    block.value,
                    block.marks,
                    block.pendingMark,
                    bit
                )
                block.copy(marks = newMarks, pendingMark = newPending)
            }
            s.copy(blocks = updated)
        }
        markDirty()
        scheduleSnapshot()
    }

    private fun clearFormatMarks() {
        val targetId = _state.value.focusedTextBlock?.id ?: return
        _state.update { s ->
            val updated = s.blocks.map { block ->
                if (block !is EditorBlock.Text || block.id != targetId) return@map block
                if (block.value.selection.collapsed) {
                    block.copy(pendingMark = 0)
                } else {
                    val newMarks = block.marks.copyOf()
                    val end = block.value.selection.max.coerceAtMost(newMarks.size)
                    for (i in block.value.selection.min until end) newMarks[i] = 0
                    block.copy(marks = newMarks, pendingMark = 0)
                }
            }
            s.copy(blocks = updated)
        }
        markDirty()
        scheduleSnapshot()
    }

    private fun setFocusedBlockType(type: RichBlockType) {
        val targetId = _state.value.focusedTextBlock?.id ?: run {
            addBlockAfter(type)
            return
        }
        _state.update { s ->
            val updated = s.blocks.map { block ->
                if (block !is EditorBlock.Text || block.id != targetId) return@map block
                val nextType = if (block.type == type && type != RichBlockType.PARAGRAPH) {
                    RichBlockType.PARAGRAPH
                } else {
                    type
                }
                block.copy(
                    type = nextType,
                    indent = if (nextType.isList) block.indent else 0,
                    checked = if (nextType == RichBlockType.TODO) block.checked else false
                )
            }
            s.copy(blocks = updated)
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun indentFocusedBlock(delta: Int) {
        val targetId = _state.value.focusedTextBlock?.id ?: return
        _state.update { s ->
            val updated = s.blocks.map { block ->
                if (block !is EditorBlock.Text || block.id != targetId || !block.type.isList) {
                    return@map block
                }
                block.copy(indent = (block.indent + delta).coerceIn(0, 3))
            }
            s.copy(blocks = updated)
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun toggleTodoChecked(blockId: String) {
        _state.update { s ->
            val blocks = s.blocks.toMutableList()
            val idx = blocks.indexOfFirst { it is EditorBlock.Text && it.id == blockId }
            if (idx < 0) return@update s
            val current = blocks[idx] as EditorBlock.Text
            val toggled = current.copy(checked = !current.checked)
            blocks[idx] = toggled

            // Sink checked todo items to the end of their contiguous todo run
            var runStart = idx
            while (runStart > 0 && (blocks[runStart - 1] as? EditorBlock.Text)?.type == RichBlockType.TODO) {
                runStart--
            }
            var runEnd = idx + 1
            while (runEnd < blocks.size && (blocks[runEnd] as? EditorBlock.Text)?.type == RichBlockType.TODO) {
                runEnd++
            }
            val run = blocks.subList(runStart, runEnd).map { it as EditorBlock.Text }
            val sortedRun = run.filter { !it.checked } + run.filter { it.checked }
            for (i in sortedRun.indices) {
                blocks[runStart + i] = sortedRun[i]
            }
            s.copy(blocks = blocks)
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun splitBlockOnEnter(blockId: String) {
        _state.update { s ->
            val list = s.blocks.toMutableList()
            val idx = list.indexOfFirst { it.id == blockId }
            if (idx < 0) return@update s
            val block = list[idx] as? EditorBlock.Text ?: return@update s

            // Empty list/quote block -> convert back to paragraph instead of adding another empty line
            if (block.value.text.isEmpty() && block.type != RichBlockType.PARAGRAPH && block.type != RichBlockType.CODE) {
                list[idx] = block.copy(type = RichBlockType.PARAGRAPH, indent = 0, checked = false)
                return@update s.copy(blocks = list)
            }

            val splitAt = block.value.selection.min.coerceIn(0, block.value.text.length)
            val leftText = block.value.text.substring(0, splitAt)
            val rightText = block.value.text.substring(splitAt)
            val safeMarks = if (block.marks.size == block.value.text.length) block.marks else IntArray(block.value.text.length)
            val leftMarks = safeMarks.copyOfRange(0, splitAt)
            val rightMarks = safeMarks.copyOfRange(splitAt, safeMarks.size)

            val nextType = when (block.type) {
                RichBlockType.BULLET, RichBlockType.NUMBER, RichBlockType.TODO -> block.type
                else -> RichBlockType.PARAGRAPH
            }
            val newBlock = EditorBlock.Text(
                type = nextType,
                indent = if (nextType.isList) block.indent else 0,
                value = TextFieldValue(rightText, TextRange(0)),
                marks = rightMarks
            )
            list[idx] = block.copy(
                value = TextFieldValue(leftText, TextRange(leftText.length)),
                marks = leftMarks
            )
            list.add(idx + 1, newBlock)
            s.copy(
                blocks = list,
                focusedBlockId = newBlock.id,
                focusRequestToken = s.focusRequestToken + 1
            )
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun mergeOrDeleteOnBackspace(blockId: String) {
        _state.update { s ->
            val list = s.blocks.toMutableList()
            val idx = list.indexOfFirst { it.id == blockId }
            if (idx < 0) return@update s
            val block = list[idx] as? EditorBlock.Text ?: return@update s

            if (block.type != RichBlockType.PARAGRAPH && block.value.text.isEmpty()) {
                list[idx] = block.copy(type = RichBlockType.PARAGRAPH, indent = 0, checked = false)
                return@update s.copy(blocks = list)
            }
            if (idx == 0) return@update s
            val prev = list[idx - 1]
            if (prev is EditorBlock.Text) {
                val mergedText = prev.value.text + block.value.text
                val prevMarks = if (prev.marks.size == prev.value.text.length) prev.marks else IntArray(prev.value.text.length)
                val currMarks = if (block.marks.size == block.value.text.length) block.marks else IntArray(block.value.text.length)
                val mergedMarks = prevMarks + currMarks
                val caret = prev.value.text.length
                list[idx - 1] = prev.copy(
                    value = TextFieldValue(mergedText, TextRange(caret)),
                    marks = mergedMarks
                )
                list.removeAt(idx)
                s.copy(
                    blocks = list,
                    focusedBlockId = prev.id,
                    focusRequestToken = s.focusRequestToken + 1
                )
            } else if (block.value.text.isEmpty()) {
                list.removeAt(idx)
                val nextFocus = list.filterIsInstance<EditorBlock.Text>().lastOrNull()?.id
                s.copy(
                    blocks = list,
                    focusedBlockId = nextFocus,
                    focusRequestToken = s.focusRequestToken + 1
                )
            } else {
                s
            }
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun addBlockAfter(type: RichBlockType) {
        val newBlock = EditorBlock.Text(type = type)
        _state.update { s ->
            val list = s.blocks.toMutableList()
            val targetIdx = list.indexOfFirst { it.id == s.focusedBlockId }
            val insertAt = if (targetIdx >= 0) targetIdx + 1 else list.size
            list.add(insertAt, newBlock)
            s.copy(
                blocks = list,
                focusedBlockId = newBlock.id,
                focusRequestToken = s.focusRequestToken + 1
            )
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun createImageBlock(imagePath: String) {
        if (imagePath.isBlank() || imagePath == "null") return
        viewModelScope.launch {
            val savedPath = fileRepository.saveFile(imagePath) ?: return@launch
            val imgBlock = EditorBlock.Image(path = savedPath)
            val trailingText = EditorBlock.Text()
            _state.update { s ->
                val list = s.blocks.toMutableList()
                val targetIdx = list.indexOfFirst { it.id == s.focusedBlockId }
                val insertAt = if (targetIdx >= 0) targetIdx + 1 else list.size
                list.add(insertAt, imgBlock)
                if (insertAt == list.lastIndex) {
                    list.add(trailingText)
                }
                s.copy(blocks = list)
            }
            markDirty()
            pushSnapshotNow(_state.value)
        }
    }

    private fun deleteBlock(blockId: String) {
        val target = _state.value.blocks.firstOrNull { it.id == blockId } ?: return
        viewModelScope.launch {
            if (target is EditorBlock.Image) {
                fileRepository.deleteFile(target.path)
            }
        }
        _state.update { s ->
            val remaining = s.blocks.filterNot { it.id == blockId }
            val safeList = if (remaining.isEmpty()) listOf(EditorBlock.Text()) else remaining
            s.copy(
                blocks = safeList,
                focusedBlockId = safeList.filterIsInstance<EditorBlock.Text>().lastOrNull()?.id
            )
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun togglePin() {
        _state.update { it.copy(isPinned = !it.isPinned) }
        markDirty()
    }

    private fun exportNote(format: NoteExportFormat, targetUri: Uri) {
        val doc = convertEditorToDomainDocument(_state.value)
        _state.update { it.copy(showExportSheet = false, exportStatusMessage = "Exporting…") }
        viewModelScope.launch {
            val result = noteTransferManager.exportNote(doc, format, targetUri)
            _state.update { it.copy(exportStatusMessage = result.message) }
        }
    }

    private fun setColorTheme(colorKey: String?) {
        _state.update { it.copy(colorKey = colorKey, showColorPicker = false) }
        markDirty()
    }

    private fun setReminder(triggerAtMillis: Long, title: String, description: String) {
        val cleanTitle = title.trim().ifBlank { null }
        val cleanDescription = description.trim().ifBlank { null }
        _state.update {
            it.copy(
                reminderAt = triggerAtMillis,
                reminderTitle = cleanTitle,
                reminderDescription = cleanDescription,
                showReminderDialog = false
            )
        }
        val doc = convertEditorToDomainDocument(_state.value)
        reminderScheduler.schedule(
            alarmId = "note_${doc.id}",
            title = doc.reminderTitle ?: doc.title,
            preview = doc.reminderDescription ?: doc.plainPreview,
            triggerAtMillis = triggerAtMillis,
            targetDocumentId = doc.id
        )
        markDirty()
    }

    private fun clearReminder() {
        val docId = _state.value.documentId
        _state.update {
            it.copy(
                reminderAt = null,
                reminderTitle = null,
                reminderDescription = null,
                showReminderDialog = false
            )
        }
        reminderScheduler.cancel("note_$docId")
        markDirty()
    }

    // ---------------------------------------------------------------------------
    // Find & Replace
    // ---------------------------------------------------------------------------

    private fun toggleFindBar() {
        _state.update { s ->
            val opening = !s.showFindBar
            if (!opening) {
                s.copy(showFindBar = false, findQuery = "", replaceQuery = "", matchCount = 0, activeMatchGlobalIndex = -1)
            } else {
                s.copy(showFindBar = true)
            }
        }
    }

    private fun totalMatches(blocks: List<EditorBlock>, query: String): Int =
        if (query.isEmpty()) 0
        else blocks.filterIsInstance<EditorBlock.Text>()
            .sumOf { AttrTextOps.findMatches(it.value.text, query).size }

    private fun updateFindQuery(query: String) {
        _state.update { s ->
            val count = totalMatches(s.blocks, query)
            s.copy(
                findQuery = query,
                matchCount = count,
                activeMatchGlobalIndex = if (count > 0) 0 else -1
            )
        }
    }

    private fun stepMatch(delta: Int) {
        _state.update { s ->
            if (s.matchCount == 0) return@update s
            val next = (s.activeMatchGlobalIndex + delta + s.matchCount) % s.matchCount
            s.copy(activeMatchGlobalIndex = next)
        }
    }

    private fun replaceCurrentMatch() {
        val s = _state.value
        if (s.findQuery.isEmpty() || s.matchCount == 0 || s.activeMatchGlobalIndex < 0) return
        var seen = 0
        var replaced = false
        val newBlocks = s.blocks.map { block ->
            if (replaced || block !is EditorBlock.Text) return@map block
            val matches = AttrTextOps.findMatches(block.value.text, s.findQuery)
            val localIdx = s.activeMatchGlobalIndex - seen
            if (localIdx in matches.indices) {
                val range = matches[localIdx]
                val newText = block.value.text.replaceRange(range.start, range.end, s.replaceQuery)
                val newMarks = AttrTextOps.remark(block.value.text, block.marks, newText)
                replaced = true
                block.copy(
                    value = TextFieldValue(newText, TextRange(range.start + s.replaceQuery.length)),
                    marks = newMarks
                )
            } else {
                seen += matches.size
                block
            }
        }
        val newCount = totalMatches(newBlocks, s.findQuery)
        _state.update {
            it.copy(
                blocks = newBlocks,
                matchCount = newCount,
                activeMatchGlobalIndex = if (newCount == 0) -1 else it.activeMatchGlobalIndex.coerceIn(0, newCount - 1)
            )
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    private fun replaceAllMatches() {
        val s = _state.value
        if (s.findQuery.isEmpty() || s.matchCount == 0) return
        val newBlocks = s.blocks.map { block ->
            if (block !is EditorBlock.Text) return@map block
            val matches = AttrTextOps.findMatches(block.value.text, s.findQuery).asReversed()
            if (matches.isEmpty()) return@map block
            var t = block.value.text
            var m = if (block.marks.size == t.length) block.marks else IntArray(t.length)
            matches.forEach { range ->
                val updated = t.replaceRange(range.start, range.end, s.replaceQuery)
                m = AttrTextOps.remark(t, m, updated)
                t = updated
            }
            block.copy(value = TextFieldValue(t, TextRange(t.length)), marks = m)
        }
        _state.update {
            it.copy(blocks = newBlocks, matchCount = 0, activeMatchGlobalIndex = -1)
        }
        markDirty()
        pushSnapshotNow(_state.value)
    }

    // ---------------------------------------------------------------------------
    // Undo / Redo
    // ---------------------------------------------------------------------------

    private fun scheduleSnapshot() {
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            delay(450)
            pushSnapshotNow(_state.value)
        }
    }

    private fun pushSnapshotNow(s: DocumentEditorState) {
        val snap = EditorSnapshot(title = s.title, blocks = s.blocks)
        if (historyIndex in undoStack.indices && undoStack[historyIndex] == snap) return
        if (historyIndex < undoStack.lastIndex) {
            undoStack.subList(historyIndex + 1, undoStack.size).clear()
        }
        undoStack.add(snap)
        if (undoStack.size > 60) {
            undoStack.removeAt(0)
        } else {
            historyIndex++
        }
        syncHistoryFlags()
    }

    private fun undo() {
        if (historyIndex <= 0) return
        historyIndex--
        applySnapshot(undoStack[historyIndex])
    }

    private fun redo() {
        if (historyIndex >= undoStack.lastIndex) return
        historyIndex++
        applySnapshot(undoStack[historyIndex])
    }

    private fun applySnapshot(snap: EditorSnapshot) {
        _state.update {
            it.copy(
                title = snap.title,
                blocks = snap.blocks,
                canUndo = historyIndex > 0,
                canRedo = historyIndex < undoStack.lastIndex
            )
        }
        markDirty()
    }

    private fun syncHistoryFlags() {
        _state.update {
            it.copy(
                canUndo = historyIndex > 0,
                canRedo = historyIndex < undoStack.lastIndex
            )
        }
    }

    // ---------------------------------------------------------------------------
    // Persistence
    // ---------------------------------------------------------------------------

    private fun markDirty() {
        dirty = true
        _state.update { it.copy(saveStatus = SaveStatus.SAVING) }
        refreshUrlPreviews(_state.value.urls)
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(350)
            persistNow()
        }
    }

    private val inFlightUrls = mutableSetOf<String>()

    private fun refreshUrlPreviews(urls: List<String>) {
        if (!appPreferences.settings.value.urlPreviewsEnabled) return
        val currentMap = _state.value.urlPreviews
        // Prune previews for URLs removed from the note
        val urlSet = urls.toSet()
        if (currentMap.keys.any { it !in urlSet }) {
            _state.update { s ->
                s.copy(urlPreviews = s.urlPreviews.filterKeys { it in urlSet })
            }
        }
        urls.forEach { url ->
            if (url in _state.value.urlPreviews || !inFlightUrls.add(url)) return@forEach
            _state.update { s ->
                s.copy(urlPreviews = s.urlPreviews + (url to UrlPreview(url = url, isLoading = true)))
            }
            viewModelScope.launch {
                try {
                    val fetched = urlPreviewFetcher.fetch(url)
                    if (url in _state.value.urls) {
                        _state.update { s ->
                            s.copy(urlPreviews = s.urlPreviews + (url to fetched))
                        }
                    }
                } finally {
                    inFlightUrls.remove(url)
                }
            }
        }
    }

    private fun flushSave() {
        autoSaveJob?.cancel()
        if (!dirty || deleted) return
        viewModelScope.launch { persistNow() }
    }

    private suspend fun persistNow() {
        if (deleted) return
        val s = _state.value
        val doc = convertEditorToDomainDocument(s)
        if (doc.isEffectivelyEmpty) {
            if (s.isExistingDocument) {
                documentRepository.deleteDocument(doc.id)
            }
            dirty = false
            _state.update { it.copy(saveStatus = SaveStatus.IDLE) }
            return
        }
        documentRepository.saveDocumentWithBlocks(doc)
        if (doc.reminderAt != null && doc.reminderAt > System.currentTimeMillis()) {
            reminderScheduler.schedule(
                alarmId = "note_${doc.id}",
                title = doc.reminderTitle ?: doc.title,
                preview = doc.reminderDescription ?: doc.plainPreview,
                triggerAtMillis = doc.reminderAt,
                targetDocumentId = doc.id
            )
        }
        dirty = false
        _state.update {
            it.copy(
                isExistingDocument = true,
                updatedAt = doc.updatedAt,
                saveStatus = SaveStatus.SAVED
            )
        }
    }

    private fun deleteDocument() {
        deleted = true
        autoSaveJob?.cancel()
        val s = _state.value
        reminderScheduler.cancel("note_${s.documentId}")
        viewModelScope.launch {
            s.blocks.filterIsInstance<EditorBlock.Image>().forEach {
                fileRepository.deleteFile(it.path)
            }
            documentRepository.deleteDocument(s.documentId)
        }
    }

    override fun onCleared() {
        autoSaveJob?.cancel()
        historyJob?.cancel()
        super.onCleared()
    }
}
