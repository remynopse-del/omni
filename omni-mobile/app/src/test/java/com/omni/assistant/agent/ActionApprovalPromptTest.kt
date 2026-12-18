package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionApprovalPromptTest {
    @Test
    fun tapPromptNamesExactVisibleTargetAndApp() {
        val prompt = ActionApprovalPrompt.create(
            ticketId = "ticket-1",
            appPackage = "com.example.chat",
            action = AgentAction.Tap(nodeId = "send"),
            targetLabel = "Send to Alice",
            expiresAtElapsedRealtime = 30_000L,
        )

        assertEquals("Tap “Send to Alice”", prompt.actionTitle)
        assertEquals("Send to Alice", prompt.targetDescription)
        assertTrue(prompt.consequenceDescription.contains("com.example.chat"))
    }

    @Test
    fun typedTextPromptShowsEntireExactPayload() {
        val exactText = "Transfer 100 to Alice"
        val prompt = ActionApprovalPrompt.create(
            ticketId = "ticket-1",
            appPackage = "com.example.bank",
            action = AgentAction.TypeText(exactText, nodeId = "amount"),
            targetLabel = "Amount field",
            expiresAtElapsedRealtime = 30_000L,
        )

        assertTrue(prompt.consequenceDescription.contains(exactText))
        assertEquals("Amount field", prompt.targetDescription)
    }

    @Test
    fun urlPromptShowsExactDestination() {
        val url = "https://example.com/pay?amount=100"
        val prompt = ActionApprovalPrompt.create(
            ticketId = "ticket-1",
            appPackage = "com.android.browser",
            action = AgentAction.OpenUrl(url),
            targetLabel = null,
            expiresAtElapsedRealtime = 30_000L,
        )

        assertEquals(url, prompt.targetDescription)
        assertTrue(prompt.consequenceDescription.contains(url))
    }

    @Test(expected = IllegalArgumentException::class)
    fun tapPromptFailsClosedWithoutVisibleTargetLabel() {
        ActionApprovalPrompt.create(
            ticketId = "ticket-1",
            appPackage = "com.example.chat",
            action = AgentAction.Tap(nodeId = "send"),
            targetLabel = null,
            expiresAtElapsedRealtime = 30_000L,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun promptRejectsMissingTicketId() {
        ActionApprovalPrompt("", "com.example.chat", "Send", "Send", "Send it", 30_000L)
    }
}