package io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.paperlite.domain.model.Reminder
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import io.github.prateekthakur272.paperlite.domain.repository.DocumentRepository
import io.github.prateekthakur272.paperlite.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val documentRepository: DocumentRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(RemindersState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            reminderRepository.getReminders().collect { list ->
                _state.update { it.copy(reminders = list, isLoading = false) }
            }
        }
        viewModelScope.launch {
            documentRepository.getDocuments().collect { docs ->
                _state.update { it.copy(documents = docs) }
            }
        }
    }

    operator fun invoke(action: RemindersAction) {
        when (action) {
            is RemindersAction.SetFilter -> _state.update { it.copy(filter = action.filter) }
            RemindersAction.OpenCreateSheet -> _state.update {
                it.copy(showSheet = true, editingReminder = null)
            }
            is RemindersAction.OpenEditSheet -> _state.update {
                it.copy(showSheet = true, editingReminder = action.reminder)
            }
            RemindersAction.DismissSheet -> _state.update {
                it.copy(showSheet = false, editingReminder = null)
            }
            is RemindersAction.SaveReminder -> saveReminder(
                triggerAtMillis = action.triggerAtMillis,
                title = action.title,
                description = action.description,
                documentId = action.documentId
            )
            is RemindersAction.ToggleComplete -> toggleComplete(action.reminder)
            is RemindersAction.DeleteReminder -> deleteReminder(action.id)
        }
    }

    private fun saveReminder(
        triggerAtMillis: Long,
        title: String,
        description: String,
        documentId: String?
    ) {
        val editing = _state.value.editingReminder
        val now = System.currentTimeMillis()
        val linkedDoc = documentId?.let { _state.value.documentsById[it] }
        val finalTitle = title.trim().ifBlank { linkedDoc?.title?.ifBlank { null } ?: "Reminder" }
        val finalDesc = description.trim().ifBlank { null }

        val reminder = if (editing != null) {
            editing.copy(
                title = finalTitle,
                description = finalDesc,
                triggerAt = triggerAtMillis,
                documentId = documentId,
                isCompleted = false,
                updatedAt = now
            )
        } else {
            Reminder(
                title = finalTitle,
                description = finalDesc,
                triggerAt = triggerAtMillis,
                documentId = documentId,
                createdAt = now,
                updatedAt = now
            )
        }

        _state.update { it.copy(showSheet = false, editingReminder = null) }
        viewModelScope.launch {
            reminderRepository.upsertReminder(reminder)
            reminderScheduler.schedule(
                alarmId = "rem_${reminder.id}",
                title = reminder.title,
                preview = reminder.description ?: linkedDoc?.plainPreview.orEmpty(),
                triggerAtMillis = reminder.triggerAt,
                targetDocumentId = reminder.documentId
            )
        }
    }

    private fun toggleComplete(reminder: Reminder) {
        val nextCompleted = !reminder.isCompleted
        viewModelScope.launch {
            reminderRepository.setCompleted(reminder.id, nextCompleted)
            val alarmId = "rem_${reminder.id}"
            if (nextCompleted) {
                reminderScheduler.cancel(alarmId)
            } else if (reminder.triggerAt > System.currentTimeMillis()) {
                val linkedDoc = reminder.documentId?.let { _state.value.documentsById[it] }
                reminderScheduler.schedule(
                    alarmId = alarmId,
                    title = reminder.title,
                    preview = reminder.description ?: linkedDoc?.plainPreview.orEmpty(),
                    triggerAtMillis = reminder.triggerAt,
                    targetDocumentId = reminder.documentId
                )
            }
        }
    }

    private fun deleteReminder(id: String) {
        _state.update { it.copy(showSheet = false, editingReminder = null) }
        viewModelScope.launch {
            reminderRepository.deleteReminder(id)
            reminderScheduler.cancel("rem_$id")
        }
    }
}
