package com.sl.uptivue.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sl.uptivue.data.network.*
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class NetworkNotice { IDLE, BUSY, SAVED, INVALID, FULL, RECORDED, CANCELLED, DELETED, FAILED }

data class NetworkUiState(
    val contracts: List<StoredContractSummary> = emptyList(),
    val selected: UUID? = null,
    val history: ContractHistory? = null,
    val notice: NetworkNotice = NetworkNotice.IDLE,
    val checking: Boolean = false,
)

@HiltViewModel
class AvailabilityViewModel @Inject constructor(
    private val store: AvailabilityStore,
    private val checks: ManualAvailabilityCheck,
) : ViewModel() {
    private val _state = MutableStateFlow(NetworkUiState())
    val state = _state.asStateFlow()
    private var task: Job? = null

    init { refresh() }

    fun refresh() = execute { load(_state.value.selected, NetworkNotice.IDLE) }

    fun select(id: UUID) = execute { load(id, NetworkNotice.IDLE) }

    fun create(address: String, graceSeconds: String) {
        if (task?.isActive == true) return
        val endpoint = HttpsEndpoint.parse(address)
        val seconds = graceSeconds.toLongOrNull()
        if (endpoint == null || seconds == null || seconds !in 0..86400) {
            _state.value = _state.value.copy(notice = NetworkNotice.INVALID)
            return
        }
        execute {
            val id = store.create(endpoint, seconds * 1000)
            load(id ?: _state.value.selected, if (id == null) NetworkNotice.FULL else NetworkNotice.SAVED)
        }
    }

    fun check() {
        val id = _state.value.selected ?: return
        execute(checking = true) {
            val notice = when (checks.run(id)) {
                ManualCheckResult.RECORDED -> NetworkNotice.RECORDED
                ManualCheckResult.FULL -> NetworkNotice.FULL
                ManualCheckResult.CONTRACT_UNAVAILABLE -> NetworkNotice.FAILED
            }
            load(id, notice)
        }
    }

    fun deleteContract() {
        val id = _state.value.selected ?: return
        execute {
            store.delete(id)
            load(null, NetworkNotice.DELETED)
        }
    }

    fun deleteHistory() {
        val id = _state.value.selected ?: return
        execute {
            store.clearHistory(id)
            load(id, NetworkNotice.DELETED)
        }
    }

    fun cancelCheck() {
        if (_state.value.checking) task?.cancel()
    }

    fun pause() {
        cancelCheck()
        checks.stopObservation()
    }

    override fun onCleared() {
        checks.stopObservation()
        super.onCleared()
    }

    private fun execute(checking: Boolean = false, action: suspend () -> Unit) {
        if (task?.isActive == true) return
        _state.value = _state.value.copy(notice = NetworkNotice.BUSY, checking = checking)
        task = viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                if (checking) {
                    withContext(NonCancellable) {
                        try {
                            load(_state.value.selected, NetworkNotice.CANCELLED)
                        } catch (_: Exception) {
                            _state.value = _state.value.copy(history = null, notice = NetworkNotice.FAILED, checking = false)
                        }
                    }
                }
                throw cancelled
            } catch (_: Exception) {
                _state.value = _state.value.copy(history = null, notice = NetworkNotice.FAILED, checking = false)
            }
        }
    }

    private suspend fun load(requested: UUID?, notice: NetworkNotice) {
        val contracts = store.contracts()
        val selected = requested?.takeIf { id -> contracts.any { it.id == id } } ?: contracts.firstOrNull()?.id
        val history = selected?.let { store.history(it) }
        _state.value = NetworkUiState(contracts, selected, history, notice)
    }
}
