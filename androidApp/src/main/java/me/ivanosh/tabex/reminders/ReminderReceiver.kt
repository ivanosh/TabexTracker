package me.ivanosh.tabex.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import me.ivanosh.tabex.tabexCourse

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val course = context.tabexCourse
        when (intent.action) {
            ACTION_REMIND -> {
                // Неточный будильник мог сработать раньше срока — тогда просто перепланируем.
                val dose = course.doseDueNow()
                if (dose != null) {
                    Notifications.showDoseReminder(context, dose.courseDay, dose.index, dose.pillsInDay)
                }
                // Планирует повтор, пока таблетка не отмечена.
                course.rescheduleReminders(justReminded = dose != null)
            }
            ACTION_RETRY -> Notifications.showRetryReminder(context)
            ACTION_TAKE -> {
                Notifications.cancelDoseReminder(context)
                course.takePill()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "me.ivanosh.tabex.REMIND"
        const val ACTION_TAKE = "me.ivanosh.tabex.TAKE"
        const val ACTION_RETRY = "me.ivanosh.tabex.RETRY"
    }
}
