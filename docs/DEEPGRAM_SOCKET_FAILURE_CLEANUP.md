# Stop microphone capture immediately on socket failure

## Audit finding
DeepgramClient.onFailure() and unexpected onClosed() set isRecording=false but did not immediately cancel the recording job or release AudioRecord. The service-level error callback ran asynchronously, leaving a window where microphone capture and command buffers remained active after the socket had failed. onFailure() also forwarded errors during intentional shutdown.

## Change
- Centralize socket-failure cleanup.
- Cancel the recording job, release AudioRecord, clear pending audio and command buffers, and cancel pending command finalization.
- Ignore onFailure/onClosed callbacks during intentional shutdown.
- Reuse the same cleanup for synchronous WebSocket setup exceptions.

## Validation required
- Run Android lint, unit tests and community APK builds.
- Simulate unexpected onFailure/onClosed and verify microphone release occurs before retry.
- Stop intentionally and verify no spurious retry callback is emitted.
