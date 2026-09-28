package me.ivanosh.tabex.ui

import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import me.ivanosh.tabex.R
import me.ivanosh.tabex.data.TabexCourse
import me.ivanosh.tabex.domain.AdviceLevel
import me.ivanosh.tabex.domain.CourseSnapshot
import me.ivanosh.tabex.domain.CourseStatus
import me.ivanosh.tabex.domain.DoseLog
import me.ivanosh.tabex.domain.NextDose
import me.ivanosh.tabex.domain.TabexGuide
import me.ivanosh.tabex.domain.TabexSchedule
import me.ivanosh.tabex.reminders.AlarmReminderScheduler
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

@Composable
fun TodayScreen(snapshot: CourseSnapshot, course: TabexCourse) {
    // Время приёма, которое пользователь указывает вручную; null — диалог закрыт.
    var logAtDate by remember { mutableStateOf<LocalDate?>(null) }
    var editing by remember { mutableStateOf<DoseLog?>(null) }
    var deleting by remember { mutableStateOf<DoseLog?>(null) }
    val futureError = stringResource(R.string.error_future_time)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ExactAlarmBanner() }
        item { DayHeaderCard(snapshot) }

        when (snapshot.status) {
            CourseStatus.NotStarted -> item {
                AdviceCard(
                    stringResource(R.string.not_started_title),
                    stringResource(R.string.not_started_text, snapshot.days.first().date.formatShort()),
                    AdviceLevel.Info,
                )
            }

            CourseStatus.Finished -> item {
                AdviceCard(
                    stringResource(R.string.finished_title),
                    stringResource(R.string.finished_text, snapshot.totalTaken, TabexSchedule.TOTAL_PILLS),
                    AdviceLevel.Success,
                )
            }

            CourseStatus.InProgress -> {
                val day = snapshot.rawCourseDay
                item {
                    NextDoseCard(
                        snapshot = snapshot,
                        onTakeNow = { course.takePill() },
                        onTakeAt = { logAtDate = snapshot.today },
                    )
                }
                if (snapshot.leftoverToday > 0) {
                    item {
                        AdviceCard(
                            pluralStringResource(R.plurals.leftover_title, snapshot.leftoverToday, snapshot.leftoverToday),
                            stringResource(R.string.leftover_text),
                            AdviceLevel.Warning,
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
                        )
                    }
                }
                item { CigarettesCard(snapshot, onAdd = course::addCigarette, onRemove = course::removeLastCigarette) }
                item {
                    Text(
                        stringResource(TabexSchedule.phaseFor(day).tipRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        onDelete = { deleting = dose },
                    )
                }
            }
        }

        item {
            Text(
                stringResource(R.string.disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    logAtDate?.let { date ->
        TimePickerDialog(
            title = stringResource(R.string.when_taken_title),
            initial = snapshot.now.localTime(),
            onConfirm = {
                course.takePill(date.at(it))
                logAtDate = null
            },
            onDismiss = { logAtDate = null },
            validate = { if (date.at(it) > snapshot.now) futureError else null },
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
            validate = { if (date.at(it) > snapshot.now) futureError else null },
        )
    }

    deleting?.let { dose ->
        ConfirmDialog(
            title = stringResource(R.string.delete_dose_title),
            text = stringResource(
                R.string.delete_dose_text,
                Instant.fromEpochMilliseconds(dose.takenAtEpochMs).formatTime(),
            ),
            confirm = stringResource(R.string.delete),
            onConfirm = { course.deleteDose(dose.id) },
            onDismiss = { deleting = null },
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
                style = MaterialTheme.typography.headlineSmall,
            )
            if (plan != null) {
                Text(
                    dayPlanDescription(plan),
                    style = MaterialTheme.typography.bodyMedium,
                )
                PillDots(taken = snapshot.takenToday.size, total = plan.pills)
            }
            LinearProgressIndicator(
                progress = { snapshot.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.course_progress, snapshot.totalTaken, TabexSchedule.TOTAL_PILLS),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    if (overdue && dose.index == 1) snapshot.now.formatTime() else dose.at.formatTime(),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                )
                // Первая таблетка дня привязана к условному времени подъёма — опоздание от него не считаем.
                val timing = when {
                    overdue && dose.index == 1 -> null
                    overdue -> stringResource(R.string.late_by, (snapshot.now - dose.at).humanize())
                    else -> stringResource(R.string.due_in, (dose.at - snapshot.now).humanize())
                }
                Text(
                    listOfNotNull(stringResource(R.string.pill_n_of, dose.index, dose.pillsInDay), timing)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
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
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (dose != null) {
                    Text(
                        stringResource(R.string.tomorrow_first_pill, dose.courseDay, dose.at.formatTime()),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TextButton(onClick = onTakeAt) { Text(stringResource(R.string.log_manually)) }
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        },
    )
}

/** Без разрешения на точные будильники Android может задерживать напоминания. */
@Composable
private fun ExactAlarmBanner() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val context = LocalContext.current
    val alarmManager = remember { context.getSystemService(AlarmManager::class.java) }
    var allowed by remember { mutableStateOf(AlarmReminderScheduler.canScheduleExact(alarmManager)) }
    LifecycleResumeEffect(Unit) {
        allowed = AlarmReminderScheduler.canScheduleExact(alarmManager)
        onPauseOrDispose { }
    }
    if (allowed) return
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.exact_alarm_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.exact_alarm_text))
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                )
            }) { Text(stringResource(R.string.allow)) }
        }
    }
}
