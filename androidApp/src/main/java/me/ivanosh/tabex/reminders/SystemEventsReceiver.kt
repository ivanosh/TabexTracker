package me.ivanosh.tabex.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import me.ivanosh.tabex.tabexCourse

/** Будильники сбрасываются при перезагрузке и смене времени — восстанавливаем их. */
class SystemEventsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        context.tabexCourse.rescheduleReminders()
    }
}
