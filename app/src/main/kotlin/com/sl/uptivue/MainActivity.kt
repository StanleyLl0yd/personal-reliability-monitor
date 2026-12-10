package com.sl.uptivue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sl.uptivue.data.ThemePreference
import com.sl.uptivue.ui.EvidenceViewModel
import com.sl.uptivue.ui.HistoryState
import com.sl.uptivue.ui.SettingsState
import com.sl.uptivue.ui.WriteState
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val model: EvidenceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Uptivue(model) }
    }
}

private enum class Destination(
    val title: Int,
    val symbol: String,
) {
    OVERVIEW(R.string.overview, "◫"),
    CONTRACTS(R.string.contracts, "≡"),
    INCIDENTS(R.string.incidents, "◇"),
    HISTORY(R.string.history, "◷"),
    DIAGNOSTICS(R.string.diagnostics, "⊕"),
}

private fun ThemePreference.title(): Int =
    when (this) {
        ThemePreference.SYSTEM -> R.string.system_theme
        ThemePreference.LIGHT -> R.string.light_theme
        ThemePreference.DARK -> R.string.dark_theme
    }

private val light =
    lightColorScheme(
        primary = Color(0xFF2856B8),
        onPrimary = Color.White,
        secondary = Color(0xFF087F76),
        background = Color(0xFFF4F7FB),
        surface = Color.White,
        onSurface = Color(0xFF152337),
        onBackground = Color(0xFF152337),
        onSurfaceVariant = Color(0xFF52647A),
    )
private val dark =
    darkColorScheme(
        primary = Color(0xFF8CACFF),
        onPrimary = Color(0xFF102349),
        secondary = Color(0xFF5ED9BC),
        background = Color(0xFF101722),
        surface = Color(0xFF1B2839),
        onSurface = Color(0xFFE5EDF8),
        onBackground = Color(0xFFE5EDF8),
        onSurfaceVariant = Color(0xFF94A3B8),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Uptivue(model: EvidenceViewModel) {
    var destination by rememberSaveable { mutableStateOf(Destination.OVERVIEW) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val settingsState by model.settingsState.collectAsStateWithLifecycle()
    val settingsSaving by model.settingsSaving.collectAsStateWithLifecycle()
    val settingsWriteFailed by model.settingsWriteFailed.collectAsStateWithLifecycle()
    val theme = (settingsState as? SettingsState.Ready)?.theme ?: ThemePreference.SYSTEM
    val history by model.history.collectAsStateWithLifecycle()
    val write by model.writeState.collectAsStateWithLifecycle()
    val darkTheme = theme == ThemePreference.DARK || (theme == ThemePreference.SYSTEM && isSystemInDarkTheme())
    MaterialTheme(colorScheme = if (darkTheme) dark else light) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (settings) stringResource(R.string.settings) else stringResource(R.string.app_name)) },
                    actions = {
                        TextButton(onClick = { settings = !settings }) {
                            Text(stringResource(if (settings) R.string.back else R.string.settings))
                        }
                    },
                )
            },
            bottomBar = {
                if (!settings) {
                    NavigationBar {
                        Destination.entries.forEach { item ->
                            NavigationBarItem(
                                selected = item == destination,
                                onClick = { destination = item },
                                icon = { Text(item.symbol) },
                                label = { Text(stringResource(item.title)) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (settings) {
                    item { Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleLarge) }
                    when (settingsState) {
                        SettingsState.Loading -> {
                            item { Text(stringResource(R.string.working)) }
                        }

                        SettingsState.Unavailable -> {
                            item { Text(stringResource(R.string.settings_unavailable)) }
                            item { OutlinedButton(onClick = model::retrySettings) { Text(stringResource(R.string.retry)) } }
                        }

                        is SettingsState.Ready -> {
                            items(ThemePreference.entries) { mode ->
                                FilterChip(
                                    selected = theme == mode,
                                    enabled = !settingsSaving,
                                    onClick = { model.setTheme(mode) },
                                    label = { Text(stringResource(mode.title())) },
                                )
                            }
                        }
                    }
                    if (settingsWriteFailed) item { Text(stringResource(R.string.settings_save_failed)) }
                } else {
                    item { Text(stringResource(destination.title), style = MaterialTheme.typography.headlineSmall) }
                    when (destination) {
                        Destination.OVERVIEW -> {
                            item { InfoCard(R.string.coverage_unknown, R.string.no_monitoring) }
                            item { InfoCard(R.string.local_only, R.string.foundation_description) }
                        }

                        Destination.CONTRACTS, Destination.INCIDENTS -> {
                            item { InfoCard(R.string.unavailable, R.string.no_monitoring) }
                        }

                        Destination.DIAGNOSTICS -> {
                            item { InfoCard(R.string.storage_test, R.string.test_explanation) }
                            item {
                                Button(enabled = write != WriteState.BUSY, onClick = model::record) {
                                    Text(stringResource(R.string.record_test))
                                }
                            }
                            item {
                                val status =
                                    when (write) {
                                        WriteState.IDLE -> R.string.test_idle
                                        WriteState.BUSY -> R.string.working
                                        WriteState.RECORDED -> R.string.test_recorded
                                        WriteState.FULL -> R.string.test_full
                                        WriteState.DELETED -> R.string.tests_deleted
                                        WriteState.FAILED -> R.string.storage_unavailable
                                    }
                                Text(stringResource(status))
                            }
                        }

                        Destination.HISTORY -> {
                            item { Text(stringResource(R.string.test_explanation)) }
                            when (val state = history) {
                                HistoryState.Loading -> {
                                    item { Text(stringResource(R.string.working)) }
                                }

                                HistoryState.Unavailable -> {
                                    item { Text(stringResource(R.string.storage_unavailable)) }
                                    item { OutlinedButton(onClick = model::retryHistory) { Text(stringResource(R.string.retry)) } }
                                }

                                is HistoryState.Ready -> {
                                    if (state.rows.isEmpty()) {
                                        item { Text(stringResource(R.string.no_tests)) }
                                    } else {
                                        item {
                                            OutlinedButton(enabled = write != WriteState.BUSY, onClick = model::delete) {
                                                Text(stringResource(R.string.delete_tests))
                                            }
                                        }
                                        if (write == WriteState.FAILED) item { Text(stringResource(R.string.storage_unavailable)) }
                                        items(state.rows, key = { it.evidenceId }) { row ->
                                            Card {
                                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        stringResource(R.string.storage_test),
                                                        style = MaterialTheme.typography.titleMedium,
                                                    )
                                                    val time =
                                                        DateTimeFormatter
                                                            .ofLocalizedDateTime(FormatStyle.MEDIUM)
                                                            .withZone(ZoneId.systemDefault())
                                                            .format(Instant.ofEpochMilli(row.wallTimeMillis))
                                                    Text(time)
                                                    Text(stringResource(R.string.point_coverage))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: Int,
    description: Int,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(description))
        }
    }
}
