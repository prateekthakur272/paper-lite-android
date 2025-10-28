package dev.prateekthakur.paperlite.presentation.screen.documents.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import dev.prateekthakur.paperlite.presentation.screen.documents.viewmodel.DocumentsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentsViewModel @Inject constructor(private val documentRepository: DocumentRepository) : ViewModel() {
    private val _state = MutableStateFlow(DocumentsState())
    val state = _state.asStateFlow()

    operator fun invoke(action: DocumentsAction) {
        Timber.Forest.d(action.toString())
        when (action) {
            DocumentsAction.Load -> loadDocuments()
            is DocumentsAction.ToggleSelection -> toggleSelection(action.id)
            DocumentsAction.ClearSelections -> clearSelections()
            DocumentsAction.DeleteSelections -> deleteSelections()
        }
    }

    private fun loadDocuments() {
        viewModelScope.launch {
            documentRepository.getDocuments().collect {
                _state.value = _state.value.copy(documents = it)
            }
        }
    }

    private fun toggleSelection(id: String){
        _state.update { state ->
            val selections = state.selectedDocumentsId.toMutableList()
            state.copy(selectedDocumentsId = if (selections.contains(id)) selections - id else selections + id)
        }
    }

    private fun clearSelections(){
        _state.update {
            it.copy(selectedDocumentsId = emptyList())
        }
    }

    private fun deleteSelections(){
        viewModelScope.launch {
            state.value.selectedDocumentsId.forEach {
                documentRepository.deleteDocument(it)
            }
            clearSelections()
        }
    }
}