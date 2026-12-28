package io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel

import io.github.prateekthakur272.paperlite.domain.model.Reminder

sealed interface RemindersAction {
    data class SetFilter(val filter: ReminderFilterType) : RemindersAction
    data object OpenCreateSheet : RemindersAction
    data class OpenEditSheet(val reminder: Reminder) : RemindersAction
    data object DismissSheet : RemindersAction
    data class SaveReminder(
        val triggerAtMillis: Long,
        val title: String,
        val description: String,
        val documentId: String?
    ) : RemindersAction
    data class ToggleComplete(val reminder: Reminder) : RemindersAction
    data class DeleteReminder(val id: String) : RemindersAction
}
