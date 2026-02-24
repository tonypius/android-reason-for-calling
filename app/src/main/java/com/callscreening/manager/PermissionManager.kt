package com.callscreening.manager

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Manager for handling runtime permissions.
 */
class PermissionManager(private val context: Context) {
    
    /**
     * Check if all required permissions are granted.
     */
    fun hasAllPermissions(): Boolean {
        return hasPhonePermission() &&
               hasRecordAudioPermission() &&
               hasReadPhoneStatePermission() &&
               hasCallLogPermission()
    }
    
    /**
     * Check if phone permission is granted.
     */
    fun hasPhonePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if record audio permission is granted.
     */
    fun hasRecordAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if read phone state permission is granted.
     */
    fun hasReadPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if call log permission is granted.
     */
    fun hasCallLogPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if app is installed as a privileged system app.
     */
    fun isSystemApp(): Boolean {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(context.packageName, 0)
            (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
    
    /**
     * Check if CAPTURE_AUDIO_OUTPUT permission is granted.
     * Only works when installed as privileged system app.
     */
    fun hasCaptureAudioOutputPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            "android.permission.CAPTURE_AUDIO_OUTPUT"
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Get all required permissions to request.
     */
    fun getRequiredPermissions(): Array<String> {
        return mutableListOf<String>().apply {
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.RECORD_AUDIO)
            add(Manifest.permission.READ_CALL_LOG)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }
    
    /**
     * Get missing permissions.
     */
    fun getMissingPermissions(): Array<String> {
        return getRequiredPermissions().filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
    }
}
