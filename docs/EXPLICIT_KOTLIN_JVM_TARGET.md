# Explicit Kotlin JVM target alignment

## Audit finding
The Android module explicitly targets Java 11 but did not explicitly set the Kotlin JVM bytecode target. Kotlin/Gradle documentation warns that default JVM targets can differ from Java targetCompatibility and cause inconsistent target validation or incorrect published metadata, especially when the Gradle runtime JDK is newer than the target.

## Change
Set the Kotlin compiler JVM target explicitly to JVM_11 at module scope, matching Java sourceCompatibility and targetCompatibility. This preserves JDK 17 as the Gradle runtime while keeping generated app bytecode compatible with the existing Java 11 target and minSdk 29.

## Sources
- Kotlin Gradle compatibility and JVM target guidance: https://kotlinlang.org/docs/gradle-configure-project.html
- Android Java/JVM target guidance: https://developer.android.com/build/jdks

## Validation required
- Run Gradle configuration and compile tasks with JDK 17.
- Confirm Java and Kotlin compile tasks both target 11.
- Run lint, unit tests and community APK assembly.
