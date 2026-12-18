# Ignore stale Deepgram callbacks

## Confirmed race
Deepgram WebSocket callbacks can arrive after the client has been stopped or replaced. The old callbacks could still:
- Trigger a wake-word action after command listening began.
- Reset the agent from a stale stop-word callback.
- Update transcription or speech levels for a newer session.
- Read audio from the replacement client.
- Stop the replacement client or restart a session after the user disabled listening.

## Change
- Capture the request generation in every Deepgram callback.
- Ignore callbacks whose request ID no longer matches the current generation.
- Require matching mode and active listening state for wake-word, stop-word, transcription, command-complete, no-command and audio-level callbacks.
- Recheck request generation and command state after Whisper refinement before handling a transcript.
- Ignore stale error callbacks before they stop or restart any client.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Simulate a late callback after stop/restart and verify it cannot alter the current session.
- Switch wake-word/command modes while callbacks are pending.
- Disable listening while a provider error/retry is pending and verify no new session starts.
