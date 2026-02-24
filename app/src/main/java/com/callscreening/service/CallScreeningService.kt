package com.callscreening.service

import android.content.Intent
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import timber.log.Timber

/**
 * Service that screens incoming calls and decides whether to allow them through
 * or present the "reason for calling" interface.
 * 
 * Requires BIND_SCREENING_SERVICE permission (granted when installed as system app).
 */
class CallScreeningService : CallScreeningService() {
    
    companion object {
        const val ACTION_CALL_SCREENING = "com.callscreening.CALL_SCREENING"
        const val EXTRA_CALL_TYPE = "call_type"
        const val EXTRA_PHONE_NUMBER = "phone_number"
        const val EXTRA_CALL_ID = "call_id"
        
        const val CALL_TYPE_INCOMING = 0
        const val CALL_TYPE_UNKNOWN = 1
    }
    
    override fun onScreenCall(callDetails: Call.Details) {
        Timber.d("Call screening triggered for: ${callDetails.handle.scheme}:${callDetails.handle.schemeSpecificPart}")
        
        val phoneNumber = callDetails.handle?.schemeSpecificPart
        val callType = when (callDetails.callDirection) {
            Call.Details.DIRECTION_INCOMING -> CALL_TYPE_INCOMING
            else -> CALL_TYPE_UNKNOWN
        }
        
        // Extract call ID for tracking
        val callId = callDetails.transactionId ?: System.currentTimeMillis().toString()
        
        // Broadcast to app to show screening UI
        val intent = Intent(ACTION_CALL_SCREENING).apply {
            putExtra(EXTRA_PHONE_NUMBER, phoneNumber)
            putExtra(EXTRA_CALL_TYPE, callType)
            putExtra(EXTRA_CALL_ID, callId)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
        
        // Decide whether to screen this call
        val shouldScreen = shouldScreenCall(callDetails)
        
        if (shouldScreen) {
            // Respond with silent call - don't ring yet
            respondToCall(
                callDetails,
                CallResponse.Builder()
                    .setSilenceCall(true)
                    .setDisconnectCall(false)
                    .setSkipCallLog(false)
                    .setSkipNotification(false)
                    .build()
            )
            
            // Start the call recording service
            startCallRecordingService(callId, phoneNumber)
        } else {
            // Allow call to ring normally
            respondToCall(
                callDetails,
                CallResponse.Builder()
                    .setSilenceCall(false)
                    .setDisconnectCall(false)
                    .build()
            )
        }
    }
    
    /**
     * Determines if a call should be screened based on user preferences.
     */
    private fun shouldScreenCall(callDetails: Call.Details): Boolean {
        // TODO: Load user preferences from SharedPreferences
        // For now, screen all unknown numbers
        val phoneNumber = callDetails.handle?.schemeSpecificPart
        
        // Check if number is in contacts
        val isInContacts = isNumberInContacts(phoneNumber)
        val isBlocked = isNumberBlocked(phoneNumber)
        
        return when {
            isBlocked -> true // Auto-block blocked numbers
            isInContacts -> false // Allow known contacts
            else -> true // Screen unknown numbers
        }
    }
    
    private fun isNumberInContacts(phoneNumber: String?): Boolean {
        // TODO: Query contacts database
        return false
    }
    
    private fun isNumberBlocked(phoneNumber: String?): Boolean {
        // TODO: Query blocked numbers list
        return false
    }
    
    private fun startCallRecordingService(callId: String, phoneNumber: String?) {
        val intent = Intent(this, CallRecordingService::class.java).apply {
            putExtra(CallRecordingService.EXTRA_CALL_ID, callId)
            putExtra(CallRecordingService.EXTRA_PHONE_NUMBER, phoneNumber)
            putExtra(CallRecordingService.EXTRA_IS_INCOMING, true)
        }
        startForegroundService(intent)
    }
}
