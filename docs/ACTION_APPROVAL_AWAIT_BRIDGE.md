# Action Approval Await Bridge

Adds a coroutine bridge for the future AgentController/UI approval handshake.

## Contract
- One suspended decision may exist at a time.
- The await is bounded by the prompt deadline, expressed as monotonic elapsed-realtime milliseconds.
- Only the exact active ticket ID can resolve the wait.
- Approve resolves `true`; cancel resolves `false`; timeout resolves `false`.
- A stale ticket cannot resolve or clear the active wait.
- Explicit cancellation wakes the waiting coroutine immediately.

## Security boundary
The returned Boolean is not an authorization token and must never be used alone to execute an action. The caller must rebuild the action descriptor and screen signature from fresh Accessibility state, consume the matching ActionApprovalGate ticket, and proceed only when its decision is exactly `APPROVED`. Sensitive-app suspension, task reset, app/window changes, and service disconnection must cancel the wait and invalidate the ticket.

## Integration order
1. AgentController issues the coordinator prompt and starts this awaiter.
2. Compose observes the prompt StateFlow and displays exact action details.
3. Approve/Cancel buttons resolve only the prompt ticket ID.
4. On `true`, the service reacquires the active window and target, rebuilds the descriptor, consumes the ticket, then executes atomically on the main thread.
5. Any mismatch, timeout, lifecycle change, or missing target fails closed.

## Tests
Unit tests added for approval, cancellation, stale IDs, timeout, explicit cancellation, and concurrent waiter rejection. They have not been executed in this environment.