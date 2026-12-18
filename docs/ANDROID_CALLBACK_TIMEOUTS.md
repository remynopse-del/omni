# Android callback timeout bounds

## Audit finding
The non-blocking screenshot and gesture refactors removed CountDownLatch waits, but the new coroutine continuations had no deadline. If Android never delivered a callback (for example during service teardown or a platform error), the agent coroutine could remain suspended indefinitely.

## Change
- Bound gesture completion callbacks to 5 seconds.
- Bound screenshot callbacks to 3 seconds.
- Return a normal failure/null result on timeout so the caller can use safe-stop or text-only fallback behavior.
- Late screenshot callbacks check continuation activity and recycle the returned bitmap instead of leaking it.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test gesture cancellation and Accessibility service shutdown while a callback is pending.
- Test screenshot failure and service teardown during capture.
- Verify a timed-out gesture is not automatically replayed without a fresh screen observation.
