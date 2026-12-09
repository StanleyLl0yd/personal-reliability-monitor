package com.sl.uptivue.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sl.uptivue.data.EvidenceRepository
import com.sl.uptivue.data.TestEvidenceRow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface HistoryState {
    data object Loading : HistoryState
    data object Unavailable : HistoryState
    data class Ready(val rows: List<TestEvidenceRow>) : HistoryState
}

enum class WriteState { IDLE, BUSY, RECORDED, FULL, DELETED, FAILED }

@HiltViewModel
class EvidenceViewModel @Inject constructor(private val repository: EvidenceRepository) : ViewModel() {
    val history: StateFlow<HistoryState> = repository.history
        .map<List<TestEvidenceRow>, HistoryState> { HistoryState.Ready(it) }
        .catch { emit(HistoryState.Unavailable) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryState.Loading)

    private val _writeState = MutableStateFlow(WriteState.IDLE)
    val writeState = _writeState.asStateFlow()

    fun record() = write { if (repository.recordTest()) WriteState.RECORDED else WriteState.FULL }
    fun delete() = write { repository.deleteTests(); WriteState.DELETED }

    private fun write(operation: suspend () -> WriteState) {
        if (_writeState.value == WriteState.BUSY) return
        _writeState.value = WriteState.BUSY
        viewModelScope.launch {
            try {
                _writeState.value = operation()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _writeState.value = WriteState.FAILED
            }
        }
    }
}
