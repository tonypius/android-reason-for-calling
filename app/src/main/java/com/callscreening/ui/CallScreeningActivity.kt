package com.callscreening.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.telecom.TelecomManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.callscreening.service.CallRecordingService
import com.callscreening.service.CallScreeningService
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.*

/**
 * Full-screen overlay activity that appears during call screening.
 * 
 * This activity:
 * 1. Displays the caller's phone number
 * 2. Shows real-time transcription
 * 3. Provides action buttons (Answer, Block, Custom Response)
 * 4. Updates as transcription comes in
 */
@AndroidEntryPoint
class CallScreeningActivity : ComponentActivity() {
    
    private var phoneNumber by mutableStateOf("")
    private var transcription by mutableStateOf("")
    private var callId by mutableStateOf("")
    private var isRecording by mutableStateOf(false)
    
    private val transcriptionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                CallRecordingService.ACTION_TRANSCRIPTION_UPDATE -> {
                    val newText = intent.getStringExtra(CallRecordingService.EXTRA_TRANSCRIPTION) ?: ""
                    if (newText.isNotEmpty()) {
                        transcription = newText
                        Timber.d("Received transcription: $newText")
                    }
                }
                CallRecordingService.ACTION_CALL_ENDED -> {
                    finish()
                }
                CallScreeningService.ACTION_CALL_SCREENING -> {
                    phoneNumber = intent.getStringExtra(CallScreeningService.EXTRA_PHONE_NUMBER) ?: ""
                    callId = intent.getStringExtra(CallScreeningService.EXTRA_CALL_ID) ?: ""
                    isRecording = true
                    Timber.d("Call screening started for: $phoneNumber")
                }
            }
        }
    }
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Timber.d("Phone state permission granted")
        } else {
            Timber.e("Phone state permission denied")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Set up full-screen overlay
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        
        // Get initial data from intent
        intent?.let {
            phoneNumber = it.getStringExtra(CallScreeningService.EXTRA_PHONE_NUMBER) ?: ""
            callId = it.getStringExtra(CallScreeningService.EXTRA_CALL_ID) ?: ""
        }
        
        checkPermissions()
        
        setContent {
            MaterialTheme {
                CallScreeningUI(
                    phoneNumber = phoneNumber,
                    transcription = transcription,
                    isRecording = isRecording,
                    onAnswer = ::answerCall,
                    onBlock = ::blockCall,
                    onCustomResponse = ::sendCustomResponse
                )
            }
        }
    }
    
    override fun onStart() {
        super.onStart()
        registerReceivers()
    }
    
    override fun onStop() {
        super.onStop()
        unregisterReceivers()
    }
    
    private fun registerReceivers() {
        val filter = IntentFilter().apply {
            addAction(CallRecordingService.ACTION_TRANSCRIPTION_UPDATE)
            addAction(CallRecordingService.ACTION_CALL_ENDED)
            addAction(CallScreeningService.ACTION_CALL_SCREENING)
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(transcriptionReceiver, filter)
    }
    
    private fun unregisterReceivers() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(transcriptionReceiver)
    }
    
    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
        }
    }
    
    private fun answerCall() {
        Timber.d("Answering call from $phoneNumber")
        
        // Use TelecomManager to answer the call
        try {
            val telecomManager = getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            
            // This requires BIND_TELECOM_CONNECTION_SERVICE permission
            // In a real implementation, you'd need to handle this differently
            // For now, just close the overlay and let the system handle it
            finish()
        } catch (e: Exception) {
            Timber.e(e, "Failed to answer call")
            finish()
        }
    }
    
    private fun blockCall() {
        Timber.d("Blocking call from $phoneNumber")
        
        // TODO: Implement blocking logic via CallScreeningService
        // For now, just close the overlay
        finish()
    }
    
    private fun sendCustomResponse(response: String) {
        Timber.d("Sending custom response: $response")
        
        // TODO: Implement custom response via TTS and call disconnection
        // This would use TextToSpeech to speak the response then disconnect
        
        finish()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallScreeningUI(
    phoneNumber: String,
    transcription: String,
    isRecording: Boolean,
    onAnswer: () -> Unit,
    onBlock: () -> Unit,
    onCustomResponse: (String) -> Unit
) {
    var showCustomResponseDialog by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Phone number header
            Text(
                text = if (phoneNumber.isNotEmpty()) phoneNumber else "Unknown Caller",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            
            // Recording indicator
            if (isRecording) {
                Surface(
                    color = Color.Red.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color.Red, RoundedCornerShape(6.dp))
                        )
                        Text(
                            text = "Recording & Transcribing...",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            // Transcription display
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Transcription",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (transcription.isNotEmpty()) transcription else "Listening...",
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            }
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Answer button
                Button(
                    onClick = onAnswer,
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Answer", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                
                // Block button
                Button(
                    onClick = onBlock,
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF44336)
                    )
                ) {
                    Text("Block", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            // Custom response button
            OutlinedButton(
                onClick = { showCustomResponseDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
            ) {
                Text("Send Custom Response", fontSize = 16.sp)
            }
        }
    }
    
    // Custom response dialog
    if (showCustomResponseDialog) {
        CustomResponseDialog(
            onDismiss = { showCustomResponseDialog = false },
            onSend = { response ->
                onCustomResponse(response)
                showCustomResponseDialog = false
            }
        )
    }
}

@Composable
fun CustomResponseDialog(
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var responseText by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Send Custom Response")
        },
        text = {
            Column {
                Text(
                    "Enter a message to speak to the caller:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = responseText,
                    onValueChange = { responseText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("I'm in a meeting, can I call you back?") },
                    minLines = 3,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (responseText.isNotBlank()) onSend(responseText) }
            ) {
                Text("Send & Disconnect")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
