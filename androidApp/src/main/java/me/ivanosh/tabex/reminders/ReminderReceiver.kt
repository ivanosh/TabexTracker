package me.ivanosh.tabex.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import me.ivanosh.tabex.tabexCourse
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.minutes

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val course = context.tabexCourse
        when (intent.action) {
            ACTION_REMIND -> {
                val dose = course.snapshot()?.nextDose
                // Неточный будильник мог сработать раньше срока — тогда просто перепланируем.
                if (dose != null && dose.at <= Clock.System.now() + 2.minutes) {
                    Notifications.showDoseReminder(context, dose.courseDay, dose.index, dose.pillsInDay)
                }
                // Планирует повтор, пока таблетка не отмечена.
                course.rescheduleReminders()
            }
            ACTION_TAKE -> {
                Notifications.cancelDoseReminder(context)
                course.takePill()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "me.ivanosh.tabex.REMIND"
        const val ACTION_TAKE = "me.ivanosh.tabex.TAKE"
    }
}
