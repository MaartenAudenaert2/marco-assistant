package com.openclaw.assistant.speech

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavTest {

    @Test fun `wraps samples in a 16 kHz mono wav header`() {
        val wav = wavOf(shortArrayOf(1, -2, 3), 16_000)
        val bytes = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals("RIFF", String(wav, 0, 4))
        assertEquals("WAVE", String(wav, 8, 4))
        assertEquals(44 + 6, wav.size)
        assertEquals(1, bytes.getShort(22).toInt()) // channels
        assertEquals(16_000, bytes.getInt(24))
        assertEquals(6, bytes.getInt(40)) // data bytes
        assertEquals(-2, bytes.getShort(46).toInt())
    }
}
