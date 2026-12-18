package com.omni.assistant.agent

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Bridges a visible approval prompt to the suspended agent coroutine.
 * This class only returns a decision; it never authorizes or executes an action.
 * The caller must still revalidate the action and screen with ActionApprovalGate.
 */
class ActionApprovalAwaiter {
    private data class Pending(val ticketId: String, val result: CompletableDeferred<Boolean>)

    private val lock = Any()
    private var pending: Pending? = null

    /**
     * Waits until the matching prompt is approved/cancelled or its monotonic
     * elapsed-realtime deadline is reached. Only one waiter may exist at a time.
     */
    // Preserve the original two-argument API so existing trailing-lambda
    // callers continue to bind their lambda to the monotonic clock provider.
    suspend fun awaitDecision(
        prompt: ActionApprovalPrompt,
        nowElapsedRealtime: () -> Long,
    ): Boolean = awaitDecision(prompt, nowElapsedRealtime, {})

    suspend fun awaitDecision(
        prompt: ActionApprovalPrompt,
        nowElapsedRealtime: () -> Long,
        onReady: () -> Unit,
    ): Boolean {
        val request = Pending(prompt.ticketId, CompletableDeferred())
        synchronized(lock) {
            check(pending == null) { "An approval decision is already pending" }
            pending = request
        }

        try {
            // Register the waiter before publishing the prompt. This closes the race
            // where Compose can render and resolve the prompt before a waiter exists.
            onReady()
            val remaining = try {
                Math.subtractExact(prompt.expiresAtElapsedRealtime, nowElapsedRealtime()).coerceAtLeast(0L)
            } catch (_: ArithmeticException) {
                0L
            }
            if (remaining == 0L) return false
            return withTimeoutOrNull(remaining) { request.result.await() } ?: false
        } finally {
            synchronized(lock) {
                if (pending === request) pending = null
            }
        }
    }

    /** Returns false for stale/unknown ticket IDs and leaves the active wait intact. */
    fun resolve(ticketId: String, approved: Boolean): Boolean {
        val request = synchronized(lock) {
            val current = pending ?: return false
            if (current.ticketId != ticketId) return false
            pending = null
            current
        }
        return request.result.complete(approved)
    }

    /** Cancels the current wait and wakes its coroutine with a negative decision. */
    fun cancel() {
        val request = synchronized(lock) {
            val current = pending ?: return
            pending = null
            current
        }
        request.result.complete(false)
    }

    fun hasPendingDecision(): Boolean = synchronized(lock) { pending != null }
}