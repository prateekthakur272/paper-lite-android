package dev.prateekthakur.paperlite.domain.model

import java.util.UUID

data class Document(
    val title: String = "",
    val blocks: List<ContentBlock> = emptyList(),
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
