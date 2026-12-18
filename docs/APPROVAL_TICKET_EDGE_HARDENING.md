# Approval Ticket Edge-Case Hardening

This change tightens the in-memory approval-ticket primitive before it is connected to the Android UI and final action execution boundary.

## Changes

- Reject blank ticket identifiers from the injected ID factory.
- Calculate expiry with checked arithmetic. An overflowing deadline now fails closed with an argument error instead of wrapping to a negative timestamp.
- Add `hasPendingTicket(nowMillis)`, which clears an expired ticket before reporting whether an approval is pending.
- Preserve one-shot consumption, action fingerprint matching, screen fingerprint matching, and the existing 30-second default / 60-second maximum lifetime.

## Clock contract

Callers must supply a monotonic elapsed-time value (for Android, a value derived from `SystemClock.elapsedRealtime()`), not wall-clock time. Wall clocks can move backwards or forwards and must not govern a short-lived authorization token.

## Added regression coverage

- Expiry at the exact deadline clears the pending ticket.
- Blank ticket IDs are rejected.
- Expiry arithmetic overflow is rejected.
- Existing tests continue to cover replay, action mutation, screen mutation, cancellation, wrong ticket IDs, and maximum TTL.

## Still not an end-to-end approval feature

This class remains a primitive only. It is not yet wired to `AgentController`, the Compose approval UI, or `OmniAccessibilityService`. It does not authorize any action by itself. Before enabling consequential actions, the integration must pause for explicit user approval, re-acquire the current screen and target at the execution boundary, compare the exact action and screen descriptors, consume the ticket once, and fail closed on timeout, cancellation, app/window changes, missing target identity, or service suspension.

Do not log or persist raw action descriptors; they can contain message text, URLs, or other sensitive content.
