package com.openclaw.assistant.chat

import com.openclaw.assistant.data.local.dao.SessionWithLatestMessageTime
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ChatCleanupTest {

    private val brussels = TimeZone.getTimeZone("Europe/Brussels")

    private fun at(month: Int, day: Int, hour: Int): Long =
        Calendar.getInstance(brussels).apply {
            clear()
            set(2026, month - 1, day, hour, 0)
        }.timeInMillis

    private val now = at(12, 30, 20)

    private fun chat(id: String, created: Long, lastMessage: Long? = null) =
        SessionWithLatestMessageTime(id, id, created, lastMessage)

    @Test fun `a chat unused for more than seven days goes`() {
        val chats = listOf(chat("old", at(12, 23, 19)), chat("kept", at(12, 23, 21)))
        assertEquals(listOf("old"), ChatCleanup.expired(chats, now))
    }

    @Test fun `the last message counts, not the day the chat was made`() {
        val chats = listOf(chat("still used", at(12, 1, 8), lastMessage = at(12, 29, 8)))
        assertEquals(emptyList<String>(), ChatCleanup.expired(chats, now))
    }

    @Test fun `today's chats are the ones used since midnight`() {
        val chats = listOf(
            chat("new today", at(12, 30, 8)),
            chat("older, used today", at(12, 28, 8), lastMessage = at(12, 30, 9)),
            chat("yesterday", at(12, 29, 23), lastMessage = at(12, 29, 23)),
        )
        assertEquals(listOf("new today", "older, used today"), ChatCleanup.fromToday(chats, now, brussels))
    }
}
