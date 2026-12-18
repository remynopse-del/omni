# Action approval ticket foundation

## What this change provides

The Android client now has a small, pure Kotlin `ActionApprovalGate` primitive. It issues an in-memory ticket tied to:

- A SHA-256 fingerprint of the exact action descriptor supplied by the caller.
- A SHA-256 fingerprint of the screen signature at review time.
- A short expiry (30 seconds by default, hard-limited to 60 seconds).
- A unique, one-use ticket ID.

A matching ticket is consumed on approval attempt. Expired tickets, changed action payloads, changed screen signatures, and cancelled tickets cannot approve an action. The gate is synchronized for callers that may cross coroutine/UI execution contexts.

## Critical integration boundary

**This is a foundation, not an active safety gate yet.** It is not currently called by `AgentController`, `HomeScreen`, or `OmniAccessibilityService`, and it does not authorize any action by itself. Existing label-based blocking remains unchanged.

The next implementation must:

1. Introduce a typed pending-action state in the agent controller.
2. Build a deterministic descriptor from the typed action fields, including recipient, exact text, amount, destination, app/package and target control where applicable. Never fingerprint an LLM explanation as a substitute for action fields.
3. Capture a stable screen/window signature at the moment the review UI is shown.
4. Show a Compose confirmation surface with the action details and explicit Approve / Cancel controls. Use a state holder outside the composable for business logic.
5. At the single action-execution boundary, re-read the target and screen signature, then consume the ticket immediately before execution. Do not use a global approved boolean or approve a later tap.
6. Cancel on task reset, service suspension, app/window change, action mutation, user cancellation, timeout, or process restart.
7. Fail closed when recipient, payload, amount, target, or screen identity cannot be established.
8. Keep authentication challenges, biometric prompts, payment credentials, and banking confirmations as manual handoffs unless a future design can prove the user is reviewing the exact native confirmation screen.

## Limitations

- SHA-256 fingerprints detect changes; they do not prove that a descriptor accurately represents the real UI target. The caller must construct descriptors from verified structured action fields.
- Screen signatures must be robust against benign dynamic content but sensitive to app/window/target changes. A simple screenshot hash is not sufficient.
- The ticket is process-memory only and intentionally does not survive restart.
- This is not cryptographic authorization against a compromised app process.
- Unit tests are added but have not been run in this environment.

## Validation required

Run the existing CI workflow for the community build:

```sh
cd omni-mobile
./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug
```

Then test on physical Android devices: cancellation, screen rotation, app switch, notification shade, keyboard changes, stale accessibility node IDs, changed recipients, edited message text, changed amounts, expiry, repeated approval taps, and service disable/re-enable.
