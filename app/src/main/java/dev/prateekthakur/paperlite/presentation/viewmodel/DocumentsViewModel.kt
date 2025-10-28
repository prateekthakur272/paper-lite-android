package dev.prateekthakur.paperlite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentsViewModel @Inject constructor(private val documentRepository: DocumentRepository) : ViewModel() {
    private val _state = MutableStateFlow(DocumentsState())
    val state = _state.asStateFlow()

    operator fun invoke(action: DocumentsAction) {
        Timber.d(action.toString())
        when (action) {
            DocumentsAction.LOAD -> loadDocuments()
        }
    }

    private fun loadDocuments() {
        viewModelScope.launch {
            documentRepository.getDocuments().collect {
                _state.value = _state.value.copy(documents = it)
            }
        }
    }
}