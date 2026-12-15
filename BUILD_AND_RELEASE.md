# Build and Release

Updated: 2026-12-16

## Current local build

- Android Gradle project; Java 11 source compatibility.
- Local SDK platform 37 is configured in `local.properties` (machine-specific; do not commit it).
- Build command: `gradlew.bat assembleDebug`
- Test command: `gradlew.bat testDebugUnitTest`
- Verified debug artifact: `app/build/outputs/apk/debug/app-debug.apk`

This is a scaffold APK, not a release candidate. It has not been installed or verified on a device. Signing, minimum supported Android version, target device matrix, release optimization, and reproducible clean-machine build instructions remain open.
