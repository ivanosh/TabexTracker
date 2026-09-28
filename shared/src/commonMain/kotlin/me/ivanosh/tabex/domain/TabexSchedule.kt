package me.ivanosh.tabex.domain

/**
 * Схема приёма по инструкции и памятке на упаковке:
 * 25 дней, 100 таблеток по 1,5 мг цитизина.
 */
enum class Phase(
    val days: IntRange,
    val pillsPerDay: Int,
    val intervalMinutes: Int,
    val description: String,
) {
    First(1..3, pillsPerDay = 6, intervalMinutes = 120, description = "6 таблеток, каждые 2 часа"),
    Second(4..12, pillsPerDay = 5, intervalMinutes = 150, description = "5 таблеток, каждые 2,5 часа"),
    Third(13..16, pillsPerDay = 4, intervalMinutes = 180, description = "4 таблетки, каждые 3 часа"),
    Fourth(17..20, pillsPerDay = 3, intervalMinutes = 300, description = "3 таблетки, каждые 5 часов"),

    // Инструкция: «по 1–2 таблетки в день». На блистере: дни 21–24 по 2, день 25 — одна.
    // Интервал инструкция не задаёт, используем 6 часов.
    Fifth(21..25, pillsPerDay = 2, intervalMinutes = 360, description = "1–2 таблетки в день"),
}

data class DayPlan(
    val day: Int,
    val pills: Int,
    val intervalMinutes: Int,
    val phase: Phase,
)

object TabexSchedule {
    const val COURSE_DAYS = 25
    const val TOTAL_PILLS = 100

    /** Отказаться от курения нужно не позднее этого дня курса. */
    const val QUIT_SMOKING_DEADLINE_DAY = 5

    fun phaseFor(day: Int): Phase {
        require(day in 1..COURSE_DAYS) { "Course day must be in 1..$COURSE_DAYS, was $day" }
        return Phase.entries.first { day in it.days }
    }

    fun planFor(day: Int): DayPlan {
        val phase = phaseFor(day)
        val pills = if (day == COURSE_DAYS) 1 else phase.pillsPerDay
        return DayPlan(day, pills, phase.intervalMinutes, phase)
    }

    val days: List<DayPlan> = (1..COURSE_DAYS).map(::planFor)

    /** Сколько таблеток положено выпить за дни, предшествующие [day]. */
    fun pillsBefore(day: Int): Int = days.filter { it.day < day }.sumOf { it.pills }
}
