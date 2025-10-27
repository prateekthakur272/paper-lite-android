package dev.prateekthakur.paperlite.domain.repository

import dev.prateekthakur.paperlite.domain.model.Document
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {

    fun getDocuments(): Flow<List<Document>>

    suspend fun getDocumentById(documentId: String): Flow<Document?>

    suspend fun addDocument(document: Document)

    suspend fun updateDocument(document: Document)

    suspend fun deleteDocument(documentId: String)
}