package io.github.prateekthakur272.paperlite.domain.model

import java.util.UUID

data class ContentBlock(
    val type: ContentBlockType,
    val data: String,
    val id: String = UUID.randomUUID().toString(),
    val orderIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
