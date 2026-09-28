package me.ivanosh.tabex.data

import me.ivanosh.tabex.domain.CourseCalculator
import me.ivanosh.tabex.domain.CourseSnapshot
import me.ivanosh.tabex.domain.Milestone
import me.ivanosh.tabex.domain.Milestones
import me.ivanosh.tabex.domain.NextDose
import me.ivanosh.tabex.domain.ReminderPlanner
import me.ivanosh.tabex.domain.ReminderSettings
import me.ivanosh.tabex.domain.SmokingCheck
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes

/** Планировщик локальных уведомлений, реализуется на каждой платформе. */
interface ReminderScheduler {
    /** Заменяет запланированное напоминание о таблетке новым; `null` — отменить. */
    fun schedule(at: Instant?)

    /** Напоминание о повторном курсе; `null` — отменить. */
    fun scheduleRetry(at: Instant?)
}

/**
 * Точка входа для UI и системных событий: изменяет состояние курса
 * и после каждого изменения перепланирует напоминание о следующей таблетке.
 */
class TabexCourse(
    val repository: CourseRepository,
    private val scheduler: ReminderScheduler,
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    fun snapshot(): CourseSnapshot? = repository.state.value?.let {
        CourseCalculator.snapshot(it, clock.now(), timeZone())
    }

    fun rescheduleReminders(justReminded: Boolean = false) {
        val state = repository.state.value
        val snapshot = snapshot()
        scheduler.schedule(
            if (state == null || snapshot == null) {
                null
            } else {
                ReminderPlanner.nextTrigger(snapshot, state.settings, timeZone(), justReminded)
            },
        )
        scheduler.scheduleRetry(snapshot?.retryReminderAt?.takeIf { it > clock.now() })
    }

    /** Показывать ли напоминание прямо сейчас: есть таблетка к приёму и не тихие часы. */
    fun doseDueNow(): NextDose? {
        val state = repository.state.value ?: return null
        val dose = snapshot()?.nextDose ?: return null
        val now = clock.now()
        val due = dose.at <= now + 2.minutes && !ReminderPlanner.isQuiet(now, state.settings, timeZone())
        return dose.takeIf { due && state.settings.enabled }
    }

    fun start(currentDay: Int, takenToday: Int, lastTakenAt: Instant?) = change {
        repository.startCourse(currentDay, takenToday, lastTakenAt, clock.now())
    }

    /** Отмечает таблетку и возвращает веху, если она достигнута. */
    fun takePill(at: Instant = clock.now()): Milestone? {
        val before = snapshot()
        change { repository.logDose(at) }
        val after = snapshot()
        return if (before != null && after != null) Milestones.afterPill(before, after) else null
    }

    fun answerSmokingCheck(check: SmokingCheck) = repository.answerSmokingCheck(check)

    /** Прерывает курс и ставит напоминание о повторном через [retryInDays] дней утром. */
    fun stopCourse(retryInDays: Int) = change {
        val tz = timeZone()
        val now = clock.now()
        val wake = repository.state.value?.settings?.wakeMinutes ?: ReminderSettings().wakeMinutes
        val retryDate = now.toLocalDateTime(tz).date.plus(DatePeriod(days = retryInDays))
        repository.answerSmokingCheck(SmokingCheck.StillSmoking)
        repository.stopCourse(now, CourseCalculator.atMinutes(retryDate, wake, tz))
    }

    fun editDose(id: Long, at: Instant) = change { repository.updateDoseTime(id, at) }

    fun deleteDose(id: Long) = change { repository.deleteDose(id) }

    fun addCigarette() = repository.addCigarette(clock.now())

    fun removeLastCigarette() = repository.removeLastCigarette()

    fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) =
        change { repository.updateSettings(transform) }

    fun reset() = change { repository.reset() }

    private inline fun change(block: () -> Unit) {
        block()
        rescheduleReminders()
    }
}
