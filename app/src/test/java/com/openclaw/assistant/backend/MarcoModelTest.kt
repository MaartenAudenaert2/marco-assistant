package com.openclaw.assistant.backend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarcoModelTest {

    @Test fun `an unknown or missing choice falls back to Haiku`() {
        assertEquals(MarcoModel.HAIKU, MarcoModel.of(null))
        assertEquals(MarcoModel.HAIKU, MarcoModel.of("iets-anders"))
        assertEquals(MarcoModel.GEMINI, MarcoModel.of("gemini"))
    }

    @Test fun `the chosen model goes along with a request`() {
        val client = HermesApiServerClient(
            AgentBackendConfig(displayName = "Hermes", type = BackendType.HERMES_API_SERVER, baseUrl = "http://host:8642"),
        )
        val body = client.buildRunsRequestBody(
            listOf(AgentMessage.user("hi")), "s", model = "gemini-3.8-flash", provider = "gemini",
        )
        assertTrue(body.contains("\"model\":\"gemini-3.8-flash\""))
        assertTrue(body.contains("\"provider\":\"gemini\""))
        assertTrue(!body.contains("\"model\":\"default\""))
        assertTrue(!client.buildRunsRequestBody(listOf(AgentMessage.user("hi"))).contains("provider"))
    }

    @Test fun `costs of the conversations started since a moment are added up`() {
        val json = """{"data":[
            {"started_at": 2000.5, "estimated_cost_usd": 0.02},
            {"started_at": 3000, "estimated_cost_usd": 0.005},
            {"started_at": 500, "estimated_cost_usd": 9.0},
            {"started_at": 4000, "estimated_cost_usd": null}]}"""
        assertEquals(0.025, HermesUsage.costSince(json, 1000), 0.000001)
    }
}
