package com.openclaw.assistant.backend

/** Own build: how long Marco thinks before answering. */
enum class ThinkingLevel(val effort: String) {
    LOW("low"), MEDIUM("medium"), HIGH("high");

    companion object {
        /** The level a spoken or typed sentence asks for, or null when it asks for none. */
        fun fromSpeech(text: String): ThinkingLevel? {
            val said = text.lowercase()
            val words = said.split(Regex("[^a-zà-ÿ]+")).filter { it.isNotEmpty() }
            if (words.any { it == "niet" || it == "not" } || "ik denk" in said) return null
            if (listOf("denkniveau", "denk niveau", "thinking level").any { it in said }) {
                return when {
                    words.any { it == "hoog" || it == "high" } -> HIGH
                    words.any { it == "gemiddeld" || it == "medium" || it == "middel" } -> MEDIUM
                    words.any { it == "laag" || it == "low" } -> LOW
                    else -> null
                }
            }
            fun thinks(how: String) = Regex("\\b(denk( wat| even)? ($how)|($how) denken|think ($how))\\b").containsMatchIn(said)
            return when {
                thinks("harder|dieper|beter") -> HIGH
                thinks("sneller|faster") -> LOW
                else -> null
            }
        }

        fun of(effort: String?): ThinkingLevel = entries.firstOrNull { it.effort == effort } ?: LOW
    }
}
