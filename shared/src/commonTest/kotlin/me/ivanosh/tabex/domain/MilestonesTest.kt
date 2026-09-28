package me.ivanosh.tabex.domain

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MilestonesTest {
    private val tz = TimeZone.UTC
    private val start = LocalDate(2026, 9, 1)

    private fun at(day: Int, hour: Int, minute: Int = 0): Instant =
        LocalDateTime(2026, 9, day, hour, minute).toInstant(tz)

    /** Состояние на день [day] с [takenToday] таблетками сегодня; предыдущие дни пройдены до приложения. */
    private fun state(day: Int, takenToday: Int, backfilled: Boolean = false) = CourseState(
        startDate = start,
        trackedFromDay = day,
        doses = (0 until takenToday).map { DoseLog(it.toLong(), day, at(day, 8 + it).toEpochMilliseconds(), backfilled) },
    )

    private fun milestone(day: Int, takenBefore: Int, backfilledBefore: Boolean = true): Milestone? {
        val now = at(day, 20)
        val before = state(day, takenBefore, backfilledBefore)
        val after = before.copy(doses = before.doses + DoseLog(99, day, now.toEpochMilliseconds()))
        return Milestones.afterPill(
            CourseCalculator.snapshot(before, now, tz),
            CourseCalculator.snapshot(after, now, tz),
        )
    }

    @Test
    fun firstLoggedPill() = assertEquals(Milestone.FirstPill, milestone(day = 1, takenBefore = 0))

    @Test
    fun regularPillHasNoMilestone() = assertNull(milestone(day = 2, takenBefore = 2, backfilledBefore = false))

    @Test
    fun completingDay() = assertEquals(Milestone.DayComplete(2), milestone(day = 2, takenBefore = 5, backfilledBefore = false))

    @Test
    fun completingQuitDay() = assertEquals(Milestone.QuitDayPassed, milestone(day = 5, takenBefore = 4, backfilledBefore = false))

    @Test
    fun completingPhase() =
        assertEquals(Milestone.PhaseComplete(Phase.Second), milestone(day = 3, takenBefore = 5, backfilledBefore = false))

    @Test
    fun halfCourse() {
        // До 10-го дня пройдено 18 + 6 * 5 = 48 таблеток, пятидесятая — вторая на 10-м.
        assertEquals(Milestone.HalfCourse, milestone(day = 10, takenBefore = 1, backfilledBefore = false))
    }

    @Test
    fun courseComplete() = assertEquals(Milestone.CourseComplete, milestone(day = 25, takenBefore = 0, backfilledBefore = false))
}

class DailyBenefitsTest {
    @Test
    fun everyFactIsShownExactlyOnceDuringCourse() {
        val shown = (1..TabexSchedule.COURSE_DAYS).flatMap { DailyBenefits.indicesFor(it, 40) }
        assertEquals((0 until 40).toList(), shown)
    }

    @Test
    fun fewerFactsThanDaysStillShowsOne() {
        (1..TabexSchedule.COURSE_DAYS).forEach { assertEquals(1, DailyBenefits.indicesFor(it, 10).count()) }
    }
}
