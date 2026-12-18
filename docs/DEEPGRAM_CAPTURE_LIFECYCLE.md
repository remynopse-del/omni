# Deepgram and command recorder lifecycle hardening

## Audit findings
- DeepgramClient started its WebSocket even when AudioRecord initialization failed.
- The Deepgram read loop referenced a consecutive-empty-read counter that was not declared in the loop scope.
- AudioRecord.read() can throw while stop/release races with a blocking read; those exceptions were not caught.
- AudioRecord.startRecording() could throw IllegalStateException, not only SecurityException.
- Deepgram stop and fallback could race, allowing a fallback source to be opened after stop.
- A failed recording loop did not always release its AudioRecord.

## Changes
- Make startAudioCapture return success/failure and skip the WebSocket when microphone capture cannot start.
- Validate positive buffer size and RECORDSTATE_RECORDING after start.
- Add the missing bounded empty-read counter.
- Catch read/start exceptions and route them through fallback/error handling.
- Serialize stop and fallback operations and make recorder release idempotent.
- Recheck isRecording during fallback and reject sources that fail to enter recording state.
- Release the recorder whenever the capture loop exits.
- Remove provider transport reason text from WebSocket failure logs/callbacks.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test unavailable microphone, invalid buffer size, startRecording exceptions, read exceptions, stop during blocked read, and fallback source exhaustion.
- Verify a failed microphone start does not open a WebSocket.
- Test Deepgram reconnect and repeated start/stop on Samsung devices.
