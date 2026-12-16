# Test Report

Updated: 2026-12-16

## Run 2026-12-16

- Command: `gradlew.bat testDebugUnitTest assembleDebug`
- Result: **PASS** (Gradle build successful; unit test task successful; debug APK packaged).
- Fixes needed: `GameContent` referenced nested `UnitSpec` without `ScenarioDef.`; `ContentLoader` could not call the private `EffectDef(Builder)` constructor.
- Coverage limit: project tests are template tests only. No battle-rule, content-acceptance, UI, AI, save/load, multiplayer, emulator, or physical-device tests have been run.

## Device evidence in original report

The original report had no device/emulator evidence. The later independent emulator check below is the current evidence; APK build success alone is not playable-game verification.

## Independent QA pass — 2026-12-16

This pass supersedes the earlier “template tests only” coverage note: the current source contains a Java battle simulator and geometry/combat tests. It does **not** establish vertical-slice acceptance.

### Build and test run

- Command: `$env:ANDROID_HOME='C:\Users\mykyt\AppData\Local\Android\Sdk'; .\gradlew.bat testDebugUnitTest assembleDebug`
- Outcome: Java compilation and `assembleDebug` succeeded; unit tests failed (41 completed, 8 failed). The combined command exits 1 because `testDebugUnitTest` is red. Failures are in `ClassKitsTest`:
  - `shieldBashDealsDamagePushesAndGrantsResolveAndCharge` — expected state version 1, got 2.
  - `fireballHitsEnemiesInRadiusOneExcludesAlliesAndGrantsHeatOnce` — expected 3 damage events, got 4.
  - `kindlingAddsFourAgainstBurningTargetOnceAndDoesNotRefreshDuration` — expected HP 81, got 78.
  - `firestormUltimateConsumesChargeHitsRadiusTwoAndStartsCooldown` — expected 3 preview targets, got 4.
  - `chargeGainIsCappedAtFortyPerActivationWindow` — expected 5 damage events, got 6.
  - `markedShotOnAlreadyMarkedTargetRefreshesAndGrantsNoHuntMark` — expected damage 19, got 16.
  - `theHuntHitsMultipleMarkedTargetsRemovesMarkedAndConsumesCharge` — expected HP 79, got 80.
  - `faithfulCompanionWardsNextDirectHitAndGrantsDefenseCharge` — `UnsupportedOperationException` while consuming a ward.
- The first seven are **contract/test expectation mismatches to reconcile**, not yet accepted engine defects. A proposed reconciliation exists on the Integration Lead’s `task/QA-02-classkits-reconciliation` branch; those edits still require a green rerun and design-backed review.
- The ward exception is a reproducible engine defect in this snapshot: `UnitState.wards()` returns an unmodifiable list, while `BattleSimulation` removes from that returned list during direct-hit resolution. The expected behavior is to consume one ward, reduce the next eligible direct single-target hit by up to the ward amount, emit `WARD_TRIGGERED`, and continue resolution without throwing. Recommendation: add a controlled `UnitState` ward-consumption method and test full absorption, partial absorption, and a subsequent hit after consumption.

### Emulator launch check

- Device: `emulator-5554` (`sdk_gphone16k_x86_64`, Android 17 / API 37).
- Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk` — **PASS**.
- Launch query: `adb shell cmd package resolve-activity --brief com.dev.hexbound` — **No activity found**.
- Launch attempt: `adb shell monkey -p com.dev.hexbound 1` — **No activities found to run**.
- Conclusion: the scaffold APK installs, but there is no launchable game screen. This blocks VS-01 and the end-to-end playable slice. No gameplay, visual, or performance claim is made from the install check.

### VS-01–VS-16 evidence map

| Acceptance | Current evidence | QA status / next evidence needed |
|---|---|---|
| VS-01 Launch and landscape | Debug APK installs; Android reports no activity. | **Blocked.** Add a launchable landscape entry point; verify cold start, relaunch, safe areas on agreed devices. |
| VS-02 Board mapping | `HexGridTest` covers logical geometry and reachability. No renderer or hit testing exists. | **Partial.** Add all-cell screen-to-`(q,r)` touch mapping checks on phone layouts. |
| VS-03 Setup/deployment | `BattleSimulation.createBattle` constructs scenario units; tests cover scenario setup. | **Partial.** Add invalid-side, duplicate-cell, out-of-bounds, and user deployment-flow acceptance cases. |
| VS-04 Movement | `BattleFlowTest` exercises movement, rejection atomicity, and command legality. | **Core-only partial.** Test preview/committed movement agreement through UI when it exists. |
| VS-05 Initiative/activation | `BattleFlowTest` checks speed order, alternating sides, and active-unit legality. | **Core-only partial.** Compare displayed queue and actual activation events in a full match. |
| VS-06 Basic attack | Class-kit and battle-flow tests cover abilities, targets, and rejection cases. | **Partial; suite red.** Reconcile failing expectations, then assert preview/resolution match. |
| VS-07 Defense/passive/resource | Class-kit tests cover Knight, Pyromancer, and Hunter behaviors. | **Partial; suite red.** Green deterministic tests and exercise all three kits in the UI. |
| VS-08 Ultimate | Class-kit tests cover charge, cooldown, and ultimate effects. | **Partial; suite red.** Verify charge display, disabled states, and use in battle. |
| VS-09 Status lifecycle | Tests cover Burning/Marked and other status behavior; failing assertions include tick timing. | **Partial; suite red.** Reconcile timings against `COMBAT_RULES.md`; cover expiration, control, and HUD updates. |
| VS-10 Ritual | Content includes two quick rituals; no dedicated ritual acceptance evidence is recorded. | **Unverified.** Add valid/invalid ritual tests and participant/cost/effect preview checks. |
| VS-11 AI turn | No AI implementation found. | **Not implemented.** AI must issue legal commands through the shared simulation interface and expose decisions for QA. |
| VS-12 Victory/defeat | Battle-flow test covers elimination victory once. | **Core-only partial.** Cover both sides, simultaneous outcome per approved rule, results UI, and persistence. |
| VS-13 Equipment | No equipment flow or observable item modifier found. | **Not implemented.** Demonstrate all five slots and at least one resolved combat change per acceptance spec. |
| VS-14 Save/reload | No campaign save implementation or tests found. | **Not implemented.** Verify persistence, migration/error handling, and no partial battle-state corruption. |
| VS-15 Preview/event log | `ActionPreview` is used by core tests; no presentation or event log exists. | **Core-only partial.** Compare UI forecast with simulation and inspect ordered explanations after resolution/rejection. |
| VS-16 Performance/readability | APK installs on one emulator; no game screen or profiling evidence. | **Unverified.** Capture gameplay on agreed 16:9 and wide/cutout devices; record frame time, memory, and crash results. |

### Priority findings

- **High — Ward consumption crashes.** Repro: start a battle with Hunter `Faithful Companion`, ward an ally, then resolve a direct single-target hit against that ally. Expected: ward reduces the hit and is consumed; actual: `UnsupportedOperationException` aborts resolution. Fix the mutation boundary in `UnitState`; add partial/full absorption regression coverage.
- **High — No launchable app.** Repro: install the debug APK on `emulator-5554`, resolve package activity, then invoke `monkey`. Expected at VS-01: an app screen launches in landscape; actual: Android reports no activity. Implement the battle/setup entry flow before presenting any gameplay as playable.
- **High — JVM suite remains red.** Repro: run the command above. Expected for CI/acceptance: deterministic suite green. Actual: 8/41 fail. Review the proposed QA-02 test updates against the written contract and rerun them with the ward fix before closing this finding.
- **High — Slice systems absent.** AI, equipment, save/reload, and UI-backed ritual flow are not evidenced in the source snapshot. These are mandatory for the first playable gate, even though broad campaign and LAN scope can wait.

### Limits

This audit read the GDD, decisions, design contracts, acceptance criteria, project/status records, code, tests, and asset/UI specifications relevant to the slice. It did not validate the full game by manual play: no launchable activity exists. The emulator/API detail and a second device layout remain to be recorded. Test expectation changes on another task branch have not been independently executed in this workspace.
