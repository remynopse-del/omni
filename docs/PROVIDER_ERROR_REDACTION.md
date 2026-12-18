# Provider error diagnostic redaction

## Audit finding
Speech provider failures could include response-body snippets, raw WebSocket error messages, full session URLs or exception messages in logs and notifications. Provider error payloads are not guaranteed to be free of request/session details.

## Change
- Report Deepgram error codes only; do not forward arbitrary message/description fields or raw WebSocket payload fragments.
- Remove Whisper exception messages from logs; retain the exception class.
- Do not include Deepgram token endpoint response bodies in thrown errors.
- Remove the full Deepgram session URL from diagnostics.
- Use generic speech-service failure notification text and generic stream/session logs.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Exercise provider HTTP and WebSocket failures and inspect Logcat/notifications for response-body or session URL leakage.
