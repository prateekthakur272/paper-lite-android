package io.github.prateekthakur272.paperlite.presentation.screen.documents.viewmodel

import io.github.prateekthakur272.paperlite.domain.model.Document

enum class NoteFilterType { ALL, PINNED, REMINDERS, CHECKLIST, IMAGES }

enum class NoteSortType(val label: String) {
    UPDATED("Recently updated"),
    CREATED("Date created"),
    TITLE("Title (A–Z)")
}

data class DocumentsState(
    val documents: List<Document> = emptyList(),
    val selectedDocumentsId: List<String> = emptyList(),
    val searchQuery: String = "",
    val filter: NoteFilterType = NoteFilterType.ALL,
    val sortBy: NoteSortType = NoteSortType.UPDATED,
    val selectedTag: String? = null,
    val isGridView: Boolean = true,
    val isLoading: Boolean = true
) {
    val pinnedCount: Int get() = documents.count { it.isPinned }
    val reminderCount: Int get() = documents.count { it.reminderAt != null }
    val checklistCount: Int get() = documents.count { it.todos.isNotEmpty() }
    val imageCount: Int get() = documents.count { it.hasImages }

    val filteredDocuments: List<Document>
        get() {
            var list = documents
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter { doc ->
                    doc.title.lowercase().contains(q) ||
                        doc.combinedMarkdown.lowercase().contains(q) ||
                        doc.tags.any { it.lowercase().contains(q) }
                }
            }
            list = when (filter) {
                NoteFilterType.ALL -> list
                NoteFilterType.PINNED -> list.filter { it.isPinned }
                NoteFilterType.REMINDERS -> list.filter { it.reminderAt != null }
                NoteFilterType.CHECKLIST -> list.filter { it.todos.isNotEmpty() }
                NoteFilterType.IMAGES -> list.filter { it.hasImages }
            }
            if (selectedTag != null) {
                list = list.filter { it.tags.contains(selectedTag) }
            }
            val comparator = when (sortBy) {
                NoteSortType.UPDATED -> compareByDescending<Document> { it.updatedAt }
                NoteSortType.CREATED -> compareByDescending { it.createdAt }
                NoteSortType.TITLE -> compareBy { it.title.lowercase() }
            }
            return list.sortedWith(
                compareByDescending<Document> { it.isPinned }.then(comparator)
            )
        }
}
