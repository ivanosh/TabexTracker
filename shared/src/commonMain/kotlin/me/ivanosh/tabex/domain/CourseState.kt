package me.ivanosh.tabex.domain

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class DoseLog(
    val id: Long,
    val courseDay: Int,
    val takenAtEpochMs: Long,
    /** Приём внесён задним числом при старте (например, принят до установки приложения). */
    val backfilled: Boolean = false,
)

@Serializable
data class ReminderSettings(
    val enabled: Boolean = true,
    /** Время первой таблетки дня, минуты от полуночи. */
    val wakeMinutes: Int = 8 * 60,
    /** Не напоминать позже этого времени, минуты от полуночи. */
    val bedMinutes: Int = 23 * 60,
    /** Через сколько минут повторить напоминание, если таблетка не отмечена. */
    val repeatMinutes: Int = 15,
)

@Serializable
data class CourseState(
    /** Дата первого дня курса. */
    val startDate: LocalDate,
    /** День курса, с которого ведётся учёт в приложении. Предыдущие дни считаются пройденными. */
    val trackedFromDay: Int = 1,
    val doses: List<DoseLog> = emptyList(),
    val cigarettesEpochMs: List<Long> = emptyList(),
    val settings: ReminderSettings = ReminderSettings(),
)
