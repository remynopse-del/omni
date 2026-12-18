# Deepgram configuration-aware startup deduplication

## Audit finding
The wake-word startup deduplication guard checked only the pending/active mode. If the user changed the wake word or speech language while a session was connecting or already active, the guard could return early and keep the old session configuration.

## Change
- Compare the pending configuration with the current wake-word configuration before treating a pending request as a duplicate.
- Compare the active configuration before treating an existing connection as reusable.
- Allow a new request to invalidate and replace a session when language or wake-word settings change.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Change wake-word phrase and language while a session is connecting; verify the old request is invalidated and the new configuration is applied.
- Change settings while connected and verify the active session is replaced once.
