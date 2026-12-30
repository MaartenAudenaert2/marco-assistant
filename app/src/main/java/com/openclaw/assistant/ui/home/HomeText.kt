package com.openclaw.assistant.ui.home

/** Own build: the one line of today's chat shown on the start page. */
object HomeText {
    fun preview(content: String, fromUser: Boolean): String {
        val line = content.replace("**", "").replace(Regex("\\s+"), " ").trim()
        return if (fromUser) "You: $line" else line
    }
}
