package me.ivanosh.tabex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.domain.ReminderSettings

private enum class TimeField { Wake, Bed }

@Composable
fun SettingsDialog(
    settings: ReminderSettings,
    onUpdate: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var editingTime by remember { mutableStateOf<TimeField?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Настройки") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Напоминания", Modifier.weight(1f))
                    Switch(checked = settings.enabled, onCheckedChange = { on -> onUpdate { it.copy(enabled = on) } })
                }
                TimeRow("Первая таблетка дня", settings.wakeMinutes) { editingTime = TimeField.Wake }
                TimeRow("Не напоминать после", settings.bedMinutes) { editingTime = TimeField.Bed }
                Text("Повторять, если не отмечено", style = MaterialTheme.typography.bodyMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Нет", 10 to "10 м", 15 to "15 м", 30 to "30 м").forEach { (minutes, label) ->
                        FilterChip(
                            selected = settings.repeatMinutes == minutes,
                            onClick = { onUpdate { it.copy(repeatMinutes = minutes) } },
                            label = { Text(label) },
                        )
                    }
                }
                HorizontalDivider()
                TextButton(onClick = { confirmReset = true }) {
                    Text("Сбросить курс и начать заново", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } },
    )

    editingTime?.let { field ->
        val current = if (field == TimeField.Wake) settings.wakeMinutes else settings.bedMinutes
        TimePickerDialog(
            title = if (field == TimeField.Wake) "Первая таблетка дня" else "Не напоминать после",
            initial = minutesToTime(current),
            onConfirm = { time ->
                val minutes = time.toMinutes()
                onUpdate { if (field == TimeField.Wake) it.copy(wakeMinutes = minutes) else it.copy(bedMinutes = minutes) }
                editingTime = null
            },
            onDismiss = { editingTime = null },
            validate = { time ->
                val minutes = time.toMinutes()
                val ok = if (field == TimeField.Wake) minutes < settings.bedMinutes else minutes > settings.wakeMinutes
                if (ok) null else "Утро должно быть раньше отбоя"
            },
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            title = "Сбросить курс?",
            text = "Вся история приёма и сигарет будет удалена.",
            confirm = "Сбросить",
            onConfirm = {
                onReset()
                onDismiss()
            },
            onDismiss = { confirmReset = false },
        )
    }
}

@Composable
private fun TimeRow(label: String, minutes: Int, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        OutlinedButton(onClick = onClick) { Text(minutesToTime(minutes).format()) }
    }
}
