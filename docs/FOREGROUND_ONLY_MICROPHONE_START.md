# Foreground-only microphone service startup

## Audit finding
MainActivity.startWakeWordIfReady() is called from onCreate(), onResume() and the Compose service-state collector. It performs suspending DataStore reads and then starts a microphone foreground service. The Activity can move to the background while those reads are in progress, so the continuation could call startForegroundService() after the app is no longer eligible for a background microphone-service launch.

Android 12+ restricts background foreground-service starts, and Android 14+ adds microphone-specific while-in-use restrictions.

## Change
- Require the Activity lifecycle to be RESUMED before beginning the startup check.
- Recheck RESUMED after DataStore reads and immediately before starting the service or launching the microphone permission request.
- Let onResume() retry startup when the app returns to the foreground.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Trigger repeated Compose state emissions while the Activity is backgrounded; verify no microphone service start is attempted.
- Open the app and verify wake-word service starts after onResume and permission checks.
- Test multi-window and notification-tap launch flows on Android 12–15+.
