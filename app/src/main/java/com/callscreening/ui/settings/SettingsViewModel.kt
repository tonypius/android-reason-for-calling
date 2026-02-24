package com.callscreening.ui.settings

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callscreening.data.TranscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject

/**
 * UI state for settings screen.
 */
data class SettingsUiState(
    val speechEngine: SpeechEngine = SpeechEngine.VOSK,
    val speechEngineName: String = "Vosk (Offline)",
    val isDownloadingModel: Boolean = false,
    val downloadProgress: Float = 0f,
    val autoDeleteEnabled: Boolean = false,
    val autoDeleteDays: Int = 30,
    val biometricLockEnabled: Boolean = false,
    val screeningNotificationsEnabled: Boolean = true,
    val transcriptionSoundEnabled: Boolean = false,
    val appVersion: String = "1.0.0"
)

/**
 * ViewModel for settings screen.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transcriptionRepository: TranscriptionRepository
) : ViewModel() {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "settings",
        Context.MODE_PRIVATE
    )
    
    private val _uiState = MutableStateFlow(loadSettings())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    enum class SpeechEngine {
        VOSK,
        ANDROID_SPEECH_API
    }
    
    init {
        _uiState.value = _uiState.value.copy(
            appVersion = getAppVersion()
        )
    }
    
    private fun loadSettings(): SettingsUiState {
        return SettingsUiState(
            speechEngine = SpeechEngine.valueOf(
                prefs.getString("speech_engine", SpeechEngine.VOSK.name) ?: SpeechEngine.VOSK.name
            ),
            speechEngineName = getSpeechEngineName(
                SpeechEngine.valueOf(
                    prefs.getString("speech_engine", SpeechEngine.VOSK.name) ?: SpeechEngine.VOSK.name
                )
            ),
            autoDeleteEnabled = prefs.getBoolean("auto_delete_enabled", false),
            autoDeleteDays = prefs.getInt("auto_delete_days", 30),
            biometricLockEnabled = prefs.getBoolean("biometric_lock_enabled", false),
            screeningNotificationsEnabled = prefs.getBoolean("screening_notifications_enabled", true),
            transcriptionSoundEnabled = prefs.getBoolean("transcription_sound_enabled", false)
        )
    }
    
    private fun getSpeechEngineName(engine: SpeechEngine): String {
        return when (engine) {
            SpeechEngine.VOSK -> "Vosk (Offline)"
            SpeechEngine.ANDROID_SPEECH_API -> "Android Speech API (Online)"
        }
    }
    
    private fun getAppVersion(): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName
        } catch (e: Exception) {
            "1.0.0"
        }
    }
    
    fun downloadVoskModel() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDownloadingModel = true, downloadProgress = 0f)
            
            try {
                // TODO: Implement actual model download
                // For now, simulate download progress
                for (i in 1..100) {
                    kotlinx.coroutines.delay(50)
                    _uiState.value = _uiState.value.copy(downloadProgress = i / 100f)
                }
                
                Timber.d("Vosk model download complete")
                _uiState.value = _uiState.value.copy(isDownloadingModel = false)
            } catch (e: Exception) {
                Timber.e(e, "Failed to download Vosk model")
                _uiState.value = _uiState.value.copy(isDownloadingModel = false)
            }
        }
    }
    
    fun toggleAutoDelete(enabled: Boolean) {
        prefs.edit().putBoolean("auto_delete_enabled", enabled).apply()
        _uiState.value = _uiState.value.copy(autoDeleteEnabled = enabled)
        
        if (!enabled) {
            // Cancel any pending deletion jobs
            Timber.d("Auto-delete disabled")
        }
    }
    
    fun setAutoDeleteDays(days: Int) {
        prefs.edit().putInt("auto_delete_days", days).apply()
        _uiState.value = _uiState.value.copy(autoDeleteDays = days)
        Timber.d("Auto-delete days set to $days")
    }
    
    fun toggleBiometricLock(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_lock_enabled", enabled).apply()
        _uiState.value = _uiState.value.copy(biometricLockEnabled = enabled)
        Timber.d("Biometric lock ${if (enabled) "enabled" else "disabled"}")
    }
    
    fun toggleScreeningNotifications(enabled: Boolean) {
        prefs.edit().putBoolean("screening_notifications_enabled", enabled).apply()
        _uiState.value = _uiState.value.copy(screeningNotificationsEnabled = enabled)
        Timber.d("Screening notifications ${if (enabled) "enabled" else "disabled"}")
    }
    
    fun toggleTranscriptionSound(enabled: Boolean) {
        prefs.edit().putBoolean("transcription_sound_enabled", enabled).apply()
        _uiState.value = _uiState.value.copy(transcriptionSoundEnabled = enabled)
        Timber.d("Transcription sound ${if (enabled) "enabled" else "disabled"}")
    }
    
    fun exportData() {
        viewModelScope.launch {
            try {
                // TODO: Implement data export to CSV/JSON
                Timber.d("Exporting data...")
                
                val transcriptions = transcriptionRepository.getAllTranscriptions()
                // Export logic here
                
                Timber.d("Data export complete")
            } catch (e: Exception) {
                Timber.e(e, "Failed to export data")
            }
        }
    }
    
    fun clearAllData() {
        viewModelScope.launch {
            try {
                // Delete all transcriptions older than 0 seconds (everything)
                transcriptionRepository.deleteOldTranscriptions(0)
                Timber.d("All data cleared")
            } catch (e: Exception) {
                Timber.e(e, "Failed to clear data")
            }
        }
    }
}
