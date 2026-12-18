# Asynchronous annotated screenshot capture

## Confirmed issue
The agent loop called `captureAnnotatedScreen()` on the main thread. The implementation then called `takeScreenshot(..., mainExecutor, ...)` and synchronously waited on a `CountDownLatch`. Because the callback was queued on the same main executor, the waiting caller prevented the callback from running until the timeout. This could make annotated screenshots consistently return null and force the text-only fallback, while also freezing the UI for the wait interval.

## Change
- Make annotated screenshot capture suspend instead of blocking.
- Read the Accessibility tree on the main dispatcher.
- Initiate the Android screenshot request on the main dispatcher, but deliver its callback on a dedicated worker executor.
- Copy the hardware-backed bitmap to a mutable software bitmap before closing the hardware buffer.
- Resume the coroutine with the screenshot result; cancellation does not block the main thread.
- Keep screenshot processing and encoding outside the synchronous UI wait path.

## Validation required
- Run `./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug`.
- Test Android 10/11+ text-only fallback and Android 11+ annotated screenshot capture.
- Confirm screenshots arrive without a multi-second UI freeze and callback resources are released.
- Test cancellation and service shutdown during an in-flight screenshot.
