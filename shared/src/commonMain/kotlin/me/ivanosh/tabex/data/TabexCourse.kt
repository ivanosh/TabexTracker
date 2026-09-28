package me.ivanosh.tabex.data

import me.ivanosh.tabex.domain.CourseCalculator
import me.ivanosh.tabex.domain.CourseSnapshot
import me.ivanosh.tabex.domain.NextDose
import me.ivanosh.tabex.domain.ReminderSettings
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone

/** Планировщик локальных уведомлений, реализуется на каждой платформе. */
interface ReminderScheduler {
    /** Заменяет запланированное напоминание новым; `null` — отменить напоминания. */
    fun schedule(dose: NextDose?, repeatMinutes: Int)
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

    fun rescheduleReminders() {
        val state = repository.state.value
        val snapshot = snapshot()
        if (state == null || snapshot == null || !state.settings.enabled) {
            scheduler.schedule(null, 0)
        } else {
            scheduler.schedule(snapshot.nextDose, state.settings.repeatMinutes)
        }
    }

    fun start(currentDay: Int, takenToday: Int, lastTakenAt: Instant?) = change {
        repository.startCourse(currentDay, takenToday, lastTakenAt, clock.now())
    }

    fun takePill(at: Instant = clock.now()) = change { repository.logDose(at) }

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
