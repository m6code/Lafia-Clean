package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.LafiaCleanApp
import com.example.core.DateMath

class SanitationSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? LafiaCleanApp ?: return Result.failure()
        val repository = app.container.repository
        val prefs = repository.currentPreferences()

        val summary = repository.refreshAllSources()

        if (prefs.notifyOnExemptions && summary.newExemptionNotices.isNotEmpty()) {
            val first = summary.newExemptionNotices.first()
            val extraCount = summary.newExemptionNotices.size - 1
            val body = if (extraCount > 0) {
                "${first.title} (+$extraCount more). Tap to review the source."
            } else {
                "${first.title} (${first.sourceName}). Tap to verify."
            }
            NotificationHelper.postExemptionAlert(
                context = applicationContext,
                title = "Possible Sanitation Exemption · Lafia",
                body = body,
                notificationId = 1001 + (first.id.hashCode() and 0x7FFF) % 500,
            )
        }

        // Send a helpful heads-up the day before the last Saturday of the month
        if (prefs.notifyDayBefore) {
            val (nextY, nextM) = DateMath.nextLastSaturday()
            val key = DateMath.monthKey(nextY, nextM)
            val satMillis = DateMath.lastSaturdayStartMillis(nextY, nextM)
            val daysUntil = DateMath.daysFromToday(satMillis)
            val alreadyNotified = repository.getLastReminderMonthKey() == key
            if (daysUntil == 1 && !alreadyNotified) {
                val override = repository.getOverrideForMonth(key)
                val dateLabel = DateMath.formatFullDate(satMillis)
                if (override?.isExempt == true) {
                    NotificationHelper.postSaturdayReminder(
                        context = applicationContext,
                        title = "Tomorrow: No Sanitation Logged",
                        body = "$dateLabel is marked exempt from ${override.stationOrSource}. Verify locally before moving early.",
                    )
                } else {
                    NotificationHelper.postSaturdayReminder(
                        context = applicationContext,
                        title = "Last Saturday Tomorrow · Lafia",
                        body = "$dateLabel is normally Sanitation Saturday (7–10 AM). Listen to NBS 97.1 FM for any exemption notice.",
                    )
                }
                repository.setLastReminderMonthKey(key)
            }
        }

        return if (summary.succeededSources > 0 || summary.failedSources == 0) {
            Result.success()
        } else {
            Result.retry()
        }
    }
}
