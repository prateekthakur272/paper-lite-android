package dev.prateekthakur.paperlite.domain.model

data class ContentBlock(
    val id: String,
    val type: ContentBlockType,
    val data: String?,
    val createdAt: Long,
    val updatedAt: Long
)
