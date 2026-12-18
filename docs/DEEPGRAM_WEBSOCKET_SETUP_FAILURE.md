# Deepgram WebSocket setup failure cleanup

## Audit finding
DeepgramClient.start() created an OkHttp Request and WebSocket without a try/catch. A malformed provider URL, invalid header or synchronous OkHttp setup failure could throw after microphone capture had already started. That left the recording coroutine and AudioRecord alive without a socket or retry callback.

## Change
- Catch synchronous Request/WebSocket construction failures.
- Stop recording, cancel the audio job, release AudioRecord and clear buffered pre-handshake audio.
- Report a generic speech connection failure so the bounded retry policy can recover without exposing the URL or exception message.

## Validation required
- Run Android lint, unit tests and community debug/release builds.
- Test malformed WebSocket URL, invalid access token/header setup and synchronous OkHttp construction failure.
- Verify no microphone remains active and a bounded retry is scheduled.
