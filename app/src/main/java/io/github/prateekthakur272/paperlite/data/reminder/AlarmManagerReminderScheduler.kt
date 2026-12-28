package io.github.prateekthakur272.paperlite.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import timber.log.Timber
import javax.inject.Inject

class AlarmManagerReminderScheduler @Inject constructor(
    private val context: Context
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(
        alarmId: String,
        title: String,
        preview: String,
        triggerAtMillis: Long,
        targetDocumentId: String?
    ) {
        if (triggerAtMillis <= System.currentTimeMillis()) {
            cancel(alarmId)
            return
        }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
            putExtra(ReminderReceiver.EXTRA_ALARM_ID, alarmId)
            if (targetDocumentId != null) {
                putExtra(ReminderReceiver.EXTRA_DOCUMENT_ID, targetDocumentId)
            }
            putExtra(ReminderReceiver.EXTRA_TITLE, title.ifBlank { "Reminder" })
            putExtra(ReminderReceiver.EXTRA_PREVIEW, preview.take(180))
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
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
            Timber.i("Scheduled reminder $alarmId (doc=$targetDocumentId) at $triggerAtMillis (exact=$canExact)")
        } catch (e: SecurityException) {
            Timber.w(e, "Exact alarm denied; falling back to inexact alarm")
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    override fun cancel(alarmId: String) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Timber.i("Cancelled reminder $alarmId")
        }
    }
}
