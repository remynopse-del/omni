package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionApprovalCoordinatorTest {
    private fun coordinator(): ActionApprovalCoordinator {
        var nextId = 0
        return ActionApprovalCoordinator(
            ActionApprovalGate(idFactory = { "ticket-${++nextId}" }),
        )
    }

    private fun request(coordinator: ActionApprovalCoordinator): ActionApprovalPrompt =
        coordinator.request("action:send:alice", "screen:chat:alice", 1_000L) { id, expiry ->
            ActionApprovalPrompt.create(
                ticketId = id,
                appPackage = "com.example.chat",
                action = AgentAction.Tap(nodeId = "send"),
                targetLabel = "Send to Alice",
                expiresAtElapsedRealtime = expiry,
            )
        }

    @Test
    fun requestPublishesPromptBoundToIssuedTicket() {
        val coordinator = coordinator()
        val prompt = request(coordinator)

        assertSame(prompt, coordinator.pendingPrompt.value)
        assertTrue(coordinator.hasPendingApproval())
    }

    @Test
    fun exactApprovalConsumesTicketAndClearsPrompt() {
        val coordinator = coordinator()
        val prompt = request(coordinator)

        val decision = coordinator.approve(
            prompt.ticketId, "action:send:alice", "screen:chat:alice", 1_100L,
        )

        assertEquals(ActionApprovalGate.Decision.APPROVED, decision)
        assertNull(coordinator.pendingPrompt.value)
        assertFalse(coordinator.hasPendingApproval())
    }

    @Test
    fun newerRequestInvalidatesPreviousTicketAndPrompt() {
        val coordinator = coordinator()
        val first = request(coordinator)
        val second = coordinator.request("action:archive:alice", "screen:chat:alice", 2_000L) { id, expiry ->
            ActionApprovalPrompt.create(
                ticketId = id,
                appPackage = "com.example.chat",
                action = AgentAction.Tap(nodeId = "archive"),
                targetLabel = "Archive chat",
                expiresAtElapsedRealtime = expiry,
            )
        }

        assertEquals("ticket-1", second.ticketId)
        assertFalse(first === coordinator.pendingPrompt.value)
        val oldAttempt = coordinator.approve(
            first.ticketId, "action:send:alice", "screen:chat:alice", 2_100L,
        )
        assertEquals(ActionApprovalGate.Decision.NO_PENDING_TICKET, oldAttempt)
        assertSame(second, coordinator.pendingPrompt.value)
    }

    @Test
    fun wrongTicketIdDoesNotClearCurrentPrompt() {
        val coordinator = coordinator()
        val prompt = request(coordinator)

        val decision = coordinator.approve(
            "wrong-ticket", "action:send:alice", "screen:chat:alice", 1_100L,
        )

        assertEquals(ActionApprovalGate.Decision.NO_PENDING_TICKET, decision)
        assertSame(prompt, coordinator.pendingPrompt.value)
    }

    @Test
    fun changedActionConsumesTicketAndClearsPrompt() {
        val coordinator = coordinator()
        val prompt = request(coordinator)

        val decision = coordinator.approve(
            prompt.ticketId, "action:send:bob", "screen:chat:alice", 1_100L,
        )

        assertEquals(ActionApprovalGate.Decision.ACTION_CHANGED, decision)
        assertNull(coordinator.pendingPrompt.value)
    }

    @Test
    fun changedScreenConsumesTicketAndClearsPrompt() {
        val coordinator = coordinator()
        val prompt = request(coordinator)

        val decision = coordinator.approve(
            prompt.ticketId, "action:send:alice", "screen:chat:bob", 1_100L,
        )

        assertEquals(ActionApprovalGate.Decision.SCREEN_CHANGED, decision)
        assertNull(coordinator.pendingPrompt.value)
    }

    @Test
    fun expiryClearsPromptAtDeadline() {
        val coordinator = coordinator()
        request(coordinator)

        assertTrue(coordinator.expireIfNeeded(31_000L))
        assertNull(coordinator.pendingPrompt.value)
        assertFalse(coordinator.expireIfNeeded(31_001L))
    }

    @Test
    fun cancelClearsPromptAndTicket() {
        val coordinator = coordinator()
        request(coordinator)

        coordinator.cancel()

        assertNull(coordinator.pendingPrompt.value)
        assertFalse(coordinator.hasPendingApproval())
    }

    @Test(expected = IllegalArgumentException::class)
    fun mismatchedPromptTicketFailsClosed() {
        val coordinator = coordinator()
        coordinator.request("action:send:alice", "screen:chat:alice", 1_000L) { _, expiry ->
            ActionApprovalPrompt.create(
                ticketId = "not-the-issued-ticket",
                appPackage = "com.example.chat",
                action = AgentAction.Tap(nodeId = "send"),
                targetLabel = "Send to Alice",
                expiresAtElapsedRealtime = expiry,
            )
        }
    }
}