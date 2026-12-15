# Development Status

Updated: 2026-12-16

## Current milestone

**M0.5 — Engineering foundation: in progress.** The repository contains the approved design package, a Java 11 Android application scaffold, content JSON, and Java models for grid, units, abilities, rituals, and events. It has no launchable Activity, command resolver, renderer, AI, campaign persistence, or network implementation yet.

## Verified

- Android SDK platform 37 is present at the configured local SDK path.
- `./gradlew testDebugUnitTest assembleDebug` passes after fixing two existing Java compilation errors (`ScenarioDef.UnitSpec` qualification and `EffectDef` constructor visibility).
- Debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
- Unit test task currently runs only template tests; no HEXBOUND gameplay acceptance tests exist.

## Not verified / outstanding

- No emulator or device was available through `adb`; installation, landscape behavior, performance, and real-device operation are unverified.
- Unity, Godot, and Blender executables were not found on PATH. The toolchain comparison is recorded in `ENGINEERING_DESIGN_REVIEW.md`; the current Java app remains the fastest reversible path to a first playable battle.
- No playable battle or production art pipeline is implemented. No feature beyond the existing data/model layer is complete.

## Next milestone

Implement and test deterministic battle setup/activation/command resolution behind the existing `BattleCommand` API, then add a landscape Android battle screen that uses the simulation. Keep the 5×10 board and class/ritual behavior driven by the approved content contracts. Resolve the Android minimum API and rendering pipeline before production art investment.
