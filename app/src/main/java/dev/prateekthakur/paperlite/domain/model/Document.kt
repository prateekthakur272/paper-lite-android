package dev.prateekthakur.paperlite.domain.model

data class Document(
    val id: String,
    val title: String,
    val blocks: List<ContentBlock>,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
