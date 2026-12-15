# Shared Interfaces and Ownership

This file records cross-agent API agreements, path ownership and reserved namespaces. It is maintained by the Integration Lead with the affected module owners. No new cross-agent interface is locked yet.

## Interface change process

1. The requesting agent sends a message (outbox, copy to inbox) to the owning agent and the Integration Lead describing the change, affected paths and acceptance impact.
2. Owner and requester agree on the exact shape; anything affecting gameplay, UX or scope also goes through the GPT/Product Owner decision process in root `DECISIONS.md`.
3. The Integration Lead records the agreement below with status `Proposed` -> `Agreed`, date and commit.
4. Implementation starts only after the entry is `Agreed`. Shared code changes are reviewed by the owning role in the PR.
5. Breaking changes require a new entry that references and supersedes the old one; never edit history out of this file.

## Path ownership

| Path / namespace | Owner | Notes |
|---|---|---|
| `app/src/main/java/com/dev/hexbound/core/**` | DeepSeek engineering | Deterministic rules engine and models; no Android imports, no UI/engine dependencies. |
| `app/src/main/assets/data/game_content.json` | DeepSeek engineering (schema), GPT design (rule/tuning values) | Values must cite design contracts; provisional values stay flagged as provisional. Never invent missing rules, classes, rewards or stats. |
| `*.gradle.kts`, `gradle/**`, `gradlew*`, `settings.gradle.kts`, `gradle.properties` | DeepSeek engineering | Build and toolchain changes. |
| Android presentation code (currently template resources; reserved `com.dev.hexbound.ui` / Activity / View packages) | DeepSeek engineering implements; UI/UX owns the UX spec and UI assets | UI/UX submits wireframes, copy decks and visual assets via its role branch and message; DeepSeek wires them into `app/src/main/res/**` and Java code until an interface record says otherwise. |
| `UI_UX_SPEC.md`, `design/ui/**` (reserved for UI/UX-owned specs, copy decks, assets) | UI/UX | UX contracts, navigation, usability; no core/build edits. |
| `art/**` or `design/art/**` (reserved), `ART_BIBLE.md` | Art | Original art sources, exports and manifest. Importing art into `app/src/main/assets/**` or `res/**` requires an interface record with DeepSeek (renderer/loader) and UI/UX (in-game presentation). |
| `com.dev.hexbound.ai/**` (reserved, not yet created) | AI | Consumes read-only `BattleState`, `ActionPreview`/queries and emits only `BattleCommand`; never mutates live state or adds hidden bonuses. |
| `com.dev.hexbound.net/**` (reserved, not yet created) | Multiplayer | LAN host-authoritative protocol/transport; depends on ENG-02 command/state/event agreement and Product Owner confirmation of A-01. |
| `com.dev.hexbound.save/**`, `com.dev.hexbound.progress/**` (reserved, not yet created) | Progression | Versioned save and progression/equipment contracts; no invented economy, reward or stat values. |
| Unit tests for owned code (`app/src/test/java/com/dev/hexbound/core/**`, future `<area>/**`) | Feature owner | Each owner keeps tests for their own modules; deterministic rules tests live with the rules engine. |
| `app/src/test/java/com/dev/hexbound/acceptance/**` (reserved), `app/src/androidTest/**`, `TEST_REPORT.md` | QA | Acceptance/regression suites and test evidence; QA may add tests elsewhere with a message to the owner, but does not rewrite owner implementation tests. |
| Design contracts: GDD, `COMBAT_RULES.md`, `HEX_GRID_SPEC.md`, `VERTICAL_SLICE_CLASSES.md`, `CLASS_CATALOG.md`, `CLASS_BALANCE_MATRIX.csv`, `RITUAL_SYSTEM.md`, `RITUAL_CATALOG.md`, `WORLD_BIBLE.md`, `CAMPAIGN_OUTLINE.md`, `ENEMY_BESTIARY.md`, `BOSS_DESIGNS.md`, `DIALOGUE_EN.csv`, `ART_BIBLE.md`, `UI_UX_SPEC.md`, root `DECISIONS.md` | GPT design (respective owners) | Flag conflicts by message/PR; never silently edit product rules or lock new defaults. |
| `coordination/**`, `AGENTS.md`, `.github/**`, `scripts/**`, `README.md` | Integration Lead | Agents submit proposed text by message; Integration Lead applies it. |
| `BUILD_AND_RELEASE.md` | DeepSeek engineering | Build/release evidence from owner; other roles send evidence by message. |
| `DEVELOPMENT_STATUS.md` | Integration Lead | Updated from owner-supplied evidence only. |
| `PROJECT_PLAN.md`, `BACKLOG.md`, `AGENT_OWNERSHIP.md`, `GAME_DIRECTOR_REVIEW.md`, `ENGINEERING_DESIGN_REVIEW.md`, `VERTICAL_SLICE_ACCEPTANCE.md` | GPT design / Game Director | Planning and review records; engineering supplies evidence. |

## Existing technical contracts to review

- `BattleCommand` is the intended player/AI/LAN intent boundary.
- `BattleState` is the authoritative mutable simulation snapshot with read-only public access.
- `CommandResult` returns acceptance, reason, state version, and events.
- `BattleEvent` is the event history boundary.
- `HexCoord` and `HexGrid` define coordinate and grid operations.

These are existing model contracts, not proof of a functioning resolver. Reconcile command legality and phase transitions before dependent AI or networking work begins.

## Open interface records (not yet agreed)

| Interface | Requester | Owner | Status | Notes |
|---|---|---|---|---|
| Simulation command/event API and rejection codes (ENG-02) | DeepSeek / AI / QA | DeepSeek engineering | Pending | Must settle phase model vs ActivationSelection, LOS blocking-cell targeting, pass-through path ties, cooldown/shield duration and damage ordering; GPT design decision needed for rule interpretations. |
| Read-only AI query surface (AI-01) | AI | DeepSeek engineering | Pending ENG-02 | Snapshot/preview/legal-action shape and determinism expectations; AI outputs `BattleCommand` only. |
| Save file envelope and versioning (PROG-01) | Progression | Progression + DeepSeek review | Pending | Needs design-supplied progression/economy tables before values exist; schema may be proposed without values. |
| LAN message envelope, sequencing and snapshot/reconnect (MP-01) | Multiplayer | Multiplayer + DeepSeek review | Pending (A-01) | Host-authoritative; no client-submitted results. |
| UI snapshot/preview/event consumption and board hit-testing (UI-01) | UI/UX | DeepSeek engineering | Pending first playable UI | Presentation consumes snapshots/events; renderer maps `(q,r)` to pixels without mutating state. |

When an item is agreed, move it to an "Agreed interfaces" table below with date, commit and exact types/fields.
