package com.omni.assistant.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionApprovalGateTest {
    private fun gate(ttl: Long = 30_000L) =
        ActionApprovalGate(ttlMillis = ttl, idFactory = { "ticket-1" })

    @Test
    fun exactActionAndScreenApproveOnce() {
        val gate = gate()
        val ticket = gate.issue("send:alice:hello", "screen:compose:42", 1_000L)

        assertEquals(
            ActionApprovalGate.Decision.APPROVED,
            gate.approve(ticket.id, "send:alice:hello", "screen:compose:42", 1_001L),
        )
        assertEquals(
            ActionApprovalGate.Decision.NO_PENDING_TICKET,
            gate.approve(ticket.id, "send:alice:hello", "screen:compose:42", 1_002L),
        )
    }

    @Test
    fun changedRecipientOrPayloadInvalidatesApproval() {
        val gate = gate()
        val ticket = gate.issue("send:alice:hello", "screen:compose:42", 1_000L)

        assertEquals(
            ActionApprovalGate.Decision.ACTION_CHANGED,
            gate.approve(ticket.id, "send:bob:hello", "screen:compose:42", 1_001L),
        )
        assertFalse(gate.hasPendingTicket())
    }

    @Test
    fun changedScreenInvalidatesApproval() {
        val gate = gate()
        val ticket = gate.issue("transfer:100:account-a", "screen:review:1", 1_000L)

        assertEquals(
            ActionApprovalGate.Decision.SCREEN_CHANGED,
            gate.approve(ticket.id, "transfer:100:account-a", "screen:review:2", 1_001L),
        )
    }

    @Test
    fun expiredTicketCannotApprove() {
        val gate = gate(ttl = 500L)
        val ticket = gate.issue("delete:file-1", "screen:delete:1", 1_000L)

        assertEquals(
            ActionApprovalGate.Decision.EXPIRED,
            gate.approve(ticket.id, "delete:file-1", "screen:delete:1", 1_500L),
        )
    }

    @Test
    fun cancelInvalidatesPendingTicket() {
        val gate = gate()
        gate.issue("book:hotel:date", "screen:booking:1", 1_000L)
        gate.cancel()

        assertFalse(gate.hasPendingTicket())
        assertEquals(
            ActionApprovalGate.Decision.NO_PENDING_TICKET,
            gate.approve("ticket-1", "book:hotel:date", "screen:booking:1", 1_001L),
        )
    }

    @Test
    fun wrongTicketIdDoesNotConsumeCurrentTicket() {
        val gate = gate()
        val ticket = gate.issue("post:message", "screen:editor:1", 1_000L)

        assertEquals(
            ActionApprovalGate.Decision.NO_PENDING_TICKET,
            gate.approve("wrong-id", "post:message", "screen:editor:1", 1_001L),
        )
        assertTrue(gate.hasPendingTicket())
        assertEquals(
            ActionApprovalGate.Decision.APPROVED,
            gate.approve(ticket.id, "post:message", "screen:editor:1", 1_002L),
        )
    }

    @Test
    fun expiryBoundaryClearsPendingTicket() {
        val gate = gate(ttl = 500L)
        gate.issue("send:alice:hello", "screen:compose:42", 1_000L)

        assertFalse(gate.hasPendingTicket(1_500L))
        assertFalse(gate.hasPendingTicket())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankTicketId() {
        ActionApprovalGate(idFactory = { " " })
            .issue("send:alice:hello", "screen:compose:42", 1_000L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsExpiryArithmeticOverflow() {
        ActionApprovalGate(ttlMillis = 30_000L)
            .issue("send:alice:hello", "screen:compose:42", Long.MAX_VALUE - 10L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnboundedTicketLifetime() {
        ActionApprovalGate(ttlMillis = 60_001L)
    }
}
