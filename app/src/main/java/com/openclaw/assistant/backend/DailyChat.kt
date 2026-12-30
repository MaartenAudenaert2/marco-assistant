package com.openclaw.assistant.backend

import com.openclaw.assistant.data.local.entity.SessionEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar
import java.util.TimeZone

/**
 * Own build: a chat is used on the day it was started. The next day a new one starts, so Hermes
 * does not get an ever longer history sent along with every question.
 */
object DailyChat {
    /** The chat screen and the side button can ask at the same moment; only one may make the chat. */
    private val choosing = Mutex()

    fun isFromToday(createdAtMs: Long, nowMs: Long, zone: TimeZone = TimeZone.getDefault()): Boolean {
        fun day(ms: Long) = Calendar.getInstance(zone).run {
            timeInMillis = ms
            get(Calendar.YEAR) * 1000 + get(Calendar.DAY_OF_YEAR)
        }
        return day(createdAtMs) == day(nowMs)
    }

    suspend fun chatFor(
        latest: suspend () -> SessionEntity?,
        nowMs: Long,
        zone: TimeZone = TimeZone.getDefault(),
        create: suspend () -> String,
    ): String = choosing.withLock {
        latest()?.takeIf { isFromToday(it.createdAt, nowMs, zone) }?.id ?: create()
    }
}
