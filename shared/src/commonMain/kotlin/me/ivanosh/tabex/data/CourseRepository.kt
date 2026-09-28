package me.ivanosh.tabex.data

import me.ivanosh.tabex.domain.CourseCalculator
import me.ivanosh.tabex.domain.CourseState
import me.ivanosh.tabex.domain.DoseLog
import me.ivanosh.tabex.domain.ReminderSettings
import me.ivanosh.tabex.domain.SmokingCheck
import me.ivanosh.tabex.domain.TabexSchedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.minutes

class CourseRepository(
    private val store: KeyValueStore,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow(load())
    val state: StateFlow<CourseState?> = _state.asStateFlow()

    /**
     * Начинает учёт курса.
     *
     * @param currentDay какой сегодня день курса (1, если начинаем сегодня).
     * @param takenToday сколько таблеток уже выпито сегодня до установки приложения.
     * @param lastTakenAt время последней выпитой сегодня таблетки.
     */
    fun startCourse(currentDay: Int, takenToday: Int, lastTakenAt: Instant?, now: Instant) {
        require(currentDay in 1..TabexSchedule.COURSE_DAYS)
        val tz = timeZone()
        val today = now.toLocalDateTime(tz).date
        val plan = TabexSchedule.planFor(currentDay)
        val count = takenToday.coerceIn(0, plan.pills)
        val last = lastTakenAt ?: now
        // Точное время ранних приёмов неизвестно — раскладываем их назад по интервалу от последнего.
        val backfill = (0 until count).map { i ->
            DoseLog(
                id = newId(),
                courseDay = currentDay,
                takenAtEpochMs = (last - (plan.intervalMinutes * (count - 1 - i)).minutes).toEpochMilliseconds(),
                backfilled = true,
            )
        }
        val old = _state.value
        commit(
            CourseState(
                startDate = today.minus(DatePeriod(days = currentDay - 1)),
                trackedFromDay = currentDay,
                doses = backfill,
                settings = old?.settings ?: ReminderSettings(),
            ),
        )
    }

    fun logDose(at: Instant) = mutate { state ->
        state.copy(doses = state.doses + DoseLog(newId(), dayOf(state, at), at.toEpochMilliseconds()))
    }

    fun updateDoseTime(id: Long, at: Instant) = mutate { state ->
        state.copy(
            doses = state.doses.map {
                if (it.id == id) it.copy(courseDay = dayOf(state, at), takenAtEpochMs = at.toEpochMilliseconds()) else it
            },
        )
    }

    fun deleteDose(id: Long) = mutate { state -> state.copy(doses = state.doses.filterNot { it.id == id }) }

    fun addCigarette(at: Instant) = mutate { it.copy(cigarettesEpochMs = it.cigarettesEpochMs + at.toEpochMilliseconds()) }

    fun removeLastCigarette() = mutate { state ->
        val last = state.cigarettesEpochMs.maxOrNull() ?: return@mutate state
        state.copy(cigarettesEpochMs = state.cigarettesEpochMs - last)
    }

    fun answerSmokingCheck(check: SmokingCheck) = mutate { it.copy(smokingCheck = check) }

    /** Прерывает курс; [retryAt] — когда напомнить о повторном курсе. */
    fun stopCourse(now: Instant, retryAt: Instant?) = mutate {
        it.copy(stoppedAtEpochMs = now.toEpochMilliseconds(), retryReminderAtEpochMs = retryAt?.toEpochMilliseconds())
    }

    fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) =
        mutate { it.copy(settings = transform(it.settings)) }

    fun reset() {
        _state.value = null
        store.putString(KEY, null)
    }

    private fun dayOf(state: CourseState, at: Instant): Int =
        CourseCalculator.courseDayOf(state, at.toLocalDateTime(timeZone()).date)

    private fun mutate(block: (CourseState) -> CourseState) {
        _state.update { current -> current?.let(block) }
        _state.value?.let(::save)
    }

    private fun commit(state: CourseState) {
        _state.value = state
        save(state)
    }

    private fun save(state: CourseState) = store.putString(KEY, json.encodeToString(CourseState.serializer(), state))

    private fun load(): CourseState? = store.getString(KEY)?.let {
        runCatching { json.decodeFromString(CourseState.serializer(), it) }.getOrNull()
    }

    private var lastId = 0L

    private fun newId(): Long {
        val candidate = Clock.System.now().toEpochMilliseconds()
        lastId = if (candidate > lastId) candidate else lastId + 1
        return lastId
    }

    private companion object {
        const val KEY = "course_state_v1"
    }
}
