package dev.prateekthakur.paperlite.domain.repository

interface FileRepository {

    suspend fun saveFile(filePath: String): String?

    suspend fun deleteFile(filePath: String)
}