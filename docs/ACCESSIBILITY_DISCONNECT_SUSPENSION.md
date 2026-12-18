# Suspend automation on Accessibility disconnect

## Audit finding
If the user or Android disables the Accessibility service while an agent task is active, the service instance can be destroyed while AgentController still holds a reference to it. Without a disconnect signal, the shared suspended flag could remain false and the agent could attempt actions through a destroyed service instance.

## Change
Set the shared suspended flag to true in onDestroy() before clearing the singleton instance. The agent loop then pauses instead of attempting further actions. onServiceConnected() clears the flag only after the foreground package has been revalidated by the sensitive-app reconnect guard.

## Validation required
- Run Android lint and unit tests.
- Disable Accessibility while a harmless agent task is active and verify no subsequent actions execute.
- Re-enable Accessibility in a safe app and verify the task resumes only after foreground validation.
- Re-enable while a protected app is foregrounded and verify the service remains suspended.
