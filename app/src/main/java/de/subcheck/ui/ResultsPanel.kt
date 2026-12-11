package de.subcheck.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.subcheck.R
import de.subcheck.data.InteractionRule
import de.subcheck.data.Severity
import de.subcheck.data.Substance

data class PairResult(val a: Substance, val b: Substance, val rule: InteractionRule?)

@Composable
fun ResultsPanel(pairs: List<PairResult>, german: Boolean, modifier: Modifier = Modifier) {
    val checked = pairs.count { it.rule != null }
    Column(modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.results_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            stringResource(R.string.pairs_checked, pairs.size, pairs.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (checked == 0) {
            Text(
                stringResource(R.string.no_interactions_found),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        // Plain Column: a nested LazyColumn inside the parent verticalScroll can
        // collapse to zero height, hiding the results after pressing Compare.
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pairs.forEach { pair -> PairRow(pair, german) }
        }
    }
}

@Composable
private fun PairRow(pair: PairResult, german: Boolean) {
    val (container, content) = when (pair.rule?.severity) {
        Severity.DANGEROUS -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        Severity.MODERATE -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        Severity.MINOR -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${pair.a.name(german)} ↔ ${pair.b.name(german)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = content,
                    modifier = Modifier.weight(1f),
                )
                pair.rule?.severity?.let { SeverityBadge(it, content) }
            }
            if (pair.rule != null) {
                Text(
                    pair.rule.text(german),
                    style = MaterialTheme.typography.bodyMedium,
                    color = content,
                )
            }
        }
    }
}

@Composable
private fun SeverityBadge(severity: Severity, color: Color) {
    val label = stringResource(
        when (severity) {
            Severity.DANGEROUS -> R.string.severity_dangerous
            Severity.MODERATE -> R.string.severity_moderate
            Severity.MINOR -> R.string.severity_minor
        }
    )
    Text(
        label.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = color,
        modifier = Modifier.padding(start = 8.dp),
    )
}