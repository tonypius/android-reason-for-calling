package com.callscreening.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callscreening.data.Transcription
import com.callscreening.data.TranscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * UI state for the main screen.
 */
data class MainUiState(
    val isScreeningEnabled: Boolean = false,
    val hasPhonePermission: Boolean = false,
    val hasRecordPermission: Boolean = false,
    val hasCallLogPermission: Boolean = false,
    val hasSystemAppPermission: Boolean = false,
    val totalCalls: Int = 0,
    val blockedCalls: Int = 0,
    val answeredCalls: Int = 0,
    val recentCalls: List<Transcription> = emptyList(),
    val isLoading: Boolean = false
)

/**
 * ViewModel for the main activity.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val transcriptionRepository: TranscriptionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    
    init {
        loadTranscriptions()
    }
    
    private fun loadTranscriptions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                transcriptionRepository.getAllTranscriptions().collect { transcriptions ->
                    val blocked = transcriptions.count { it.userAction == "blocked" }
                    val answered = transcriptions.count { it.userAction == "answered" }
                    
                    _uiState.value = _uiState.value.copy(
                        totalCalls = transcriptions.size,
                        blockedCalls = blocked,
                        answeredCalls = answered,
                        recentCalls = transcriptions.take(20),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to load transcriptions")
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
    
    fun toggleScreening() {
        val newState = !_uiState.value.isScreeningEnabled
        _uiState.value = _uiState.value.copy(isScreeningEnabled = newState)
        
        // TODO: Persist to SharedPreferences
        Timber.d("Call screening ${if (newState) "enabled" else "disabled"}")
    }
    
    fun updatePermissions(
        phone: Boolean,
        record: Boolean,
        callLog: Boolean,
        systemApp: Boolean
    ) {
        _uiState.value = _uiState.value.copy(
            hasPhonePermission = phone,
            hasRecordPermission = record,
            hasCallLogPermission = callLog,
            hasSystemAppPermission = systemApp
        )
    }
}
