package com.openclaw.assistant.backend

/**
 * Own build: the models Marco can answer with. Each request names one, so no server setting changes.
 * The cost per question is a rough estimate for Marco's long instructions, in US cents.
 */
enum class MarcoModel(val id: String, val provider: String, val model: String, val label: String, val centsPerQuestion: String) {
    HAIKU("haiku", "anthropic", "claude-haiku-5-5", "Haiku 5.5", "0.4"),
    GEMINI("gemini", "gemini", "gemini-3.8-flash", "Gemini Flash", "1.5"),
    SONNET("sonnet", "anthropic", "claude-sonnet-5-6", "Sonnet 5.6", "4");

    companion object {
        fun of(id: String?): MarcoModel = entries.firstOrNull { it.id == id } ?: HAIKU
    }
}
