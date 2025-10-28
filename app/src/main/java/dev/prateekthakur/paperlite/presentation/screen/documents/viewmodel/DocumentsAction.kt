package dev.prateekthakur.paperlite.presentation.screen.documents.viewmodel

sealed class DocumentsAction {
    data object Load: DocumentsAction()
    data class ToggleSelection(val id: String): DocumentsAction()
    data object ClearSelections: DocumentsAction()
    data object DeleteSelections: DocumentsAction()
}