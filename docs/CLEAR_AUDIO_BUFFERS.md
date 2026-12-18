# Clear in-memory audio buffers after use

## Audit finding
AudioRecorder returned a copy of the recorded PCM bytes but retained the original ByteArrayOutputStream contents until the recorder object was collected. DeepgramClient.stop() released the microphone and cleared pending handshake audio but retained command audio and transcript buffers.

## Change
- Snapshot and reset AudioRecorder's internal buffer when delivering a completed recording.
- Snapshot and reset the AudioRecorder buffer when stop() returns.
- Clear Deepgram command audio, transcript and finalization counters on stop.
- Keep the caller-owned ByteArray intact for transcription while removing the internal duplicate.

## Validation required
- Run Android lint and unit tests.
- Verify transcription still receives the complete byte array after the internal buffer is reset.
- Verify stop/teardown clears both wake and command audio buffers.
