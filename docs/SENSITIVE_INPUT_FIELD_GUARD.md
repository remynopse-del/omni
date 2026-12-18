# Block automated typing into sensitive input fields

## Audit finding
The Tap guard blocked obvious consequential buttons, and SensitiveAppGuard suspended automation in protected apps, but TypeText could still enter passwords, PINs, one-time codes, card security data and similar secrets in ordinary apps or browser login forms.

## Change
- Add a pure sensitive-input label policy with unit tests.
- Inspect AccessibilityNodeInfo.isPassword plus hint, content description, resource ID and parent labels.
- Check the target before focusing and recheck the freshly reacquired node immediately before ACTION_SET_TEXT.
- Apply the same check to coordinate-focused input fields.
- Return a generic manual-completion message; never echo the field label or typed payload.

## Limitations
Accessibility metadata is not universal. Custom controls with missing/incorrect labels may not be detected; protected-app suspension and the existing action guard remain defense in depth. Sensitive fields should be completed manually.

## Validation required
- Run Android lint, unit tests and community APK builds.
- Test password, PIN, OTP, CVV, card-number and ordinary text fields across WebView, Compose and native Android apps.
