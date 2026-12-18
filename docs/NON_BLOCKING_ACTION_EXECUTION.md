# Non-blocking Android action execution

## Confirmed issues
The Accessibility action loop invokes service actions on the main dispatcher. The prior implementation synchronously waited on `CountDownLatch` for `dispatchGesture` callbacks, which can be delivered on the service's main thread. It also used `Thread.sleep` for input focus and explicit wait actions. Those patterns can freeze the UI, time out gesture callbacks, and make valid swipes or fallback taps appear to fail.

The screenshot path had the same blocking pattern and is repaired in the preceding change.

## Changes
- Make the action entry point and gesture-dependent helpers suspending.
- Await tap and swipe callbacks with `suspendCancellableCoroutine`; dispatch remains on the main dispatcher and the coroutine yields while Android completes the gesture.
- Replace blocking input-focus sleeps with coroutine `delay`.
- Reacquire the input node after focus changes and validate that it is still enabled/editable before setting text.
- Replace the blocking wait action with coroutine delay and reject durations outside 0–10,000 ms.
- Reject unknown swipe directions instead of silently treating them as an upward swipe.
- Release AccessibilityNodeInfo objects without double-recycling the root node.
- Reuse the asynchronous screenshot callback path for both annotated and base64 screenshot APIs.

## Safety and behavior
This does not bypass the consequential-action label guard or the sensitive-app suspension check. A gesture that Android rejects or cancels reports failure; it is not silently treated as successful.

## Validation still required
- Run `./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug`.
- Verify tap, fallback-coordinate tap, all four swipe directions, scroll fallback, text entry, cancellation and wait limits on Android 10+.
- Confirm no main-thread stalls or duplicate gesture retries.
- Test with Samsung One UI and a current Android emulator; the service uses platform Accessibility APIs and OEM behavior can differ.
