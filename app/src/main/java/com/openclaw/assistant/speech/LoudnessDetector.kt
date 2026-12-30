package com.openclaw.assistant.speech

import kotlin.math.max
import kotlin.math.min

/** Own build: tells speech from room noise by how loud a window is, in dBFS. */
class LoudnessDetector {
    private var floor: Float? = null

    fun isSpeech(decibel: Float): Boolean {
        val noise = floor ?: min(decibel, QUIET_ROOM)
        val speech = decibel > max(noise + MARGIN, QUIET_ROOM)
        // Follow the room: down at once, up slowly so a sentence does not become "noise".
        floor = if (decibel < noise) decibel else noise + RISE
        return speech
    }

    private companion object {
        const val QUIET_ROOM = -45f
        const val MARGIN = 10f
        const val RISE = 0.02f
    }
}
