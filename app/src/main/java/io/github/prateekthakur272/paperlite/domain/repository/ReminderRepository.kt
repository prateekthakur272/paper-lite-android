package io.github.prateekthakur272.paperlite.domain.repository

import io.github.prateekthakur272.paperlite.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun getReminders(): Flow<List<Reminder>>
    suspend fun upsertReminder(reminder: Reminder)
    suspend fun setCompleted(id: String, completed: Boolean)
    suspend fun deleteReminder(id: String)
}
