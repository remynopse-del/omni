# Reacquire AccessibilityService after reconnect

## Confirmed issue
AgentController captured OmniAccessibilityService.instance once before the action loop. If Android or the user disabled Accessibility, the old service instance could be destroyed. Re-enabling creates a new service instance, but the controller retained the old object and would attempt screenshot/action calls through it after the suspension flag cleared.

## Change
- Keep the initial availability check, but reacquire the service instance at the start of every agent step after any suspension.
- Discard screenshot observations and LLM responses if the service was suspended or replaced while the request was in flight.
- Check service identity again on the main dispatcher immediately before action execution.
- Wait up to two minutes for a service reconnect; if it does not happen, fail with a clear instruction instead of leaving the task suspended forever.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Disable and re-enable Accessibility during a harmless task; verify the new service instance is used.
- Disable without re-enabling and verify the task exits after the bounded wait.
- Re-enable while Settings is foregrounded and verify the task remains paused until a safe app transition.
