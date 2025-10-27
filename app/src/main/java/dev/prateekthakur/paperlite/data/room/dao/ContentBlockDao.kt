package dev.prateekthakur.paperlite.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import dev.prateekthakur.paperlite.data.room.entity.ContentBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentBlockDao {

    @Query("SELECT * FROM content_blocks WHERE document_id = :documentId ORDER BY createdAt ASC")
    fun getBlocks(documentId: String): Flow<List<ContentBlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: ContentBlockEntity)

    @Update
    suspend fun updateBlock(block: ContentBlockEntity)

    @Query("DELETE FROM content_blocks WHERE id = :id")
    suspend fun deleteBlock(id: String)
}