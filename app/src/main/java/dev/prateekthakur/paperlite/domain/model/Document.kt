package dev.prateekthakur.paperlite.domain.model

import android.text.format.DateFormat
import java.util.UUID

data class Document(
    val title: String = "Document ${DateFormat.format("dd MMM yyyy hh:mm", System.currentTimeMillis())}",
    val blocks: List<ContentBlock> = listOf(ContentBlock(type = ContentBlockType.TEXT, data = "")),
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
