package dev.prateekthakur.paperlite.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.prateekthakur.paperlite.data.room.entity.DocumentEntity
import dev.prateekthakur.paperlite.data.room.entity.DocumentWithContent
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Transaction
    @Query("SELECT * FROM documents ORDER BY createdAt ASC")
    fun getDocuments(): Flow<List<DocumentWithContent>>

    @Transaction
    @Query("SELECT * FROM documents WHERE id = :id")
    fun getDocumentById(id: String): Flow<DocumentWithContent?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity)

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocument(id: String)
}