package dev.prateekthakur.paperlite.domain.model

data class Page(
    val id: String,
    val contents: List<ContentBlock>,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
