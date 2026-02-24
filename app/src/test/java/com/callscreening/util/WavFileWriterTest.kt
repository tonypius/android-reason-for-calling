package com.callscreening.util

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream

/**
 * Unit tests for WavFileWriter utilities.
 */
class WavFileWriterTest {
    
    @Test
    fun writeWavHeader_writesCorrectHeader() {
        val output = ByteArrayOutputStream()
        
        WavFileWriter.writeWavHeader(output, 16000, 1, 16)
        
        val header = output.toByteArray()
        assertEquals(44, header.size)
        
        // Check RIFF header
        assertEquals('R'.code.toByte(), header[0])
        assertEquals('I'.code.toByte(), header[1])
        assertEquals('F'.code.toByte(), header[2])
        assertEquals('F'.code.toByte(), header[3])
        
        // Check WAVE format
        assertEquals('W'.code.toByte(), header[8])
        assertEquals('A'.code.toByte(), header[9])
        assertEquals('V'.code.toByte(), header[10])
        assertEquals('E'.code.toByte(), header[11])
        
        // Check fmt chunk
        assertEquals('f'.code.toByte(), header[12])
        assertEquals('m'.code.toByte(), header[13])
        assertEquals('t'.code.toByte(), header[14])
        assertEquals(' '.code.toByte(), header[15])
    }
    
    @Test
    fun calculateFileSize_returnsCorrectSize() {
        val fileSize = WavFileWriter.calculateFileSize(10, 16000, 1, 16)
        
        // WAV header is 44 bytes
        // 10 seconds * 16000 samples/sec * 1 channel * 2 bytes/sample = 320000 bytes
        val expected = 44 + 320000
        assertEquals(expected, fileSize)
    }
    
    @Test
    fun calculateFileSize_withStereo() {
        val fileSize = WavFileWriter.calculateFileSize(5, 44100, 2, 16)
        
        // 5 seconds * 44100 samples/sec * 2 channels * 2 bytes/sample = 882000 bytes
        val expected = 44 + 882000
        assertEquals(expected, fileSize)
    }
}
