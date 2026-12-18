# Remove unused Deepgram command-session pre-provisioning

## Audit finding
Every wake-word startup fetched an additional Deepgram command-session token in preProvisionCommandSession(). The current command capture path uses AudioRecorder plus Whisper, not a Deepgram COMMAND-mode client. The pre-provisioned session was therefore never consumed and generated unnecessary backend requests.

The error-retry path also returned to built-in recognition for command mode before reaching the COMMAND retry branch, confirming that the pre-provisioned session was unreachable in the current flow.

## Change
- Remove the unused pre-provisioned session field, job, method and startup call.
- Always provision a session for the mode actually being started.
- Retry only the active wake-word session after a wake-word connection failure.
- Retain command-mode support in DeepgramClient for a future explicit implementation, but do not fetch unused command credentials.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Verify wake-word startup makes one session-token request rather than two.
- Verify command capture continues to use the existing local AudioRecorder/Whisper path.
