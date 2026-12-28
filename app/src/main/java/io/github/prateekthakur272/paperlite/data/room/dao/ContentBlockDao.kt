package io.github.prateekthakur272.paperlite.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.prateekthakur272.paperlite.data.room.entity.ContentBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentBlockDao {

    @Query("SELECT * FROM content_blocks WHERE document_id = :documentId ORDER BY orderIndex ASC, createdAt ASC")
    fun getBlocks(documentId: String): Flow<List<ContentBlockEntity>>

    @Query("SELECT * FROM content_blocks WHERE document_id = :documentId ORDER BY orderIndex ASC, createdAt ASC")
    suspend fun getBlocksOnce(documentId: String): List<ContentBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: ContentBlockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlocks(blocks: List<ContentBlockEntity>)

    @Update
    suspend fun updateBlock(block: ContentBlockEntity)

    @Query("DELETE FROM content_blocks WHERE id = :id")
    suspend fun deleteBlock(id: String)

    @Query("DELETE FROM content_blocks WHERE document_id = :documentId")
    suspend fun deleteBlocksForDocument(documentId: String)

    @Query("DELETE FROM content_blocks WHERE document_id = :documentId AND id NOT IN (:keepIds)")
    suspend fun deleteRemovedBlocks(documentId: String, keepIds: List<String>)
}