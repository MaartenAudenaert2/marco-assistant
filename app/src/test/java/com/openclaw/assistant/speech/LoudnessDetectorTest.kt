package com.openclaw.assistant.speech

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoudnessDetectorTest {

    @Test fun `a quiet room is not speech`() {
        val d = LoudnessDetector()
        assertTrue(List(50) { d.isSpeech(-55f) }.none { it })
    }

    @Test fun `a voice well above the room noise is speech`() {
        val d = LoudnessDetector()
        repeat(20) { d.isSpeech(-55f) }
        assertTrue(d.isSpeech(-25f))
        assertFalse(d.isSpeech(-54f))
    }

    @Test fun `steady background noise is not speech but a voice over it is`() {
        val d = LoudnessDetector()
        assertTrue(List(100) { d.isSpeech(-38f) }.none { it })
        assertTrue(d.isSpeech(-18f))
    }

    @Test fun `speaking right away is noticed`() {
        assertTrue(LoudnessDetector().isSpeech(-20f))
    }
}
