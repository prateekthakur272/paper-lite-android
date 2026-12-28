package io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel

sealed interface DocumentsAction {
    data class ToggleSelection(val id: String) : DocumentsAction
    data object ClearSelections : DocumentsAction
    data object DeleteSelections : DocumentsAction
    data class UpdateSearch(val query: String) : DocumentsAction
    data class SetFilter(val filter: NoteFilterType) : DocumentsAction
    data class SetSort(val sortBy: NoteSortType) : DocumentsAction
    data class SelectTag(val tag: String?) : DocumentsAction
    data object ToggleViewMode : DocumentsAction
    data class TogglePin(val id: String, val currentlyPinned: Boolean) : DocumentsAction
    data class ToggleChecklistItem(val documentId: String, val todoIndex: Int) : DocumentsAction
}
