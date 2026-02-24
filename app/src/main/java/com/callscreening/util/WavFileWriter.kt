package com.callscreening.util

import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Utility class for writing WAV file headers.
 * 
 * WAV file structure:
 * - RIFF header (12 bytes)
 * - fmt chunk (24 bytes)
 * - data chunk header (8 bytes)
 * - Audio data
 */
object WavFileWriter {
    
    private val RIFF_HEADER = "RIFF".toByteArray()
    private val WAVE_FORMAT = "WAVE".toByteArray()
    private val FMT_CHUNK = "fmt ".toByteArray()
    private val DATA_CHUNK = "data".toByteArray()
    
    /**
     * Writes a placeholder WAV header to the output stream.
     * The actual file size will be updated later with updateWavHeader().
     */
    fun writeWavHeader(
        output: FileOutputStream,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        
        // RIFF header
        header.put(RIFF_HEADER) // ChunkID
        header.putInt(0) // FileSize - placeholder, will be updated
        header.put(WAVE_FORMAT) // Format
        
        // fmt sub-chunk
        header.put(FMT_CHUNK) // Subchunk1ID
        header.putInt(16) // Subchunk1Size (16 for PCM)
        header.putShort(1) // AudioFormat (1 for PCM)
        header.putShort(channels.toShort()) // NumChannels
        header.putInt(sampleRate) // SampleRate
        header.putInt(byteRate) // ByteRate
        header.putShort(blockAlign.toShort()) // BlockAlign
        header.putShort(bitsPerSample.toShort()) // BitsPerSample
        
        // data sub-chunk
        header.put(DATA_CHUNK) // Subchunk2ID
        header.putInt(0) // Subchunk2Size - placeholder, will be updated
        
        output.write(header.array())
    }
    
    /**
     * Updates the WAV header with the final file size.
     * Must be called after all audio data has been written.
     */
    fun updateWavHeader(output: FileOutputStream, dataSize: Int) {
        // Close the output stream first
        output.flush()
        
        // Get the file channel
        val channel = output.channel
        
        // Update file size (36 + dataSize)
        val fileSizeBuffer = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
        fileSizeBuffer.putInt(36 + dataSize)
        fileSizeBuffer.flip()
        channel.position(4)
        channel.write(fileSizeBuffer)
        
        // Update data size
        val dataSizeBuffer = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
        dataSizeBuffer.putInt(dataSize)
        dataSizeBuffer.flip()
        channel.position(40)
        channel.write(dataSizeBuffer)
    }
    
    /**
     * Calculates the expected size of a WAV file based on duration.
     */
    fun calculateFileSize(
        durationSeconds: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): Int {
        val bytesPerSample = bitsPerSample / 8
        val bytesPerSecond = sampleRate * channels * bytesPerSample
        return 44 + (durationSeconds * bytesPerSecond)
    }
}
