package com.callscreening

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.room.Room
import com.callscreening.data.AppDatabase
import com.callscreening.data.TranscriptionDao
import com.callscreening.data.TranscriptionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import timber.log.Timber
import javax.inject.Singleton

/**
 * Custom Application class for Hilt dependency injection.
 */
@HiltAndroidApp
class CallScreeningApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            
            // Call recording channel
            val recordingChannel = NotificationChannel(
                "call_recording_channel",
                "Call Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when a call is being recorded and transcribed"
            }
            
            // Service notifications channel
            val serviceChannel = NotificationChannel(
                "service_channel",
                "Foreground Services",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Background service notifications"
            }
            
            notificationManager.createNotificationChannel(recordingChannel)
            notificationManager.createNotificationChannel(serviceChannel)
        }
    }
}

/**
 * Hilt module for providing dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(application: Application): AppDatabase {
        return Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "call_screening_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun provideTranscriptionDao(database: AppDatabase): TranscriptionDao {
        return database.transcriptionDao()
    }
    
    @Provides
    fun provideTranscriptionRepository(dao: TranscriptionDao): TranscriptionRepository {
        return TranscriptionRepository(dao)
    }
}
