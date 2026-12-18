# Typed approval descriptors

This change adds a deterministic descriptor builder between typed `AgentAction` values and `ActionApprovalGate`.

## Binding rules

- Every action variant has an explicit type tag.
- All execution-relevant fields are included, including complete text and URL values (not truncated previews).
- Tap descriptors include node ID, coordinates, foreground package, and the observed target label.
- Screen descriptors include foreground package and the complete screen description supplied by the caller.
- Fields are length-prefixed, so embedded delimiters cannot make two different values serialize identically.
- Missing package or screen description is rejected rather than issuing a weak ticket.

The descriptor builder does not execute actions, infer recipients, or decide whether an action is consequential. The caller remains responsible for acquiring trustworthy target and screen information immediately before presenting the approval request and again at execution time.

## Integration still required

The descriptor builder is not yet connected to `AgentController`, Compose, or `OmniAccessibilityService`. It must not be described as an active approval workflow. The next integration step is a pending-approval state with a cancellable coroutine handoff and a final service-side revalidation immediately before execution.

## Privacy

The canonical descriptor contains exact text/URLs in memory to allow equality checks. Callers must not log or persist it. The approval gate stores only a SHA-256 fingerprint. Screen descriptions can contain personal content, so they should remain transient and must not be sent to analytics or backend logs.
