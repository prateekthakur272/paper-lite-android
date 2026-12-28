package io.github.prateekthakur272.paperlite.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.github.prateekthakur272.paperlite.MainActivity
import io.github.prateekthakur272.paperlite.R
import timber.log.Timber

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return
        val alarmId = intent.getStringExtra(EXTRA_ALARM_ID)
            ?: intent.getStringExtra(EXTRA_DOCUMENT_ID)
            ?: return
        val documentId = intent.getStringExtra(EXTRA_DOCUMENT_ID)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Reminder" }
        val preview = intent.getStringExtra(EXTRA_PREVIEW).orEmpty().ifBlank {
            if (documentId != null) "Tap to open note" else "Tap to view reminders"
        }

        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (documentId != null) {
                putExtra(EXTRA_DOCUMENT_ID, documentId)
            } else {
                putExtra(EXTRA_OPEN_REMINDERS, true)
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            alarmId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.reminder)
            .setContentTitle(title)
            .setContentText(preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(preview))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Timber.w("POST_NOTIFICATIONS not granted; skipping reminder notification")
            return
        }

        NotificationManagerCompat.from(context).notify(alarmId.hashCode(), notification)
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Note Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Scheduled reminders and alerts"
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_REMIND = "io.github.prateekthakur272.paperlite.ACTION_NOTE_REMINDER"
        const val CHANNEL_ID = "note_reminders"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_DOCUMENT_ID = "extra_document_id"
        const val EXTRA_OPEN_REMINDERS = "extra_open_reminders"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_PREVIEW = "extra_preview"
    }
}
