package io.github.prateekthakur272.paperlite.presentation.screen.reminders.viewmodel

import io.github.prateekthakur272.paperlite.domain.model.Document
import io.github.prateekthakur272.paperlite.domain.model.Reminder

enum class ReminderFilterType { ALL, UPCOMING, OVERDUE, COMPLETED }

data class RemindersState(
    val reminders: List<Reminder> = emptyList(),
    val documents: List<Document> = emptyList(),
    val filter: ReminderFilterType = ReminderFilterType.ALL,
    val showSheet: Boolean = false,
    val editingReminder: Reminder? = null,
    val isLoading: Boolean = true
) {
    private val nowMs: Long get() = System.currentTimeMillis()

    val upcomingCount: Int
        get() = reminders.count { !it.isCompleted && it.triggerAt > nowMs }

    val overdueCount: Int
        get() = reminders.count { !it.isCompleted && it.triggerAt <= nowMs }

    val completedCount: Int
        get() = reminders.count { it.isCompleted }

    val documentsById: Map<String, Document>
        get() = documents.associateBy { it.id }

    val filteredReminders: List<Reminder>
        get() {
            val now = nowMs
            val list = when (filter) {
                ReminderFilterType.ALL -> reminders
                ReminderFilterType.UPCOMING -> reminders.filter { !it.isCompleted && it.triggerAt > now }
                ReminderFilterType.OVERDUE -> reminders.filter { !it.isCompleted && it.triggerAt <= now }
                ReminderFilterType.COMPLETED -> reminders.filter { it.isCompleted }
            }
            return list.sortedWith(
                compareBy<Reminder> { it.isCompleted }.thenBy { it.triggerAt }
            )
        }
}
