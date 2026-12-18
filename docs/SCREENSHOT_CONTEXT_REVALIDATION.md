# Screenshot context revalidation

## Problem
Screenshot capture is asynchronous. While Android captures a frame, the foreground app or its Accessibility tree can change. Returning the frame with the earlier element coordinates can misalign numbered marks with controls, and a protected-app transition during capture could race with the initial suspension check.

## Change
- Snapshot the foreground package before reading the Accessibility tree.
- After screenshot capture, reject the result if the service became suspended or the foreground package changed.
- Re-read the Accessibility tree and compare it with the pre-capture tree before drawing marks.
- Recycle the bitmap whenever the capture is discarded.
- Apply the foreground/suspension check to the unannotated base64 screenshot API as well.

## Behavior
A mismatched frame now falls back to the text-only screen description instead of sending stale coordinates or a screenshot from a different foreground context. This is a conservative fail-closed behavior; fast-changing screens may occasionally use text-only perception for one step.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test navigation and rapid screen transitions while screenshot capture is in flight.
- Verify a protected-app transition during capture causes the bitmap to be discarded.
- Measure the impact of comparing Accessibility snapshots on large trees.
