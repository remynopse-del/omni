# Kotlin and Android Gradle Plugin compatibility

## Audit finding
The project used:
- Android Gradle Plugin 9.2.1
- Kotlin Gradle Plugin 2.4.10
- Gradle wrapper 9.4.1

The wrapper meets AGP 9.2's minimum Gradle requirement. However, JetBrains' Kotlin compatibility matrix lists Kotlin 2.4.0–2.4.10 as fully supported only through AGP 9.1.0. This project used AGP 9.2.1, outside that supported range.

## Change
Upgrade the Kotlin plugin version catalog entry to 2.4.21. JetBrains lists Kotlin 2.4.20–2.4.21 as fully supported through AGP 9.3.1 and Gradle 9.7.0, which covers the project's AGP 9.2.1 and Gradle 9.4.1.

The Kotlin Compose compiler plugin uses the same version catalog entry, so it remains aligned with the Kotlin plugin.

## Sources
- Kotlin Gradle compatibility matrix: https://kotlinlang.org/docs/gradle-configure-project.html
- Android Gradle Plugin / Gradle requirements: https://developer.android.com/build/releases/about-agp
- Kotlin 2.4.21 plugin publication: https://plugins.gradle.org/plugin/org.jetbrains.kotlin.plugin.compose/2.4.21

## Validation required
- Run ./gradlew --version and ./gradlew help.
- Run ./gradlew lintCommunityDebug testCommunityDebugUnitTest assembleCommunityDebug.
- Build all configured flavor variants and check Compose compiler diagnostics.
