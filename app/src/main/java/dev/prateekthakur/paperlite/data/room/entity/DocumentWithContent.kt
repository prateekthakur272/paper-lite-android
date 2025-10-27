package dev.prateekthakur.paperlite.data.room.entity

import androidx.room.Embedded
import androidx.room.Relation
import dev.prateekthakur.paperlite.domain.model.Document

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
        blocks = contentBlocks.map { it.toDomain() },
        createdAt = document.createdAt,
        updatedAt = document.updatedAt
    )
}
