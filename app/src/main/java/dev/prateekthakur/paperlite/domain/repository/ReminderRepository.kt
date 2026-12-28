package dev.prateekthakur.paperlite.domain.repository

import dev.prateekthakur.paperlite.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun getReminders(): Flow<List<Reminder>>
    suspend fun upsertReminder(reminder: Reminder)
    suspend fun setCompleted(id: String, completed: Boolean)
    suspend fun deleteReminder(id: String)
}
