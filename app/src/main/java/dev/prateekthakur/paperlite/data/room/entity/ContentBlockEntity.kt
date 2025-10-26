package dev.prateekthakur.paperlite.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import dev.prateekthakur.paperlite.domain.model.ContentBlockType

@Entity(
    tableName = "content_blocks",
    foreignKeys = [
        ForeignKey(
            entity = PageEntity::class,
            parentColumns = ["id"],
            childColumns = ["page_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ContentBlockEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "page_id") val pageId: String,
    val type: ContentBlockType,
    val data: String?,
    val createdAt: Long,
    val updatedAt: Long,
)