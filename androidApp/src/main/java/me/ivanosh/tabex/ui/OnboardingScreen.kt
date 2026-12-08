package me.ivanosh.tabex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import me.ivanosh.tabex.R
import me.ivanosh.tabex.domain.TabexSchedule

@Composable
fun OnboardingScreen(onStart: (currentDay: Int, takenToday: Int, lastTakenAt: Instant?) -> Unit) {
    var alreadyTaking by rememberSaveable { mutableStateOf(false) }
    var day by rememberSaveable { mutableIntStateOf(2) }
    var taken by rememberSaveable { mutableIntStateOf(0) }
    var lastMinutes by rememberSaveable { mutableIntStateOf(Clock.System.now().localTime().toMinutes()) }
    var pickTime by remember { mutableStateOf(false) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val plan = TabexSchedule.planFor(day)

    val start = {
        if (alreadyTaking) {
            val last = if (taken > 0) Clock.System.now().localDate().at(minutesToTime(lastMinutes)) else null
            onStart(day, taken, last)
        } else {
            onStart(1, 0, null)
        }
    }

    if (step == 1) {
        Scaffold { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.notif_setup_title), style = MaterialTheme.typography.headlineMedium)
                NotificationSetup()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { step = 0 }) { Text(stringResource(R.string.back)) }
                    Button(onClick = start, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.onboarding_start))
                    }
                }
            }
        }
        return
    }

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displaySmall)
            Text(
                stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyLarge
            )
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.onboarding_summary_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.onboarding_summary_1))
                    Text(stringResource(R.string.onboarding_summary_2))
                    Text(stringResource(R.string.onboarding_summary_3))
                }
            }

            Text(stringResource(R.string.onboarding_question), style = MaterialTheme.typography.titleMedium)
            // Радиокнопки столбиком, а не сегменты в ряд: при крупном системном шрифте подписи
            // в сегментах ломались и вылезали за кнопку.
            Column(Modifier.fillMaxWidth().selectableGroup()) {
                listOf(false to R.string.onboarding_start_today, true to R.string.onboarding_already_taking).forEach { (value, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(selected = alreadyTaking == value, onClick = { alreadyTaking = value }, role = Role.RadioButton)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = alreadyTaking == value, onClick = null)
                        Text(stringResource(label), Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (alreadyTaking) {
                Stepper(stringResource(R.string.onboarding_current_day), day, 1..TabexSchedule.COURSE_DAYS) {
                    day = it
                    taken = taken.coerceAtMost(TabexSchedule.planFor(it).pills)
                }
                Text(
                    stringResource(R.string.onboarding_day_hint, day, dayPlanDescription(plan)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Stepper(stringResource(R.string.onboarding_taken_today), taken, 0..plan.pills) { taken = it }
                if (taken > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.onboarding_last_pill), Modifier.weight(1f))
                        OutlinedButton(onClick = { pickTime = true }) {
                            Text(minutesToTime(lastMinutes).format())
                        }
                    }
                }
            } else {
                Text(
                    stringResource(R.string.onboarding_first_pill_hint),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                stringResource(R.string.onboarding_contraindications),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                stringResource(R.string.disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.next))
            }
        }
    }

    if (pickTime) {
        val futureError = stringResource(R.string.error_future_time)
        TimePickerDialog(
            title = stringResource(R.string.last_pill_time_title),
            initial = minutesToTime(lastMinutes),
            onConfirm = {
                lastMinutes = it.toMinutes()
                pickTime = false
            },
            onDismiss = { pickTime = false },
            validate = { if (it > Clock.System.now().localTime()) futureError else null }
        )
    }
}
