package com.sl.uptivue.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sl.uptivue.R
import com.sl.uptivue.core.availability.*
import com.sl.uptivue.data.network.AvailabilityObservationRow
import com.sl.uptivue.data.network.ContractHistory
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private fun NetworkUiState.selectedContract() = contracts.firstOrNull { it.id == selected }
private fun NetworkUiState.busy() = notice == NetworkNotice.BUSY || checking

fun LazyListScope.networkOverview(state: NetworkUiState) {
    item("network-overview") {
        NetworkCard {
            Text(stringResource(R.string.network_manual_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.network_manual_coverage))
            val contract = state.selectedContract()
            val latest = state.history?.timeline?.latest
            if (state.notice == NetworkNotice.FAILED) {
                Text(stringResource(R.string.network_failed))
            } else if (contract == null || latest == null) {
                Text(stringResource(R.string.coverage_unknown))
                Text(stringResource(R.string.network_no_check))
            } else {
                Text(contract.address ?: stringResource(R.string.network_endpoint_unavailable))
                Text(stringResource(R.string.network_last_result, stringResource(latest.outcome.label())))
                if (latest.limitation == AssessmentLimitation.OVERLAPPING_OBSERVATIONS) {
                    Text(stringResource(R.string.network_overlapping_observations))
                }
                Text(formatTime(latest.latest.completedWallMillis))
                state.history?.latestRecord()?.let { ObservedPath(it) }
                    ?: Text(stringResource(R.string.network_observed_context_unknown))
                Text(stringResource(R.string.network_unresolved, state.history?.timeline?.incidents?.count { it.recovery == null } ?: 0))
                IgnoredObservations(state.history)
            }
        }
    }
}

fun LazyListScope.networkContracts(state: NetworkUiState, model: AvailabilityViewModel) {
    networkSelection(state, model)
    item("network-create") {
        var address by remember { mutableStateOf("") }
        var grace by remember { mutableStateOf("0") }
        LaunchedEffect(state.notice) {
            if (state.notice == NetworkNotice.SAVED) address = ""
        }
        NetworkCard {
            Text(stringResource(R.string.network_add), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.network_contract_explanation))
            OutlinedTextField(
                value = address, onValueChange = { if (it.length <= 2048) address = it },
                modifier = Modifier.fillMaxWidth(), enabled = !state.busy(),
                label = { Text(stringResource(R.string.network_address)) },
                placeholder = { Text("https://example.test/health") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, autoCorrectEnabled = false),
                singleLine = true,
            )
            OutlinedTextField(
                value = grace, onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) grace = it },
                modifier = Modifier.fillMaxWidth(), enabled = !state.busy(),
                label = { Text(stringResource(R.string.network_grace)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            Button(enabled = !state.busy(), onClick = { model.create(address, grace) }) {
                Text(stringResource(R.string.network_save))
            }
            NetworkStatus(state)
        }
    }
    if (state.selected != null) {
        item("network-delete-contract") {
            ConfirmDelete(state, R.string.network_delete_contract, R.string.network_delete_contract_explanation, model::deleteContract)
        }
    }
}

fun LazyListScope.networkDiagnostics(state: NetworkUiState, model: AvailabilityViewModel) {
    networkSelection(state, model)
    item("network-diagnostics") {
        NetworkCard {
            Text(stringResource(R.string.network_manual_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.network_consent))
            Text(stringResource(R.string.network_manual_coverage))
            val contract = state.selectedContract()
            if (contract == null) {
                Text(stringResource(R.string.network_create_first))
            } else {
                Text(contract.address ?: stringResource(R.string.network_endpoint_unavailable))
                if (state.checking) {
                    OutlinedButton(onClick = model::cancelCheck) { Text(stringResource(R.string.network_cancel)) }
                } else {
                    Button(enabled = !state.busy() && contract.address != null, onClick = model::check) {
                        Text(stringResource(R.string.network_check))
                    }
                }
            }
            NetworkStatus(state)
            state.history?.timeline?.latest?.let { latest ->
                Text(stringResource(R.string.network_last_result, stringResource(latest.outcome.label())))
                if (latest.limitation == AssessmentLimitation.OVERLAPPING_OBSERVATIONS) {
                    Text(stringResource(R.string.network_overlapping_observations))
                }
                Text(formatTime(latest.latest.completedWallMillis))
                Text(resultDescription(latest.latest.outcome))
                latest.latest.scopeGap?.let { Text(stringResource(R.string.network_scope_gap, stringResource(it.label()))) }
                state.history?.latestRecord()?.let { ObservedPath(it) }
                    ?: Text(stringResource(R.string.network_observed_context_unknown))
                IgnoredObservations(state.history)
            }
        }
    }
}

fun LazyListScope.networkHistory(state: NetworkUiState, model: AvailabilityViewModel) {
    networkSelection(state, model)
    val records = state.history?.records.orEmpty()
    item("network-history-header") {
        Text(stringResource(R.string.network_history), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.network_manual_coverage))
        NetworkStatus(state)
        IgnoredObservations(state.history)
        if (records.isEmpty() && state.notice != NetworkNotice.FAILED && !state.busy()) Text(stringResource(R.string.network_no_check))
    }
    if (records.isNotEmpty()) item("network-clear-history") {
        ConfirmDelete(state, R.string.network_clear_history, R.string.network_clear_history_explanation, model::deleteHistory)
    }
    items(records.asReversed(), key = { "network-${it.evidenceId}" }) { record ->
        NetworkCard { ObservationDetails(record) }
    }
}

fun LazyListScope.networkIncidents(state: NetworkUiState, model: AvailabilityViewModel) {
    networkSelection(state, model)
    val history = state.history
    val incidents = history?.timeline?.incidents.orEmpty()
    item("network-incident-heading") {
        NetworkStatus(state)
        Text(stringResource(R.string.network_incident_explanation))
        if (incidents.isEmpty() && state.notice != NetworkNotice.FAILED && !state.busy()) Text(stringResource(R.string.network_no_incident))
    }
    if (history != null) {
        val byId = history.records.associateBy { it.evidenceId }
        items(incidents.asReversed(), key = { "incident-${it.confirmation.latest.id}" }) { incident ->
            NetworkCard {
                Text(stringResource(if (incident.recovery == null) R.string.network_incident_open else R.string.network_incident_recovered),
                    style = MaterialTheme.typography.titleMedium)
                val first = byId[incident.firstFailureId.toString()]
                val confirmation = byId[incident.confirmation.latest.id.toString()]
                if (first != null) {
                    Text(stringResource(R.string.network_first_failure))
                    ObservationDetails(first)
                }
                if (confirmation != null && confirmation.evidenceId != first?.evidenceId) {
                    Text(stringResource(R.string.network_confirmation))
                    ObservationDetails(confirmation)
                }
                incident.recovery?.let { recovery ->
                    byId[recovery.id.toString()]?.let {
                        Text(stringResource(R.string.network_recovery))
                        ObservationDetails(it)
                    }
                }
                Text(stringResource(if (incident.recovery == null) R.string.network_retest_advice else R.string.network_recovery_limit))
            }
        }
    }
}

private fun LazyListScope.networkSelection(state: NetworkUiState, model: AvailabilityViewModel) {
    item("network-selection") {
        var expanded by remember { mutableStateOf(false) }
        val selected = state.selectedContract()
        NetworkCard {
            Text(stringResource(R.string.network_selected), style = MaterialTheme.typography.titleMedium)
            Text(selected?.address ?: stringResource(if (selected == null) R.string.network_create_first else R.string.network_endpoint_unavailable))
            selected?.let { Text(stringResource(R.string.network_grace_value, it.graceMillis / 1000)) }
            if (state.contracts.size > 1) {
                Box {
                    OutlinedButton(enabled = !state.busy(), onClick = { expanded = true }) {
                        Text(stringResource(R.string.network_choose))
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        state.contracts.forEach { contract ->
                            DropdownMenuItem(
                                text = { Text(contract.address ?: contract.id.toString()) },
                                onClick = { expanded = false; model.select(contract.id) },
                            )
                        }
                    }
                }
            }
            if (state.notice == NetworkNotice.FAILED) {
                OutlinedButton(onClick = model::refresh) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}

@Composable
private fun ConfirmDelete(state: NetworkUiState, title: Int, explanation: Int, action: () -> Unit) {
    var visible by remember(state.selected) { mutableStateOf(false) }
    OutlinedButton(enabled = !state.busy(), onClick = { visible = true }) { Text(stringResource(title)) }
    if (visible) AlertDialog(
        onDismissRequest = { visible = false },
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(explanation)) },
        confirmButton = {
            TextButton(onClick = { visible = false; action() }) { Text(stringResource(R.string.network_delete_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = { visible = false }) { Text(stringResource(R.string.network_cancel)) }
        },
    )
}

@Composable
private fun NetworkCard(content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun NetworkStatus(state: NetworkUiState) {
    val label = when (state.notice) {
        NetworkNotice.IDLE -> return
        NetworkNotice.BUSY -> R.string.working
        NetworkNotice.SAVED -> R.string.network_saved
        NetworkNotice.INVALID -> R.string.network_invalid
        NetworkNotice.FULL -> R.string.network_full
        NetworkNotice.RECORDED -> R.string.network_recorded
        NetworkNotice.CANCELLED -> R.string.network_cancelled
        NetworkNotice.DELETED -> R.string.network_deleted
        NetworkNotice.FAILED -> R.string.network_failed
    }
    Text(stringResource(label))
}

@Composable
private fun ObservationDetails(row: AvailabilityObservationRow) {
    val evidence = row.evidence()
    Text(stringResource(R.string.network_evidence_number, row.sequence))
    Text(formatTime(row.completedWallMillis))
    Text(resultDescription(evidence.outcome))
    evidence.scopeGap?.let { Text(stringResource(R.string.network_scope_gap, stringResource(it.label()))) }
    Text(stringResource(R.string.network_duration, row.completedElapsedMillis - row.startedElapsedMillis))
    ObservedPath(row)
}

@Composable
private fun IgnoredObservations(history: ContractHistory?) {
    val count = history?.timeline?.ignoredObservations ?: 0
    if (count > 0) Text(stringResource(R.string.network_ignored_observations, count))
}

@Composable
private fun ObservedPath(row: AvailabilityObservationRow) {
    val context = row.pathCapabilities()
    if (context == null) {
        Text(stringResource(R.string.network_observed_context_unknown))
        return
    }
    val names = mutableListOf<String>()
    for (transport in context.transports.sortedBy { it.ordinal }) {
        names += stringResource(transport.label())
    }
    Text(stringResource(R.string.network_observed_transports, names.joinToString(", ")))
    Text(stringResource(if (context.validatedByPlatform) R.string.network_platform_validated else R.string.network_platform_not_validated))
    Text(stringResource(if (context.metered) R.string.network_metered else R.string.network_unmetered))
    Text(stringResource(R.string.network_context_limit))
}

private fun NetworkTransport.label(): Int = when (this) {
    NetworkTransport.WIFI -> R.string.network_wifi
    NetworkTransport.CELLULAR -> R.string.network_cellular
    NetworkTransport.ETHERNET -> R.string.network_ethernet
    NetworkTransport.VPN -> R.string.network_vpn
    NetworkTransport.OTHER -> R.string.network_other
}

@Composable
private fun resultDescription(outcome: ProbeOutcome): String = when (outcome) {
    is ProbeOutcome.HttpResponse -> stringResource(R.string.network_http, outcome.statusCode)
    is ProbeOutcome.Failed -> stringResource(R.string.network_failure, stringResource(outcome.failure.label()))
    is ProbeOutcome.Unobserved -> stringResource(R.string.network_unobserved, stringResource(outcome.gap.label()))
}

private fun ContractOutcome.label(): Int = when (this) {
    ContractOutcome.UNKNOWN -> R.string.network_unknown
    ContractOutcome.OBSERVED_SUCCESS -> R.string.network_success
    ContractOutcome.GRACE_PENDING -> R.string.network_pending
    ContractOutcome.CONFIRMED_VIOLATION -> R.string.network_violation
}

private fun ProbeFailure.label(): Int = when (this) {
    ProbeFailure.DNS -> R.string.network_dns
    ProbeFailure.CONNECTION -> R.string.network_connection
    ProbeFailure.TLS -> R.string.network_tls
    ProbeFailure.TIMEOUT -> R.string.network_timeout
    ProbeFailure.IO -> R.string.network_io
}

private fun CoverageGap.label(): Int = when (this) {
    CoverageGap.NO_DEFAULT_NETWORK -> R.string.network_no_path
    CoverageGap.PATH_CHANGED -> R.string.network_path_changed
    CoverageGap.CANCELLED -> R.string.network_cancelled_gap
    CoverageGap.RESTRICTED -> R.string.network_restricted
    CoverageGap.UNAVAILABLE -> R.string.network_context_unknown
}

private fun formatTime(millis: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(millis))
