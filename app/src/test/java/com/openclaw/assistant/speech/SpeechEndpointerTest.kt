package com.openclaw.assistant.speech

import com.openclaw.assistant.speech.SpeechEndpointer.Event
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechEndpointerTest {

    private fun endpointer(max: Long = 30_000L) =
        SpeechEndpointer(silenceAfterSpeechMs = 1500, noSpeechTimeoutMs = 5000, maxUtteranceMs = max)

    private fun SpeechEndpointer.feed(isSpeech: Boolean, windows: Int): List<Event> =
        List(windows) { accept(isSpeech, 100) }

    @Test
    fun `gives up when nobody starts speaking`() {
        val e = endpointer()
        assertTrue(e.feed(false, 49).all { it == Event.NONE })
        assertEquals(Event.NO_SPEECH, e.accept(false, 100))
    }

    @Test
    fun `reports the start of speech once`() {
        val e = endpointer()
        assertEquals(listOf(Event.SPEECH_STARTED, Event.NONE, Event.NONE), e.feed(true, 3))
    }

    @Test
    fun `ends after enough silence following speech`() {
        val e = endpointer()
        e.feed(true, 5)
        assertTrue(e.feed(false, 14).all { it == Event.NONE })
        assertEquals(Event.END_OF_SPEECH, e.accept(false, 100))
    }

    @Test
    fun `a short pause in the middle of a sentence does not end it`() {
        val e = endpointer()
        e.feed(true, 5)
        e.feed(false, 14)
        e.feed(true, 5)
        assertTrue(e.feed(false, 14).all { it == Event.NONE })
    }

    @Test
    fun `ends a sentence that never stops`() {
        val e = endpointer(max = 1000)
        e.feed(true, 9)
        assertEquals(Event.END_OF_SPEECH, e.accept(true, 100))
    }
}
