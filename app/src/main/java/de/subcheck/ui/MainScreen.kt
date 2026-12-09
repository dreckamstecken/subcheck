package de.subcheck.ui

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.subcheck.R
import de.subcheck.data.Category
import de.subcheck.data.Interactions
import de.subcheck.data.Substances
import de.subcheck.data.Substance
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainScreen() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("subcheck", Context.MODE_PRIVATE) }
    var german by remember {
        mutableStateOf(prefs.getBoolean("german", Locale.getDefault().language == "de"))
    }
    var showDisclaimer by remember { mutableStateOf(!prefs.getBoolean("disclaimer_done", false)) }
    var showSettings by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf<Category?>(null) }
    val selected = remember { mutableStateOf(emptySet<String>()) }

    val visible = Substances.all.filter { s ->
        (categoryFilter == null || s.category == categoryFilter) &&
            (query.isBlank() || s.name(german).contains(query, ignoreCase = true))
    }

    val pairs = remember(selected.value, german) {
        val subs = Substances.all.filter { it.id in selected.value }
        val out = mutableListOf<PairResult>()
        for (i in subs.indices) for (j in i + 1 until subs.size) {
            val a = subs[i]; val b = subs[j]
            out += PairResult(a, b, Interactions.find(a.id, b.id))
        }
        out.sortedWith(compareBy({ it.rule?.severity?.ordinal ?: 3 }, { it.a.id }))
    }

    fun dismissDisclaimer() {
        showDisclaimer = false
        prefs.edit().putBoolean("disclaimer_done", true).apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Filled.Settings, stringResource(R.string.settings))
                    }
                },
            )
        },
    ) { padding ->
        androidx.compose.foundation.layout.Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
        ) {
            if (selected.value.size < 2) {
                Text(
                    stringResource(R.string.no_substances_selected),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                ResultsPanel(pairs, german)
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
            ) {
                CategoryChip(categoryFilter == null, R.string.select_substances) { categoryFilter = null }
                CategoryChip(categoryFilter == Category.PSYCHOPHARMA, R.string.cat_psychopharmaceuticals) { categoryFilter = Category.PSYCHOPHARMA }
                CategoryChip(categoryFilter == Category.MEDICINE, R.string.cat_other_medicines) { categoryFilter = Category.MEDICINE }
                CategoryChip(categoryFilter == Category.DRUG, R.string.cat_illegal_drugs) { categoryFilter = Category.DRUG }
                CategoryChip(categoryFilter == Category.HERB, R.string.cat_herbs_plants) { categoryFilter = Category.HERB }
            }

            FlowRow(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
            ) {
                visible.forEach { s ->
                    FilterChip(
                        selected = s.id in selected.value,
                        onClick = {
                            selected.value =
                                if (s.id in selected.value) selected.value - s.id else selected.value + s.id
                        },
                        label = { Text("${s.emoji} ${s.name(german)}") },
                    )
                }
            }
        }
    }

    if (showDisclaimer) {
        DisclaimerDialog(onDismiss = ::dismissDisclaimer, onNeverShow = ::dismissDisclaimer)
    }
    if (showSettings) {
        SettingsDialog(
            german = german,
            onGerman = { german = it; prefs.edit().putBoolean("german", it).apply() },
            onShowDisclaimer = { showSettings = false; showDisclaimer = true },
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun CategoryChip(selected: Boolean, labelRes: Int, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(stringResource(labelRes)) })
}

@Composable
fun SettingsDialog(
    german: Boolean,
    onGerman: (Boolean) -> Unit,
    onShowDisclaimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings)) },
        text = {
            androidx.compose.foundation.layout.Column {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(selected = !german, onClick = { onGerman(false) }, label = { Text(stringResource(R.string.language_english)) })
                    FilterChip(selected = german, onClick = { onGerman(true) }, label = { Text(stringResource(R.string.language_german)) })
                }
                TextButton(onClick = onShowDisclaimer) { Text(stringResource(R.string.show_disclaimer)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.disclaimer_ok)) } },
    )
}