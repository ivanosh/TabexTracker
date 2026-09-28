package me.ivanosh.tabex.ui

import me.ivanosh.tabex.R
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration

val deviceTimeZone: TimeZone get() = TimeZone.currentSystemDefault()

fun LocalTime.format(): String = "%02d:%02d".format(hour, minute)

fun Instant.localTime(): LocalTime = toLocalDateTime(deviceTimeZone).time

fun Instant.localDate(): LocalDate = toLocalDateTime(deviceTimeZone).date

fun Instant.formatTime(): String = localTime().format()

fun LocalDate.formatShort(): String {
    val locale = Locale.getDefault()
    val pattern = DateFormat.getBestDateTimePattern(locale, "dMMM")
    return java.time.LocalDate.of(year, monthNumber, dayOfMonth).format(DateTimeFormatter.ofPattern(pattern, locale))
}

fun LocalDate.at(time: LocalTime): Instant = LocalDateTime(this, time).toInstant(deviceTimeZone)

fun minutesToTime(minutes: Int): LocalTime = LocalTime(minutes / 60, minutes % 60)

fun LocalTime.toMinutes(): Int = hour * 60 + minute

@Composable
fun Duration.humanize(): String {
    val totalMinutes = inWholeMinutes.coerceAtLeast(0).toInt()
    val days = totalMinutes / (60 * 24)
    val hours = totalMinutes / 60 % 24
    val minutes = totalMinutes % 60
    return when {
        days > 0 -> stringResource(R.string.duration_days_hours, days, hours)
        hours > 0 -> stringResource(R.string.duration_hours_minutes, hours, minutes)
        else -> stringResource(R.string.duration_minutes, minutes)
    }
}
