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
import de.subcheck.data.Amplifier
import de.subcheck.data.CombinationHint
import de.subcheck.data.InteractionRule
import de.subcheck.data.Severity
import de.subcheck.data.Substance

data class PairResult(val a: Substance, val b: Substance, val rule: InteractionRule?)

@Composable
fun ResultsPanel(
    pairs: List<PairResult>,
    hints: List<CombinationHint> = emptyList(),
    amplifiers: List<Amplifier> = emptyList(),
    german: Boolean,
    modifier: Modifier = Modifier,
) {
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
        if (checked == 0 && hints.isEmpty() && amplifiers.isEmpty()) {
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
        val noInteraction = pairs.filter { it.rule == null }
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            pairs.filter { it.rule != null }.forEach { pair -> PairRow(pair, german) }
            if (hints.isNotEmpty()) {
                Text(
                    stringResource(R.string.combination_effects_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                )
                hints.forEach { hint -> HintCard(hint, german) }
            }
            if (amplifiers.isNotEmpty()) {
                Text(
                    stringResource(R.string.amplifiers_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                )
                amplifiers.forEach { amp -> AmplifierCard(amp, german) }
            }
            // Checked pairs without a known interaction, listed last.
            if (noInteraction.isNotEmpty()) {
                Text(
                    stringResource(R.string.checked_pairs_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                )
                noInteraction.forEach { pair -> PairRow(pair, german) }
            }
        }
    }
}

/** Shared card shell: severity-tinted card with badge and text. */
@Composable
private fun SeverityCard(severity: Severity, title: String?, text: String) {
    val (container, content) = when (severity) {
        Severity.DANGEROUS -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        Severity.MODERATE -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        Severity.MINOR -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title ?: "",
                    style = MaterialTheme.typography.titleSmall,
                    color = content,
                    modifier = Modifier.weight(1f),
                )
                SeverityBadge(severity, content)
            }
            Text(text, style = MaterialTheme.typography.bodyMedium, color = content)
        }
    }
}

@Composable
private fun HintCard(hint: CombinationHint, german: Boolean) {
    SeverityCard(
        severity = hint.severity,
        title = null,
        text = if (german) hint.textDe else hint.textEn,
    )
}

@Composable
private fun AmplifierCard(amp: Amplifier, german: Boolean) {
    SeverityCard(
        severity = amp.severity,
        title = null,
        text = if (german) amp.textDe else amp.textEn,
    )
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
            } else {
                Text(
                    stringResource(R.string.no_interaction_pair),
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.7f),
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