# Community release backend validation

## Audit finding
The community backend URL defaults to http://localhost:4000 for local development. The release Network Security Configuration correctly blocks all cleartext traffic, but a CommunityRelease APK could still be built with that unusable localhost URL and fail only at runtime.

## Change
- Detect explicit CommunityRelease tasks, fully qualified assembleRelease/bundleRelease tasks, and aggregate assemble/build tasks.
- Fail Gradle configuration early unless OMNI_COMMUNITY_BACKEND_URL begins with HTTPS.
- Keep localhost HTTP available for debug builds only.

## Validation required
- Run a debug community build with the localhost default; it should remain allowed.
- Run a community release build without an HTTPS URL; it should fail with the actionable GradleException.
- Run a community release build with a valid HTTPS URL; it should proceed.
- Build the Google Play and Aptoide release variants to ensure they are unaffected.
