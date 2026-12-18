# Foreground transition required after Accessibility re-enable

## Audit finding
When a user re-enables the Accessibility service from Android Settings, onServiceConnected() can observe the Settings app as the foreground package. Clearing suspension immediately would resume the previous agent task on the Settings screen, potentially causing the agent to interact with system settings rather than its original target app.

## Change
- Keep the agent suspended when Settings or Android System UI is foregrounded during reconnect.
- Remember the package that was active at reconnect.
- Require a transition to a different foreground app before clearing the reconnect suspension.
- Re-run sensitive-app and launcher checks on that new foreground package before resuming.

## Validation required
- Run Android lint and unit tests.
- Re-enable Omni from Android Settings while a task is suspended; verify no actions occur in Settings.
- Return to a safe target app and verify the agent resumes.
- Return to a protected app and verify the service disables itself.
