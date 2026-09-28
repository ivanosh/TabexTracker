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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import me.ivanosh.tabex.data.TabexCourse
import me.ivanosh.tabex.domain.Advice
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

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ExactAlarmBanner() }
        item { DayHeaderCard(snapshot) }

        when (snapshot.status) {
            CourseStatus.NotStarted -> item {
                AdviceCard(
                    Advice(
                        "Курс ещё не начался",
                        "Первый день — ${snapshot.days.first().date.formatShort()}.",
                        AdviceLevel.Info,
                    ),
                )
            }

            CourseStatus.Finished -> item {
                AdviceCard(
                    Advice(
                        "Курс завершён 🎉",
                        "Принято ${pluralPills(snapshot.totalTaken)} из ${TabexSchedule.TOTAL_PILLS}. " +
                            "Держитесь — самое важное теперь не возвращаться к сигаретам.",
                        AdviceLevel.Success,
                    ),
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
                            Advice(
                                "Сегодня не успеть ещё ${pluralPills(snapshot.leftoverToday)}",
                                TabexGuide.leftoverAdvice,
                                AdviceLevel.Warning,
                            ),
                        )
                    }
                }
                item { AdviceCard(TabexGuide.smokingAdvice(day)) }
                if (day > TabexSchedule.QUIT_SMOKING_DEADLINE_DAY && snapshot.cigarettesToday > 0) {
                    item { AdviceCard(TabexGuide.stillSmokingAdvice) }
                }
                item { CigarettesCard(snapshot, onAdd = course::addCigarette, onRemove = course::removeLastCigarette) }
                item {
                    Text(
                        TabexGuide.phaseTip(day),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item { Text("Принято сегодня", style = MaterialTheme.typography.titleMedium) }
                if (snapshot.takenToday.isEmpty()) {
                    item { Text("Пока ничего не отмечено", color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
                TabexGuide.disclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    logAtDate?.let { date ->
        TimePickerDialog(
            title = "Когда вы приняли таблетку?",
            initial = snapshot.now.localTime(),
            onConfirm = {
                course.takePill(date.at(it))
                logAtDate = null
            },
            onDismiss = { logAtDate = null },
            validate = { if (date.at(it) > snapshot.now) "Время ещё не наступило" else null },
        )
    }

    editing?.let { dose ->
        val taken = Instant.fromEpochMilliseconds(dose.takenAtEpochMs)
        val date = taken.localDate()
        TimePickerDialog(
            title = "Изменить время приёма",
            initial = taken.localTime(),
            onConfirm = {
                course.editDose(dose.id, date.at(it))
                editing = null
            },
            onDismiss = { editing = null },
            validate = { if (date.at(it) > snapshot.now) "Время ещё не наступило" else null },
        )
    }

    deleting?.let { dose ->
        ConfirmDialog(
            title = "Удалить приём?",
            text = "Запись о таблетке в ${Instant.fromEpochMilliseconds(dose.takenAtEpochMs).formatTime()} " +
                "будет удалена, график пересчитается.",
            confirm = "Удалить",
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
                if (plan != null) "День ${plan.day} из ${TabexSchedule.COURSE_DAYS}" else snapshot.today.formatShort(),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (plan != null) {
                Text(
                    if (plan.day == TabexSchedule.COURSE_DAYS) "Последний день: 1 таблетка" else plan.phase.description,
                    style = MaterialTheme.typography.bodyMedium,
                )
                PillDots(taken = snapshot.takenToday.size, total = plan.pills)
            }
            LinearProgressIndicator(
                progress = { snapshot.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Курс: ${snapshot.totalTaken} из ${TabexSchedule.TOTAL_PILLS} таблеток",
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
                    if (overdue) "Пора принять таблетку" else "Следующая таблетка",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(dose.at.formatTime(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                Text(
                    buildString {
                        append("Таблетка ${dose.index} из ${dose.pillsInDay} · ")
                        append(if (overdue) "опоздание ${(snapshot.now - dose.at).humanize()}" else "через ${(dose.at - snapshot.now).humanize()}")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onTakeNow) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Text("Принял сейчас", Modifier.padding(start = 8.dp))
                    }
                    OutlinedButton(onClick = onTakeAt) { Text("Указать время") }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Text(
                        if (snapshot.leftoverToday > 0) "На сегодня хватит" else "На сегодня всё",
                        Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                if (dose != null) {
                    Text(
                        "Завтра, день ${dose.courseDay}: первая таблетка в ${dose.at.formatTime()}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                TextButton(onClick = onTakeAt) { Text("Отметить приём вручную") }
            }
        }
    }
}

@Composable
private fun CigarettesCard(snapshot: CourseSnapshot, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Сигарет сегодня: ${snapshot.cigarettesToday}", style = MaterialTheme.typography.titleMedium)
                val last = snapshot.lastCigarette
                Text(
                    if (last == null) "Отмечайте каждую — так видно, как сокращается курение"
                    else "Без сигарет уже ${(snapshot.now - last).humanize()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledTonalIconButton(onClick = onRemove, enabled = snapshot.cigarettesToday > 0) {
                Text("−", style = MaterialTheme.typography.titleLarge)
            }
            FilledTonalIconButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Выкурил сигарету")
            }
        }
    }
}

@Composable
private fun DoseRow(dose: DoseLog, index: Int, onEdit: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        headlineContent = { Text(Instant.fromEpochMilliseconds(dose.takenAtEpochMs).formatTime()) },
        supportingContent = {
            Text(if (dose.backfilled) "Таблетка $index · внесена при старте" else "Таблетка $index")
        },
        trailingContent = {
            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Изменить время") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Удалить") }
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
            Text("Напоминания могут опаздывать", style = MaterialTheme.typography.titleMedium)
            Text("Разрешите точные будильники, чтобы уведомления приходили минута в минуту.")
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                )
            }) { Text("Разрешить") }
        }
    }
}
