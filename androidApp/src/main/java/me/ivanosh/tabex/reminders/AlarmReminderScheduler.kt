package me.ivanosh.tabex.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import me.ivanosh.tabex.data.ReminderScheduler
import me.ivanosh.tabex.domain.NextDose
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.minutes

class AlarmReminderScheduler(private val context: Context) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(dose: NextDose?, repeatMinutes: Int) {
        val pending = pendingIntent()
        alarmManager.cancel(pending)
        if (dose == null) {
            Notifications.cancelDoseReminder(context)
            return
        }
        val now = Clock.System.now()
        val triggerAt = when {
            dose.at > now + 1.minutes -> dose.at
            // Таблетка уже просрочена: напоминание показано, повторяем через заданный интервал.
            repeatMinutes > 0 -> now + repeatMinutes.minutes
            else -> return
        }.toEpochMilliseconds()

        if (canScheduleExact(alarmManager)) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun pendingIntent(): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_REMIND),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    companion object {
        private const val REQUEST_CODE = 100

        fun canScheduleExact(alarmManager: AlarmManager): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }
}
