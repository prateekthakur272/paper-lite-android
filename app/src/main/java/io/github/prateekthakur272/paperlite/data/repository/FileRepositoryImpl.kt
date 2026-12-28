package io.github.prateekthakur272.paperlite.data.repository

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.net.toUri
import io.github.prateekthakur272.paperlite.domain.repository.FileRepository
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID
import javax.inject.Inject

class FileRepositoryImpl @Inject constructor(
    private val context: Context
) : FileRepository {

    override suspend fun saveFile(filePath: String): String? {
        Timber.d("📁 FileRepositoryImpl: Saving file from $filePath")

        return try {
            val uri = filePath.toUri()
            val targetDir = context.filesDir
            val extension = resolveExtension(uri, filePath)
            val newFileName = "${UUID.randomUUID()}.$extension"
            val destFile = File(targetDir, newFileName)

            val savedPath = if (uri.scheme == "content") {
                saveContentUriToFile(uri, destFile)
            } else {
                copyLocalFile(filePath, destFile)
            }

            if (savedPath != null) {
                Timber.i("✅ FileRepositoryImpl: File saved successfully at $savedPath")
            } else {
                Timber.e("❌ FileRepositoryImpl: File save failed for $filePath")
            }

            savedPath
        } catch (e: Exception) {
            Timber.e(e, "❌ FileRepositoryImpl: Failed to save file at $filePath")
            null
        }
    }

    override suspend fun deleteFile(filePath: String) {
        Timber.d("🗑 FileRepositoryImpl: Deleting file at $filePath")
        try {
            val file = File(filePath)
            if (file.exists() && file.delete()) {
                Timber.i("✅ FileRepositoryImpl: File deleted successfully -> $filePath")
            } else {
                Timber.w("⚠️ FileRepositoryImpl: File not found or failed to delete -> $filePath")
            }
        } catch (e: Exception) {
            Timber.e(e, "❌ FileRepositoryImpl: Failed to delete file at $filePath")
        }
    }

    private fun saveContentUriToFile(uri: Uri, destFile: File): String? {
        return try {
            val resolver = context.contentResolver
            val inputStream: InputStream =
                resolver.openInputStream(uri)
                    ?: throw IllegalStateException("Unable to open input stream for URI: $uri")

            FileOutputStream(destFile).use { output ->
                inputStream.copyTo(output)
            }

            Timber.d("📥 FileRepositoryImpl: Saved content URI to ${destFile.absolutePath}")
            destFile.absolutePath
        } catch (e: Exception) {
            Timber.e(e, "❌ FileRepositoryImpl: Failed to save content URI $uri")
            null
        }
    }

    private fun resolveExtension(uri: Uri, rawPath: String): String {
        if (uri.scheme == "content") {
            val mimeType = context.contentResolver.getType(uri)
            val fromMime = mimeType?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            if (!fromMime.isNullOrBlank()) return fromMime
        }
        return File(rawPath).extension.ifEmpty { "jpg" }
    }

    private fun copyLocalFile(sourcePath: String, destFile: File): String? {
        return try {
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists()) {
                Timber.e("❌ FileRepositoryImpl: Source file not found at $sourcePath")
                return null
            }

            sourceFile.copyTo(destFile, overwrite = true)
            Timber.d("📤 FileRepositoryImpl: Copied local file to ${destFile.absolutePath}")
            destFile.absolutePath
        } catch (e: Exception) {
            Timber.e(e, "❌ FileRepositoryImpl: Failed to copy file from $sourcePath")
            null
        }
    }
}