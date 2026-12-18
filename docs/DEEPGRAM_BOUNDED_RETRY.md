# Bounded Deepgram retry and fatal-error handling

## Audit findings
- Wake-word WebSocket failures retried every two seconds forever, potentially creating unbounded backend session requests.
- Session-token failures (including HTTP 401/403) were not distinguished from transient network failures.
- Microphone permission, buffer-size and source-initialization failures could trigger the same retry loop even though retrying could not fix them.
- There was no signal to reset retry backoff after a successful WebSocket connection.

## Change
- Add a tested exponential backoff policy: 1s, 2s, 4s, 8s and 16s, then stop.
- Treat microphone permission/source failures as fatal until the user/device state changes.
- Treat authentication failures as fatal and show an actionable notification.
- Retry transient provider/network failures only while wake-word listening is still enabled.
- Invalidate the failed request before scheduling retries, so stop/disable/new-start operations cancel delayed retries.
- Reset retry attempts only after the WebSocket successfully opens.

## Validation required
- Run Android lint, unit tests and community debug/release APK assembly.
- Simulate HTTP 401/403, HTTP 503, WebSocket close, duplicate error callbacks, microphone permission denial and source failure.
- Verify retries stop after five attempts and no delayed retry starts after wake-word disable or service shutdown.
