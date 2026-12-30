package com.openclaw.assistant.backend

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Own build: what Hermes estimates the conversations have cost. */
object HermesUsage {

    /** Total in US dollars of the sessions in a `/api/sessions` answer that started at or after [epochSeconds]. */
    fun costSince(body: String, epochSeconds: Long): Double =
        Json.parseToJsonElement(body).jsonObject["data"]?.jsonArray.orEmpty().sumOf { item ->
            val session = item.jsonObject
            val started = session["started_at"]?.jsonPrimitive?.doubleOrNull ?: 0.0
            if (started >= epochSeconds) session["estimated_cost_usd"]?.jsonPrimitive?.doubleOrNull ?: 0.0 else 0.0
        }

    /** Blocking; call off the main thread. Null when Hermes cannot be asked. */
    fun fetchCostSince(config: AgentBackendConfig, epochSeconds: Long): Double? = runCatching {
        val base = (HermesEndpointSelection.forBackend(config.id) ?: config.baseUrl ?: return null).trimEnd('/')
        val request = Request.Builder().url("${base.removeSuffix("/v1")}/api/sessions?limit=200")
        config.apiKeyOrToken?.takeIf { it.isNotBlank() }?.let { request.header("Authorization", "Bearer $it") }
        OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).build().newCall(request.build()).execute().use { response ->
            if (!response.isSuccessful) return null
            costSince(response.body?.string().orEmpty(), epochSeconds)
        }
    }.getOrNull()
}
