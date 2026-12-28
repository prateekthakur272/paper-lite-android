package dev.prateekthakur.paperlite.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import dev.prateekthakur.paperlite.data.room.dao.DocumentDao
import dev.prateekthakur.paperlite.data.room.dao.ReminderDao
import dev.prateekthakur.paperlite.data.room.entity.toDomain
import dev.prateekthakur.paperlite.domain.reminder.ReminderScheduler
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
                        documentId = doc.id,
                        title = doc.reminderTitle?.ifBlank { null } ?: doc.title,
                        preview = doc.reminderDescription?.ifBlank { null } ?: doc.plainPreview,
                        triggerAtMillis = trigger
                    )
                }
                reminderDao.getUpcomingReminders(now).forEach { r ->
                    reminderScheduler.schedule(
                        documentId = r.documentId ?: r.id,
                        title = r.title,
                        preview = r.description.orEmpty(),
                        triggerAtMillis = r.triggerAt
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
