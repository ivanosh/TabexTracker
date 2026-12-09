package me.ivanosh.tabex

import android.app.Application
import android.content.Context
import me.ivanosh.tabex.data.CourseRepository
import me.ivanosh.tabex.data.PreferencesStore
import me.ivanosh.tabex.data.TabexCourse
import me.ivanosh.tabex.reminders.AlarmReminderScheduler
import me.ivanosh.tabex.reminders.Notifications
import me.ivanosh.tabex.update.AppUpdater
import me.ivanosh.tabex.update.createUpdater

class TabexApplication : Application() {

    val course: TabexCourse by lazy {
        TabexCourse(
            repository = CourseRepository(PreferencesStore(this)),
            scheduler = AlarmReminderScheduler(this)
        )
    }

    /** Апдейтер из GitHub Releases; `null` в сборке для F-Droid. */
    val updater: AppUpdater? by lazy { createUpdater(this) }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        course.rescheduleReminders()
    }
}

val Context.tabexCourse: TabexCourse get() = (applicationContext as TabexApplication).course

val Context.appUpdater: AppUpdater? get() = (applicationContext as TabexApplication).updater
