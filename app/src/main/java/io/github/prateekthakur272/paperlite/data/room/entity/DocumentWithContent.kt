package io.github.prateekthakur272.paperlite.data.room.entity

import androidx.room.Embedded
import androidx.room.Relation
import io.github.prateekthakur272.paperlite.domain.model.Document

data class DocumentWithContent(
    @Embedded val document: DocumentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "document_id"
    )
    val contentBlocks: List<ContentBlockEntity>
)


fun DocumentWithContent.toDomain(): Document {
    return Document(
        id = document.id,
        title = document.title,
        blocks = contentBlocks
            .sortedWith(compareBy({ it.orderIndex }, { it.createdAt }))
            .map { it.toDomain() },
        isPinned = document.isPinned,
        colorKey = document.colorKey,
        reminderAt = document.reminderAt,
        reminderTitle = document.reminderTitle,
        reminderDescription = document.reminderDescription,
        createdAt = document.createdAt,
        updatedAt = document.updatedAt
    )
}
