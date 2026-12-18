package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Test

class ActionMemorySanitizerTest {
    @Test
    fun typedTextPayloadIsNeverStored() {
        val secret = "private message or one-time code"
        val summary = ActionMemorySanitizer.summarize(AgentAction.TypeText(secret))

        assertEquals("type", summary["action"])
        assertFalse(summary.toString().contains(secret))
        assertEquals(true, (summary["params"] as Map<*, *>)["payload_redacted"])
    }

    @Test
    fun urlAndQueryParametersAreNeverStored() {
        val secretUrl = "https://example.test/reset?token=private-token"
        val summary = ActionMemorySanitizer.summarize(AgentAction.OpenUrl(secretUrl))

        assertEquals("open_url", summary["action"])
        assertFalse(summary.toString().contains(secretUrl))
        assertFalse(summary.toString().contains("private-token"))
    }

    @Test
    fun tapCoordinatesAndNodeIdsAreNotStored() {
        val summary = ActionMemorySanitizer.summarize(AgentAction.Tap(nodeId = "private-node-id"))

        assertEquals(mapOf("action" to "tap"), summary)
        assertFalse(summary.toString().contains("private-node-id"))
    }

    @Test
    fun completionReasonIsNotStored() {
        val summary = ActionMemorySanitizer.summarize(AgentAction.Done(true, "private account details"))

        assertEquals("done", summary["action"])
        assertFalse(summary.toString().contains("private account details"))
    }
}
