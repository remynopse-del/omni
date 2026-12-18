# Deepgram session request deduplication and invalidation

## Confirmed race conditions
- Multiple Activity lifecycle callbacks can request wake-word startup while a backend session token is still being provisioned. The old request ID made stale responses harmless, but each duplicate still created an unnecessary backend request.
- A pending wake-word session could finish after command listening started and create a new wake-word client over the command recorder.
- Disabling wake word or shutting down the service did not invalidate an in-flight session request, so it could complete and restart Deepgram after the user had turned listening off.

## Change
- Track the pending Deepgram mode and configuration.
- Deduplicate identical in-flight requests.
- Invalidate pending requests when wake word is disabled, command listening starts, the service shuts down, or the service is destroyed.
- Clear pending state only when the matching request succeeds or fails; stale completions cannot clear a newer request.
- Avoid repeated wake-word startup when the listener is already connected or provisioning.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Simulate overlapping wake-word start requests and verify only one session token request is created.
- Start command listening while wake-word provisioning is pending and verify the stale request cannot create a client.
- Disable wake word during provisioning and verify no client starts afterward.
