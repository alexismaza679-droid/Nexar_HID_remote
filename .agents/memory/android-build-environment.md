---
name: Android build environment
description: The durable constraint for building and validating native Android artifacts in this workspace.
---

The native Android project should remain independent from the existing web artifacts and use Android Studio/SDK as its supported build environment when the Replit container does not expose `ANDROID_HOME`.

**Why:** The workspace can provide Java and Gradle, but Android SDK discovery is environment-dependent; claiming a successful APK build without the SDK would be misleading.

**How to apply:** Keep the Gradle wrapper and Android Studio setup documentation in the native project, and report SDK absence explicitly when local Gradle reaches the SDK-location check.