# Sensitive-app guard on Accessibility reconnect

## Audit finding
The reconnect recovery path unconditionally cleared the suspended flag in onServiceConnected(). If the user re-enabled Omni while a protected banking/payment app was still foregrounded, no new window transition was guaranteed to arrive before the agent resumed. This could create a gap in the protected-app guard.

The protection latch also remained true after a later safe-app transition, which could suppress a subsequent disable attempt if the service stayed connected.

## Change
- Inspect rootInActiveWindow during onServiceConnected().
- Keep the agent suspended when the foreground package is unknown or Android System UI is active.
- Reapply the sensitive-package and launcher-target checks before clearing suspension.
- Clear bankingProtectionActive only after a known safe foreground transition.
- Suspend while System UI is foregrounded, then resume after a safe application transition.

## Safety behavior
The service resumes only after it can identify a safe foreground app. If the active window cannot be inspected, it fails closed and waits for the next Accessibility event.

## Validation required
- Run Android lint and unit tests.
- Test manually re-enabling Accessibility while a known protected app remains foregrounded.
- Test reconnect with a launcher showing a protected app icon.
- Verify safe-app transition resumes the task and a subsequent protected-app transition disables the service again.
- Test lock screen, notification shade and System UI transitions on Samsung One UI and AOSP.
