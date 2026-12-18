# Debug-only localhost backend networking

## Problem
The community build's documented local backend uses HTTP over a loopback connection. The app targets Android 35 and had no Network Security Configuration. Android 9–16 default to blocking cleartext HTTP, so the documented adb reverse setup can fail on the project's minimum-supported Android versions even though the backend is reachable. Android 17 adds an implicit localhost exception, but the app must not rely on that newer platform behavior.

## Change
- Reference a variant-specific @xml/network_security_config from the app manifest.
- Debug builds keep cleartext disabled by default and allow it only for localhost, 127.0.0.1, and the Android Emulator host alias 10.0.2.2.
- Release builds explicitly keep cleartext disabled for all destinations.
- Use http://localhost:4000 as the USB adb reverse development default.
- Document http://10.0.2.2:4000 for emulator-to-host development.
- Update the SDK requirement in the README to match compileSdk 37.

## Security boundary
This does not enable cleartext traffic globally and does not permit arbitrary LAN or public HTTP hosts. Remote/self-hosted backends must use HTTPS. The release network policy remains HTTPS-only.

## Validation required
- Run ./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug.
- Build both assembleCommunityRelease and the other release flavors to verify the variant-specific resource exists for every build type.
- Test USB adb reverse on Android 10–16, emulator host access through 10.0.2.2, and confirm release builds reject HTTP.
