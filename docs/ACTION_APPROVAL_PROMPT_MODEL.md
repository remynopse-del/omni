# Action Approval Prompt Model

This change adds an ephemeral presentation model for a future Android approval dialog.

## What it provides
- A ticket identifier and elapsed-realtime expiry for UI lifecycle handling.
- The app package and a human-readable action title and target.
- An exact consequence description. Typed text and URLs are shown in full so the user can review the actual payload rather than a vague summary.
- Fail-closed construction for tap prompts when the target has no visible label.

## Privacy
The prompt can contain message text, URLs, or other sensitive content. Keep it in memory only. Do not log it, persist it, include it in analytics, or send it to the backend. The Compose UI should display it locally and clear it on approval, cancellation, expiry, app/window change, service suspension, or task reset.

## Security boundary
Creating or displaying this model does not approve or authorize an action. This PR does not change action execution and does not weaken the existing label guard. The future integration must still re-acquire the current accessibility tree at the execution boundary, rebuild the typed descriptor, consume the one-shot ticket, and execute only if the exact action and screen still match. Sensitive-app protection remains a hard stop.

## Tests
Unit tests cover exact tap target display, full typed-text payload, exact URL destination, missing tap target rejection, and missing ticket rejection. Tests have been added but not executed in this environment.