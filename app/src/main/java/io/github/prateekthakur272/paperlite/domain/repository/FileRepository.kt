package io.github.prateekthakur272.paperlite.domain.repository

interface FileRepository {

    suspend fun saveFile(filePath: String): String?

    suspend fun deleteFile(filePath: String)
}