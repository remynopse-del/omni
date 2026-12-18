# Privacy-safe action deduplication keys

## Audit finding
AgentController.actionSignature() included the first 20 characters of TypeText payloads and the first 30 characters of OpenUrl values. These signatures were placed in recent-action warnings sent to the model and could also appear in safe-stop logs. This bypassed the earlier raw-action-history redaction.

## Change
- Extract action signature generation into a pure, testable helper.
- Omit typed text and app package names from deduplication keys.
- Retain only the target node/coordinates for type actions.
- Retain only the URL host, never the path, query or fragment.
- Add unit tests proving text and URL payloads do not appear in signatures.

## Validation required
- Run Android unit tests, lint and community APK assembly.
- Inspect recent-action warnings and safe-stop logs to confirm they contain no typed text or full URLs.
