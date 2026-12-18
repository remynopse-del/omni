# Redact sensitive screen content before model requests

## Audit finding
The TypeText guard prevented the agent from entering many credential fields, but the screen-perception path still sent AccessibilityNodeInfo text and raw screenshot pixels to the model. Password/OTP/card values already present on screen could therefore be exposed to the model provider even though the agent could not type into those fields.

## Change
- Detect sensitive nodes using isPassword plus the multilingual SensitiveInputPolicy.
- Replace sensitive node text with a generic redaction marker and remove its content description from ScreenElement output.
- Black out the corresponding screen-coordinate rectangles, with a small margin, on the screenshot bitmap before scaling/annotation/base64 encoding.
- Reuse the same detection logic for the TypeText execution guard.

## Limitations
Accessibility metadata can be absent or incorrect. Custom canvas-rendered fields, unlabeled WebView controls and values drawn outside the field bounds may not be detected. Protected-app suspension remains defense in depth; users should not use the agent on banking, authentication or other highly sensitive screens.

## Validation required
- Run Android lint, unit tests and APK builds.
- Test password, OTP, card number and API-key fields in native, Compose and WebView screens.
- Verify both screenshot pixels and compact text descriptions contain only redaction markers for detected fields.
