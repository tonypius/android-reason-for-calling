package com.callscreening.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.io.IOException

/**
 * Instrumented tests for TranscriptionDao and TranscriptionRepository.
 */
@RunWith(AndroidJUnit4::class)
class TranscriptionRepositoryTest {
    
    private lateinit var db: AppDatabase
    private lateinit var dao: TranscriptionDao
    private lateinit var repository: TranscriptionRepository
    
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.transcriptionDao()
        repository = TranscriptionRepository(dao)
    }
    
    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }
    
    @Test
    fun insertAndRetrieveTranscription() = runTest {
        val transcription = Transcription(
            callId = "test-call-1",
            phoneNumber = "+1234567890",
            isIncoming = true,
            timestamp = System.currentTimeMillis(),
            fullTranscription = "Hello, this is a test",
            audioFilePath = "/path/to/audio.wav",
            durationSeconds = 30,
            userAction = "answered",
            customResponseText = null
        )
        
        val id = repository.insert(transcription)
        assertTrue(id > 0)
        
        val retrieved = dao.getTranscriptionByCallId("test-call-1")
        assertNotNull(retrieved)
        assertEquals("test-call-1", retrieved?.callId)
        assertEquals("+1234567890", retrieved?.phoneNumber)
        assertEquals("Hello, this is a test", retrieved?.fullTranscription)
    }
    
    @Test
    fun getAllTranscriptions_returnsSortedByTimestamp() = runTest {
        val time1 = System.currentTimeMillis()
        val time2 = time1 + 1000
        val time3 = time2 + 1000
        
        val t1 = Transcription(
            callId = "call-1",
            phoneNumber = "111",
            isIncoming = true,
            timestamp = time1,
            fullTranscription = "First",
            audioFilePath = null,
            durationSeconds = null,
            userAction = null,
            customResponseText = null
        )
        
        val t2 = Transcription(
            callId = "call-2",
            phoneNumber = "222",
            isIncoming = true,
            timestamp = time2,
            fullTranscription = "Second",
            audioFilePath = null,
            durationSeconds = null,
            userAction = null,
            customResponseText = null
        )
        
        val t3 = Transcription(
            callId = "call-3",
            phoneNumber = "333",
            isIncoming = true,
            timestamp = time3,
            fullTranscription = "Third",
            audioFilePath = null,
            durationSeconds = null,
            userAction = null,
            customResponseText = null
        )
        
        repository.insert(t1)
        repository.insert(t2)
        repository.insert(t3)
        
        val all = repository.getAllTranscriptions().first()
        assertEquals(3, all.size)
        assertEquals("Third", all[0].fullTranscription) // Most recent first
        assertEquals("Second", all[1].fullTranscription)
        assertEquals("First", all[2].fullTranscription)
    }
    
    @Test
    fun updateTranscription() = runTest {
        val original = Transcription(
            callId = "call-1",
            phoneNumber = "+1234567890",
            isIncoming = true,
            timestamp = System.currentTimeMillis(),
            fullTranscription = "Original text",
            audioFilePath = null,
            durationSeconds = null,
            userAction = null,
            customResponseText = null
        )
        
        val id = repository.insert(original)
        
        val updated = original.copy(
            id = id,
            fullTranscription = "Updated text",
            userAction = "blocked"
        )
        
        repository.update(updated)
        
        val retrieved = dao.getTranscriptionByCallId("call-1")
        assertEquals("Updated text", retrieved?.fullTranscription)
        assertEquals("blocked", retrieved?.userAction)
    }
    
    @Test
    fun deleteTranscription() = runTest {
        val transcription = Transcription(
            callId = "call-1",
            phoneNumber = "+1234567890",
            isIncoming = true,
            timestamp = System.currentTimeMillis(),
            fullTranscription = "To be deleted",
            audioFilePath = null,
            durationSeconds = null,
            userAction = null,
            customResponseText = null
        )
        
        val id = repository.insert(transcription)
        var all = repository.getAllTranscriptions().first()
        assertEquals(1, all.size)
        
        val toDelete = transcription.copy(id = id)
        repository.delete(toDelete)
        
        all = repository.getAllTranscriptions().first()
        assertEquals(0, all.size)
    }
    
    @Test
    fun finalizeTranscription_createsNewIfNotExists() = runTest {
        repository.finalizeTranscription(
            callId = "new-call",
            phoneNumber = "+1234567890",
            isIncoming = true,
            audioFilePath = "/path/to/audio.wav",
            finalTranscription = "Final transcription"
        )
        
        val retrieved = dao.getTranscriptionByCallId("new-call")
        assertNotNull(retrieved)
        assertEquals("new-call", retrieved?.callId)
        assertEquals("Final transcription", retrieved?.fullTranscription)
        assertEquals("/path/to/audio.wav", retrieved?.audioFilePath)
    }
}
