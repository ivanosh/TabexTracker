package me.ivanosh.tabex.ui

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.ivanosh.tabex.R
import me.ivanosh.tabex.domain.AdviceLevel

/** Разделы по официальной инструкции к Табексу; тексты — в строковых ресурсах. */
private val sections = listOf(
    R.string.guide_how_title to R.array.guide_how,
    R.string.guide_smoking_title to R.array.guide_smoking,
    R.string.guide_side_effects_title to R.array.guide_side_effects,
    R.string.guide_overdose_title to R.array.guide_overdose,
    R.string.guide_contraindications_title to R.array.guide_contraindications,
    R.string.guide_caution_title to R.array.guide_caution,
)

@Composable
fun GuideScreen() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AdviceCard(stringResource(R.string.important), stringResource(R.string.disclaimer), AdviceLevel.Info)
        }
        items(sections, key = { it.first }) { (title, items) -> GuideSection(title, items) }
    }
}

@Composable
private fun GuideSection(@StringRes title: Int, @ArrayRes items: Int) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            stringArrayResource(items).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
