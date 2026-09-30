package me.ivanosh.tabex.domain

import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/** Решает, когда должно сработать следующее напоминание, с учётом повторов и тихих часов. */
object ReminderPlanner {

    /**
     * @param justReminded напоминание об этой таблетке только что показано — следующее нужно не раньше повтора.
     */
    fun nextTrigger(snapshot: CourseSnapshot, settings: ReminderSettings, timeZone: TimeZone, justReminded: Boolean = false): Instant? {
        if (!settings.enabled) return null
        val dose = snapshot.nextDose ?: return null
        val now = snapshot.now
        // Неточный будильник мог сработать чуть раньше срока — после показа не звоним второй раз в то же время.
        if (dose.at > now && !(justReminded && dose.at <= now + 2.minutes)) return dose.at

        // Таблетка просрочена: повторяем, но не ночью (от отбоя до первой таблетки). Иначе ждём утра —
        // так напоминания не пропадут, даже если повторы выключены.
        if (settings.repeatMinutes > 0) {
            val repeat = now + settings.repeatMinutes.minutes
            if (!isQuiet(repeat, settings, timeZone)) return repeat
        }
        return nextWake(now, settings, timeZone)
    }

    /** Ночь: от отбоя до подъёма (отбой может быть и после полуночи). */
    fun isQuiet(at: Instant, settings: ReminderSettings, timeZone: TimeZone): Boolean {
        val time = at.toLocalDateTime(timeZone).time
        val minutes = time.hour * 60 + time.minute
        val bed = settings.bedMinutes
        val wake = settings.wakeMinutes
        return if (bed > wake) minutes >= bed || minutes < wake else minutes >= bed && minutes < wake
    }

    private fun nextWake(now: Instant, settings: ReminderSettings, timeZone: TimeZone): Instant {
        val today = now.toLocalDateTime(timeZone).date
        val wakeToday = CourseCalculator.atMinutes(today, settings.wakeMinutes, timeZone)
        return if (wakeToday > now) {
            wakeToday
        } else {
            CourseCalculator.atMinutes(
                today.plus(DatePeriod(days = 1)),
                settings.wakeMinutes,
                timeZone
            )
        }
    }
}
