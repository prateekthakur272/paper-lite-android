package io.github.prateekthakur272.paperlite.data.repository

import io.github.prateekthakur272.paperlite.data.room.dao.ReminderDao
import io.github.prateekthakur272.paperlite.data.room.entity.toDomain
import io.github.prateekthakur272.paperlite.data.room.entity.toEntity
import io.github.prateekthakur272.paperlite.domain.model.Reminder
import io.github.prateekthakur272.paperlite.domain.repository.ReminderRepository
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
