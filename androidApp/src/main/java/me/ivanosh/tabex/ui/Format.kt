package me.ivanosh.tabex.ui

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration

val deviceTimeZone: TimeZone get() = TimeZone.currentSystemDefault()

private val months = listOf("янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")

fun LocalTime.format(): String = "%02d:%02d".format(hour, minute)

fun Instant.localTime(): LocalTime = toLocalDateTime(deviceTimeZone).time

fun Instant.localDate(): LocalDate = toLocalDateTime(deviceTimeZone).date

fun Instant.formatTime(): String = localTime().format()

fun LocalDate.formatShort(): String = "$dayOfMonth ${months[monthNumber - 1]}"

fun LocalDate.at(time: LocalTime): Instant = LocalDateTime(this, time).toInstant(deviceTimeZone)

fun minutesToTime(minutes: Int): LocalTime = LocalTime(minutes / 60, minutes % 60)

fun LocalTime.toMinutes(): Int = hour * 60 + minute

fun Duration.humanize(): String {
    val totalMinutes = inWholeMinutes.coerceAtLeast(0)
    val days = totalMinutes / (60 * 24)
    val hours = totalMinutes / 60 % 24
    val minutes = totalMinutes % 60
    return when {
        days > 0 -> "$days дн $hours ч"
        hours > 0 -> "$hours ч $minutes мин"
        else -> "$minutes мин"
    }
}

fun pluralPills(n: Int): String {
    val mod100 = n % 100
    val mod10 = n % 10
    val word = when {
        mod100 in 11..14 -> "таблеток"
        mod10 == 1 -> "таблетка"
        mod10 in 2..4 -> "таблетки"
        else -> "таблеток"
    }
    return "$n $word"
}
