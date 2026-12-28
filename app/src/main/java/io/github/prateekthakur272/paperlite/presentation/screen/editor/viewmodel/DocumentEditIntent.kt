package io.github.prateekthakur272.paperlite.presentation.screen.editor.viewmodel

import android.net.Uri
import androidx.compose.ui.text.input.TextFieldValue
import io.github.prateekthakur272.paperlite.data.backup.NoteExportFormat
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType

sealed interface DocumentEditIntent {
    data class OpenDocument(val id: String) : DocumentEditIntent
    data class UpdateTitle(val title: String) : DocumentEditIntent
    data class FocusBlock(val blockId: String) : DocumentEditIntent
    data class UpdateTextValue(val blockId: String, val value: TextFieldValue) : DocumentEditIntent
    data class ToggleFormatMark(val bit: Int) : DocumentEditIntent
    data object ClearFormatMarks : DocumentEditIntent
    data class SetBlockType(val type: RichBlockType) : DocumentEditIntent
    data class ToggleTodoChecked(val blockId: String) : DocumentEditIntent
    data class IndentBlock(val delta: Int) : DocumentEditIntent
    data class SplitBlockOnEnter(val blockId: String) : DocumentEditIntent
    data class MergeOrDeleteOnBackspace(val blockId: String) : DocumentEditIntent
    data class AddBlockAfter(val type: RichBlockType) : DocumentEditIntent
    data class CreateImageBlock(val imagePath: String) : DocumentEditIntent
    data class DeleteBlock(val blockId: String) : DocumentEditIntent
    data object TogglePin : DocumentEditIntent
    data class SetColorTheme(val colorKey: String?) : DocumentEditIntent
    data object ToggleColorPicker : DocumentEditIntent
    data object ToggleReminderDialog : DocumentEditIntent
    data object ToggleExportSheet : DocumentEditIntent
    data class ExportNote(val format: NoteExportFormat, val targetUri: Uri) : DocumentEditIntent
    data object ClearExportStatus : DocumentEditIntent
    data class SetReminder(
        val triggerAtMillis: Long,
        val title: String,
        val description: String
    ) : DocumentEditIntent
    data object ClearReminder : DocumentEditIntent
    data object ToggleFindBar : DocumentEditIntent
    data class UpdateFindQuery(val query: String) : DocumentEditIntent
    data class UpdateReplaceQuery(val query: String) : DocumentEditIntent
    data object FindNext : DocumentEditIntent
    data object FindPrevious : DocumentEditIntent
    data object ReplaceCurrent : DocumentEditIntent
    data object ReplaceAll : DocumentEditIntent
    data class AdjustFontSize(val delta: Float) : DocumentEditIntent
    data object Undo : DocumentEditIntent
    data object Redo : DocumentEditIntent
    data object FlushSave : DocumentEditIntent
    data object DeleteDocument : DocumentEditIntent
}
