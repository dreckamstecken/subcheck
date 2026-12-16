package de.subcheck.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.subcheck.R
import de.subcheck.data.Combination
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
        // English is the default; the German choice is persisted.
        mutableStateOf(prefs.getBoolean("german", false))
    }
    // Force the resource locale so every stringResource (incl. dialogs and
    // chips) follows the toggle. stringResource resolves via LocalContext and
    // LocalConfiguration, so override both with a configuration-context that
    // carries the selected locale.
    val locale = if (german) Locale.GERMAN else Locale.ENGLISH
    val localized = remember(locale) {
        ctx.createConfigurationContext(
            Configuration(ctx.resources.configuration).apply { setLocale(locale) }
        )
    }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.resources.configuration,
        LocalView provides LocalView.current,
    ) {
        MainScreenContent(
            german,
            onGerman = {
                german = it
                prefs.edit().putBoolean("german", it).apply()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MainScreenContent(
    german: Boolean,
    onGerman: (Boolean) -> Unit,
) {
    // Show the disclaimer on every launch, in the user's current language.
    // On the very first launch the language is English (the default).
    var showDisclaimer by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val selected = remember { mutableStateOf(emptySet<String>()) }
    // Comparison is triggered by the button; results only appear after pressing it.
    var compared by remember { mutableStateOf(emptySet<String>()) }

    // Autocomplete suggestions while typing in the substance input field.
    val suggestions = remember(query, german, selected.value) {
        if (query.isBlank()) emptyList()
        else Substances.all.filter { s ->
            s.id !in selected.value && s.name(german).contains(query, ignoreCase = true)
        }.take(8)
    }

    val pairs = remember(compared) {
        val subs = Substances.all.filter { it.id in compared }
        val out = mutableListOf<PairResult>()
        for (i in subs.indices) for (j in i + 1 until subs.size) {
            val a = subs[i]; val b = subs[j]
            out += PairResult(a, b, Interactions.find(a, b))
        }
        out.sortedWith(compareBy({ it.rule?.severity?.ordinal ?: Int.MAX_VALUE }, { it.a.id }))
    }
    val hints = remember(compared) {
        Combination.hints(Substances.all.filter { it.id in compared })
    }
    val amplifiers = remember(compared) {
        Interactions.findAmplifiers(Substances.all.filter { it.id in compared })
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
            // Chips of the substances chosen so far; tap the cross to remove them.
            if (selected.value.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
                ) {
                    Substances.all.filter { it.id in selected.value }.forEach { s ->
                        AssistChip(
                            onClick = { selected.value = selected.value - s.id },
                            label = { Text("${s.emoji} ${s.name(german)}") },
                            trailingIcon = {
                                Icon(Icons.Filled.Close, stringResource(R.string.remove), Modifier.size(18.dp))
                            },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.search)) },
                placeholder = { Text(stringResource(R.string.add_substance)) },
                singleLine = true,
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, stringResource(R.string.clear))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // Autocomplete suggestions below the input field.
            if (suggestions.isNotEmpty()) {
                ElevatedCard {
                    Column {
                        suggestions.forEach { s ->
                            TextButton(
                                onClick = {
                                    selected.value = selected.value + s.id
                                    query = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("${s.emoji} ${s.name(german)}")
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { compared = selected.value },
                enabled = selected.value.size >= 2,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.compare_button, selected.value.size))
            }

            // Results sit below the button so they are in view right after pressing it.
            if (selected.value.size < 2) {
                Text(
                    stringResource(R.string.no_substances_selected),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (compared.size < 2) {
                Text(
                    stringResource(R.string.compare_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                ResultsPanel(pairs, hints, amplifiers, german)
            }
        }
    }

    if (showDisclaimer) {
        DisclaimerDialog(
            localized = LocalContext.current,
            onDismiss = { showDisclaimer = false },
        )
    }
    if (showSettings) {
        SettingsDialog(
            localized = LocalContext.current,
            german = german,
            onGerman = onGerman,
            onShowDisclaimer = { showSettings = false; showDisclaimer = true },
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
fun SettingsDialog(
    localized: Context,
    german: Boolean,
    onGerman: (Boolean) -> Unit,
    onShowDisclaimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val res = localized.resources
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(res.getString(R.string.settings)) },
        text = {
            androidx.compose.foundation.layout.Column {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(selected = !german, onClick = { onGerman(false) }, label = { Text(res.getString(R.string.language_english)) })
                    FilterChip(selected = german, onClick = { onGerman(true) }, label = { Text(res.getString(R.string.language_german)) })
                }
                TextButton(onClick = onShowDisclaimer) { Text(res.getString(R.string.show_disclaimer)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(res.getString(R.string.disclaimer_ok)) } },
    )
}