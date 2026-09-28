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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.R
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
        title = { Text(stringResource(R.string.settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_reminders), Modifier.weight(1f))
                    Switch(checked = settings.enabled, onCheckedChange = { on -> onUpdate { it.copy(enabled = on) } })
                }
                TimeRow(stringResource(R.string.settings_first_pill), settings.wakeMinutes) { editingTime = TimeField.Wake }
                TimeRow(stringResource(R.string.settings_quiet_after), settings.bedMinutes) { editingTime = TimeField.Bed }
                Text(stringResource(R.string.settings_repeat), style = MaterialTheme.typography.bodyMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 10, 15, 30).forEach { minutes ->
                        FilterChip(
                            selected = settings.repeatMinutes == minutes,
                            onClick = { onUpdate { it.copy(repeatMinutes = minutes) } },
                            label = {
                                Text(
                                    if (minutes == 0) {
                                        stringResource(R.string.repeat_off)
                                    } else {
                                        stringResource(R.string.repeat_minutes, minutes)
                                    },
                                )
                            },
                        )
                    }
                }
                HorizontalDivider()
                TextButton(onClick = { confirmReset = true }) {
                    Text(stringResource(R.string.settings_reset), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )

    editingTime?.let { field ->
        val orderError = stringResource(R.string.error_wake_before_bed)
        val current = if (field == TimeField.Wake) settings.wakeMinutes else settings.bedMinutes
        TimePickerDialog(
            title = stringResource(if (field == TimeField.Wake) R.string.settings_first_pill else R.string.settings_quiet_after),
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
                if (ok) null else orderError
            },
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            title = stringResource(R.string.reset_title),
            text = stringResource(R.string.reset_text),
            confirm = stringResource(R.string.reset),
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
