# Action Approval Coordinator

Adds an in-memory lifecycle layer between the approval prompt model and the one-shot ticket gate.

## Behavior
- A request issues a ticket and publishes a prompt only when the prompt carries the exact issued ticket ID and expiry.
- A new request invalidates any previous pending request.
- An approval attempt with the wrong ticket ID leaves the current request intact.
- A matching ticket is consumed by the gate; approval succeeds only when the current action descriptor and screen signature still match and the deadline has not passed.
- A changed action, changed screen, cancellation, or expiry clears the visible pending prompt.
- The coordinator exposes a read-only StateFlow for a future Compose screen.

## Privacy and time
Raw action and screen descriptors are passed to the gate, which fingerprints them; the coordinator does not retain them. The prompt itself can contain sensitive text or URLs and must remain memory-only. All time values are monotonic elapsed-realtime milliseconds.

## Explicit limitation
This is a state/lifecycle primitive only. It does not pause AgentController, render a dialog, reacquire AccessibilityNodeInfo, or execute an action. The caller must rebuild descriptors from fresh on-device state immediately before calling approve, and must only execute when the result is APPROVED. Sensitive-app protection and the current action guard remain unchanged.

## Tests
Unit tests cover request publication, exact approval, wrong-ticket handling, changed action, changed screen, expiry, cancellation, and mismatched prompt identity. Tests have been added but not executed here.