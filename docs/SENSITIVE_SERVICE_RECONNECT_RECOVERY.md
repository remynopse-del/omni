# Sensitive-app service reconnect recovery

## Problem
The Accessibility service sets the global suspension flag when it detects a protected app, then disables itself. The agent loop can be waiting for that flag to become false. If the user later re-enables Omni in Android Accessibility settings, Android reconnects the service, but a stale true flag can leave the task waiting indefinitely.

## Change
On `onServiceConnected()`, reset `suspended.value` to false. This callback occurs when Android has connected/reconnected the service, including after the user explicitly re-enables it.

This only restores the agent's lifecycle state after the user has re-enabled the service. It does not inspect or automate the protected app, and it does not weaken the sensitive-app guard.

## Validation still required
- Run `./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug`.
- On an emulator/device, start a harmless task, foreground a configured protected test app, confirm Omni disables itself, then manually re-enable Omni in Accessibility settings.
- Confirm the waiting task resumes only after reconnection and no action is replayed without a fresh screen observation.
- Verify cancellation while the service is disabled.
