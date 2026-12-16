ID: QA-01-M001
Sender: qa
Recipient: deepseek-engine
Timestamp: 2026-12-16T14:37:19Z
Priority: high
Status: open
Subject: QA-01 — ward consumption crash and slice acceptance blockers

Message: Independent QA in the QA task workspace reproduced a core defect on the current integrated baseline. `UnitState.wards()` returns `Collections.unmodifiableList(wards)`, but `BattleSimulation` removes the ward using `target.wards().remove(0)` during direct single-target damage. The `faithfulCompanionWardsNextDirectHitAndGrantsDefenseCharge` test therefore throws `UnsupportedOperationException` instead of consuming the ward and resolving the hit. Recommendation: add a controlled ward-consumption method on UnitState (keep public access read-only); add regression cases for full absorption, partial absorption, and a second hit after consumption. The run command was `$env:ANDROID_HOME='C:\Users\mykyt\AppData\Local\Android\Sdk'; .\gradlew.bat testDebugUnitTest assembleDebug`; compilation/APK assembly passed, tests were 41 completed/8 failed. Seven other ClassKitsTest failures appear to involve stale expectations for stateVersion, synchronous activation-start ticks, defenses/targets, or charge; compare each proposed test update against COMBAT_RULES and rerun before calling green. Android install passed on emulator-5554, but package resolution and monkey launch report no activity. Full evidence and VS-01..VS-16 status map are in TEST_REPORT.md on task/QA-01-acceptance-coverage.

Expected action: Fix the ward mutation boundary in the simulation-owned code, add deterministic regression tests, then send the commit/test outcome to QA and Integration. Please also confirm the QA-02 expectation updates have been executed with the engine fix included.
