package dev.prateekthakur.paperlite.domain.model

import java.util.UUID

data class ContentBlock(
    val type: ContentBlockType,
    val data: String,
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
