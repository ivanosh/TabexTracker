package me.ivanosh.tabex.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.R
import me.ivanosh.tabex.domain.CourseSnapshot
import me.ivanosh.tabex.domain.DayProgress
import me.ivanosh.tabex.domain.Phase
import me.ivanosh.tabex.domain.TabexSchedule

@Composable
fun CourseScreen(snapshot: CourseSnapshot) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        fullWidth { OverviewCard(snapshot) }
        fullWidth { PhasesCard(snapshot) }
        fullWidth {
            Text(
                stringResource(R.string.course_by_day),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        items(snapshot.days, key = { it.plan.day }) { DayCell(it) }
    }
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun OverviewCard(snapshot: CourseSnapshot) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { snapshot.progress },
                    modifier = Modifier.size(96.dp),
                    strokeWidth = 8.dp,
                )
                Text("${(snapshot.progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
            }
            Column(Modifier.padding(start = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.course_pills_of, snapshot.totalTaken, TabexSchedule.TOTAL_PILLS),
                    style = MaterialTheme.typography.titleMedium,
                )
                val daysLeft = (TabexSchedule.COURSE_DAYS - snapshot.courseDay).coerceAtLeast(0)
                Text(stringResource(R.string.course_days_left, daysLeft))
                Text(
                    stringResource(
                        R.string.course_dates,
                        snapshot.days.first().date.formatShort(),
                        snapshot.days.last().date.formatShort(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val missed = snapshot.days.filter { it.isPast && !it.isComplete }.sumOf { it.plan.pills - it.taken }
                if (missed > 0) {
                    Text(
                        pluralStringResource(R.plurals.course_missed, missed, missed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun PhasesCard(snapshot: CourseSnapshot) {
    val current = snapshot.todayPlan?.phase
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.course_schedule), style = MaterialTheme.typography.titleMedium)
            Phase.entries.forEach { phase ->
                val isCurrent = phase == current
                Row {
                    Text(
                        stringResource(R.string.phase_days, phase.days.first, phase.days.last),
                        Modifier.weight(0.35f),
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        stringResource(phase.descriptionRes),
                        Modifier.weight(0.65f),
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: DayProgress) {
    val scheme = MaterialTheme.colorScheme
    val container = when {
        day.isComplete -> scheme.primaryContainer
        day.isPast -> scheme.errorContainer
        else -> scheme.surfaceVariant
    }
    Card(
        modifier = Modifier.aspectRatio(0.75f),
        colors = CardDefaults.cardColors(containerColor = container),
        border = if (day.isToday) BorderStroke(2.dp, scheme.primary) else null,
    ) {
        Column(
            Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text(
                day.plan.day.toString() + if (day.plan.day == TabexSchedule.QUIT_SMOKING_DEADLINE_DAY) " 🚭" else "",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(day.date.formatShort(), style = MaterialTheme.typography.labelSmall)
            Text("${minOf(day.taken, day.plan.pills)}/${day.plan.pills}", style = MaterialTheme.typography.labelMedium)
            if (day.cigarettes > 0) {
                Text("🚬${day.cigarettes}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
