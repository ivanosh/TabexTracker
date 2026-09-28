package me.ivanosh.tabex.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import me.ivanosh.tabex.data.ReminderScheduler
import kotlinx.datetime.Instant

class AlarmReminderScheduler(private val context: Context) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(at: Instant?) {
        if (at == null) Notifications.cancelDoseReminder(context)
        set(pendingIntent(ReminderReceiver.ACTION_REMIND, REQUEST_CODE), at)
    }

    override fun scheduleRetry(at: Instant?) {
        set(pendingIntent(ReminderReceiver.ACTION_RETRY, RETRY_REQUEST_CODE), at)
    }

    private fun set(pending: PendingIntent, at: Instant?) {
        alarmManager.cancel(pending)
        if (at == null) return
        val triggerAt = at.toEpochMilliseconds()
        if (canScheduleExact(alarmManager)) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun pendingIntent(action: String, requestCode: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, ReminderReceiver::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    companion object {
        private const val REQUEST_CODE = 100
        private const val RETRY_REQUEST_CODE = 101

        fun canScheduleExact(alarmManager: AlarmManager): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }
}
