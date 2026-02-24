package com.callscreening.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.telephony.TelephonyManager
import androidx.core.app.NotificationCompat
import com.callscreening.data.TranscriptionRepository
import com.callscreening.util.WavFileWriter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.vosk.LibVosk
import org.vosk.LogLevel
import org.vosk.Model
import org.vosk.Recognizer
import timber.log.Timber
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import javax.inject.Inject

/**
 * Foreground service that captures call audio and performs speech recognition.
 * 
 * This service:
 * 1. Captures audio from VOICE_CALL stream (requires CAPTURE_AUDIO_OUTPUT permission)
 * 2. Performs real-time speech recognition using Vosk (on-device)
 * 3. Broadcasts transcriptions to the UI
 * 4. Saves audio recordings for later review
 * 
 * NOTE: This service REQUIRES the app to be installed as a privileged system app
 * to access the VOICE_CALL audio stream.
 */
@AndroidEntryPoint
class CallRecordingService : Service() {
    
    @Inject
    lateinit var transcriptionRepository: TranscriptionRepository
    
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var audioRecord: AudioRecord? = null
    private var recognizer: Recognizer? = null
    private var model: Model? = null
    private var recordingJob: Job? = null
    private var recognitionJob: Job? = null
    
    private val _transcriptionState = MutableStateFlow<String>("")
    val transcriptionState: StateFlow<String> = _transcriptionState
    
    private var currentCallId: String? = null
    private var currentPhoneNumber: String? = null
    private var isIncomingCall = false
    
    private var audioFile: File? = null
    private var audioOutputStream: FileOutputStream? = null
    
    companion object {
        const val EXTRA_CALL_ID = "call_id"
        const val EXTRA_PHONE_NUMBER = "phone_number"
        const val EXTRA_IS_INCOMING = "is_incoming"
        
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "call_recording_channel"
        
        const val SAMPLE_RATE = 16000
        const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        const val BUFFER_SIZE = 4096
        
        const val ACTION_TRANSCRIPTION_UPDATE = "com.callscreening.TRANSCRIPTION_UPDATE"
        const val EXTRA_TRANSCRIPTION = "transcription"
        const val ACTION_CALL_ENDED = "com.callscreening.CALL_ENDED"
    }
    
    override fun onCreate() {
        super.onCreate()
        Timber.d("CallRecordingService created")
        createNotificationChannel()
        initializeVosk()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            currentCallId = it.getStringExtra(EXTRA_CALL_ID)
            currentPhoneNumber = it.getStringExtra(EXTRA_PHONE_NUMBER)
            isIncomingCall = it.getBooleanExtra(EXTRA_IS_INCOMING, true)
            
            startForeground(NOTIFICATION_ID, createNotification())
            startRecording()
        }
        
        return START_NOT_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        Timber.d("CallRecordingService destroyed")
        stopRecording()
        releaseResources()
        serviceScope.cancel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Call Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Records and transcribes incoming calls"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, CallScreeningActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Recording call")
            .setContentText(currentPhoneNumber ?: "Unknown number")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    private fun initializeVosk() {
        try {
            // Set Vosk log level
            LibVosk.setLogLevel(LogLevel.INFO)
            
            // Initialize model (should be downloaded/extracted to app storage)
            val modelDir = File(filesDir, "vosk-model-small-en-us-0.15")
            if (!modelDir.exists()) {
                Timber.e("Vosk model not found at ${modelDir.absolutePath}")
                // TODO: Implement model download/extraction logic
                return
            }
            
            model = Model(modelDir.absolutePath)
            Timber.d("Vosk model initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Vosk model")
        }
    }
    
    private fun startRecording() {
        Timber.d("Starting call recording for ${currentPhoneNumber}")
        
        // Create audio file for saving the call
        audioFile = File(getExternalFilesDir(null), "call_${currentCallId}_${System.currentTimeMillis()}.wav")
        
        try {
            // Initialize AudioRecord with VOICE_CALL source
            // NOTE: This requires CAPTURE_AUDIO_OUTPUT permission (system app only)
            val minBufferSize = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT
            )
            
            audioRecord = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                AudioRecord.Builder()
                    .setAudioSource(android.media.MediaRecorder.AudioSource.VOICE_CALL)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(CHANNEL_CONFIG)
                    .setAudioFormat(AUDIO_FORMAT)
                    .setBufferSizeInBytes(maxOf(BUFFER_SIZE, minBufferSize))
                    .build()
            } else {
                @Suppress("DEPRECATION")
                AudioRecord(
                    android.media.MediaRecorder.AudioSource.VOICE_CALL,
                    SAMPLE_RATE,
                    CHANNEL_CONFIG,
                    AUDIO_FORMAT,
                    maxOf(BUFFER_SIZE, minBufferSize)
                )
            }
            
            // Initialize recognizer
            recognizer = Recognizer(model, SAMPLE_RATE.toFloat())
            
            // Start recording
            audioRecord?.startRecording()
            
            // Start audio capture job
            recordingJob = serviceScope.launch(Dispatchers.IO) {
                captureAudio()
            }
            
            // Start recognition job
            recognitionJob = serviceScope.launch(Dispatchers.Default) {
                performRecognition()
            }
            
            Timber.d("Call recording started successfully")
            
        } catch (e: SecurityException) {
            Timber.e(e, "CAPTURE_AUDIO_OUTPUT permission not granted. App must be installed as system app.")
            stopSelf()
        } catch (e: Exception) {
            Timber.e(e, "Failed to start recording")
            stopSelf()
        }
    }
    
    private suspend fun captureAudio() {
        val buffer = ByteArray(BUFFER_SIZE)
        audioOutputStream = FileOutputStream(audioFile)
        
        // Write WAV header
        writeWavHeader(audioOutputStream!!, SAMPLE_RATE, 1, 16)
        
        var totalBytes = 0
        
        while (audioRecord != null && audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
            val readBytes = audioRecord?.read(buffer, 0, buffer.size) ?: 0
            
            if (readBytes > 0) {
                // Write to audio file
                audioOutputStream?.write(buffer, 0, readBytes)
                totalBytes += readBytes
                
                // Send audio to recognizer
                recognizer?.acceptWaveForm(buffer, readBytes)
            }
            
            delay(10) // Small delay to prevent CPU overload
        }
        
        // Update WAV header with final file size
        updateWavHeader(audioOutputStream!!, totalBytes)
        
        Timber.d("Audio capture complete: $totalBytes bytes")
    }
    
    private suspend fun performRecognition() {
        while (isActive) {
            recognizer?.let { recognizer ->
                if (recognizer.result?.isFinal == true) {
                    val result = recognizer.result
                    val text = result?.text ?: ""
                    
                    if (text.isNotEmpty()) {
                        Timber.d("Transcription: $text")
                        
                        // Update state
                        _transcriptionState.value = text
                        
                        // Broadcast transcription
                        val intent = Intent(ACTION_TRANSCRIPTION_UPDATE).apply {
                            putExtra(EXTRA_TRANSCRIPTION, text)
                            putExtra(EXTRA_CALL_ID, currentCallId)
                        }
                        sendBroadcast(intent)
                        
                        // Save to database
                        currentCallId?.let { callId ->
                            serviceScope.launch {
                                transcriptionRepository.addTranscriptionSegment(
                                    callId = callId,
                                    text = text,
                                    timestamp = System.currentTimeMillis()
                                )
                            }
                        }
                    }
                }
            }
            delay(100)
        }
    }
    
    private fun stopRecording() {
        Timber.d("Stopping recording")
        
        recordingJob?.cancel()
        recognitionJob?.cancel()
        
        audioRecord?.let {
            if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                it.stop()
            }
            it.release()
        }
        audioRecord = null
        
        recognizer?.close()
        recognizer = null
        
        audioOutputStream?.close()
        audioOutputStream = null
        
        // Broadcast call ended
        val intent = Intent(ACTION_CALL_ENDED).apply {
            putExtra(EXTRA_CALL_ID, currentCallId)
            putExtra("audio_file_path", audioFile?.absolutePath)
        }
        sendBroadcast(intent)
        
        // Save final transcription to database
        saveFinalTranscription()
    }
    
    private fun saveFinalTranscription() {
        currentCallId?.let { callId ->
            serviceScope.launch {
                transcriptionRepository.finalizeTranscription(
                    callId = callId,
                    phoneNumber = currentPhoneNumber ?: "Unknown",
                    isIncoming = isIncomingCall,
                    audioFilePath = audioFile?.absolutePath,
                    finalTranscription = _transcriptionState.value
                )
            }
        }
    }
    
    private fun releaseResources() {
        model?.close()
        model = null
    }
    
    private fun writeWavHeader(output: FileOutputStream, sampleRate: Int, channels: Int, bitsPerSample: Int) {
        WavFileWriter.writeWavHeader(output, sampleRate, channels, bitsPerSample)
    }
    
    private fun updateWavHeader(output: FileOutputStream, dataSize: Int) {
        WavFileWriter.updateWavHeader(output, dataSize)
    }
}
