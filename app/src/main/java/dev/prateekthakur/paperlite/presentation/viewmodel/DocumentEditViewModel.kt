package dev.prateekthakur.paperlite.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentEditViewModel @Inject constructor(private val documentRepository: DocumentRepository) : ViewModel() {

    private val _state = MutableStateFlow(DocumentEditState())
    val state = _state.asStateFlow()

    operator fun invoke(intent: DocumentEditIntent) {
        Timber.d("Intent: $intent")
        when (intent) {
            is DocumentEditIntent.CreateBlock -> createBlock(intent.index, intent.block)
            is DocumentEditIntent.UpdateBlock -> updateBlock(intent.block)
            is DocumentEditIntent.DeleteBlock -> deleteBlock(intent.blockId)
            is DocumentEditIntent.UpdateTitle -> updateTitle(intent.title)
            is DocumentEditIntent.OpenDocument -> openDocument(intent.id)
            DocumentEditIntent.Save -> save()
            DocumentEditIntent.Draft -> {}
        }
    }

    private fun openDocument(id: String){
        viewModelScope.launch {
            documentRepository.getDocumentById(id).collect { document ->
                if(document!= null){
                    _state.update {
                        it.copy(document = document)
                    }
                }
            }
        }
    }

    private fun updateTitle(title: String){
        _state.update { oldState ->
            val document = oldState.document.copy(title = title)
            oldState.copy(document = document)
        }
    }

    private fun createBlock(index: Int, block: ContentBlock) {
        _state.update { oldState ->
            val updatedDocument = oldState.document.copy(
                blocks = oldState.document.blocks.toMutableList().apply {
                    add(index, block)
                }
            )
            oldState.copy(document = updatedDocument)
        }
    }

    private fun updateBlock(block: ContentBlock) {
        _state.update { oldState ->
            val updatedDocument = oldState.document.copy(
                blocks = oldState.document.blocks.map { existing ->
                    if (existing.id == block.id) block else existing
                }
            )
            oldState.copy(document = updatedDocument)
        }
    }

    private fun deleteBlock(blockId: String) {
        _state.update { oldState ->
            val updatedDocument = oldState.document.copy(
                blocks = oldState.document.blocks.filterNot { it.id == blockId }
            )
            oldState.copy(document = updatedDocument)
        }
    }

    private fun save(){
        viewModelScope.launch {
            documentRepository.addDocument(_state.value.document)
        }
    }
}