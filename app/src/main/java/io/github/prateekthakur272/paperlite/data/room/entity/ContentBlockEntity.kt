package io.github.prateekthakur272.paperlite.data.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.prateekthakur272.paperlite.domain.model.ContentBlock
import io.github.prateekthakur272.paperlite.domain.model.ContentBlockType

@Entity(
    tableName = "content_blocks",
    indices = [Index(value = ["document_id"])],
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
    val data: String,
    val orderIndex: Int = 0,
    val createdAt: Long,
    val updatedAt: Long,
)


fun ContentBlockEntity.toDomain() = ContentBlock(
    id = id,
    type = type,
    data = data,
    orderIndex = orderIndex,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ContentBlock.toEntity(documentId: String, orderIndex: Int = this.orderIndex) = ContentBlockEntity(
    id = id,
    documentId = documentId,
    type = type,
    data = data,
    orderIndex = orderIndex,
    createdAt = createdAt,
    updatedAt = updatedAt
)