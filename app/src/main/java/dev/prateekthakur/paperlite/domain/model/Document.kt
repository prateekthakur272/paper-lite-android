package dev.prateekthakur.paperlite.domain.model

data class Document(
    val id: String,
    val title: String,
    val pages: List<Page>,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
