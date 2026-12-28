package dev.prateekthakur.paperlite.domain.reminder

interface ReminderScheduler {
    fun schedule(documentId: String, title: String, preview: String, triggerAtMillis: Long)
    fun cancel(documentId: String)
}
