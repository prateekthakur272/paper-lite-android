package io.github.prateekthakur272.paperlite.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.github.prateekthakur272.paperlite.domain.model.Document

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val isPinned: Boolean = false,
    val colorKey: String? = null,
    val reminderAt: Long? = null,
    val reminderTitle: String? = null,
    val reminderDescription: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

fun Document.toEntity(): DocumentEntity {
    return DocumentEntity(
        id = id,
        title = title,
        isPinned = isPinned,
        colorKey = colorKey,
        reminderAt = reminderAt,
        reminderTitle = reminderTitle,
        reminderDescription = reminderDescription,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}