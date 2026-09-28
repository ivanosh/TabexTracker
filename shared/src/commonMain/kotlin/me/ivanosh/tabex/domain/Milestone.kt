package me.ivanosh.tabex.domain

/** Поводы порадоваться за пользователя после отмеченной таблетки. */
sealed interface Milestone {
    data object FirstPill : Milestone
    data class DayComplete(val day: Int) : Milestone

    /** Закрыт 5-й день — крайний срок отказа от курения позади. */
    data object QuitDayPassed : Milestone

    /** Завершён этап схемы, дальше таблеток меньше. */
    data class PhaseComplete(val next: Phase) : Milestone
    data object HalfCourse : Milestone
    data object CourseComplete : Milestone
}

object Milestones {
    private const val HALF = TabexSchedule.TOTAL_PILLS / 2

    /** Самая значимая веха, достигнутая этой таблеткой, или `null` для обычного приёма. */
    fun afterPill(before: CourseSnapshot, after: CourseSnapshot): Milestone? {
        val day = after.rawCourseDay
        val dayBefore = before.days.getOrNull(day - 1)
        val dayAfter = after.days.getOrNull(day - 1)
        val dayJustCompleted = dayBefore != null && dayAfter != null && !dayBefore.isComplete && dayAfter.isComplete
        val phase = dayAfter?.plan?.phase

        return when {
            dayJustCompleted && day == TabexSchedule.COURSE_DAYS -> Milestone.CourseComplete
            dayJustCompleted && day == TabexSchedule.QUIT_SMOKING_DEADLINE_DAY -> Milestone.QuitDayPassed
            dayJustCompleted && phase != null && day == phase.days.last ->
                Milestone.PhaseComplete(Phase.entries[phase.ordinal + 1])
            before.totalTaken < HALF && after.totalTaken >= HALF -> Milestone.HalfCourse
            before.loggedDoses == 0 && after.loggedDoses > 0 -> Milestone.FirstPill
            dayJustCompleted -> Milestone.DayComplete(day)
            else -> null
        }
    }
}
