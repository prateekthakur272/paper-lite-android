package io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.paperlite.data.preferences.AppPreferences
import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.domain.model.ContentBlockType
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import io.github.prateekthakur272.paperlite.domain.repository.DocumentRepository
import io.github.prateekthakur272.paperlite.domain.repository.FileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentsViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val fileRepository: FileRepository,
    private val reminderScheduler: ReminderScheduler,
    appPreferences: AppPreferences
) : ViewModel() {
    private val _state = MutableStateFlow(
        DocumentsState(isGridView = appPreferences.settings.value.defaultGridView)
    )
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            documentRepository.getDocuments().collect { docs ->
                _state.update { it.copy(documents = docs, isLoading = false) }
            }
        }
    }

    operator fun invoke(action: DocumentsAction) {
        Timber.d("DocumentsAction: $action")
        when (action) {
            is DocumentsAction.ToggleSelection -> toggleSelection(action.id)
            DocumentsAction.ClearSelections -> _state.update { it.copy(selectedDocumentsId = emptyList()) }
            DocumentsAction.DeleteSelections -> deleteSelections()
            is DocumentsAction.UpdateSearch -> _state.update { it.copy(searchQuery = action.query) }
            is DocumentsAction.SetFilter -> _state.update { it.copy(filter = action.filter) }
            is DocumentsAction.SetSort -> _state.update { it.copy(sortBy = action.sortBy) }
            is DocumentsAction.SelectTag -> _state.update { it.copy(selectedTag = action.tag) }
            DocumentsAction.ToggleViewMode -> _state.update { it.copy(isGridView = !it.isGridView) }
            is DocumentsAction.TogglePin -> togglePin(action.id, action.currentlyPinned)
            is DocumentsAction.ToggleChecklistItem -> toggleChecklistItem(action.documentId, action.todoIndex)
        }
    }

    private fun toggleSelection(id: String) {
        _state.update { s ->
            val current = s.selectedDocumentsId
            s.copy(selectedDocumentsId = if (current.contains(id)) current - id else current + id)
        }
    }

    private fun deleteSelections() {
        viewModelScope.launch {
            val selectedIds = _state.value.selectedDocumentsId
            val docsToDelete = _state.value.documents.filter { selectedIds.contains(it.id) }
            docsToDelete.forEach { doc ->
                reminderScheduler.cancel("note_${doc.id}")
                doc.blocks.filter { it.type == ContentBlockType.IMAGE }.forEach { img ->
                    fileRepository.deleteFile(img.data)
                }
                documentRepository.deleteDocument(doc.id)
            }
            _state.update { it.copy(selectedDocumentsId = emptyList()) }
        }
    }

    private fun togglePin(id: String, currentlyPinned: Boolean) {
        viewModelScope.launch {
            documentRepository.setPinned(id, !currentlyPinned)
        }
    }

    private fun toggleChecklistItem(documentId: String, todoIndex: Int) {
        val doc = _state.value.documents.firstOrNull { it.id == documentId } ?: return
        var seenTodos = 0
        val updatedBlocks = doc.blocks.map { block ->
            if (block.type != ContentBlockType.TEXT) return@map block
            val count = NoteMarkdownCodec.todoLineCount(block.data)
            val localIndex = todoIndex - seenTodos
            if (localIndex in 0 until count) {
                seenTodos += count
                val result = NoteMarkdownCodec.toggleTodoAndSort(block.data, localIndex)
                if (result != null) block.copy(data = result.markdown) else block
            } else {
                seenTodos += count
                block
            }
        }
        viewModelScope.launch {
            documentRepository.saveDocumentWithBlocks(doc.copy(blocks = updatedBlocks))
        }
    }
}
