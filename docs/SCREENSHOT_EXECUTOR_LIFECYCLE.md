# Screenshot callback executor lifecycle

## Audit finding
A service-owned single-thread executor was shut down in onDestroy(). An Android screenshot request can still be completing when the Accessibility service is destroyed; if the platform dispatches its callback after shutdown, the executor can reject the callback and leave the coroutine waiting until timeout.

## Change
Use a lightweight daemon-thread executor for each screenshot callback instead of a service-owned executor. The callback worker ends when the callback completes, and it remains available even if the service is destroyed before Android dispatches the callback. No persistent executor thread is retained.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test service destruction immediately after a screenshot request and verify callback cleanup or timeout without rejected-executor errors.
