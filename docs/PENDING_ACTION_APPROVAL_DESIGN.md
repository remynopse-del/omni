# Pending consequential-action approval: design notes

## Goal

Let Omni prepare ordinary workflows while keeping the final consequential action under clear user control. A model prompt or a button-label heuristic is not an authorization system.

## Proposed execution model

1. **Prepare** — the agent may navigate, search, draft text, and assemble a cart when consistent with the user's task.
2. **Classify** — a deterministic client-side policy classifies consequential operations, including sending or sharing information, calls, bookings, orders, payments, transfers, deletion, permission grants, and account/security changes.
3. **Pause** — the executor does not execute the commit action. It creates a pending proposal and suspends the agent loop.
4. **Show exact details** — the app displays the action category, destination/recipient, exact text or selected items, amount/currency, and irreversible consequences when those facts are actually observable. Unknown fields must be shown as unknown, never inferred.
5. **Approve or cancel** — the user approves only after reviewing the details. Cancel clears the proposal and stops the task.
6. **Revalidate** — before any approved operation, the client rechecks the foreground package, screen/window identity, target identity, and action payload. If any relevant field changed or cannot be verified, discard approval and require a new review.
7. **One-shot execution** — an approval is bound to one immutable proposal fingerprint, expires quickly, and can be consumed once. It must not authorize the next arbitrary tap or another action.
8. **Report outcome** — distinguish action attempted, app-confirmed success, and unknown result. Do not claim completion merely because a tap was dispatched.

## Mandatory invariants

- The agent cannot approve its own proposal.
- User intent to achieve an outcome (for example, “send this”) is not the same as reviewing and approving the final recipient and content.
- No blanket “allow all future actions” switch for consequential actions.
- Screen changes, target changes, payload edits, app changes, task cancellation, service suspension, or expiry invalidate the proposal.
- Approval does not override Android permissions, biometric/PIN challenges, secure windows, app policy, or protected sensitive-app suspension.
- Credentials, passwords, OTPs, payment credentials, and authentication challenges are never read, summarized, sent to a model, or included in proposal fingerprints.
- If the app cannot confidently expose the exact consequence (for example, a custom-drawn or unlabeled payment control), stop and ask the user to complete that step manually.

## Implementation sequence

### Phase A — action contract
Replace implicit approval-by-generic-tap with a typed proposal model. Keep normal Tap, TypeText, Swipe, Scroll, OpenApp, and OpenUrl as non-commit actions only when policy permits. A consequential proposal must carry structured, user-displayable details and a stable fingerprint.

### Phase B — executor boundary
Route every action through one executor gate. No direct service call, retry path, duplicate-action path, recovery path, or overlay command may bypass classification and validation.

### Phase C — UI and lifecycle
Expose a StateFlow for the pending proposal. Render a confirmation sheet in Omni's Compose UI with explicit Approve and Cancel controls. On process recreation, service disconnect, foreground-app change, task reset, or timeout, invalidate the proposal rather than restoring an approval token.

### Phase D — verification
Add unit tests for policy classification, canonical proposal serialization, fingerprint equality, expiry, one-shot consumption, and invalidation. Add instrumentation tests for stale node IDs, coordinate taps, screen changes, app changes, cancellation, repeated approvals, and unlabeled controls. Test with real devices and target apps before enabling the flow.

## Platform and distribution constraints

- Google Play policy says general automation apps using AccessibilityService must not autonomously initiate, plan, and execute actions. A confirmation dialog does not automatically make a general-purpose autonomous workflow Play-policy compliant. Treat Play distribution as a separate policy review; do not misdeclare the service as an accessibility tool.
- Android 14 (API 34) introduced accessibility data sensitivity for views that app developers mark as sensitive. Android 16 (API 36) extends the protection to injected gestures targeting those views for services not declared as accessibility tools. This protects apps that opt in; Omni cannot use it to guarantee that every third-party app marks its sensitive views.
- Apps may use secure windows, custom controls, or inaccessible UI trees. Missing details must cause a manual handoff, not a guess.
- Accessibility screenshots and node text are sensitive data. Minimize collection and transmission, avoid raw content in logs, disclose cloud/provider handling, and honor user revocation.

## Research references

- Android AccessibilityService API: https://developer.android.com/reference/android/accessibilityservice/AccessibilityService
- Google Play AccessibilityService policy: https://support.google.com/googleplay/android-developer/answer/10964491
- Android tapjacking and accessibility data sensitivity: https://developer.android.com/privacy-and-security/risks/tapjacking
- OWASP MASTG-BEST-0075: https://mas.owasp.org/MASTG/best-practices/MASTG-BEST-0075/
- OWASP MASVS platform interaction: https://mas.owasp.org/MASVS/09-MASVS-PLATFORM/

## Status

Design only. This document does not claim the typed approval workflow exists. Current PRs #4–#6 provide prompt guardrails, a heuristic label guard, and safe-stop behavior; the payload-bound approval UI and executor protocol remain unimplemented and unverified.
