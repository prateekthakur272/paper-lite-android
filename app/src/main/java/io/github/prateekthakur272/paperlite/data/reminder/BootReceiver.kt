package io.github.prateekthakur272.paperlite.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import io.github.prateekthakur272.paperlite.data.room.dao.DocumentDao
import io.github.prateekthakur272.paperlite.data.room.dao.ReminderDao
import io.github.prateekthakur272.paperlite.data.room.entity.toDomain
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var documentDao: DocumentDao

    @Inject
    lateinit var reminderDao: ReminderDao

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val upcoming = documentDao.getUpcomingReminders(now)
                upcoming.forEach { docWithContent ->
                    val doc = docWithContent.toDomain()
                    val trigger = doc.reminderAt ?: return@forEach
                    reminderScheduler.schedule(
                        alarmId = "note_${doc.id}",
                        title = doc.reminderTitle?.ifBlank { null } ?: doc.title,
                        preview = doc.reminderDescription?.ifBlank { null } ?: doc.plainPreview,
                        triggerAtMillis = trigger,
                        targetDocumentId = doc.id
                    )
                }
                reminderDao.getUpcomingReminders(now).forEach { r ->
                    reminderScheduler.schedule(
                        alarmId = "rem_${r.id}",
                        title = r.title,
                        preview = r.description.orEmpty(),
                        triggerAtMillis = r.triggerAt,
                        targetDocumentId = r.documentId
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
