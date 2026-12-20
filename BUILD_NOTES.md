# Build notes

This workspace does not have the Android SDK, Gradle executable, emulator or `adb` installed. The project was created from clean source files, and build automation is included, but a local APK compile and device compatibility run could not be performed in this workspace.

GitHub Actions installs JDK 21, Gradle 9.9.3, Android SDK Platform 36 and Build Tools 37.0.0, generates the standard Gradle wrapper, runs `testDebugUnitTest`, and assembles the debug APK.
