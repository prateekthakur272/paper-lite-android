package dev.prateekthakur.paperlite.data.repository

import dev.prateekthakur.paperlite.data.room.dao.ReminderDao
import dev.prateekthakur.paperlite.data.room.entity.toDomain
import dev.prateekthakur.paperlite.data.room.entity.toEntity
import dev.prateekthakur.paperlite.domain.model.Reminder
import dev.prateekthakur.paperlite.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ReminderRepositoryRoomImpl @Inject constructor(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override fun getReminders(): Flow<List<Reminder>> =
        reminderDao.getReminders().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertReminder(reminder: Reminder) {
        reminderDao.upsertReminder(reminder.toEntity())
    }

    override suspend fun setCompleted(id: String, completed: Boolean) {
        reminderDao.setCompleted(id, completed, System.currentTimeMillis())
    }

    override suspend fun deleteReminder(id: String) {
        reminderDao.deleteReminder(id)
    }
}
