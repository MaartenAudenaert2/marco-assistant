package com.openclaw.assistant.chat

import com.openclaw.assistant.backend.DailyChat
import com.openclaw.assistant.data.local.dao.SessionWithLatestMessageTime
import java.util.TimeZone

/** Own build: which chats to throw away. A chat counts from its last message. */
object ChatCleanup {
    private const val KEEP_MS = 7 * 24 * 60 * 60 * 1000L

    private val SessionWithLatestMessageTime.lastUsed: Long
        get() = latestMessageTime ?: createdAt

    fun expired(chats: List<SessionWithLatestMessageTime>, nowMs: Long): List<String> =
        chats.filter { nowMs - it.lastUsed > KEEP_MS }.map { it.id }

    fun fromToday(
        chats: List<SessionWithLatestMessageTime>,
        nowMs: Long,
        zone: TimeZone = TimeZone.getDefault(),
    ): List<String> = chats.filter { DailyChat.isFromToday(it.lastUsed, nowMs, zone) }.map { it.id }
}
