package me.ivanosh.tabex.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

class ReminderPlannerTest {
    private val tz = TimeZone.UTC
    private val start = LocalDate(2026, 9, 1)

    private fun at(day: Int, hour: Int, minute: Int = 0, second: Int = 0): Instant =
        LocalDateTime(2026, 9, day, hour, minute, second).toInstant(tz)

    private fun trigger(state: CourseState, now: Instant): Instant? =
        ReminderPlanner.nextTrigger(CourseCalculator.snapshot(state, now, tz), state.settings, tz)

    private fun stateWithLastDoseAt(time: Instant, settings: ReminderSettings = ReminderSettings()) =
        CourseState(startDate = start, doses = listOf(DoseLog(1, 1, time.toEpochMilliseconds())), settings = settings)

    @Test
    fun futureDoseTriggersAtItsTime() {
        assertEquals(at(1, 12), trigger(stateWithLastDoseAt(at(1, 10)), at(1, 11)))
    }

    @Test
    fun doseDueWithinAMinuteIsNotTreatedAsOverdue() {
        val now = at(1, 11, 59, 30)
        assertEquals(at(1, 12), trigger(stateWithLastDoseAt(at(1, 10)), now))
    }

    @Test
    fun afterReminderShownNextTriggerIsRepeat() {
        // Будильник сработал на 20 секунд раньше срока — повтор через 15 минут, а не ещё раз сейчас.
        val state = stateWithLastDoseAt(at(1, 10))
        val now = at(1, 11, 59, 40)
        val snapshot = CourseCalculator.snapshot(state, now, tz)
        assertEquals(now + 15.minutes, ReminderPlanner.nextTrigger(snapshot, state.settings, tz, justReminded = true))
    }

    @Test
    fun overdueDoseRepeats() {
        assertEquals(at(1, 12, 30), trigger(stateWithLastDoseAt(at(1, 10)), at(1, 12, 15)))
    }

    @Test
    fun noRepeatsAtNight() {
        // Таблетка в 23:50, повтор выпал бы на 00:05 — ночь. Ждём утра.
        val state = stateWithLastDoseAt(at(1, 21, 50))
        assertEquals(at(2, 8), trigger(state, at(1, 23, 50)))
    }

    @Test
    fun repeatsOffStillRemindsNextMorning() {
        val state = stateWithLastDoseAt(at(1, 10), ReminderSettings(repeatMinutes = 0))
        assertEquals(at(2, 8), trigger(state, at(1, 12, 5)))
    }

    @Test
    fun disabledRemindersNeverTrigger() {
        assertNull(trigger(stateWithLastDoseAt(at(1, 10), ReminderSettings(enabled = false)), at(1, 11)))
    }
}
