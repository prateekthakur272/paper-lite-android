package dev.prateekthakur.paperlite.presentation.viewmodel

import dev.prateekthakur.paperlite.domain.model.Document

data class DocumentsState(
    val documents: List<Document> = emptyList(),
    val selectedDocumentsId: List<String> = emptyList(),
)
