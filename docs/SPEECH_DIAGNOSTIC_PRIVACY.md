# Speech diagnostic privacy

## Confirmed issue
The voice pipeline wrote raw transcripts to Logcat from Deepgram, Whisper, Android SpeechRecognizer and SpeechCorrector. It also included partial transcripts and complete commands in notification text. WebSocket payload snippets and Whisper error response bodies could contain provider response content.

## Change
- Replace raw transcript logs with character counts, language, mode and candidate counts.
- Remove speech text from wake-word and command diagnostic messages.
- Remove raw WebSocket message snippets and provider error bodies from logs.
- Remove transcript text from foreground-service notification content; notifications now use generic listening/processing states.
- Stop logging the installed-app inventory report itself; retain only its length metric.

## Retained diagnostics
Audio byte counts, connection state, mode, error class/message, language, timing and character counts remain available to diagnose failures without storing speech content.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Exercise Deepgram, Whisper and built-in SpeechRecognizer flows and inspect Logcat for transcript leakage.
- Inspect lock-screen notifications during partial and final transcription.
