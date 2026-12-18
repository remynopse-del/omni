# Speech exception diagnostic redaction

## Audit finding
Some speech-provider exception logs included exception messages or full exception stack traces. Parser exceptions can embed a snippet of malformed JSON, and transport exceptions can include request/session details.

## Change
- Log exception classes instead of exception messages for Deepgram transport/audio failures.
- Do not attach parser exceptions to WebSocket parse warnings, because their messages may echo payload fragments.
- Keep the failure category and source name for troubleshooting.

## Validation required
- Run Android lint and unit tests.
- Exercise malformed WebSocket messages and transport failures; verify Logcat does not contain message fragments, response bodies or session URLs.
