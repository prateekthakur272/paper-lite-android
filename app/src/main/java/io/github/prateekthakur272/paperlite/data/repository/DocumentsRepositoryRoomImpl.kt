package io.github.prateekthakur272.paperlite.data.repository

import androidx.room.withTransaction
import io.github.prateekthakur272.paperlite.data.room.dao.ContentBlockDao
import io.github.prateekthakur272.paperlite.data.room.dao.DocumentDao
import io.github.prateekthakur272.paperlite.data.room.database.DocumentDatabase
import io.github.prateekthakur272.paperlite.data.room.entity.toDomain
import io.github.prateekthakur272.paperlite.data.room.entity.toEntity
import io.github.prateekthakur272.paperlite.domain.model.ContentBlock
import io.github.prateekthakur272.paperlite.domain.model.Document
import io.github.prateekthakur272.paperlite.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DocumentsRepositoryRoomImpl @Inject constructor(
    private val database: DocumentDatabase,
    private val documentDao: DocumentDao,
    private val contentBlockDao: ContentBlockDao
) : DocumentRepository {
    override fun getDocuments(): Flow<List<Document>> {
        return documentDao.getDocuments().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getDocumentById(documentId: String): Flow<Document?> {
        return documentDao.getDocumentById(documentId).map { it?.toDomain() }
    }

    override suspend fun addDocument(document: Document) {
        documentDao.insertDocument(document.toEntity())
    }

    override suspend fun saveDocumentWithBlocks(document: Document) {
        database.withTransaction {
            val now = System.currentTimeMillis()
            val updatedDoc = document.copy(updatedAt = now)
            documentDao.insertDocument(updatedDoc.toEntity())

            val blockEntities = updatedDoc.blocks.mapIndexed { index, block ->
                block.toEntity(documentId = updatedDoc.id, orderIndex = index)
            }
            if (blockEntities.isEmpty()) {
                contentBlockDao.deleteBlocksForDocument(updatedDoc.id)
            } else {
                contentBlockDao.deleteRemovedBlocks(
                    documentId = updatedDoc.id,
                    keepIds = blockEntities.map { it.id }
                )
                contentBlockDao.insertBlocks(blockEntities)
            }
        }
    }

    override suspend fun updateDocument(document: Document) {
        documentDao.updateDocument(document.toEntity())
    }

    override suspend fun setPinned(documentId: String, pinned: Boolean) {
        documentDao.setPinned(documentId, pinned, System.currentTimeMillis())
    }

    override suspend fun deleteDocument(documentId: String) {
        documentDao.deleteDocument(documentId)
    }

    override suspend fun createBlock(
        documentId: String,
        block: ContentBlock
    ) {
        contentBlockDao.insertBlock(block.toEntity(documentId))
    }

    override suspend fun deleteBlock(blockId: String) {
        contentBlockDao.deleteBlock(blockId)
    }

    override suspend fun updateBlock(documentId: String, block: ContentBlock) {
        contentBlockDao.updateBlock(block.toEntity(documentId))
    }
}
