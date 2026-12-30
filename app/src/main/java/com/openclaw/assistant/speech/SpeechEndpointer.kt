package com.openclaw.assistant.speech

/** Decides when a spoken command is over, from per-window voice activity. */
class SpeechEndpointer(
    private val silenceAfterSpeechMs: Long,
    private val noSpeechTimeoutMs: Long,
    private val maxUtteranceMs: Long = 25_000L
) {
    enum class Event { NONE, SPEECH_STARTED, END_OF_SPEECH, NO_SPEECH }

    private var started = false
    private var waitedMs = 0L
    private var utteranceMs = 0L
    private var silenceMs = 0L

    fun accept(isSpeech: Boolean, durationMs: Long): Event {
        if (!started) {
            if (isSpeech) {
                started = true
                utteranceMs = durationMs
                return Event.SPEECH_STARTED
            }
            waitedMs += durationMs
            return if (waitedMs >= noSpeechTimeoutMs) Event.NO_SPEECH else Event.NONE
        }
        utteranceMs += durationMs
        silenceMs = if (isSpeech) 0L else silenceMs + durationMs
        val over = silenceMs >= silenceAfterSpeechMs || utteranceMs >= maxUtteranceMs
        return if (over) Event.END_OF_SPEECH else Event.NONE
    }
}
