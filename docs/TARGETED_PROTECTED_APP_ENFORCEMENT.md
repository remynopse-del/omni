# Targeted protected-app enforcement

## Audit finding
SensitiveAppGuard's launcher-wide scan disabled the AccessibilityService whenever any protected banking app icon appeared anywhere in the launcher tree. On devices where a user keeps a banking icon on the home screen, this could disable Omni continuously and prevent safe automation in unrelated apps.

## Change
- Remove launcher-wide icon scanning from service connection and foreground transitions.
- Keep package-level suspension when a protected app actually becomes foreground.
- Block agent Tap actions whose resolved label matches a protected financial app.
- Block explicit OpenApp actions for protected packages or app names.
- Preserve manual opening of protected apps; once foreground, the service suspends itself.

## Security behavior
An unlabeled icon may still launch a protected app if its label cannot be resolved, but the package-level foreground guard suspends automation immediately on transition. The agent cannot continue operating inside the protected app.

## Validation required
- Run Android lint, unit tests and APK builds.
- Verify a launcher containing bank icons no longer disables the service.
- Verify agent taps/OpenApp cannot intentionally launch labeled/known protected apps.
- Verify manually opening a protected app self-disables the service; after leaving the protected app, manually re-enable Accessibility and confirm it reconnects on the safe screen.
