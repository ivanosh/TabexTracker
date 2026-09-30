package me.ivanosh.tabex.domain

import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

enum class CourseStatus { NotStarted, InProgress, Finished, Stopped }

data class NextDose(
    val courseDay: Int,
    /** Номер таблетки в пределах дня, с единицы. */
    val index: Int,
    val pillsInDay: Int,
    val at: Instant,
    val isOverdue: Boolean
)

data class DayProgress(
    val plan: DayPlan,
    val date: LocalDate,
    val taken: Int,
    val cigarettes: Int,
    val isToday: Boolean,
    val isPast: Boolean,
    /** День прошёл до начала учёта в приложении. */
    val beforeTracking: Boolean
) {
    val isComplete: Boolean get() = taken >= plan.pills
}

data class CourseSnapshot(
    val now: Instant,
    val today: LocalDate,
    /** Номер текущего дня курса без ограничений: может быть меньше 1 или больше 25. */
    val rawCourseDay: Int,
    val status: CourseStatus,
    val todayPlan: DayPlan?,
    val takenToday: List<DoseLog>,
    val nextDose: NextDose?,
    val totalTaken: Int,
    val days: List<DayProgress>,
    /** Сколько таблеток сегодня не помещается в график до отбоя. */
    val leftoverToday: Int,
    /** Сколько таблеток не выпито вчера. */
    val missedYesterday: Int,
    val cigarettesToday: Int,
    val lastCigarette: Instant?,
    /** Сколько таблеток отмечено в приложении (без внесённых задним числом при старте). */
    val loggedDoses: Int,
    /** Пора спросить, удалось ли бросить курить. */
    val needsSmokingCheck: Boolean,
    val retryReminderAt: Instant?
) {
    val courseDay: Int get() = rawCourseDay.coerceIn(1, TabexSchedule.COURSE_DAYS)
    val progress: Float get() = totalTaken.toFloat() / TabexSchedule.TOTAL_PILLS
}

object CourseCalculator {

    fun courseDayOf(state: CourseState, date: LocalDate): Int = state.startDate.daysUntil(date) + 1

    /** День курса, к которому относится момент [at] (см. [courseDateOf]). */
    fun courseDayAt(state: CourseState, at: Instant, timeZone: TimeZone): Int =
        courseDayOf(state, courseDateOf(at, state.settings, timeZone))

    /**
     * Дата «суток курса» для момента [at]. Сутки начинаются не в полночь, а посреди ночи между отбоем
     * и подъёмом: таблетка, выпитая в час ночи, закрывает вчерашний день и не сдвигает график нового.
     */
    fun courseDateOf(at: Instant, settings: ReminderSettings, timeZone: TimeZone): LocalDate {
        val local = at.toLocalDateTime(timeZone)
        val minutes = local.hour * 60 + local.minute
        return if (minutes < dayBoundaryMinutes(settings)) local.date.minus(DatePeriod(days = 1)) else local.date
    }

    /** Середина ночи между отбоем и подъёмом; если она выпадает на вечер — полночь. */
    fun dayBoundaryMinutes(settings: ReminderSettings): Int {
        val night = (settings.wakeMinutes - settings.bedMinutes + MINUTES_PER_DAY) % MINUTES_PER_DAY
        val middle = (settings.bedMinutes + night / 2) % MINUTES_PER_DAY
        return if (middle <= settings.wakeMinutes) middle else 0
    }

    /** Отбой суток курса [date]: тем же числом или, если отбой после полуночи, следующим. */
    fun bedtimeOf(date: LocalDate, settings: ReminderSettings, timeZone: TimeZone): Instant {
        val bedDate = if (settings.bedMinutes > settings.wakeMinutes) date else date.plus(DatePeriod(days = 1))
        return atMinutes(bedDate, settings.bedMinutes, timeZone)
    }

    fun dateOf(state: CourseState, courseDay: Int): LocalDate = state.startDate.plus(DatePeriod(days = courseDay - 1))

    fun snapshot(state: CourseState, now: Instant, timeZone: TimeZone): CourseSnapshot {
        val today = courseDateOf(now, state.settings, timeZone)
        val rawDay = courseDayOf(state, today)
        val status = when {
            state.stoppedAtEpochMs != null -> CourseStatus.Stopped
            rawDay < 1 -> CourseStatus.NotStarted
            rawDay > TabexSchedule.COURSE_DAYS -> CourseStatus.Finished
            else -> CourseStatus.InProgress
        }
        val todayPlan = if (status == CourseStatus.InProgress) TabexSchedule.planFor(rawDay) else null
        val dosesByDay = state.doses.groupBy { it.courseDay }
        val takenToday = dosesByDay[rawDay].orEmpty().sortedBy { it.takenAtEpochMs }

        val cigarettesByDay = state.cigarettesEpochMs.groupingBy {
            courseDayAt(state, Instant.fromEpochMilliseconds(it), timeZone)
        }.eachCount()

        val days = TabexSchedule.days.map { plan ->
            val beforeTracking = plan.day < state.trackedFromDay
            DayProgress(
                plan = plan,
                date = dateOf(state, plan.day),
                taken = if (beforeTracking) plan.pills else dosesByDay[plan.day].orEmpty().size,
                cigarettes = cigarettesByDay[plan.day] ?: 0,
                isToday = plan.day == rawDay,
                isPast = plan.day < rawDay,
                beforeTracking = beforeTracking
            )
        }

        val (nextDose, leftover) =
            if (status == CourseStatus.Stopped) null to 0 else nextDose(state, rawDay, takenToday, now, timeZone)
        val yesterday = days.getOrNull(rawDay - 2)?.takeIf { status == CourseStatus.InProgress && !it.beforeTracking }

        return CourseSnapshot(
            now = now,
            today = today,
            rawCourseDay = rawDay,
            status = status,
            todayPlan = todayPlan,
            takenToday = takenToday,
            nextDose = nextDose,
            totalTaken = days.sumOf { minOf(it.taken, it.plan.pills) },
            days = days,
            leftoverToday = leftover,
            missedYesterday = yesterday?.let { (it.plan.pills - it.taken).coerceAtLeast(0) } ?: 0,
            cigarettesToday = cigarettesByDay[rawDay] ?: 0,
            lastCigarette = state.cigarettesEpochMs.maxOrNull()?.let(Instant::fromEpochMilliseconds),
            loggedDoses = state.doses.count { !it.backfilled },
            needsSmokingCheck = status == CourseStatus.InProgress &&
                rawDay > TabexSchedule.QUIT_SMOKING_DEADLINE_DAY &&
                state.smokingCheck == null,
            retryReminderAt = state.retryReminderAtEpochMs?.let(Instant::fromEpochMilliseconds)
        )
    }

    /**
     * Следующая таблетка считается от фактического времени последнего приёма:
     * если пользователь выпил таблетку позже, весь дальнейший график сдвигается.
     * Если следующая таблетка выпадает на время после отбоя, оставшиеся сегодняшние пропускаются —
     * следующей считается первая таблетка завтрашнего дня.
     */
    private fun nextDose(
        state: CourseState,
        rawDay: Int,
        takenToday: List<DoseLog>,
        now: Instant,
        timeZone: TimeZone
    ): Pair<NextDose?, Int> {
        if (rawDay > TabexSchedule.COURSE_DAYS) return null to 0
        if (rawDay < 1) return firstDoseOf(state, 1, now, timeZone) to 0

        val plan = TabexSchedule.planFor(rawDay)
        val taken = takenToday.size
        if (taken >= plan.pills) return firstDoseOf(state, rawDay + 1, now, timeZone) to 0

        if (taken == 0) return firstDoseOf(state, rawDay, now, timeZone) to 0

        val last = Instant.fromEpochMilliseconds(takenToday.last().takenAtEpochMs)
        val at = last + plan.intervalMinutes.minutes
        if (at >= bedtimeOf(dateOf(state, rawDay), state.settings, timeZone)) {
            return firstDoseOf(state, rawDay + 1, now, timeZone) to (plan.pills - taken)
        }
        return NextDose(rawDay, taken + 1, plan.pills, at, isOverdue = at < now) to 0
    }

    private fun firstDoseOf(state: CourseState, day: Int, now: Instant, timeZone: TimeZone): NextDose? {
        if (day > TabexSchedule.COURSE_DAYS) return null
        val plan = TabexSchedule.planFor(day)
        val at = atMinutes(dateOf(state, day), state.settings.wakeMinutes, timeZone)
        return NextDose(day, 1, plan.pills, at, isOverdue = at < now)
    }

    fun atMinutes(date: LocalDate, minutes: Int, timeZone: TimeZone): Instant =
        LocalDateTime(date, LocalTime(minutes / 60, minutes % 60)).toInstant(timeZone)

    private const val MINUTES_PER_DAY = 24 * 60
}
