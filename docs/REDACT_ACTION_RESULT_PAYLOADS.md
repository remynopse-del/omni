# Redact URL and private labels from action results

## Audit finding
OpenUrl ActionResult descriptions included the first 60 characters of the URL. AgentController adds action results to the next LLM prompt history and the activity log, so paths and query tokens could be copied into logs and subsequent requests. OpenApp results included app names/package IDs, and blocked consequential-control messages echoed the visible target label.

## Change
- Use generic success/failure descriptions for URL opening.
- Use generic success/failure descriptions for app opening.
- Do not echo the target label in consequential-action block results.
- Keep detailed URLs and labels only in the immediate user-visible approval/policy context where needed, not in reusable action-result history.

## Validation required
- Run Android unit tests, lint and community APK assembly.
- Inspect action feedback/history for URL path, query, app name and target-label leakage.
