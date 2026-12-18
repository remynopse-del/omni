package com.omni.assistant.agent

import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import com.omni.assistant.data.AgentAction
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionApprovalAwaiterTest {
    private fun prompt(ticketId: String = "ticket-1", expiry: Long = 10_000L) =
        ActionApprovalPrompt.create(
            ticketId = ticketId,
            appPackage = "com.example.chat",
            action = AgentAction.Tap(nodeId = "send"),
            targetLabel = "Send to Alice",
            expiresAtElapsedRealtime = expiry,
        )

    @Test
    fun waiterIsRegisteredBeforePromptCanBePublished() = runBlocking {
        val awaiter = ActionApprovalAwaiter()
        var promptPublished = false

        val task = async {
            awaiter.awaitDecision(
                prompt(),
                nowElapsedRealtime = { 1_000L },
                onReady = {
                    assertTrue(awaiter.hasPendingDecision())
                    promptPublished = true
                },
            )
        }
        while (!promptPublished) yield()

        // A response in the first UI frame is now guaranteed to find the waiter.
        assertTrue(awaiter.resolve("ticket-1", true))
        assertTrue(task.await())
        assertFalse(awaiter.hasPendingDecision())
    }

    @Test
    fun matchingApprovalResolvesSuspendedCoroutine() = runBlocking {
        val awaiter = ActionApprovalAwaiter()
        val task = async { awaiter.awaitDecision(prompt()) { 1_000L } }
        while (!awaiter.hasPendingDecision()) yield()

        assertTrue(awaiter.resolve("ticket-1", true))
        assertTrue(task.await())
        assertFalse(awaiter.hasPendingDecision())
    }

    @Test
    fun matchingCancellationResolvesAsFalse() = runBlocking {
        val awaiter = ActionApprovalAwaiter()
        val task = async { awaiter.awaitDecision(prompt()) { 1_000L } }
        while (!awaiter.hasPendingDecision()) yield()

        assertTrue(awaiter.resolve("ticket-1", false))
        assertFalse(task.await())
    }

    @Test
    fun wrongTicketDoesNotResolveActiveWait() = runBlocking {
        val awaiter = ActionApprovalAwaiter()
        val task = async { awaiter.awaitDecision(prompt()) { 1_000L } }
        while (!awaiter.hasPendingDecision()) yield()

        assertFalse(awaiter.resolve("old-ticket", true))
        assertTrue(awaiter.hasPendingDecision())
        assertTrue(awaiter.resolve("ticket-1", true))
        assertTrue(task.await())
    }

    @Test
    fun expiredPromptFailsWithoutWaiting() = runBlocking {
        val awaiter = ActionApprovalAwaiter()

        assertFalse(awaiter.awaitDecision(prompt(expiry = 1_000L)) { 1_000L })
        assertFalse(awaiter.hasPendingDecision())
    }

    @Test
    fun explicitCancelWakesWaiterAsFalse() = runBlocking {
        val awaiter = ActionApprovalAwaiter()
        val task = async { awaiter.awaitDecision(prompt()) { 1_000L } }
        while (!awaiter.hasPendingDecision()) yield()

        awaiter.cancel()

        assertFalse(task.await())
        assertFalse(awaiter.hasPendingDecision())
    }

    @Test(expected = IllegalStateException::class)
    fun rejectsConcurrentWaiters() = runBlocking {
        val awaiter = ActionApprovalAwaiter()
        val task = async { awaiter.awaitDecision(prompt()) { 1_000L } }
        while (!awaiter.hasPendingDecision()) yield()
        try {
            awaiter.awaitDecision(prompt("ticket-2")) { 1_000L }
        } finally {
            awaiter.cancel()
            task.await()
        }
    }
}