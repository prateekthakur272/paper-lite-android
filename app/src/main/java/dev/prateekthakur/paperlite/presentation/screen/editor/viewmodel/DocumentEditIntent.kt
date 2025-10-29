package dev.prateekthakur.paperlite.presentation.screen.editor.viewmodel

import dev.prateekthakur.paperlite.domain.model.ContentBlock

sealed class DocumentEditIntent {
    data object Save: DocumentEditIntent()
    data object Delete: DocumentEditIntent()
    data class OpenDocument(val id: String): DocumentEditIntent()
    data class CreateBlock(val index: Int, val block: ContentBlock): DocumentEditIntent()
    data class UpdateBlock(val block: ContentBlock): DocumentEditIntent()
    data class DeleteBlock(val blockId: String): DocumentEditIntent()
    data class UpdateTitle(val title: String): DocumentEditIntent()
    data class CreateImageBlock(val imagePath: String): DocumentEditIntent()
    data class DeleteImageBlock(val blockId: String): DocumentEditIntent()
}