package me.ivanosh.tabex.domain

enum class AdviceLevel { Info, Warning, Success }

/**
 * Этап отказа от курения по инструкции: в первые дни курить допускается,
 * отказаться нужно не позднее [TabexSchedule.QUIT_SMOKING_DEADLINE_DAY]-го дня.
 * Тексты локализуются на стороне платформы.
 */
enum class SmokingStage(val level: AdviceLevel) {
    ReduceAllowed(AdviceLevel.Info),
    QuitTomorrow(AdviceLevel.Warning),
    QuitToday(AdviceLevel.Warning),
    NoSmoking(AdviceLevel.Success),
}

object TabexGuide {

    fun smokingStage(day: Int): SmokingStage = when {
        day < TabexSchedule.QUIT_SMOKING_DEADLINE_DAY - 1 -> SmokingStage.ReduceAllowed
        day == TabexSchedule.QUIT_SMOKING_DEADLINE_DAY - 1 -> SmokingStage.QuitTomorrow
        day == TabexSchedule.QUIT_SMOKING_DEADLINE_DAY -> SmokingStage.QuitToday
        else -> SmokingStage.NoSmoking
    }

    /** Сколько дней осталось до крайнего срока отказа от курения. */
    fun daysUntilQuitDeadline(day: Int): Int = (TabexSchedule.QUIT_SMOKING_DEADLINE_DAY - day).coerceAtLeast(0)

    /** Курение после крайнего срока — повод по инструкции прервать курс и повторить через 2–3 месяца. */
    fun isSmokingPastDeadline(day: Int, cigarettesToday: Int): Boolean =
        day > TabexSchedule.QUIT_SMOKING_DEADLINE_DAY && cigarettesToday > 0
}
