package me.ivanosh.tabex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import me.ivanosh.tabex.R
import me.ivanosh.tabex.data.TabexCourse
import me.ivanosh.tabex.domain.AdviceLevel
import me.ivanosh.tabex.domain.CourseSnapshot
import me.ivanosh.tabex.domain.CourseStatus
import me.ivanosh.tabex.domain.DoseLog
import me.ivanosh.tabex.domain.NextDose
import me.ivanosh.tabex.domain.SmokingCheck
import me.ivanosh.tabex.domain.TabexGuide
import me.ivanosh.tabex.domain.TabexSchedule

@Composable
fun TodayScreen(snapshot: CourseSnapshot, course: TabexCourse, onTakePill: (Instant?) -> Unit, onOpenNotificationSetup: () -> Unit) {
    // Время приёма, которое пользователь указывает вручную; null — диалог закрыт.
    var logAtDate by remember { mutableStateOf<LocalDate?>(null) }
    var editing by remember { mutableStateOf<DoseLog?>(null) }
    var deleting by remember { mutableStateOf<DoseLog?>(null) }
    val futureError = stringResource(R.string.error_future_time)
    var smokingCheckPostponed by rememberSaveable { mutableStateOf(false) }
    var showStopDialog by remember { mutableStateOf(false) }
    var confirmEarlyAt by remember { mutableStateOf<Instant?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { RemindersBanner(onOpenNotificationSetup) }
        item { DayHeaderCard(snapshot) }

        when (snapshot.status) {
            CourseStatus.NotStarted -> item {
                AdviceCard(
                    stringResource(R.string.not_started_title),
                    stringResource(R.string.not_started_text, snapshot.days.first().date.formatShort()),
                    AdviceLevel.Info
                )
            }

            CourseStatus.Finished -> item {
                AdviceCard(
                    stringResource(R.string.finished_title),
                    stringResource(R.string.finished_text, snapshot.totalTaken, TabexSchedule.TOTAL_PILLS),
                    AdviceLevel.Success
                )
            }

            CourseStatus.Stopped -> item {
                val retryAt = snapshot.retryReminderAt
                AdviceCard(
                    title = stringResource(R.string.stopped_title),
                    text = if (retryAt != null) {
                        stringResource(R.string.stopped_text, retryAt.localDate().formatShort())
                    } else {
                        stringResource(R.string.stopped_text_no_date)
                    },
                    level = AdviceLevel.Info,
                    action = {
                        Button(onClick = course::reset) { Text(stringResource(R.string.start_new_course)) }
                    }
                )
            }

            CourseStatus.InProgress -> {
                val day = snapshot.rawCourseDay
                item {
                    NextDoseCard(
                        snapshot = snapshot,
                        onTakeNow = {
                            // Раньше срока больше чем на полчаса — переспрашиваем: чаще схемы принимать нельзя.
                            val dose = snapshot.nextDose
                            val early = dose != null && dose.index > 1 && dose.at - snapshot.now > 30.minutes
                            if (early) confirmEarlyAt = dose!!.at else onTakePill(null)
                        },
                        // Календарная дата, а не дата суток курса: после полуночи это уже «сегодня».
                        onTakeAt = { logAtDate = snapshot.now.localDate() }
                    )
                }
                if (snapshot.missedYesterday > 0 && snapshot.takenToday.isEmpty()) {
                    item {
                        AdviceCard(
                            pluralStringResource(R.plurals.missed_yesterday_title, snapshot.missedYesterday, snapshot.missedYesterday),
                            stringResource(R.string.missed_yesterday_text),
                            AdviceLevel.Info
                        )
                    }
                }
                if (snapshot.leftoverToday > 0) {
                    item {
                        AdviceCard(
                            pluralStringResource(R.plurals.leftover_title, snapshot.leftoverToday, snapshot.leftoverToday),
                            stringResource(R.string.leftover_text),
                            AdviceLevel.Warning
                        )
                    }
                }
                item { SmokingAdviceCard(day) }
                if (TabexGuide.isSmokingPastDeadline(day, snapshot.cigarettesToday)) {
                    item {
                        AdviceCard(
                            stringResource(R.string.still_smoking_title),
                            stringResource(R.string.still_smoking_text),
                            AdviceLevel.Warning,
                            action = {
                                AdviceAction(stringResource(R.string.stop_course_action)) { showStopDialog = true }
                            }
                        )
                    }
                }
                // Ключ: карточки выше появляются и исчезают — без него совет сменился бы при каждой отметке.
                item(key = "benefit") { BenefitCard() }
                item { CigarettesCard(snapshot, onAdd = course::addCigarette, onRemove = course::removeLastCigarette) }
                item {
                    Text(
                        stringResource(TabexSchedule.phaseFor(day).tipRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item { Text(stringResource(R.string.taken_today), style = MaterialTheme.typography.titleMedium) }
                if (snapshot.takenToday.isEmpty()) {
                    item { Text(stringResource(R.string.nothing_logged), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(snapshot.takenToday.withIndex().toList(), key = { it.value.id }) { (index, dose) ->
                    DoseRow(
                        dose = dose,
                        index = index + 1,
                        onEdit = { editing = dose },
                        onDelete = { deleting = dose }
                    )
                }
            }
        }

        item {
            Text(
                stringResource(R.string.disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    confirmEarlyAt?.let { dueAt ->
        ConfirmDialog(
            title = stringResource(R.string.early_pill_title),
            text = stringResource(R.string.early_pill_text, dueAt.formatTime()),
            confirm = stringResource(R.string.early_pill_confirm),
            onConfirm = { onTakePill(null) },
            onDismiss = { confirmEarlyAt = null }
        )
    }

    if (snapshot.needsSmokingCheck && !smokingCheckPostponed && !showStopDialog) {
        SmokingCheckDialog(
            day = snapshot.rawCourseDay,
            onQuit = { course.answerSmokingCheck(SmokingCheck.Quit) },
            onStillSmoking = { showStopDialog = true },
            onLater = { smokingCheckPostponed = true }
        )
    }

    if (showStopDialog) {
        StopCourseDialog(
            onStop = { days ->
                course.stopCourse(days)
                showStopDialog = false
            },
            onContinue = {
                course.answerSmokingCheck(SmokingCheck.StillSmoking)
                showStopDialog = false
            }
        )
    }

    logAtDate?.let { date ->
        TimePickerDialog(
            title = stringResource(R.string.when_taken_title),
            initial = snapshot.now.localTime(),
            onConfirm = {
                onTakePill(date.at(it))
                logAtDate = null
            },
            onDismiss = { logAtDate = null },
            validate = { if (date.at(it) > snapshot.now) futureError else null }
        )
    }

    editing?.let { dose ->
        val taken = Instant.fromEpochMilliseconds(dose.takenAtEpochMs)
        val date = taken.localDate()
        TimePickerDialog(
            title = stringResource(R.string.edit_dose_title),
            initial = taken.localTime(),
            onConfirm = {
                course.editDose(dose.id, date.at(it))
                editing = null
            },
            onDismiss = { editing = null },
            validate = { if (date.at(it) > snapshot.now) futureError else null }
        )
    }

    deleting?.let { dose ->
        ConfirmDialog(
            title = stringResource(R.string.delete_dose_title),
            text = stringResource(
                R.string.delete_dose_text,
                Instant.fromEpochMilliseconds(dose.takenAtEpochMs).formatTime()
            ),
            confirm = stringResource(R.string.delete),
            onConfirm = { course.deleteDose(dose.id) },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun DayHeaderCard(snapshot: CourseSnapshot) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val plan = snapshot.todayPlan
            Text(
                if (plan != null) {
                    stringResource(R.string.day_of, plan.day, TabexSchedule.COURSE_DAYS)
                } else {
                    snapshot.today.formatShort()
                },
                style = MaterialTheme.typography.headlineSmall
            )
            if (plan != null) {
                Text(
                    dayPlanDescription(plan),
                    style = MaterialTheme.typography.bodyMedium
                )
                PillDots(taken = snapshot.takenToday.size, total = plan.pills)
            }
            LinearProgressIndicator(
                progress = { snapshot.progress },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                stringResource(R.string.course_progress, snapshot.totalTaken, TabexSchedule.TOTAL_PILLS),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NextDoseCard(snapshot: CourseSnapshot, onTakeNow: () -> Unit, onTakeAt: () -> Unit) {
    val dose: NextDose? = snapshot.nextDose
    val forToday = dose != null && dose.courseDay == snapshot.rawCourseDay
    val overdue = forToday && dose!!.isOverdue
    val colors = if (overdue) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    }
    Card(Modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (forToday) {
                dose!!
                Text(
                    stringResource(if (overdue) R.string.time_to_take else R.string.next_pill),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    if (overdue && dose.index == 1) snapshot.now.formatTime() else dose.at.formatTime(),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )
                // Первая таблетка дня привязана к условному времени подъёма — опоздание от него не считаем.
                // Меньше минуты не показываем: «опоздание 0 мин» / «через 0 мин» выглядит как ошибка.
                val gap = if (overdue) snapshot.now - dose.at else dose.at - snapshot.now
                val timing = when {
                    overdue && dose.index == 1 -> null
                    gap < 1.minutes -> null
                    overdue -> stringResource(R.string.late_by, gap.humanize())
                    else -> stringResource(R.string.due_in, gap.humanize())
                }
                Text(
                    listOfNotNull(stringResource(R.string.pill_n_of, dose.index, dose.pillsInDay), timing)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onTakeNow) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Text(stringResource(R.string.take_now), Modifier.padding(start = 8.dp))
                    }
                    OutlinedButton(onClick = onTakeAt) { Text(stringResource(R.string.take_at_time)) }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Text(
                        stringResource(if (snapshot.leftoverToday > 0) R.string.enough_for_today else R.string.done_for_today),
                        Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (dose != null) {
                    Text(
                        stringResource(R.string.tomorrow_first_pill, dose.courseDay, dose.at.formatTime()),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                // Ручная отметка нужна, только если сегодняшние таблетки не уместились в график;
                // при выполненной норме лишняя таблетка превысила бы дозу.
                if (snapshot.leftoverToday > 0) {
                    TextButton(onClick = onTakeAt) { Text(stringResource(R.string.log_manually)) }
                }
            }
        }
    }
}

@Composable
private fun CigarettesCard(snapshot: CourseSnapshot, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.cigarettes_today, snapshot.cigarettesToday), style = MaterialTheme.typography.titleMedium)
                val last = snapshot.lastCigarette
                Text(
                    if (last == null) {
                        stringResource(R.string.cigarettes_hint)
                    } else {
                        stringResource(R.string.smoke_free_for, (snapshot.now - last).humanize())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(onClick = onRemove, enabled = snapshot.cigarettesToday > 0) {
                Text("−", style = MaterialTheme.typography.titleLarge)
            }
            FilledTonalIconButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cigarette_add))
            }
        }
    }
}

@Composable
private fun DoseRow(dose: DoseLog, index: Int, onEdit: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        headlineContent = { Text(Instant.fromEpochMilliseconds(dose.takenAtEpochMs).formatTime()) },
        supportingContent = {
            Text(stringResource(if (dose.backfilled) R.string.dose_row_backfilled else R.string.dose_row, index))
        },
        trailingContent = {
            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit_time)) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete)) }
            }
        }
    )
}

/** Напоминания не дойдут без уведомлений или будут опаздывать без точных будильников. */
@Composable
private fun RemindersBanner(onSetup: () -> Unit) {
    if (rememberReminderPermissions().allGranted) return
    AdviceCard(
        title = stringResource(R.string.reminders_not_set_title),
        text = stringResource(R.string.reminders_not_set_text),
        level = AdviceLevel.Warning,
        action = { AdviceAction(stringResource(R.string.set_up), onSetup) }
    )
}

/** Реальная польза отказа от курения: случайный факт при каждом запуске, кнопка — следующий случайный. */
@Composable
private fun BenefitCard() {
    val all = stringArrayResource(R.array.quit_benefits)
    if (all.isEmpty()) return
    var shown by rememberSaveable { mutableIntStateOf(Random.nextInt(all.size)) }
    AdviceCard(
        title = stringResource(R.string.benefit_title),
        text = all[shown % all.size],
        level = AdviceLevel.Success,
        action = if (all.size > 1) {
            {
                AdviceAction(stringResource(R.string.benefit_more)) {
                    // Следующий — любой другой, не тот же самый.
                    shown = (shown + 1 + Random.nextInt(all.size - 1)) % all.size
                }
            }
        } else {
            null
        }
    )
}
