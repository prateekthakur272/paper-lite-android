package dev.prateekthakur.paperlite.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.ContentBlockType

@Entity(
    tableName = "content_blocks",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["document_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ContentBlockEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "document_id") val documentId: String,
    val type: ContentBlockType,
    val data: String?,
    val createdAt: Long,
    val updatedAt: Long,
)


fun ContentBlockEntity.toDomain() = ContentBlock(
    id = id,
    type = type,
    data = data,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ContentBlock.toEntity(documentId: String) = ContentBlockEntity(
    id = id,
    documentId = documentId,
    type = type,
    data = data,
    createdAt = createdAt,
    updatedAt = updatedAt
)