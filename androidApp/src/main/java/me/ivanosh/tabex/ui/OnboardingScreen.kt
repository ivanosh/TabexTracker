package me.ivanosh.tabex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.domain.TabexGuide
import me.ivanosh.tabex.domain.TabexSchedule
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

@Composable
fun OnboardingScreen(onStart: (currentDay: Int, takenToday: Int, lastTakenAt: Instant?) -> Unit) {
    var alreadyTaking by rememberSaveable { mutableStateOf(false) }
    var day by rememberSaveable { mutableIntStateOf(2) }
    var taken by rememberSaveable { mutableIntStateOf(0) }
    var lastMinutes by rememberSaveable { mutableIntStateOf(Clock.System.now().localTime().toMinutes()) }
    var pickTime by remember { mutableStateOf(false) }
    val plan = TabexSchedule.planFor(day)

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Табекс", style = MaterialTheme.typography.displaySmall)
            Text(
                "Помощник по курсу: напомнит о каждой таблетке и подстроит график под фактическое время приёма.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Курс в двух словах", style = MaterialTheme.typography.titleMedium)
                    Text("• 25 дней, 100 таблеток")
                    Text("• Первые дни — таблетка каждые 2 часа, затем реже")
                    Text("• Курить можно первые дни, бросить — не позднее 5-го дня")
                }
            }

            Text("С чего начинаем?", style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !alreadyTaking,
                    onClick = { alreadyTaking = false },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) { Text("Начинаю сегодня") }
                SegmentedButton(
                    selected = alreadyTaking,
                    onClick = { alreadyTaking = true },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text("Уже принимаю") }
            }

            if (alreadyTaking) {
                Stepper("Какой сегодня день курса?", day, 1..TabexSchedule.COURSE_DAYS) {
                    day = it
                    taken = taken.coerceAtMost(TabexSchedule.planFor(it).pills)
                }
                Text(
                    "День $day: ${plan.phase.description}. Дни до сегодняшнего будут отмечены как пройденные.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Stepper("Сколько таблеток уже выпито сегодня?", taken, 0..plan.pills) { taken = it }
                if (taken > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Последняя таблетка в", Modifier.weight(1f))
                        OutlinedButton(onClick = { pickTime = true }) {
                            Text(minutesToTime(lastMinutes).format())
                        }
                    }
                }
            } else {
                Text(
                    "Отметьте первую таблетку в приложении, как только выпьете её, — " +
                        "от этого времени рассчитаются следующие.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Text(
                TabexGuide.disclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = {
                    if (alreadyTaking) {
                        val last = if (taken > 0) Clock.System.now().localDate().at(minutesToTime(lastMinutes)) else null
                        onStart(day, taken, last)
                    } else {
                        onStart(1, 0, null)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Начать курс") }
        }
    }

    if (pickTime) {
        TimePickerDialog(
            title = "Время последней таблетки",
            initial = minutesToTime(lastMinutes),
            onConfirm = {
                lastMinutes = it.toMinutes()
                pickTime = false
            },
            onDismiss = { pickTime = false },
            validate = { if (it > Clock.System.now().localTime()) "Время ещё не наступило" else null },
        )
    }
}

