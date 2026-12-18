# Safe-stop integration

## Scope

This branch is stacked on `project-unrestricted-ai/android-action-label-guard` (PR #5), which itself is stacked on the backend prompt guardrails (PR #4). It integrates the safe-stop behavior into that branch lineage so the consequential-tap guard is not paired with older automatic navigation behavior.

## Behavior

- If the screen remains unchanged for three observations, the agent fails safely and asks the user to inspect the phone.
- If the same action has already been attempted twice in the current task, the agent stops before a third attempt.
- Neither condition triggers BACK, HOME, or another substitute device action.
- A new user command is required to resume. This avoids silently changing app context or dismissing an in-progress form.

## Implementation

The decision thresholds live in the pure Kotlin `AgentStopPolicy` helper. `AgentController` applies the policy and reports a clear terminal error. Unit tests cover the threshold boundaries.

## Remaining limitations

- The label-based consequential-action guard in PR #5 is heuristic. Unlabelled icons, custom views, unsupported translations and non-Tap action paths may not be recognized.
- This does not implement the pending-action approval card, target/payload fingerprint, one-shot approval token, or revalidation before commit.
- A safe stop is not a replacement for sensitive-app restrictions, user disclosure, consent, or Android platform protections.
- The Android build, unit tests, lint, instrumentation tests and physical-device behavior have not been run in this environment.

## Manual QA

1. Start a task that produces no screen change. Confirm it stops after three unchanged observations.
2. Confirm no BACK or HOME action is emitted on that path.
3. Cause the agent to request the same action repeatedly. Confirm it stops before the third identical attempt.
4. Confirm the terminal error remains visible and a fresh user command can start another task.
5. Confirm the sensitive-app suspension and consequential-label guard still block their existing cases.
