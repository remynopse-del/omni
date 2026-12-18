# AudioRecord read-error and fallback recovery

## Confirmed issues
- AudioRecorder treated every non-positive AudioRecord.read() result as an empty read and immediately continued. Negative platform errors could create a tight CPU loop that never advanced its recording timeout.
- DeepgramClient silently skipped negative/zero reads. A dead AudioRecord could spin indefinitely.
- DeepgramClient's fallback helper returned the last source index even when opening that source failed. The caller could mistake failure for a successful fallback and continue with a null recorder.
- A final silent source could continue streaming silence indefinitely after all fallback sources had been exhausted.

## Changes
- Classify AudioRecord.read() results as data, retry, or error.
- Delay briefly for zero-byte reads and stop/recover after a bounded number of consecutive empty reads.
- Stop command recording on negative read errors and release the recorder through a synchronized, idempotent cleanup helper.
- Make Deepgram fallback return a nullable source index: null means no source was successfully opened.
- On read errors, try the next configured source; stop and report a clear error if all sources fail.
- Stop wake-word capture if the final available source remains silent beyond the existing fallback window.
- Add unit tests for positive, zero and negative read result classification.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test normal microphone capture, simulated ERROR_DEAD_OBJECT/ERROR_INVALID_OPERATION, and failure of every fallback source.
- Verify no busy loop, duplicate release or unbounded silent stream occurs.
- Test Samsung One UI microphone behavior and emulator audio capture.
