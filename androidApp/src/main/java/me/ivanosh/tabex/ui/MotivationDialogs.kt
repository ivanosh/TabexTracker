package me.ivanosh.tabex.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.R
import me.ivanosh.tabex.domain.Milestone
import me.ivanosh.tabex.domain.TabexSchedule

/** Праздничный диалог на важных этапах курса. */
@Composable
fun MilestoneDialog(milestone: Milestone, onDismiss: () -> Unit) {
    val (emoji, title, text) = when (milestone) {
        Milestone.FirstPill -> Triple(
            "🚀",
            stringResource(R.string.milestone_first_title),
            stringResource(R.string.milestone_first_text),
        )
        is Milestone.DayComplete -> Triple(
            "✅",
            stringResource(R.string.milestone_day_title, milestone.day),
            stringResource(R.string.milestone_day_text, TabexSchedule.COURSE_DAYS - milestone.day),
        )
        Milestone.QuitDayPassed -> Triple(
            "🚭",
            stringResource(R.string.milestone_quit_day_title),
            stringResource(R.string.milestone_quit_day_text),
        )
        is Milestone.PhaseComplete -> Triple(
            "📉",
            stringResource(R.string.milestone_phase_title),
            stringResource(R.string.milestone_phase_text, stringResource(milestone.next.descriptionRes)),
        )
        Milestone.HalfCourse -> Triple(
            "🌓",
            stringResource(R.string.milestone_half_title),
            stringResource(R.string.milestone_half_text),
        )
        Milestone.CourseComplete -> Triple(
            "🏆",
            stringResource(R.string.milestone_complete_title),
            stringResource(R.string.milestone_complete_text),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(emoji, style = MaterialTheme.typography.displayMedium) },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = { Text(text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        confirmButton = { Button(onClick = onDismiss) { Text(stringResource(R.string.milestone_continue)) } },
    )
}

/** Вопрос после крайнего срока: удалось ли бросить курить. */
@Composable
fun SmokingCheckDialog(day: Int, onQuit: () -> Unit, onStillSmoking: () -> Unit, onLater: () -> Unit) {
    AlertDialog(
        onDismissRequest = onLater,
        icon = { Text("🚭", style = MaterialTheme.typography.displaySmall) },
        title = { Text(stringResource(R.string.smoking_check_title, day), textAlign = TextAlign.Center) },
        text = { Text(stringResource(R.string.smoking_check_text)) },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = onQuit, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.smoking_check_quit))
                }
                OutlinedButton(onClick = onStillSmoking, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.smoking_check_still))
                }
                TextButton(onClick = onLater, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.smoking_check_later))
                }
            }
        },
    )
}

/** Рекомендация прервать курс и повторить его позже, с напоминанием через 60, 75 или 90 дней. */
@Composable
fun StopCourseDialog(onStop: (retryInDays: Int) -> Unit, onContinue: () -> Unit) {
    AlertDialog(
        onDismissRequest = onContinue,
        title = { Text(stringResource(R.string.stop_course_title)) },
        text = { Text(stringResource(R.string.stop_course_text)) },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(60, 75, 90).forEach { days ->
                    OutlinedButton(onClick = { onStop(days) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.stop_course_remind_in, days))
                    }
                }
                TextButton(onClick = onContinue, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(stringResource(R.string.stop_course_continue))
                }
            }
        },
    )
}
