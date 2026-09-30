package me.ivanosh.tabex.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

class CourseCalculatorTest {
    private val tz = TimeZone.UTC
    private val start = LocalDate(2026, 9, 1)

    private fun at(day: Int, hour: Int, minute: Int = 0): Instant = LocalDateTime(2026, 9, day, hour, minute).toInstant(tz)

    private fun dose(courseDay: Int, time: Instant, id: Long = time.toEpochMilliseconds()) =
        DoseLog(id, courseDay, time.toEpochMilliseconds())

    @Test
    fun scheduleHasHundredPillsIn25Days() {
        assertEquals(25, TabexSchedule.days.size)
        assertEquals(100, TabexSchedule.days.sumOf { it.pills })
        assertEquals(18, TabexSchedule.pillsBefore(4))
    }

    @Test
    fun firstDoseOfDayIsAtWakeTime() {
        val state = CourseState(startDate = start)
        val snapshot = CourseCalculator.snapshot(state, at(1, 7), tz)
        assertEquals(1, snapshot.rawCourseDay)
        assertEquals(at(1, 8), snapshot.nextDose?.at)
        assertEquals(1, snapshot.nextDose?.index)
    }

    @Test
    fun nextDoseShiftsFromActualIntakeTime() {
        // День 4: интервал 2,5 часа. Таблетку выпили в 9:40 вместо 8:00.
        val state = CourseState(startDate = start, doses = listOf(dose(4, at(4, 9, 40))))
        val snapshot = CourseCalculator.snapshot(state, at(4, 10), tz)
        assertEquals(4, snapshot.rawCourseDay)
        assertEquals(at(4, 12, 10), snapshot.nextDose?.at)
        assertEquals(2, snapshot.nextDose?.index)
    }

    @Test
    fun afterAllDailyPillsNextIsTomorrowMorning() {
        val doses = (0 until 6).map { dose(1, at(1, 8 + it * 2), id = it.toLong()) }
        val state = CourseState(startDate = start, doses = doses)
        val snapshot = CourseCalculator.snapshot(state, at(1, 19), tz)
        assertEquals(2, snapshot.nextDose?.courseDay)
        assertEquals(at(2, 8), snapshot.nextDose?.at)
    }

    @Test
    fun pillsThatDoNotFitBeforeBedtimeAreReported() {
        // День 1, первая таблетка в 20:00: следующая в 22:00, затем 00:00 — уже следующий день.
        val state = CourseState(startDate = start, doses = listOf(dose(1, at(1, 20)), dose(1, at(1, 22), 2)))
        val snapshot = CourseCalculator.snapshot(state, at(1, 22, 5), tz)
        assertEquals(4, snapshot.leftoverToday)
        assertEquals(2, snapshot.nextDose?.courseDay)
    }

    @Test
    fun pillDueAfterBedtimeIsLeftover() {
        // Последняя таблетка пришлась бы на 23:00 — это уже отбой: не планируем её на ночь.
        val doses = listOf(13, 15, 17, 19, 21).map { dose(1, at(1, it), id = it.toLong()) }
        val snapshot = CourseCalculator.snapshot(CourseState(startDate = start, doses = doses), at(1, 21, 5), tz)
        assertEquals(1, snapshot.leftoverToday)
        assertEquals(at(2, 8), snapshot.nextDose?.at)
    }

    @Test
    fun bedtimeAfterMidnightKeepsLateDose() {
        val doses = listOf(13, 15, 17, 19, 21).map { dose(1, at(1, it), id = it.toLong()) }
        val settings = ReminderSettings(bedMinutes = 30)
        val snapshot = CourseCalculator.snapshot(CourseState(startDate = start, doses = doses, settings = settings), at(1, 21, 5), tz)
        assertEquals(0, snapshot.leftoverToday)
        assertEquals(at(1, 23), snapshot.nextDose?.at)
    }

    @Test
    fun courseDayChangesInTheMiddleOfTheNight() {
        // Отбой 23:00, подъём 8:00 — сутки курса меняются в 3:30.
        val state = CourseState(startDate = start)
        assertEquals(1, CourseCalculator.courseDayAt(state, at(2, 1), tz))
        assertEquals(1, CourseCalculator.courseDayAt(state, at(2, 3, 29), tz))
        assertEquals(2, CourseCalculator.courseDayAt(state, at(2, 3, 30), tz))
        assertEquals(2, CourseCalculator.courseDayAt(state, at(2, 7), tz))
    }

    @Test
    fun pillTakenAfterMidnightClosesYesterday() {
        val doses = (0 until 5).map { dose(1, at(1, 11 + it * 2), id = it.toLong()) } + dose(1, at(2, 1), id = 9)
        val snapshot = CourseCalculator.snapshot(CourseState(startDate = start, doses = doses), at(2, 1, 5), tz)
        assertEquals(1, snapshot.rawCourseDay)
        assertEquals(2, snapshot.nextDose?.courseDay)
        assertEquals(at(2, 8), snapshot.nextDose?.at)
    }

    @Test
    fun missedPillsOfYesterdayAreReported() {
        val doses = (0 until 5).map { dose(1, at(1, 8 + it * 2), id = it.toLong()) }
        val snapshot = CourseCalculator.snapshot(CourseState(startDate = start, doses = doses), at(2, 9), tz)
        assertEquals(1, snapshot.missedYesterday)
    }

    @Test
    fun noMissedPillsBeforeTracking() {
        val snapshot = CourseCalculator.snapshot(CourseState(startDate = start, trackedFromDay = 2), at(2, 9), tz)
        assertEquals(0, snapshot.missedYesterday)
    }

    @Test
    fun daysBeforeTrackingCountAsTaken() {
        val state = CourseState(startDate = start, trackedFromDay = 4)
        val snapshot = CourseCalculator.snapshot(state, at(4, 12), tz)
        assertEquals(18, snapshot.totalTaken)
        assertTrue(snapshot.days[0].beforeTracking)
    }

    @Test
    fun courseFinishesAfterDay25() {
        val state = CourseState(startDate = start)
        val snapshot = CourseCalculator.snapshot(state, at(26, 10), tz)
        assertEquals(CourseStatus.Finished, snapshot.status)
        assertNull(snapshot.nextDose)
    }

    @Test
    fun smokingCheckIsAskedAfterDeadlineOnce() {
        val state = CourseState(startDate = start)
        assertEquals(false, CourseCalculator.snapshot(state, at(5, 12), tz).needsSmokingCheck)
        assertEquals(true, CourseCalculator.snapshot(state, at(6, 12), tz).needsSmokingCheck)
        val answered = state.copy(smokingCheck = SmokingCheck.Quit)
        assertEquals(false, CourseCalculator.snapshot(answered, at(6, 12), tz).needsSmokingCheck)
    }

    @Test
    fun stoppedCourseHasNoNextDose() {
        val state = CourseState(startDate = start, stoppedAtEpochMs = at(6, 12).toEpochMilliseconds())
        val snapshot = CourseCalculator.snapshot(state, at(6, 13), tz)
        assertEquals(CourseStatus.Stopped, snapshot.status)
        assertNull(snapshot.nextDose)
    }

    @Test
    fun smokingAdviceChangesOnDeadline() {
        assertEquals(SmokingStage.ReduceAllowed, TabexGuide.smokingStage(1))
        assertEquals(SmokingStage.QuitTomorrow, TabexGuide.smokingStage(4))
        assertEquals(SmokingStage.QuitToday, TabexGuide.smokingStage(5))
        assertEquals(SmokingStage.NoSmoking, TabexGuide.smokingStage(6))
        assertEquals(4, TabexGuide.daysUntilQuitDeadline(1))
    }
}
