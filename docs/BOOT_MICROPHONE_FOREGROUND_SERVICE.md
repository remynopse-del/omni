# Boot-time microphone foreground-service compatibility

## Confirmed issue
BootReceiver started OmniListenerService directly from ACTION_BOOT_COMPLETED. OmniListenerService is declared with the microphone foreground-service type and captures audio for wake-word detection. Android 14 (API 34) and later prohibit microphone foreground-service launches from BOOT_COMPLETED receivers. Android's runtime may throw ForegroundServiceStartNotAllowedException or SecurityException, preventing reliable boot recovery.

## Change
- Do not start OmniListenerService from the boot receiver.
- Check whether wake-word listening is enabled and the user has a valid signed-in, onboarded, active account.
- If notifications are permitted, post a low-priority notification asking the user to open Omni.
- MainActivity already checks the same prerequisites and starts the listener after the user opens the app, when the app is foregrounded.
- If notifications are disabled, do not attempt a background microphone start; the user can still open Omni manually.

## Platform rationale
Android's foreground-service type guidance explicitly states that microphone foreground services cannot be launched from BOOT_COMPLETED receivers. This restriction has applied since Android 14. See:
- https://developer.android.com/develop/background-work/services/fgs/service-types
- https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- https://developer.android.com/about/versions/15/behavior-changes-15

## Validation required
- Run Android lint, unit tests and community APK assembly.
- Test boot on Android 13, 14 and 15+ with notification permission granted and denied.
- Verify no foreground-service start is attempted from BootReceiver.
- Tap the resume notification and confirm MainActivity starts the listener only after foreground entry and permission checks.
