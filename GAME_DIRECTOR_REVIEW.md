# Game Director Review

**Review date:** 2026-12-16  
**Scope:** Repository evidence and the engineering direction described in the handoff request. No implementation was changed and no build/test was run for this review.

## Executive recommendation

**Approve the pure-Java simulation core as the engine-independent rules layer. Modify the native Android app direction to a time-boxed greybox only until a short presentation-pipeline spike proves it can meet the polished-game target.** Do not rewrite the rules core if a game engine is selected later. Make presentation, input, persistence, platform services, and transport replaceable behind narrow interfaces. Decide Unity/other engine versus native Android rendering before building content-heavy animation and VFX systems.

A Java core is a sensible fit for discrete, turn-based rules and deterministic command resolution. It does not by itself provide the polished 2.5D rendering, animation authoring, camera tools, VFX, audio, UI layout, content workflows, or device profiling expected by the GDD. Native Android may ship a polished 2D game, but matching this game's anime-fantasy presentation with custom Canvas/OpenGL infrastructure is a significant production cost. Treat “Unity is not installed” as a local environment constraint, not as evidence that Unity is unsuitable or that a native engine is automatically preferable.

## Confirmed repository facts

- Product requirements remain in [GDD_HEXBOUND.md](GDD_HEXBOUND.md); existing locked decisions and unresolved questions remain in [DECISIONS.md](DECISIONS.md). Product scope is Android landscape, 5×10 axial combat, offline campaign, rituals, meaningful equipment, anime fantasy, and future LAN 1v1 PvP.
- There is an Android Gradle project and Java core at `app/src/main/java/com/dev/hexbound/core`. `HexGrid` and immutable domain/content types exist. JSON content is in `app/src/main/assets/data/game_content.json`.
- No `BattleSimulation` implementation, AI controller, Activity, custom View/renderer, save repository, or network transport appears in the current source tree. The manifest declares an application but no launcher Activity.
- The current tests are the template `ExampleUnitTest.addition_isCorrect` and `ExampleInstrumentedTest.useAppContext`; they do not exercise HEXBOUND rules.
- `app/build.gradle.kts` sets `minSdk = 36` and Java source/target 11. GDD §4 has Android 10+ (API 29) as the initial minimum default pending verification. The configured minimum is therefore a product/device-coverage question, not proof of API 29 support.
- No architecture decision record or engineering status report is present in the repository. No repository artifact confirms the reported emulator/toolchain status or Unity installation state. Those are reported by DeepSeek/request, not independently verified here.

## Engineering direction assessment

### 1. Is a pure-Java simulation core appropriate?

Yes, provided it stays deterministic, presentation-independent, and testable on the JVM. HEXBOUND's rules are discrete: axial coordinates, turn/activation state, commands, status timing, resources, rituals, and outcomes. Java can express these without Unity. The existing immutable definitions, state copy, commands/events, and `HexGrid` are a useful beginning.

### 2. Can it support grid combat, animation/effects, AI, and multiplayer?

The core can own grid/combat rules, AI evaluation, command validation, event generation, and authoritative LAN state. It should emit data/events, not render. An Android or engine presentation layer can animate those events. LAN can send stable-ID commands and snapshots/events through a transport adapter. These capabilities are architectural, not yet demonstrated in the repository.

### 3. Long-term limitations compared with Unity or another engine

A Java rules core does not offer a content pipeline for skeletal/3D animation, rigging, shaders, camera/lighting, particles, scene authoring, timeline tools, localization workflow, input abstraction, asset bundles, or mature game-device profiling. Native Android has platform services and UI but game rendering and editor tooling become custom work. Unity offers these integrated tools but adds engine/package/version management, Android build complexity, engine coupling, and a different language boundary. A 2D-focused engine is also a realistic alternative if the art spike favors 2D skeletal production.

### 4. Is native Android suitable for a polished commercial game?

Technically possible; not established as the lowest-risk approach for HEXBOUND. A primarily 2D, restrained presentation may work well in native Android, but custom character animation, layered VFX, and iteration by designers/artists can become costly. A polished native result requires a named renderer approach, asset pipeline, profiling targets, tooling, and ownership—not just an Activity and canvas.

### 5. Avoiding a full prototype rewrite

- Keep `core` free of `android.*`, `androidx.*`, renderer, lifecycle, and engine types.
- Let screens consume read-only snapshots and ordered `BattleEvent`s; screens issue `BattleCommand`s.
- Define adapters for content, rendering/animation, input, save storage, audio/haptics, AI scheduling, and network transport.
- Keep IDs, coordinates, units, abilities, statuses, rituals, state serialization, and command schemas stable and versioned.
- Build the greybox with the same core APIs and data assets intended for production. Avoid prototype-only combat branches.
- Add golden/replay scenarios to lock rule outcomes before adding a second presentation.
- Place renderer-specific models in an adapter that maps logical axial cells to screen coordinates; never put pixels into `BattleState`.

### 6–7. Engine-independent and replaceable parts

| Keep engine-independent | Make replaceable behind an adapter |
|---|---|
| `HexCoord`/`HexGrid`; `BattleState`; commands/events; combat/status/ritual resolution; stable IDs; class/ability/content validation; deterministic AI decisions; scenario definitions; save/network DTOs and schema versions | Android Activity/navigation; board renderer/camera; animation/VFX/audio; touch/controller input; local save I/O; Android discovery/socket transport; localization/UI widgets; telemetry/device services |

## Design compliance and risks

The proposed Java/native approach does not require dropping any HEXBOUND mechanic. A reduced greybox is appropriate only if it tests the real mechanics through actual inputs and outcomes. Do not remove equipment effects, class distinction, a multi-unit ritual, AI turns, or win/loss from the first gameplay validation merely because content count is small. If one feature is deferred, preserve its data/API seam and record the reason.

Key risks:

1. **Prototype mistaken for product architecture:** native rendering can expand into a custom game engine without a production plan.
2. **Rules not implemented yet:** the repository has geometry/content scaffolding but no authoritative BattleSimulation source found in this review.
3. **Data-driven overstated:** classes/skills are in JSON, but data files cannot replace missing generic resolution, validator, and event logic.
4. **Android minimum mismatch:** configured API 36 is above the GDD's API 29 default; confirm target audience/device floor.
5. **Contracts not reconciled:** combat and ritual docs include provisional timing, costs, and caps. The current content asset implements only quick rituals and explicitly excludes advanced rituals.
6. **No presentational proof:** no Activity/UI and no art assets were found; emulator/toolchain status does not establish phone readability or performance.
7. **Migration boundary risk:** Java can be called from Unity via a bridge, but using JNI for per-frame interaction is unnecessary and brittle. Prefer a shared pure-Java/Kotlin module where possible, or port the small deterministic core with parity tests if Unity/C# becomes the chosen production core. Make that trade explicit before implementation grows.

## Alternative comparison

| Path | Strengths | Main costs/risks | Fit |
|---|---|---|---|
| Java core + native Android UI/renderer | Reuses current code; direct Android integration; no engine install; can deliver a focused 2D game | Custom authoring/rendering/animation/VFX tools; harder design iteration; risk of expanding a homemade engine | Good for core and early greybox; production only if a spike proves art and iteration needs |
| Java core + Unity presentation | Strong 2.5D/3D, animation, VFX, camera, authoring, profiling; keep rules layer | Java/C# boundary/build tooling; either bridge or port core; Unity learning/setup and package discipline | Strong candidate for polished 2.5D anime fantasy if art spike favors it |
| Unity/C# owns both rules and presentation | One language/tooling ecosystem, natural integration | Rewrites or ports current Java scaffolding; rules risk coupling to Unity unless deliberately kept in plain C# assemblies | Viable if Unity is confirmed early and simulation remains engine-independent at assembly level |
| Java core + another 2D game engine | Animation/editor tools with lower 2D scope; preserve core | Engine ecosystem and Android export spike still required; may be less suited if 2.5D wins | Viable if production art selects 2D skeletal sprites |

## Approval questions and gates

These remain decisions for the Product Owner/Technical Lead; this review does not silently lock them:

1. Is Android API 29 the intended floor, or is the project intentionally targeting API 36+ only?
2. Which presentation pipeline will the vertical slice validate: native Android, Unity, or a 2D engine? Complete the GDD §18.4 comparison with the Technical Lead and Art Director.
3. What is the agreed rule for simultaneous team wipe? `COMBAT_RULES.md` proposes DRAW; it is not locked in DECISIONS.
4. Which provisional combat/class/ritual values are approved for the implementation spike, and which remain test-only?
5. Is `game_content.json` intended to represent only the greybox subset? It presently rejects advanced rituals by design; catalog breadth is future scope.

## Source references

See `COMBAT_RULES.md`, `HEX_GRID_SPEC.md`, `VERTICAL_SLICE_CLASSES.md`, `RITUAL_SYSTEM.md`, `RITUAL_CATALOG.md`, `ART_BIBLE.md`, `UI_UX_SPEC.md`, `PROJECT_PLAN.md`, `BACKLOG.md`, `AGENT_OWNERSHIP.md`, and the Android source under `app/src/main`.
- Existing artifact: `app/build/test-results/testDebugUnitTest/TEST-com.dev.hexbound.ExampleUnitTest.xml` records one passing JVM template test on 2026-12-15T22:53:24Z. This is limited evidence that a Gradle JVM test task ran on that date; it is not evidence of combat behavior, Android emulator/device operation, or an installable APK. No APK is present under `app/build/outputs` in this workspace snapshot.
