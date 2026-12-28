package io.github.prateekthakur272.paperlite.domain.model

import java.util.UUID

data class Reminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val triggerAt: Long,
    val isCompleted: Boolean = false,
    val documentId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
