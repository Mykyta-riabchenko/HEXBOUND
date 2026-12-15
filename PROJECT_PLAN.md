# HEXBOUND Project Plan

## Direction
The GDD is the product source of truth. This plan organizes the vertical slice and follow-on work; it does not change locked decisions. The first playable target is the GDD's 5×10 axial arena, 3 heroes vs 3 AI, Knight/Pyromancer/Hunter, core actions, one ritual, one arena, save, and battle UI. The 30-class architecture remains; first public version targets 10–12 polished classes. LAN remains the working default of 1v1 PvP.

## Milestones and gates

| Milestone | Deliverables | Dependencies | Review gate / acceptance | Owner | Reviewer |
|---|---|---|---|---|---|
| M0 — Design contracts | COMBAT_RULES.md, HEX_GRID_SPEC.md, VERTICAL_SLICE_CLASSES.md, class schema, RITUAL_SYSTEM.md, ritual schema, ART_BIBLE.md, UI_UX_SPEC.md; open questions and decisions | GDD and DECISIONS read | Game Director review: consistent terminology, rules authority, no unresolved contradictions; defaults explicitly labeled | Game Director + Agents 01–05 | Game Director |
| M1 — Greybox | 5×10 board, 3v3, move/range/LOS, turn flow, win/loss, initial statuses, 3 classes, one ritual | M0 contracts; technical architecture | Deterministic scenarios pass; illegal commands rejected; phone landscape board readable | Technical Lead | Game Director |
| M2 — Vertical slice | One arena, 3 standard enemies + mini-boss, one ritual, battle UI, basic animation, five equipment slots with test items, local save | M1 | End-to-end playable mission; UI previews match simulation; save/load evidence | Technical Lead + design owners | Game Director |
| M3 — Content expansion | Campaign slice; 8–10 working classes then 10–12 public target; gear, enemies, progression, AI | M2; production estimates | Content/balance review; distinct classes, counterplay, mobile session/readability checks | Design owners + Technical Lead | Game Director |
| M4 — LAN release candidate | 1v1 host/client, discovery, validation, reconnect, synchronization | M0 protocol decisions; M1 stable state/commands | Two-device LAN evidence; invalid command and reconnect tests | Technical Lead | Game Director |
| M5 — Release polish | Localization, accessibility, optimization, device matrix, audio, release build | M3 and M4 | Acceptance criteria in GDD §24; release review | Technical Lead + Art/UI | Game Director |

## Cross-team contracts
- Simulation is authoritative for legality and BattleState; UI and animation are presentation only.
- Axial coordinates, targeting, status timing, activation flow, command/event schema, class data and ritual validation must be shared across AI and LAN.
- Design approvals precede broad implementation. Technical Lead may propose implementation changes through a written impact proposal.
- Product-level changes require Product Owner approval and updates to both GDD and DECISIONS.

## Current open questions
Carry forward DECISIONS.md open questions: LAN PvP vs co-op, alternate classes per hero, 2D vs cel-shaded 3D, minimum Android/reference device, tactical-card deck, and monetization. Do not block greybox where GDD says not to. Agents may add scoped questions in their deliverables.

## Design handoff status — 2026-12-15

| Contract / deliverable | Draft present | Director review |
|---|---|---|
| HEX_GRID_SPEC.md + COMBAT_RULES.md | Yes; includes 48 deterministic expected-outcome scenarios | Reviewed as prototype defaults. Seam/depth mapping is explicit. Simultaneous wipe = DRAW is a proposed default needing approval before lock; no simulator evidence yet. |
| VERTICAL_SLICE_CLASSES.md + CLASS_CATALOG.md + CLASS_BALANCE_MATRIX.csv | Yes; 3 detailed starter classes, 30-class architecture, matchup checks | Reviewed as balance proposals. Resource families, caps, scaling and numeric values remain TO TEST; reconcile shared status/cooldown semantics before implementation. |
| RITUAL_SYSTEM.md + RITUAL_CATALOG.md | Yes; schema, patterns, validation, 12 candidate rituals and 20 expected cases | Reviewed as design proposals. Align tags/costs with class schema; frequency limits and values remain TO TEST. Host validation awaits Technical Lead implementation. |
| WORLD_BIBLE.md + CAMPAIGN_OUTLINE.md + ENEMY_BESTIARY.md + BOSS_DESIGNS.md + DIALOGUE_EN.csv | Yes; four regions, 12 archetypes, 4 phased bosses | Reviewed for alignment with GDD §14; no product conflict found in sampled review. Localization and encounter tuning remain future work. |
| ART_BIBLE.md + UI_UX_SPEC.md | Yes; style/UI contracts, wireframes, asset/naming/QA materials | Reviewed against GDD §§17–18. Pipeline recommendation is provisional pending Technical Lead spike; device readability and production art remain unverified. |

**Gate result:** M0 design package is assembled for technical handoff and review, but not fully approved as implementation-locked contracts. The Technical Lead role is not connected in this workspace, so technical architecture, schema compatibility, engine pipeline comparison, and implementation evidence are outstanding. The design acceptance scenarios have not been run against an implementation. The only existing test report is a passing template JVM test, and no device checks are evidenced. Continue with a contract reconciliation pass before broad implementation.

## Engineering coordination update — 2026-12-16

Repository inspection found an Android/Java scaffold and data-driven class/ability/content models, plus a substantial `HexGrid`; it did **not** find a command resolver (`BattleSimulation`), playable Activity/renderer, AI, save, campaign, or LAN implementation. Existing source tests are template tests, not HEXBOUND acceptance evidence. The reported emulator/toolchain status is not independently represented by a repository artifact.

### Added gate before broad implementation

- **M0.5 — Engineering contract and pipeline spike:** create an ADR describing native Android greybox scope, production presentation options, Java core module boundary, command/snapshot/event APIs, target Android floor and device matrix. Reconcile phase model, LOS target semantics, pass-through paths, content schema, and data timing with design contracts. Owner: Technical Lead; review: Game Director + Art Director.
- **M1 — Playable loop:** use VERTICAL_SLICE_ACCEPTANCE.md VS-01–VS-16. Build only after M0.5 interface choices are reviewable; no large content expansion before command-to-event battle loop exists.

### Outstanding decisions

Do not treat the Java/native approach or Android API floor as product-approved yet. This review recommends approving Java for the simulation core and time-boxing native Android rendering as a greybox, while comparing Unity/another engine before production animation/VFX investment. Record final API-floor and production-pipeline decisions only after Technical Lead/Art Director evidence and Product Owner review.

