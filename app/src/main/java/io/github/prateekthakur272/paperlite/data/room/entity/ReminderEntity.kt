package io.github.prateekthakur272.paperlite.data.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.prateekthakur272.paperlite.domain.model.Reminder

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["document_id"])],
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["document_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String? = null,
    val triggerAt: Long,
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "document_id") val documentId: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    title = title,
    description = description,
    triggerAt = triggerAt,
    isCompleted = isCompleted,
    documentId = documentId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    title = title,
    description = description,
    triggerAt = triggerAt,
    isCompleted = isCompleted,
    documentId = documentId,
    createdAt = createdAt,
    updatedAt = updatedAt
)
