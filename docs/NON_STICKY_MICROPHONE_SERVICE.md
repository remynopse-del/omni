# Non-sticky microphone foreground service startup

## Audit finding
OmniListenerService returned START_STICKY and called startForeground()/acquired a wake lock in onCreate(). If Android killed the process and restarted the sticky service with a null Intent while the app was backgrounded, the service could attempt to recreate a microphone foreground service without a user-visible foreground start. Android 12+ restricts background FGS starts, and Android 14+ enforces while-in-use microphone permission checks.

## Change
- Move startForeground() and wake-lock acquisition from onCreate() to onStartCommand(), after an explicit non-null start action and RECORD_AUDIO permission check.
- Catch foreground-service startup exceptions and stop cleanly.
- Return START_NOT_STICKY and reject null-intent system restarts.
- Handle ACTION_STOP before microphone permission/foreground startup.
- Stop the service after command capture when wake-word mode is disabled or unavailable.
- Include the selected speech provider in wake-word service synchronization and avoid starting the microphone FGS unless Deepgram is selected.
- Catch settings/startup failures and shut down instead of leaving an idle foreground service and wake lock running.

## Trade-off
If Android kills the process, the microphone service will not silently restart in the background. MainActivity restarts it when the user returns to the foreground; the boot notification remains the user-driven recovery path.

## Validation required
- Run Android lint, unit tests and debug/release APK builds.
- Test Android 12–15+ process death, null-intent restart, permission revocation, background launch rejection and notification-driven recovery.
