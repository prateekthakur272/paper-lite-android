package io.github.prateekthakur272.paperlite.domain.reminder

interface ReminderScheduler {
    fun schedule(
        alarmId: String,
        title: String,
        preview: String,
        triggerAtMillis: Long,
        targetDocumentId: String? = null
    )
    fun cancel(alarmId: String)
}
