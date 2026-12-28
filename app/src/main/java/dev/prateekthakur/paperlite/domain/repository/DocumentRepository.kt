package dev.prateekthakur.paperlite.domain.repository

import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.Document
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {

    fun getDocuments(): Flow<List<Document>>

    suspend fun getDocumentById(documentId: String): Flow<Document?>

    suspend fun addDocument(document: Document)

    suspend fun saveDocumentWithBlocks(document: Document)

    suspend fun updateDocument(document: Document)

    suspend fun setPinned(documentId: String, pinned: Boolean)

    suspend fun deleteDocument(documentId: String)

    suspend fun createBlock(documentId: String, block: ContentBlock)

    suspend fun deleteBlock(blockId: String)

    suspend fun updateBlock(documentId: String, block: ContentBlock)
}