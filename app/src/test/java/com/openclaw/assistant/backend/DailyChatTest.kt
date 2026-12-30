package com.openclaw.assistant.backend

import com.openclaw.assistant.data.local.entity.SessionEntity
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DailyChatTest {

    private val brussels = TimeZone.getTimeZone("Europe/Brussels")

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance(brussels).apply {
            clear()
            set(year, month - 1, day, hour, minute)
        }.timeInMillis

    @Test fun `a chat started earlier today goes on`() {
        assertTrue(DailyChat.isFromToday(at(2026, 12, 30, 0, 1), at(2026, 12, 30, 23, 59), brussels))
    }

    @Test fun `a chat from just before midnight is yesterday's`() {
        assertFalse(DailyChat.isFromToday(at(2026, 12, 29, 23, 59), at(2026, 12, 30, 0, 1), brussels))
    }

    @Test fun `the same date a year earlier is not today`() {
        assertFalse(DailyChat.isFromToday(at(2025, 12, 30, 12, 0), at(2026, 12, 30, 12, 0), brussels))
    }

    @Test fun `the day follows the local clock, not UTC`() {
        // 00:30 and 01:30 in Brussels are on different dates in UTC
        assertTrue(DailyChat.isFromToday(at(2026, 12, 30, 0, 30), at(2026, 12, 30, 1, 30), brussels))
    }

    private fun chatAt(latest: SessionEntity?, now: Long): String =
        runBlocking { DailyChat.chatFor({ latest }, now, brussels) { "new" } }

    @Test fun `the morning's chat is still used late in the evening`() {
        val morning = SessionEntity(id = "morning", createdAt = at(2026, 12, 30, 8, 0))
        assertEquals("morning", chatAt(morning, at(2026, 12, 30, 23, 59)))
    }

    @Test fun `the next morning starts a new chat`() {
        val yesterday = SessionEntity(id = "yesterday", createdAt = at(2026, 12, 30, 8, 0))
        assertEquals("new", chatAt(yesterday, at(2026, 12, 31, 8, 0)))
    }

    @Test fun `without any chat one is made`() {
        assertEquals("new", chatAt(null, at(2026, 12, 30, 8, 0)))
    }

    @Test fun `the screen and the side button asking at once get one new chat`() = runBlocking {
        val now = at(2026, 12, 30, 8, 0)
        var stored: SessionEntity? = null
        var made = 0
        suspend fun ask() = DailyChat.chatFor({ stored }, now, brussels) {
            delay(10) // writing to the database takes a moment
            made++
            stored = SessionEntity(id = "new$made", createdAt = now)
            "new$made"
        }
        assertEquals(listOf("new1", "new1"), listOf(async { ask() }, async { ask() }).awaitAll())
    }
}
