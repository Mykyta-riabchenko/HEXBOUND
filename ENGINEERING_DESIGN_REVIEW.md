# Engineering Design Review

**Purpose:** Review the current Java/Android greybox architecture against product contracts before significant implementation. This is a design review, not an implementation approval or test report.

## Repository architecture observed

- Android application module: `app`; Java 11 compile source/target; Gradle Android plugin configuration in `app/build.gradle.kts`.
- `com.dev.hexbound.core` contains axial grid helpers, unit/state/command/event/result models, content definitions, JSON loader, and effects/status models.
- `app/src/main/assets/data/game_content.json` is schemaVersion 1 and identifies the content as `greybox-0.1.0`.
- No dedicated Java library/Gradle module for core was found. Core classes are currently compiled as part of the Android app module, although source imports are mostly standard Java and `ContentLoader` uses `org.json`.
- No BattleSimulation, AI, screen/renderer, save, or transport implementation was found. Only example/template tests exist.

## Assessment

### Simulation core

Pure Java is appropriate for the rules layer. Keep it deterministic and independent of Android lifecycle/rendering. Extract it into `:core` (Java library) once current Android-compatible JSON dependencies are clarified, or keep source in the app temporarily with a hard rule that core packages import no Android classes. A standalone module permits fast JVM rule testing, reuse, and future engine integration.

State transition API should eventually be one authoritative entry point, e.g. `BattleSimulation.apply(BattleState, BattleCommand) -> CommandResult + new/read-only state/events`, with transaction/rollback behavior on rejection. Avoid mutating state from UI, AI, or transport. Make RNG explicit and serializable. Define snapshot/replay compatibility and content version checks before LAN/save.

### Current progress is groundwork, not a playable simulation

`HexGrid` implements many shared geometry operations and content definitions are data-driven. But no `BattleSimulation` class or gameplay screen is present; therefore the existing files cannot yet demonstrate legal activation sequencing, damage, death, status tick windows, equipment effects, AI, ritual interruptions, or victory/defeat. No rule-compliance claim should be based on model or asset presence alone.

## Interfaces/contracts to add before broad content work

| Contract | Minimum shape | Source of truth / acceptance |
|---|---|---|
| Battle simulation | Validated setup; `apply(command)`; stable rejection code; state version; ordered events; terminal outcome; no mutation on rejection | `COMBAT_RULES.md`; deterministic command scenarios |
| Battle snapshot | Immutable/read-only view: phase, active side/unit, positions, HP/shields/status/resources/cooldowns/charge, legal actions/previews, event sequence | `COMBAT_RULES.md`, `UI_UX_SPEC.md`; UI cannot mutate it |
| Hex mapping | Logical `(q,r)` ↔ renderer cell center and hit test, one orientation/transform per board | `HEX_GRID_SPEC.md`; all cells selectable at multiple aspect ratios |
| Content registry | Versioned schema, strict validation, stable IDs, clear error paths, schema migration policy | class/ritual contracts and GDD §20.2 |
| Ability/effect resolver | Generic effect types with explicit target/LOS/cost/cooldown/status/timing; no UI-specific branches | `VERTICAL_SLICE_CLASSES.md`, `COMBAT_RULES.md` |
| Ritual validator/resolver | Host/simulation authority for count/tags/geometry/cost/availability/interruptions; preview derives from same validator | `RITUAL_SYSTEM.md`; RITUAL-01..20 expected cases |
| AI | Produces only `BattleCommand`; queries legal actions and state snapshot; no hidden bonuses | GDD §16 and `COMBAT_RULES.md` |
| Presentation | Consumes snapshots/events; animation queue can lag presentation without delaying/reordering authoritative state | `UI_UX_SPEC.md`, GDD §20.3 |
| Save | Versioned campaign/roster/equipment/progression; no partial match state unless approved; atomic writes | GDD §20.4 |
| LAN | Host-authoritative commands, version/sequence/dedupe, snapshots/reconnect, no client-submitted results | GDD §21 and ritual Host validation |
| Telemetry/test harness | Reproducible scenario seed, command log, final-state/event assertions; no production analytics assumption | GDD §24; consent/privacy decision remains separate |

## Migration seams

1. **Keep the rules model independent.** No Android `Context`, `View`, resource ID, `Bitmap`, engine object, wall-clock timer, or animation callback in `core`.
2. **Separate rendering coordinates.** Axial logic remains integer-based. Renderer maps cells to pixels; input maps touch to a cell. Avoid writing camera offsets into domain state.
3. **Separate scheduling.** Simulation resolves a command synchronously/deterministically. UI animation and AI planning are scheduled outside it.
4. **Separate persistence and transport serialization.** Define versioned DTOs instead of serializing Java object graphs. Do not send display names or client-calculated outcomes.
5. **Keep content engine-neutral.** JSON IDs and rule values remain independent of engine assets. Use asset references as stable IDs resolved by presentation.
6. **Choose core-language strategy deliberately.** Unity cannot directly reuse Java source as native C# gameplay code without a bridge/plugin. Before moving beyond prototype, choose either a supported bridge/shared service or a tested port to plain C# with identical command replay/golden outcomes. Avoid JNI calls per cell/frame.
7. **Support deterministic replays.** Given content version, scenario, seed, and ordered commands, the core should produce the same state/events. This underpins AI diagnostics, LAN recovery, balance iteration and migration parity.

## Risks/questions for Technical Lead

- Confirm whether this repository has an untracked/remote `BattleSimulation` branch; none was present in the checked workspace tree.
- Clarify `org.json` availability in a standalone Java module and whether data parsing should use a shared JSON library or generated schema. Current comment says it is available both Android/JVM, but the project has no standalone core module yet.
- Reconcile design data: COMBAT_RULES has round/status conventions; game JSON currently ticks Burning at owner activation start, which is an explicit status override only if that rule is represented as approved data. Ensure the design contract allows this and UI previews match it.
- `GameContent.validate()` currently rejects non-QUICK rituals; this is acceptable for the declared greybox subset but must not be presented as complete 2–7 ritual support.
- Confirm target SDK/min SDK/device matrix. `minSdk = 36` conflicts with the GDD's provisional Android 10+ (API 29) starting target.
- Confirm app launch surface and landscape enforcement; current manifest contains no declared activity or orientation.
- Decide whether `game_content.json` is authored directly, generated, or validated from a schema; avoid silent drift from the authored class/ritual specs.

## Recommendation

Continue implementation in small steps with the current Java rules scaffold, but make the core independently testable before implementing many abilities. Build a minimal actual battle loop and board renderer using replaceable interfaces. In parallel, time-box a native-vs-engine presentation spike before producing expensive production art or a large custom animation system. No final production pipeline is validated yet.

## Additional code-to-contract findings (read-only audit)

- `BattleState.Phase` currently has `SETUP`, `ROUND_START`, `ACTIVATION`, `ROUND_END`, `FINISHED`; `COMBAT_RULES.md` also names `ActivationSelection`. Resolve whether selection is a separate phase or a state within `ACTIVATION` before wiring UI/network sequencing.
- `BattleCommand` has a `sequence` field, but no resolver/protocol currently enforces stable rejection codes or no-mutation-on-rejection.
- `HexGrid.findReachable()` allows pass-through occupancy then filters occupied destinations. The canonical path behavior through multiple equal-cost routes should be tested against the written direction-path tie-break rule before relying on pass-through skills.
- LOS ray behavior and opaque target-cell inclusion need to be fixed in the ability targeting contract (may attacks hit a blocking cell/unit on that cell, or only cells before it?).
- Current JSON content has a greybox subset: three classes, two quick rituals and one 3v3 scenario. `GameContent.validate()` explicitly rejects advanced rituals. This is acceptable as a prototype boundary only if 2–7 participant support remains planned and no document reports it as implemented.
- The current `AndroidManifest.xml` has no Activity/orientation entry. A code-level future landscape setting is possible, but no launch/UI evidence exists now.
- Existing test artifact records 1 passing `addition_isCorrect` JVM test on 2026-12-15; no APK artifact exists under `app/build/outputs` in the checked snapshot. This does not verify Android emulator/device readiness.
