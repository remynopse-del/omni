# Try alternate microphone sources when start fails

## Audit finding
Both AudioRecorder and DeepgramClient selected the first AudioRecord whose state was initialized, then called startRecording() only after leaving the source-selection loop. Some Android/OEM combinations can initialize a source but reject startRecording(). In that case the code returned failure without trying the next supported source.

## Change
- Attempt startRecording() inside the source-selection loop.
- Accept a source only when recordingState is RECORDSTATE_RECORDING.
- Release failed sources safely and continue to the next configured source.
- Stop immediately if microphone permission was revoked.
- Preserve source-index tracking so later runtime fallback starts after the active source.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test MIC and UNPROCESSED source start failures independently.
- Verify the next source is selected and capture begins on Samsung One UI and AOSP devices.
