# AgentController Approval UI Bridge

This change connects the existing approval coordinator, coroutine awaiter, and Compose review dialog.

## Flow
1. A caller invokes `requestActionApproval` with the action and the screen/package/target snapshot it observed.
2. The controller issues a short-lived one-shot ticket, publishes an ephemeral prompt, and suspends.
3. HomeScreen renders `ActionApprovalDialog`; the user's response is matched against the exact ticket ID.
4. A positive response returns the ticket ID to the suspended caller. It is deliberately not a Boolean authorization.
5. Before execution, the caller must reacquire the Accessibility window, rebuild the full descriptor, and call `consumeApprovalAfterRevalidation`. Only `ActionApprovalGate.Decision.APPROVED` is acceptable.
6. Cancellation, timeout, agent reset, or a new command clears the pending request.

## Important limitation
The current agent loop does not yet call `requestActionApproval`, and the Accessibility service does not yet provide an atomic fresh-revalidation-and-execute method. Therefore this PR wires the controller/UI lifecycle but does not enable consequential actions or bypass the existing label guard. Do not call the ticket-consumption API with stale screen data.

Prompt text is ephemeral and should never be logged or persisted. A follow-up must cancel pending requests when the Accessibility service disconnects or enters sensitive-app suspension, then implement the final execution boundary on the main thread.
