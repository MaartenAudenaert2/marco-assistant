package com.openclaw.assistant.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeTextTest {

    @Test fun `an answer with line breaks and bold becomes one plain line`() {
        assertEquals("Morgen: Digital Interfaces en meer", HomeText.preview("  **Morgen:**\n\nDigital   Interfaces\n en meer ", fromUser = false))
    }

    @Test fun `what the user said is marked as theirs`() {
        assertEquals("You: lukt het", HomeText.preview("lukt het ", fromUser = true))
    }
}
