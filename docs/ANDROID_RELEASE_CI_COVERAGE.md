# Android release CI coverage

## Audit finding
The existing Android CI job built and tested only CommunityDebug. The release Network Security Configuration and the new HTTPS-only community release validation were therefore not compiled or exercised by CI.

## Change
Add a CommunityRelease CI step that supplies a non-routable HTTPS placeholder URL and runs:
- lintCommunityRelease
- testCommunityReleaseUnitTest
- assembleCommunityRelease

The placeholder is used only as a build-time BuildConfig value; CI does not connect to it.

## Validation
The workflow will validate release resources, manifest merging, R8/minification, unit-test compilation and the Gradle HTTPS guard when GitHub Actions is enabled for the fork.
