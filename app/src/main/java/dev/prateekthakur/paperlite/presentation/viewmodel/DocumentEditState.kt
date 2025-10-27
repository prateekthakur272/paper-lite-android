package dev.prateekthakur.paperlite.presentation.viewmodel

import dev.prateekthakur.paperlite.domain.model.Document

data class DocumentEditState(
    val document: Document = Document(),
    val focusedBlockId: String? = null
)
