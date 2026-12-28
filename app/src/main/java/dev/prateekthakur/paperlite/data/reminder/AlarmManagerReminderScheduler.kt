package dev.prateekthakur.paperlite.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import dev.prateekthakur.paperlite.domain.reminder.ReminderScheduler
import timber.log.Timber
import javax.inject.Inject

class AlarmManagerReminderScheduler @Inject constructor(
    private val context: Context
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(
        documentId: String,
        title: String,
        preview: String,
        triggerAtMillis: Long
    ) {
        if (triggerAtMillis <= System.currentTimeMillis()) {
            cancel(documentId)
            return
        }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
            putExtra(ReminderReceiver.EXTRA_DOCUMENT_ID, documentId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title.ifBlank { "Note Reminder" })
            putExtra(ReminderReceiver.EXTRA_PREVIEW, preview.take(180))
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            documentId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()

        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
            Timber.i("Scheduled reminder for $documentId at $triggerAtMillis (exact=$canExact)")
        } catch (e: SecurityException) {
            Timber.w(e, "Exact alarm denied; falling back to inexact alarm")
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    override fun cancel(documentId: String) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            documentId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Timber.i("Cancelled reminder for $documentId")
        }
    }
}
