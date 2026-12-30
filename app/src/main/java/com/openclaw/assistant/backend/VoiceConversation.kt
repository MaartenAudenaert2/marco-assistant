package com.openclaw.assistant.backend

import java.util.UUID

/**
 * Own build: which Hermes conversation a spoken question belongs to. Follow-ups share one, so
 * "turn it off" means something; after a long silence a new one keeps the history short.
 */
class VoiceConversation(private val idleLimitMs: Long = 10 * 60_000L) {
    private var id: String? = null
    private var lastMs = 0L

    @Synchronized
    fun idAt(nowMs: Long): String {
        val current = id?.takeIf { nowMs - lastMs <= idleLimitMs } ?: "voice-${UUID.randomUUID()}"
        id = current
        lastMs = nowMs
        return current
    }

    companion object {
        val shared = VoiceConversation()
    }
}
