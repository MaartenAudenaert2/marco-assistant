package com.openclaw.assistant.backend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThinkingLevelTest {

    @Test fun `naming the level sets it`() {
        assertEquals(ThinkingLevel.HIGH, ThinkingLevel.fromSpeech("Zet je denkniveau op hoog."))
        assertEquals(ThinkingLevel.MEDIUM, ThinkingLevel.fromSpeech("denk niveau gemiddeld"))
        assertEquals(ThinkingLevel.LOW, ThinkingLevel.fromSpeech("Marco, denkniveau laag alsjeblieft"))
        assertEquals(ThinkingLevel.HIGH, ThinkingLevel.fromSpeech("set your thinking level to high"))
    }

    @Test fun `asking for harder or faster thinking sets it too`() {
        assertEquals(ThinkingLevel.HIGH, ThinkingLevel.fromSpeech("Denk harder na over deze."))
        assertEquals(ThinkingLevel.HIGH, ThinkingLevel.fromSpeech("je mag dieper denken"))
        assertEquals(ThinkingLevel.LOW, ThinkingLevel.fromSpeech("Denk wat sneller"))
    }

    @Test fun `other sentences change nothing`() {
        assertNull(ThinkingLevel.fromSpeech("Wat is je denkniveau?"))
        assertNull(ThinkingLevel.fromSpeech("zet je denkniveau niet op hoog"))
        assertNull(ThinkingLevel.fromSpeech("Ik denk dat de lamp te hoog hangt"))
        assertNull(ThinkingLevel.fromSpeech("ik denk harder dan jij"))
        assertNull(ThinkingLevel.fromSpeech("zet de verwarming hoog"))
    }
}
