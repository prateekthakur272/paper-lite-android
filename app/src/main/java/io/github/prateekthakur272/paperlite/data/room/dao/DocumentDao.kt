package io.github.prateekthakur272.paperlite.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import io.github.prateekthakur272.paperlite.data.room.entity.DocumentEntity
import io.github.prateekthakur272.paperlite.data.room.entity.DocumentWithContent
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Transaction
    @Query("SELECT * FROM documents ORDER BY isPinned DESC, updatedAt DESC")
    fun getDocuments(): Flow<List<DocumentWithContent>>

    @Transaction
    @Query("SELECT * FROM documents WHERE id = :id")
    fun getDocumentById(id: String): Flow<DocumentWithContent?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity)

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("UPDATE documents SET isPinned = :pinned, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean, updatedAt: Long)

    @Transaction
    @Query("SELECT * FROM documents WHERE reminderAt IS NOT NULL AND reminderAt > :nowMs")
    suspend fun getUpcomingReminders(nowMs: Long): List<DocumentWithContent>

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocument(id: String)
}