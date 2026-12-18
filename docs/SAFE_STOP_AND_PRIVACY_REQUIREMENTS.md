# Safe-stop and privacy requirements

## Change in this branch

The agent previously issued BACK after three unchanged observations and HOME after five. Those are real device actions and can unexpectedly leave an app, discard a form, or interrupt the user's current workflow.

The agent now stops after three unchanged observations and asks the user to review the phone. It does not automatically navigate away.

## Why this matters

- Android Accessibility services can inspect screen content and interact with apps; that is a powerful capability and must be narrowly scoped and transparent.
- Android's security guidance recommends HTTPS for sensitive network traffic and minimizing data transmitted or stored.
- Android platform privacy guidance warns against logging personal information and recommends data minimization and user-visible consent.
- Google Play's Accessibility API policy places strict limits on autonomous planning/execution uses and requires clear disclosure and consent for applicable non-accessibility tools. This project should not assume Play Store distribution eligibility.

## Follow-up work

1. Add a foreground disclosure screen before first use, separately explaining screen text, screenshots, actions, cloud transmission, providers and retention.
2. Require affirmative consent and allow consent revocation at any time.
3. Add an explicit per-task preview/approval gate for any action that sends, deletes, purchases, publishes, changes settings or submits a form.
4. Add on-device redaction for obvious email addresses, phone numbers, payment-like strings and secrets before any cloud request. Redaction must be tested and must not be described as perfect.
5. Add a "screen data sharing" toggle defaulting off until the user opts in; text-only operation should remain possible where supported.
6. Avoid raw screen content in logs; log event codes and counts only.
7. Add task-level cancellation, maximum duration and maximum action count.
8. Never bypass Android permissions, secure-window restrictions, authentication challenges or app-level security.

## Validation

- Source change is limited to the unchanged-screen recovery branch.
- Android lint, unit tests and APK assembly have not been run in this environment.
- Manual QA must verify that after three unchanged observations the agent stops, performs no Back/Home action, reports a clear reason and accepts a new user command.
