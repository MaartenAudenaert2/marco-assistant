package com.openclaw.assistant.chat

import org.junit.Assert.assertEquals
import org.junit.Test

class ChatLinksTest {

    private fun urls(text: String) = findChatLinks(text).map { it.url }

    @Test fun `a plain address is found, without the full stop after it`() {
        val text = "Kijk op https://voorbeeld.be/a?x=1&y=2."
        val link = findChatLinks(text).single()
        assertEquals("https://voorbeeld.be/a?x=1&y=2", link.url)
        assertEquals("https://voorbeeld.be/a?x=1&y=2", text.substring(link.start, link.end))
    }

    @Test fun `brackets around an address are not part of it, brackets inside are`() {
        assertEquals(listOf("https://a.be/x"), urls("(zie https://a.be/x)"))
        assertEquals(listOf("https://nl.wikipedia.org/wiki/Gent_(stad)"), urls("https://nl.wikipedia.org/wiki/Gent_(stad)"))
    }

    @Test fun `a markdown link shows its name and covers the whole construction`() {
        val text = "Bekijk [**de gids**](https://a.be/gids) even"
        val link = findChatLinks(text).single()
        assertEquals("de gids", link.label)
        assertEquals("https://a.be/gids", link.url)
        assertEquals("[**de gids**](https://a.be/gids)", text.substring(link.start, link.end))
    }

    @Test fun `www without a scheme opens as https`() {
        val link = findChatLinks("ga naar www.google.be, daar").single()
        assertEquals("www.google.be", link.label)
        assertEquals("https://www.google.be", link.url)
    }

    @Test fun `bold stars are not part of the address`() {
        assertEquals(listOf("https://a.be"), urls("**https://a.be**"))
    }

    @Test fun `several links come in reading order`() {
        assertEquals(listOf("https://b.be", "https://c.be"), urls("www geen, https://b.be en [c](https://c.be)"))
    }

    @Test fun `only web addresses become links`() {
        assertEquals(emptyList<String>(), urls("[klik](intent://x) file:///sdcard/a https:// en gewone tekst.be"))
    }
}
