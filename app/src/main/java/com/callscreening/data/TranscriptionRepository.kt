package com.callscreening.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Room entity representing a transcribed call.
 */
@Entity(tableName = "transcriptions")
data class Transcription(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "call_id")
    val callId: String,
    
    @ColumnInfo(name = "phone_number")
    val phoneNumber: String,
    
    @ColumnInfo(name = "is_incoming")
    val isIncoming: Boolean,
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,
    
    @ColumnInfo(name = "full_transcription")
    val fullTranscription: String,
    
    @ColumnInfo(name = "audio_file_path")
    val audioFilePath: String?,
    
    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Int?,
    
    @ColumnInfo(name = "user_action")
    val userAction: String?, // "answered", "blocked", "ignored", "custom_response"
    
    @ColumnInfo(name = "custom_response_text")
    val customResponseText: String?
)

/**
 * DAO for accessing transcription data.
 */
@Dao
interface TranscriptionDao {
    
    @Query("SELECT * FROM transcriptions ORDER BY timestamp DESC")
    fun getAllTranscriptions(): Flow<List<Transcription>>
    
    @Query("SELECT * FROM transcriptions WHERE call_id = :callId LIMIT 1")
    suspend fun getTranscriptionByCallId(callId: String): Transcription?
    
    @Query("SELECT * FROM transcriptions WHERE phone_number = :phoneNumber ORDER BY timestamp DESC")
    fun getTranscriptionsByPhoneNumber(phoneNumber: String): Flow<List<Transcription>>
    
    @Query("SELECT * FROM transcriptions WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    fun getTranscriptionsByDateRange(startTime: Long, endTime: Long): Flow<List<Transcription>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transcription: Transcription): Long
    
    @Update
    suspend fun update(transcription: Transcription)
    
    @Delete
    suspend fun delete(transcription: Transcription)
    
    @Query("DELETE FROM transcriptions WHERE call_id = :callId")
    suspend fun deleteByCallId(callId: String)
    
    @Query("DELETE FROM transcriptions WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldTranscriptions(beforeTimestamp: Long)
}

/**
 * Room database for storing call transcriptions.
 */
@Database(
    entities = [Transcription::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transcriptionDao(): TranscriptionDao
}

/**
 * Repository for managing transcription data.
 */
class TranscriptionRepository(
    private val dao: TranscriptionDao
) {
    fun getAllTranscriptions() = dao.getAllTranscriptions()
    
    suspend fun getTranscriptionByCallId(callId: String) = dao.getTranscriptionByCallId(callId)
    
    fun getTranscriptionsByPhoneNumber(phoneNumber: String) = 
        dao.getTranscriptionsByPhoneNumber(phoneNumber)
    
    fun getTranscriptionsByDateRange(startTime: Long, endTime: Long) = 
        dao.getTranscriptionsByDateRange(startTime, endTime)
    
    suspend fun insert(transcription: Transcription) = dao.insert(transcription)
    
    suspend fun update(transcription: Transcription) = dao.update(transcription)
    
    suspend fun delete(transcription: Transcription) = dao.delete(transcription)
    
    suspend fun deleteByCallId(callId: String) = dao.deleteByCallId(callId)
    
    suspend fun deleteOldTranscriptions(beforeTimestamp: Long) = 
        dao.deleteOldTranscriptions(beforeTimestamp)
    
    /**
     * Creates or updates a transcription as call data arrives.
     */
    suspend fun addTranscriptionSegment(
        callId: String,
        text: String,
        timestamp: Long
    ) {
        // This is a simplified version - in production, you'd want to append segments
        // rather than replacing the entire transcription
        val existing = dao.getTranscriptionByCallId(callId)
        if (existing != null) {
            dao.update(existing.copy(fullTranscription = existing.fullTranscription + " " + text))
        }
    }
    
    /**
     * Finalizes a transcription when a call ends.
     */
    suspend fun finalizeTranscription(
        callId: String,
        phoneNumber: String,
        isIncoming: Boolean,
        audioFilePath: String?,
        finalTranscription: String
    ) {
        val existing = dao.getTranscriptionByCallId(callId)
        if (existing != null) {
            dao.update(
                existing.copy(
                    fullTranscription = finalTranscription,
                    audioFilePath = audioFilePath
                )
            )
        } else {
            dao.insert(
                Transcription(
                    callId = callId,
                    phoneNumber = phoneNumber,
                    isIncoming = isIncoming,
                    timestamp = System.currentTimeMillis(),
                    fullTranscription = finalTranscription,
                    audioFilePath = audioFilePath,
                    durationSeconds = null,
                    userAction = null,
                    customResponseText = null
                )
            )
        }
    }
    
    /**
     * Updates user action for a transcription.
     */
    suspend fun updateUserAction(
        callId: String,
        action: String,
        customResponse: String? = null
    ) {
        val existing = dao.getTranscriptionByCallId(callId) ?: return
        dao.update(
            existing.copy(
                userAction = action,
                customResponseText = customResponse
            )
        )
    }
}
