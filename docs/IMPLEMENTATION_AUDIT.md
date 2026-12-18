# Implementation audit — first source-level pass

Date: 2026-12-18

Scope: read-only inspection of the current fork's Android agent loop, AccessibilityService, sensitive-app guard, community build and backend entitlement flow.

## Confirmed architecture

- Android client is Kotlin and uses an AccessibilityService.
- Backend is Phoenix/Elixir with PostgreSQL.
- Community flavor is a distinct package ID and omits store billing and Google sign-in.
- Community authentication is deliberately disabled unless backend `COMMUNITY_MODE=true`.
- When enabled, community sign-in creates a local account and the billing layer returns an active `community` entitlement. The backend entitlement plug therefore permits the community-mode LLM routes. No subscription bypass is needed or recommended.

## Bug fixed in this branch

The Android agent loop waits on `OmniAccessibilityService.suspended.first { !it }` when a sensitive app is detected. The service then calls `disableSelf()`. Before this change, `onServiceConnected()` reset `bankingProtectionActive` but did not reset `suspended`. If the user later re-enabled Omni, the agent loop could remain suspended because the state flag was stale.

Change:
- Reset `suspended.value = false` when the user re-enables the AccessibilityService and Android reconnects it.
- This does not automate, inspect or bypass the protected app. It only releases the waiting agent after the service has been explicitly re-enabled.

Commit: `de4a9aca9f73e236aa1d1376a5b61d97ece489a0`

## Risks found for the next code cycle

1. The agent loop can execute taps and text entry without a separate per-action confirmation UI. A text action can be used to enter or send content in arbitrary apps. Add an explicit confirmation boundary for consequential actions before enabling broad autonomous use.
2. Sensitive-app detection is based on a maintained package-name list and keyword/launcher-label heuristics. It is not a complete security boundary. Add user-configurable protected packages and default-deny behavior for unknown high-risk contexts; do not claim complete banking protection.
3. The AccessibilityService builds screen descriptions from visible node text and captures annotated screenshots. These can include private information. Redaction must happen on-device before data leaves the phone, and screenshot retention must remain off by default.
4. The agent's self-recovery path can press Back/Home after repeated unchanged screens. Recovery should be disabled while a confirmation dialog is pending and should never cross app boundaries without a fresh observation.
5. Provider fallback must never silently incur paid usage. Each provider needs an explicit user-selected spend ceiling and per-task budget.
6. The community backend's `COMMUNITY_MODE` setting must only be enabled on a private/self-hosted deployment with authentication, HTTPS, rate limits and resource quotas. It should not be enabled on a public unauthenticated service.

## Required validation

The GitHub source edit is committed, but it has not been compiled or run on a device in this environment.

1. Run `./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug` in `omni-mobile`.
2. Test the lifecycle on an emulator: start a harmless test task, foreground a configured test-sensitive package, verify Omni disables itself, manually re-enable Omni in Android Accessibility settings, and verify the waiting task exits its suspended state without repeating an action.
3. Confirm no screenshot or accessibility context is sent while suspended.
4. Verify task cancellation while waiting for the service to reconnect.
5. Record Android version, emulator/device, commit SHA and sanitized logs.

## Explicit non-goals

- No bypass of Android permission prompts, FLAG_SECURE, authentication challenges or app-level security protections.
- No automatic password, one-time-code, banking, payment or financial transaction handling.
- No credentials, API keys, private screenshots or real user data in source control or test artifacts.
