package com.openclaw.assistant.chat

/** Own build: where the web links are in a chat message, so they can be tapped. */
data class ChatLink(val start: Int, val end: Int, val label: String, val url: String)

// [name](https://…), or an address on its own. Only web addresses: nothing that could open an app.
private val LINK = Regex(
    """\[([^\]\n]+)]\((https?://[^\s()]*(?:\([^\s()]*\)[^\s()]*)*)\)|(?:https?://|(?<![\w/.])www\.)[^\s<>"'`\[\]]+""",
    RegexOption.IGNORE_CASE,
)

fun findChatLinks(text: String): List<ChatLink> = LINK.findAll(text).mapNotNull { match ->
    val start = match.range.first
    val named = match.groups[2]?.value
    if (named != null) {
        val label = match.groupValues[1].replace("*", "").replace("`", "")
        ChatLink(start, match.range.last + 1, label, named)
    } else {
        val address = trimAddress(match.value)
        if (address.substringAfter("://").isEmpty()) return@mapNotNull null
        val url = if (address.startsWith("www.", ignoreCase = true)) "https://$address" else address
        ChatLink(start, start + address.length, address, url)
    }
}.toList()

/** Drops the punctuation of the sentence around an address. */
private fun trimAddress(address: String): String {
    var end = address.length
    while (end > 0) {
        val last = address[end - 1]
        val unopened = last == ')' && address.take(end).count { it == ')' } > address.take(end).count { it == '(' }
        if (last !in ".,;:!?*" && !unopened) break
        end--
    }
    return address.take(end)
}
