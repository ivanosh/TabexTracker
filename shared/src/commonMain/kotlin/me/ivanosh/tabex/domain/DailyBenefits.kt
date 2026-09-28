package me.ivanosh.tabex.domain

/**
 * Раскладывает список фактов о пользе отказа от курения по дням курса:
 * каждому дню — свой непересекающийся набор, чтобы факты не повторялись.
 * Сами тексты хранятся на стороне платформы, отсортированными по смыслу курса
 * (сначала общие, затем — по времени без сигарет).
 */
object DailyBenefits {
    fun indicesFor(day: Int, total: Int): IntRange {
        if (total <= 0) return IntRange.EMPTY
        val courseDay = day.coerceIn(1, TabexSchedule.COURSE_DAYS)
        val start = (courseDay - 1) * total / TabexSchedule.COURSE_DAYS
        val end = courseDay * total / TabexSchedule.COURSE_DAYS
        // Фактов меньше, чем дней: показываем хотя бы один.
        return if (end > start) start until end else (start % total)..(start % total)
    }
}
