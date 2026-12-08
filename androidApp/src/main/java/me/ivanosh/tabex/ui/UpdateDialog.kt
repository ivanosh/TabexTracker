package me.ivanosh.tabex.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.ivanosh.tabex.R
import me.ivanosh.tabex.update.AppUpdater
import me.ivanosh.tabex.update.UpdateState

/** Диалоги апдейтера: найдено обновление, скачивание, разрешение на установку, ошибка, «последняя версия». */
@Composable
fun UpdateDialogs(updater: AppUpdater) {
    val state by updater.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(updater) {
        updater.onResume()
        onPauseOrDispose { }
    }
    val context = LocalContext.current

    when (val current = state) {
        UpdateState.Idle, UpdateState.Checking, UpdateState.Installing -> Unit

        is UpdateState.Available -> AlertDialog(
            onDismissRequest = { updater.postpone(current.update) },
            title = { Text(stringResource(R.string.update_title)) },
            text = {
                Column(
                    Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(stringResource(R.string.update_text, current.update.version))
                    if (current.update.notes.isNotBlank()) {
                        Text(
                            current.update.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { updater.install(current.update) }) { Text(stringResource(R.string.update_install)) }
            },
            dismissButton = {
                TextButton(onClick = { updater.postpone(current.update) }) { Text(stringResource(R.string.update_later)) }
            }
        )

        is UpdateState.Downloading -> AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.update_downloading)) },
            text = {
                val progress = current.progress
                if (progress == null) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {}
        )

        is UpdateState.NeedsInstallPermission -> AlertDialog(
            onDismissRequest = updater::dismiss,
            title = { Text(stringResource(R.string.update_title)) },
            text = { Text(stringResource(R.string.update_permission)) },
            confirmButton = {
                TextButton(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    )
                }) { Text(stringResource(R.string.open_settings)) }
            },
            dismissButton = { TextButton(onClick = updater::dismiss) { Text(stringResource(R.string.cancel)) } }
        )

        UpdateState.UpToDate -> MessageDialog(stringResource(R.string.update_up_to_date), updater::dismiss)
        UpdateState.Failed -> MessageDialog(stringResource(R.string.update_failed), updater::dismiss)
    }
}

@Composable
private fun MessageDialog(text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}
