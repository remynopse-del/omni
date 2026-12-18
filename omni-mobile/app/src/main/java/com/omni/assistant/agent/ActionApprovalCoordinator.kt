package com.omni.assistant.agent

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory lifecycle coordinator for a single pending approval request.
 *
 * This class presents review state and validates the one-shot ticket. It never
 * executes an action. The caller must invoke approve only after re-reading the
 * active screen and rebuilding the exact action and screen descriptors.
 *
 * All timestamps are monotonic elapsed-realtime milliseconds.
 */
class ActionApprovalCoordinator(
    private val gate: ActionApprovalGate = ActionApprovalGate(),
) {
    private val _pendingPrompt = MutableStateFlow<ActionApprovalPrompt?>(null)
    val pendingPrompt: StateFlow<ActionApprovalPrompt?> = _pendingPrompt.asStateFlow()

    private var actionDescriptor: String? = null
    private var screenSignature: String? = null

    /**
     * Replaces any previous request and publishes the new prompt. If prompt
     * construction fails, the ticket is cancelled and no pending UI is shown.
     */
    @Synchronized
    fun request(
        actionDescriptor: String,
        screenSignature: String,
        nowElapsedRealtime: Long,
        promptFactory: (ticketId: String, expiresAtElapsedRealtime: Long) -> ActionApprovalPrompt,
    ): ActionApprovalPrompt {
        cancel()
        val ticket = gate.issue(actionDescriptor, screenSignature, nowElapsedRealtime)
        return try {
            val prompt = promptFactory(ticket.id, ticket.expiresAtMillis)
            require(prompt.ticketId == ticket.id) { "Prompt ticket ID does not match issued ticket" }
            require(prompt.expiresAtElapsedRealtime == ticket.expiresAtMillis) { "Prompt expiry does not match issued ticket" }
            this.actionDescriptor = actionDescriptor
            this.screenSignature = screenSignature
            _pendingPrompt.value = prompt
            prompt
        } catch (error: Throwable) {
            gate.cancel()
            this.actionDescriptor = null
            this.screenSignature = null
            _pendingPrompt.value = null
            throw error
        }
    }

    /**
     * Consumes the pending ticket. Call only after fresh target/screen inspection
     * at the action execution boundary. Any matching-ticket failure clears UI state.
     */
    @Synchronized
    fun approve(
        ticketId: String,
        currentActionDescriptor: String,
        currentScreenSignature: String,
        nowElapsedRealtime: Long,
    ): ActionApprovalGate.Decision {
        val prompt = _pendingPrompt.value ?: return ActionApprovalGate.Decision.NO_PENDING_TICKET
        if (prompt.ticketId != ticketId) return ActionApprovalGate.Decision.NO_PENDING_TICKET

        val decision = gate.approve(
            ticketId = ticketId,
            currentActionDescriptor = currentActionDescriptor,
            currentScreenSignature = currentScreenSignature,
            nowMillis = nowElapsedRealtime,
        )
        clearLocalState()
        return decision
    }

    @Synchronized
    fun cancel() {
        gate.cancel()
        clearLocalState()
    }

    /** Clears the prompt at or beyond its deadline; does not approve anything. */
    @Synchronized
    fun expireIfNeeded(nowElapsedRealtime: Long): Boolean {
        if (_pendingPrompt.value == null) return false
        if (gate.hasPendingTicket(nowElapsedRealtime)) return false
        clearLocalState()
        return true
    }

    @Synchronized
    fun hasPendingApproval(): Boolean = _pendingPrompt.value != null

    private fun clearLocalState() {
        actionDescriptor = null
        screenSignature = null
        _pendingPrompt.value = null
    }
}