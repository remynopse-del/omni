# Wake-word preference and listener lifecycle

## Confirmed issues
- WakeServiceState carried the wakeWordEnabled setting but did not include it in canSyncService.
- MainActivity.startWakeWordIfReady() also omitted the setting check, so Activity startup/resume could start the microphone foreground service even after the user disabled wake-word listening.
- The Compose state collector did nothing when the setting became false, leaving an already-running microphone service active.
- stopListenerService() sent an ACTION_STOP start command, which could create a new service instance merely to stop it.
- OmniListenerService.onDestroy() did not stop the command recorder or cancel its pre-provisioning job.

## Changes
- Include wakeWordEnabled in the listener-service eligibility state.
- Stop the existing service when sign-in, onboarding, entitlement or wake-word preference no longer permits listening.
- Re-check the preference inside MainActivity before starting the microphone service.
- Use Context.stopService() so a stop request cannot instantiate a new microphone foreground service.
- Release recorder, speech recognizer, Deepgram client, pre-provisioning job, wake lock and coroutine scope when the service is destroyed.

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Toggle wake word off while listening and verify the foreground notification and microphone capture stop.
- Relaunch/resume the app with wake word disabled and verify no microphone service starts.
- Toggle it back on with microphone permission granted and verify one listener service starts.
- Stop the service while a command recorder and pre-provisioning session are active; verify all resources are released.
