package com.omni.assistant.agent

import java.security.MessageDigest
import java.util.UUID

/**
 * In-memory, one-shot approval primitive for consequential actions.
 *
 * This class deliberately does not execute actions. The caller must present the
 * exact action descriptor and current screen signature again at the execution
 * boundary before consuming approval.
 */
class ActionApprovalGate(
    private val ttlMillis: Long = DEFAULT_TTL_MILLIS,
    private val idFactory: () -> String = { UUID.randomUUID().toString() },
) {
    data class Ticket internal constructor(
        val id: String,
        val actionFingerprint: String,
        val expiresAtMillis: Long,
    )

    enum class Decision {
        APPROVED,
        NO_PENDING_TICKET,
        EXPIRED,
        ACTION_CHANGED,
        SCREEN_CHANGED,
    }

    private data class Pending(
        val ticket: Ticket,
        val screenFingerprint: String,
    )

    private var pending: Pending? = null

    init {
        require(ttlMillis in 1..MAX_TTL_MILLIS) {
            "Approval ticket lifetime must be between 1ms and $MAX_TTL_MILLIS ms"
        }
    }

    @Synchronized
    fun issue(
        actionDescriptor: String,
        screenSignature: String,
        nowMillis: Long,
    ): Ticket {
        require(actionDescriptor.isNotBlank()) { "Action descriptor must not be blank" }
        require(screenSignature.isNotBlank()) { "Screen signature must not be blank" }

        val ticketId = idFactory()
        require(ticketId.isNotBlank()) { "Approval ticket ID must not be blank" }
        val expiresAt = try {
            Math.addExact(nowMillis, ttlMillis)
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("Approval ticket expiry exceeds the supported time range")
        }
        val ticket = Ticket(
            id = ticketId,
            actionFingerprint = fingerprint(actionDescriptor),
            expiresAtMillis = expiresAt,
        )
        pending = Pending(ticket, fingerprint(screenSignature))
        return ticket
    }

    /**
     * Any matching-ticket attempt consumes the ticket, including stale or
     * expired attempts. A different ticket ID cannot consume the current ticket.
     */
    @Synchronized
    fun approve(
        ticketId: String,
        currentActionDescriptor: String,
        currentScreenSignature: String,
        nowMillis: Long,
    ): Decision {
        val current = pending ?: return Decision.NO_PENDING_TICKET
        if (current.ticket.id != ticketId) return Decision.NO_PENDING_TICKET

        pending = null
        if (nowMillis >= current.ticket.expiresAtMillis) return Decision.EXPIRED
        if (currentActionDescriptor.isBlank() ||
            fingerprint(currentActionDescriptor) != current.ticket.actionFingerprint
        ) return Decision.ACTION_CHANGED
        if (currentScreenSignature.isBlank() ||
            fingerprint(currentScreenSignature) != current.screenFingerprint
        ) return Decision.SCREEN_CHANGED

        return Decision.APPROVED
    }

    @Synchronized
    fun cancel() {
        pending = null
    }

    @Synchronized
    fun hasPendingTicket(): Boolean = pending != null

    /** Clears expired tickets before reporting pending state. Use a monotonic clock. */
    @Synchronized
    fun hasPendingTicket(nowMillis: Long): Boolean {
        val current = pending ?: return false
        if (nowMillis >= current.ticket.expiresAtMillis) {
            pending = null
            return false
        }
        return true
    }

    private fun fingerprint(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    companion object {
        const val DEFAULT_TTL_MILLIS = 30_000L
        const val MAX_TTL_MILLIS = 60_000L
    }
}
