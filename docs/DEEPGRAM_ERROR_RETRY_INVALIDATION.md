# Invalidate failed Deepgram client before retry

## Audit finding
The Deepgram onError callback stopped and cleared the current client, then waited before retrying. The request generation remained current during that delay. If the provider emitted more than one failure/close callback, each callback could schedule another retry and create overlapping session requests.

## Change
Invalidate the request generation immediately after accepting the first current-client error and before stopping the client or scheduling fallback/retry. All later callbacks from that client become stale and are ignored.

## Validation required
- Run Android lint and unit tests.
- Simulate onFailure followed by onClosed and verify only one fallback/retry is scheduled.
- Verify disabling wake word during the retry delay prevents a new session.
