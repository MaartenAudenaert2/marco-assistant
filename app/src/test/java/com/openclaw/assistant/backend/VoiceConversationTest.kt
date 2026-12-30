package com.openclaw.assistant.backend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class VoiceConversationTest {

    private val minute = 60_000L

    @Test fun `follow-up questions stay in the same conversation`() {
        val conversation = VoiceConversation()
        val first = conversation.idAt(0)
        assertEquals(first, conversation.idAt(9 * minute))
        // each question restarts the ten minutes
        assertEquals(first, conversation.idAt(18 * minute))
    }

    @Test fun `a long silence starts a new conversation`() {
        val conversation = VoiceConversation()
        val first = conversation.idAt(0)
        assertNotEquals(first, conversation.idAt(11 * minute))
    }
}
