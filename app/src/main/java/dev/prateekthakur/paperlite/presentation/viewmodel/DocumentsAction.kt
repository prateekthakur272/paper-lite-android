package dev.prateekthakur.paperlite.presentation.viewmodel

sealed class DocumentsAction {
    data object LOAD: DocumentsAction()
}