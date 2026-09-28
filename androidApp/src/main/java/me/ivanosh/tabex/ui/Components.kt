package me.ivanosh.tabex.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalTime
import me.ivanosh.tabex.R
import me.ivanosh.tabex.domain.AdviceLevel
import me.ivanosh.tabex.domain.DayPlan
import me.ivanosh.tabex.domain.Phase
import me.ivanosh.tabex.domain.SmokingStage
import me.ivanosh.tabex.domain.TabexGuide
import me.ivanosh.tabex.domain.TabexSchedule

/** Ряд кружков-таблеток, как на блистере: заполненные — принятые. */
@Composable
fun PillDots(taken: Int, total: Int, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            val filled = i < taken
            val color = MaterialTheme.colorScheme.primary
            Spacer(
                Modifier
                    .size(size)
                    .background(if (filled) color else Color.Transparent, CircleShape)
                    .border(2.dp, color, CircleShape)
            )
        }
    }
}

@Composable
fun AdviceCard(title: String, text: String, level: AdviceLevel, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    val colors = when (level) {
        AdviceLevel.Info -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
        AdviceLevel.Warning -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
        AdviceLevel.Success -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    }
    Card(modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(text, style = MaterialTheme.typography.bodyMedium)
            action?.invoke()
        }
    }
}

@Composable
fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        FilledTonalIconButton(onClick = { onChange(value - 1) }, enabled = value > range.first) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            value.toString(),
            Modifier.width(40.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        FilledTonalIconButton(onClick = { onChange(value + 1) }, enabled = value < range.last) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.more))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    title: String,
    initial: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
    validate: (LocalTime) -> String? = { null }
) {
    val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour = true)
    val picked = LocalTime(state.hour, state.minute)
    val error = validate(picked)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state)
                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(picked) }, enabled = error == null) { Text(stringResource(R.string.done)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm()
                onDismiss()
            }) {
                Text(confirm, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@get:StringRes
val Phase.descriptionRes: Int
    get() = when (this) {
        Phase.First -> R.string.phase_first
        Phase.Second -> R.string.phase_second
        Phase.Third -> R.string.phase_third
        Phase.Fourth -> R.string.phase_fourth
        Phase.Fifth -> R.string.phase_fifth
    }

@get:StringRes
val Phase.tipRes: Int
    get() = when (this) {
        Phase.First -> R.string.phase_tip_first
        Phase.Second -> R.string.phase_tip_second
        Phase.Third -> R.string.phase_tip_third
        Phase.Fourth -> R.string.phase_tip_fourth
        Phase.Fifth -> R.string.phase_tip_fifth
    }

@Composable
fun dayPlanDescription(plan: DayPlan): String = if (plan.day == TabexSchedule.COURSE_DAYS) {
    stringResource(R.string.phase_last_day)
} else {
    stringResource(plan.phase.descriptionRes)
}

@Composable
fun SmokingAdviceCard(day: Int) {
    val stage = TabexGuide.smokingStage(day)
    val (title, text) = when (stage) {
        SmokingStage.ReduceAllowed -> stringResource(R.string.smoking_reduce_title) to stringResource(
            R.string.smoking_reduce_text,
            TabexSchedule.QUIT_SMOKING_DEADLINE_DAY,
            TabexGuide.daysUntilQuitDeadline(day)
        )
        SmokingStage.QuitTomorrow ->
            stringResource(R.string.smoking_tomorrow_title) to stringResource(R.string.smoking_tomorrow_text)
        SmokingStage.QuitToday ->
            stringResource(R.string.smoking_today_title) to stringResource(R.string.smoking_today_text)
        SmokingStage.NoSmoking ->
            stringResource(R.string.smoking_none_title) to stringResource(R.string.smoking_none_text)
    }
    AdviceCard(title, text, stage.level)
}

/** Кнопка-действие внутри [AdviceCard]: цвет берётся от карточки, иначе на цветном фоне текст теряется. */
@Composable
fun AdviceAction(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}
