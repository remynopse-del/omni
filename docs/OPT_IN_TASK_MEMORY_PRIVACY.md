# Opt-in task memory and payload redaction

## Confirmed privacy issues
- Task-memory search sent every user goal to the backend even when the user had never opted into memory.
- The generic confirmation card did not show which task, app context or action types would be stored.
- The saved action sequence included truncated raw model JSON, which could contain typed messages, private URLs, query tokens, coordinates and node identifiers.
- TypeText success messages included the first 50 characters of the entered text in the in-memory activity log.

## Changes
- Add a persistent Task memory setting, disabled by default.
- Do not search prior task memories unless the setting is enabled.
- Re-check the setting before saving, so disabling memory while a task is running or awaiting confirmation prevents the save.
- Offer memory only for successful tasks.
- Store sanitized action summaries; typed text, full URLs, app identifiers, tap coordinates, node IDs and completion reasons are omitted.
- Remove raw action JSON from subsequent prompt history; keep only the action type.
- Remove entered text from TypeText result messages.
- Show the task goal, app context, action types and step count in the confirmation card before saving.
- Explain the opt-in behavior and the fact that turning memory off does not delete previously stored backend memories.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Run the ActionMemorySanitizer tests and inspect serialized memory payloads.
- Verify memory search is not called with the setting off.
- Verify disabling memory before confirmation prevents the POST.
- Review the confirmation card on a small Android display for clipping.
