package io.github.prateekthakur272.paperlite.domain.model

import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.domain.markdown.TodoItemPreview
import java.util.UUID

data class Document(
    val title: String = "",
    val blocks: List<ContentBlock> = listOf(ContentBlock(type = ContentBlockType.TEXT, data = "")),
    val id: String = UUID.randomUUID().toString(),
    val isPinned: Boolean = false,
    val colorKey: String? = null,
    val reminderAt: Long? = null,
    val reminderTitle: String? = null,
    val reminderDescription: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    /** Concatenated markdown body of all text blocks. */
    val combinedMarkdown: String
        get() = blocks
            .filter { it.type == ContentBlockType.TEXT }
            .joinToString("\n") { it.data }

    val tags: List<String>
        get() = NoteMarkdownCodec.extractTagsFromMarkdown(combinedMarkdown)

    val urls: List<String>
        get() = NoteMarkdownCodec.extractUrlsFromMarkdown(combinedMarkdown)

    val plainPreview: String
        get() = NoteMarkdownCodec.plain(combinedMarkdown)

    val todos: List<TodoItemPreview>
        get() = NoteMarkdownCodec.extractTodos(combinedMarkdown)

    val hasImages: Boolean
        get() = blocks.any { it.type == ContentBlockType.IMAGE }

    val firstImagePath: String?
        get() = blocks.firstOrNull { it.type == ContentBlockType.IMAGE }?.data

    val isEffectivelyEmpty: Boolean
        get() = title.isBlank() && blocks.all {
            it.type == ContentBlockType.TEXT && it.data.isBlank()
        }

    fun toShareMarkdown(): String = buildString {
        if (title.isNotBlank()) {
            appendLine("# $title")
            appendLine()
        }
        val body = combinedMarkdown.trim()
        if (body.isNotEmpty()) {
            appendLine(body)
        }
    }.trim()
}
