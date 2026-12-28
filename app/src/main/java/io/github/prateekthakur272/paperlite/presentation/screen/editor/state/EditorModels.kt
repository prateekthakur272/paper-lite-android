package io.github.prateekthakur272.paperlite.presentation.screen.editor.state

import androidx.compose.ui.text.input.TextFieldValue
import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.domain.markdown.ParsedBlock
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.domain.model.UrlPreview
import java.util.UUID

enum class SaveStatus { IDLE, SAVING, SAVED }

sealed interface EditorBlock {
    val id: String

    data class Text(
        override val id: String = UUID.randomUUID().toString(),
        val type: RichBlockType = RichBlockType.PARAGRAPH,
        val indent: Int = 0,
        val checked: Boolean = false,
        val value: TextFieldValue = TextFieldValue(""),
        val marks: IntArray = IntArray(value.text.length),
        val pendingMark: Int? = null
    ) : EditorBlock {
        fun toParsedBlock(): ParsedBlock = ParsedBlock(
            type = type,
            indent = indent,
            checked = checked,
            text = value.text,
            marks = if (marks.size == value.text.length) marks else IntArray(value.text.length)
        )

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Text) return false
            return id == other.id &&
                type == other.type &&
                indent == other.indent &&
                checked == other.checked &&
                value == other.value &&
                pendingMark == other.pendingMark &&
                marks.contentEquals(other.marks)
        }

        override fun hashCode(): Int {
            var result = id.hashCode()
            result = 31 * result + type.hashCode()
            result = 31 * result + indent
            result = 31 * result + checked.hashCode()
            result = 31 * result + value.hashCode()
            result = 31 * result + (pendingMark ?: 0)
            result = 31 * result + marks.contentHashCode()
            return result
        }
    }

    data class Image(
        override val id: String = UUID.randomUUID().toString(),
        val path: String
    ) : EditorBlock
}

data class EditorSnapshot(
    val title: String,
    val blocks: List<EditorBlock>
)

data class DocumentEditorState(
    val documentId: String = UUID.randomUUID().toString(),
    val title: String = "",
    val blocks: List<EditorBlock> = listOf(EditorBlock.Text()),
    val isPinned: Boolean = false,
    val colorKey: String? = null,
    val reminderAt: Long? = null,
    val reminderTitle: String? = null,
    val reminderDescription: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val focusedBlockId: String? = null,
    val focusRequestToken: Int = 0,
    val saveStatus: SaveStatus = SaveStatus.IDLE,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val fontSizeSp: Float = 15f,
    val showColorPicker: Boolean = false,
    val showReminderDialog: Boolean = false,
    val showExportSheet: Boolean = false,
    val exportStatusMessage: String? = null,
    val showFindBar: Boolean = false,
    val findQuery: String = "",
    val replaceQuery: String = "",
    val matchCount: Int = 0,
    val activeMatchGlobalIndex: Int = -1,
    val isExistingDocument: Boolean = false,
    val urlPreviewsEnabled: Boolean = true,
    val urlPreviews: Map<String, UrlPreview> = emptyMap()
) {
    val focusedTextBlock: EditorBlock.Text?
        get() = blocks.filterIsInstance<EditorBlock.Text>()
            .firstOrNull { it.id == focusedBlockId }
            ?: blocks.filterIsInstance<EditorBlock.Text>().lastOrNull()

    val activeFormatMask: Int
        get() = focusedTextBlock?.let {
            AttrTextOps.activeMask(it.value, it.marks, it.pendingMark)
        } ?: 0

    val wordCount: Int
        get() = blocks.filterIsInstance<EditorBlock.Text>()
            .sumOf { b ->
                val trimmed = b.value.text.trim()
                if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
            }

    val tags: List<String>
        get() = NoteMarkdownCodec.extractTags(
            blocks.filterIsInstance<EditorBlock.Text>().map { it.toParsedBlock() }
        )

    val urls: List<String>
        get() = NoteMarkdownCodec.extractUrls(
            blocks.filterIsInstance<EditorBlock.Text>().map { it.toParsedBlock() }
        )

    fun toShareMarkdown(): String = buildString {
        if (title.isNotBlank()) {
            appendLine("# $title")
            appendLine()
        }
        val parsed = blocks.filterIsInstance<EditorBlock.Text>().map { it.toParsedBlock() }
        val md = NoteMarkdownCodec.serialize(parsed).trim()
        if (md.isNotEmpty()) appendLine(md)
    }.trim()
}
