package dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentEditViewModel @Inject constructor(private val documentRepository: DocumentRepository) :
    ViewModel() {

    private val _state = MutableStateFlow(Document())
    val state = _state.asStateFlow()

    operator fun invoke(intent: DocumentEditIntent) {
        Timber.Forest.d("Intent: $intent")
        when (intent) {
            is DocumentEditIntent.CreateBlock -> createBlock(intent.index, intent.block)
            is DocumentEditIntent.UpdateBlock -> updateBlock(intent.block)
            is DocumentEditIntent.DeleteBlock -> deleteBlock(intent.blockId)
            is DocumentEditIntent.UpdateTitle -> updateTitle(intent.title)
            is DocumentEditIntent.OpenDocument -> openDocument(intent.id)
            DocumentEditIntent.Delete -> delete()
            DocumentEditIntent.Save -> save()
            DocumentEditIntent.Draft -> {}
        }
    }

    private var autoSaveJob: Job? = null

    private fun scheduleSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(300)
            save()
        }
    }

    private fun openDocument(id: String) {
        viewModelScope.launch {
            documentRepository.getDocumentById(id).filterNotNull().collect {
                _state.value = it
            }
        }
    }

    private fun updateTitle(title: String) {
        _state.update { it.copy(title = title) }
        scheduleSave()
    }

    private fun createBlock(index: Int, block: ContentBlock) {
        _state.update { it.copy(blocks = it.blocks + block) }
        scheduleSave()
    }

    private fun updateBlock(block: ContentBlock) {
        _state.update { old ->
            old.copy(blocks = old.blocks.map {
                if (block.id == it.id) block else it
            })
        }
        scheduleSave()
    }

    private fun deleteBlock(blockId: String) {
        _state.update {
            it.copy(blocks = it.blocks.filter { block-> block.id != blockId })
        }
        scheduleSave()
    }

    private fun save() {
        viewModelScope.launch {
            documentRepository.addDocument(_state.value)
            state.value.blocks.forEach {
                documentRepository.createBlock(state.value.id, it)
            }
        }
    }

    private fun delete(){
        viewModelScope.launch {
            documentRepository.deleteDocument(state.value.id)
        }
    }
}