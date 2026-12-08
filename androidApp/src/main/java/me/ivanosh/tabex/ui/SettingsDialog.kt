package me.ivanosh.tabex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.BuildConfig
import me.ivanosh.tabex.R
import me.ivanosh.tabex.domain.ReminderSettings
import me.ivanosh.tabex.update.AppUpdater
import me.ivanosh.tabex.update.UpdateState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    settings: ReminderSettings,
    onUpdate: ((ReminderSettings) -> ReminderSettings) -> Unit,
    onOpenNotificationSetup: () -> Unit,
    onReset: () -> Unit,
    updater: AppUpdater?,
    onDismiss: () -> Unit
) {
    var editingWake by remember { mutableStateOf(false) }
    var editingBed by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings)) },
        text = {
            // Прокрутка: с крупным системным шрифтом настройки не помещаются в диалог.
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_reminders), Modifier.weight(1f))
                    Switch(checked = settings.enabled, onCheckedChange = { on -> onUpdate { it.copy(enabled = on) } })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_first_pill), Modifier.weight(1f))
                    OutlinedButton(onClick = { editingWake = true }) {
                        Text(minutesToTime(settings.wakeMinutes).format())
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_bedtime))
                        Text(
                            stringResource(R.string.settings_bedtime_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = { editingBed = true }) {
                        Text(minutesToTime(settings.bedMinutes).format())
                    }
                }
                Text(stringResource(R.string.settings_repeat_minutes), style = MaterialTheme.typography.bodyMedium)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 10, 15, 30).forEach { minutes ->
                        FilterChip(
                            selected = settings.repeatMinutes == minutes,
                            onClick = { onUpdate { it.copy(repeatMinutes = minutes) } },
                            label = {
                                Text(if (minutes == 0) stringResource(R.string.repeat_off) else minutes.toString())
                            }
                        )
                    }
                }
                TextButton(onClick = onOpenNotificationSetup) {
                    Text(stringResource(R.string.settings_notifications))
                }
                HorizontalDivider()
                if (updater != null) {
                    UpdateSettings(updater)
                    HorizontalDivider()
                }
                TextButton(onClick = { confirmReset = true }) {
                    Text(stringResource(R.string.settings_reset), color = MaterialTheme.colorScheme.error)
                }
                Text(
                    stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )

    if (editingWake) {
        TimePickerDialog(
            title = stringResource(R.string.settings_first_pill),
            initial = minutesToTime(settings.wakeMinutes),
            onConfirm = { time ->
                onUpdate { it.copy(wakeMinutes = time.toMinutes()) }
                editingWake = false
            },
            onDismiss = { editingWake = false }
        )
    }

    if (editingBed) {
        TimePickerDialog(
            title = stringResource(R.string.settings_bedtime),
            initial = minutesToTime(settings.bedMinutes),
            onConfirm = { time ->
                onUpdate { it.copy(bedMinutes = time.toMinutes()) }
                editingBed = false
            },
            onDismiss = { editingBed = false }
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
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun UpdateSettings(updater: AppUpdater) {
    val autoCheck by updater.autoCheck.collectAsState()
    val state by updater.state.collectAsState()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.settings_auto_update), Modifier.weight(1f))
        Switch(checked = autoCheck, onCheckedChange = updater::setAutoCheck)
    }
    val checking = state == UpdateState.Checking
    TextButton(onClick = updater::checkNow, enabled = !checking) {
        Text(stringResource(if (checking) R.string.update_checking else R.string.settings_check_now))
    }
}
