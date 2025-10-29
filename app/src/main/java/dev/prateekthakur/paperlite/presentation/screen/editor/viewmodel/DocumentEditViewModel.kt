package dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.prateekthakur.paperlite.domain.model.ContentBlock
import dev.prateekthakur.paperlite.domain.model.ContentBlockType
import dev.prateekthakur.paperlite.domain.model.Document
import dev.prateekthakur.paperlite.domain.repository.DocumentRepository
import dev.prateekthakur.paperlite.domain.repository.FileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DocumentEditViewModel @Inject constructor(
    private val documentRepository: DocumentRepository,
    private val fileRepository: FileRepository
) :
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
            is DocumentEditIntent.CreateImageBlock -> createImageBlock(intent.imagePath)
            is DocumentEditIntent.DeleteImageBlock -> deleteImageBlock(intent.blockId)
            DocumentEditIntent.Delete -> delete()
            DocumentEditIntent.Save -> save()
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
            _state.value = documentRepository.getDocumentById(id).filterNotNull().first()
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
            it.copy(blocks = it.blocks.filter { block -> block.id != blockId })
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

    private fun delete() {
        viewModelScope.launch {
            documentRepository.deleteDocument(state.value.id)
        }
    }

    private fun createImageBlock(imagePath: String) {
        viewModelScope.launch {
            val imageFile = fileRepository.saveFile(imagePath)
            if (imageFile != null) {
                val block = ContentBlock(ContentBlockType.IMAGE, imageFile)
                createBlock(0, block)
            }
        }
    }

    private fun deleteImageBlock(blockId: String) {
        viewModelScope.launch {
            val block = state.value.blocks.firstOrNull { it.id == blockId }
            if(block != null) {
                fileRepository.deleteFile(block.data)
                deleteBlock(blockId)
            }
        }
    }
}