package me.ivanosh.tabex.ui

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import me.ivanosh.tabex.R
import me.ivanosh.tabex.reminders.AlarmReminderScheduler

data class ReminderPermissions(val notifications: Boolean, val exactAlarms: Boolean) {
    val allGranted: Boolean get() = notifications && exactAlarms
}

private fun Context.readReminderPermissions(): ReminderPermissions {
    val notifications = NotificationManagerCompat.from(this).areNotificationsEnabled() &&
        (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            )
    val exact = AlarmReminderScheduler.canScheduleExact(getSystemService(AlarmManager::class.java))
    return ReminderPermissions(notifications, exact)
}

/** Состояние разрешений, перечитывается при каждом возвращении на экран (например, из системных настроек). */
@Composable
fun rememberReminderPermissions(): ReminderPermissions {
    val context = LocalContext.current
    var permissions by remember { mutableStateOf(context.readReminderPermissions()) }
    LifecycleResumeEffect(Unit) {
        permissions = context.readReminderPermissions()
        onPauseOrDispose { }
    }
    return permissions
}

/** Гайд по настройке напоминаний: уведомления, точные будильники и режим «Не беспокоить». */
@Composable
fun NotificationSetup(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val permissions = rememberReminderPermissions()
    var askedOnce by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { askedOnce = true }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.notif_setup_subtitle), style = MaterialTheme.typography.bodyLarge)

        PermissionCard(
            title = stringResource(R.string.notif_perm_title),
            text = stringResource(R.string.notif_perm_text),
            granted = permissions.notifications,
            action = stringResource(R.string.allow),
            onAction = {
                // Системный диалог показывается ограниченное число раз — дальше только через настройки.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !askedOnce) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    context.openSettings(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }
            },
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PermissionCard(
                title = stringResource(R.string.exact_perm_title),
                text = stringResource(R.string.exact_perm_text),
                granted = permissions.exactAlarms,
                action = stringResource(R.string.allow),
                onAction = {
                    context.openSettings(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                    )
                },
            )
        }
        PermissionCard(
            title = stringResource(R.string.dnd_title),
            text = stringResource(R.string.dnd_text),
            granted = false,
            action = stringResource(R.string.open_settings),
            outlined = true,
            onAction = { context.openSettings(Intent(Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS)) },
        )
    }
}

@Composable
private fun PermissionCard(
    title: String,
    text: String,
    granted: Boolean,
    action: String,
    onAction: () -> Unit,
    outlined: Boolean = false,
) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (granted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (granted) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        stringResource(R.string.status_allowed),
                        Modifier.padding(start = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(text, style = MaterialTheme.typography.bodyMedium)
            if (!granted) {
                if (outlined) {
                    OutlinedButton(onClick = onAction) { Text(action) }
                } else {
                    FilledTonalButton(onClick = onAction) { Text(action) }
                }
            }
        }
    }
}

private fun Context.openSettings(intent: Intent) {
    runCatching { startActivity(intent) }
        .onFailure { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }
}
