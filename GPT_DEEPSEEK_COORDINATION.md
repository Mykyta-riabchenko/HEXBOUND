# GPT–DeepSeek Coordination

## Mission and authority

The shared GDD and accepted design contracts govern the product. GPT owns product direction and design approval; DeepSeek owns technical architecture and implementation. Both work from the same repository and preserve history. The current review is a design-side assessment; it does not claim that engineering changes or tests have occurred.

| Area | GPT — Game Design/Product | DeepSeek — Engineering |
|---|---|---|
| Product goals, scope, priorities | Accountable; proposes and approves design within Product Owner authority | Consulted; reports feasibility, cost and risks |
| Combat/class/ritual rules and balance | Owns requirements, examples, tuning intent, acceptance | Implements faithfully; proposes alternatives when blocked |
| World, enemies, art/UI intent | Owns source specs and reviews product fit | Implements technical surfaces/assets/pipelines; reports constraints |
| Architecture, modules, dependencies, build/device plan | Reviews against requirements and maintainability | Owns and documents technical choices |
| Simulation, AI, save, Android, LAN code | Reviews behavior and acceptance evidence | Owns implementation, automated tests, builds and bug fixes |
| Product scope change | Approves with Product Owner; updates GDD and DECISIONS | Must not silently narrow scope |
| Technical implementation change with no gameplay impact | Consulted on impact | May decide and record ADR/implementation note |
| Change with gameplay, UX, balance, platform reach or scope impact | Joint review; GPT recommends; Product Owner approval before adopting | Submits proposal and waits for decision before shipping altered behavior |

## Ownership of shared files

- `GDD_HEXBOUND.md`: product requirements; edits only through documented design change.
- `DECISIONS.md`: append-only decision history; do not rewrite previous choices. Record proposals/status separately from approved decisions.
- `COMBAT_RULES.md`, `HEX_GRID_SPEC.md`, `VERTICAL_SLICE_CLASSES.md`, `CLASS_CATALOG.md`, `RITUAL_SYSTEM.md`, `RITUAL_CATALOG.md`, `WORLD_BIBLE.md`, `CAMPAIGN_OUTLINE.md`, `ENEMY_BESTIARY.md`, `BOSS_DESIGNS.md`, `DIALOGUE_EN.csv`, `ART_BIBLE.md`, `UI_UX_SPEC.md`: design-side owners; implementation may flag conflicts but must not silently edit product rules.
- `PROJECT_PLAN.md`, `BACKLOG.md`, `AGENT_OWNERSHIP.md`: Game Director maintains cross-team sequence/status after owner evidence.
- Source under `app/`, build files and future ADR/technical documents: DeepSeek maintains; design review requests changes through an issue/proposal with exact paths/evidence.
- `VERTICAL_SLICE_ACCEPTANCE.md`: joint reference; GPT owns product behavior and acceptance, DeepSeek owns implementation evidence.
- `GAME_DIRECTOR_REVIEW.md`: GPT review record. `ENGINEERING_DESIGN_REVIEW.md`: GPT review of architecture/contracts, updated as engineering evidence arrives.

## Change proposal process

1. DeepSeek states the conflict/limitation and cites affected requirement plus source/code paths.
2. Present at least two options where feasible, with schedule/complexity, gameplay, device and migration trade-offs.
3. Identify the smallest prototype/spike or evidence needed; do not label unmeasured assumptions as facts.
4. GPT reviews gameplay and acceptance impact and recommends an option.
5. Product Owner approval is recorded in `DECISIONS.md`; update GDD/spec only if the product rule changes.
6. DeepSeek implements behind the approved contract, adds automated tests/build evidence and reports modified files.
7. GPT reviews behavior against acceptance scenarios; unresolved gaps remain open, not “complete.”

Urgent implementation details that do not alter user-visible behavior may proceed under technical ownership, with an ADR. Never use a technical ADR to silently alter balance, timing, controls, platform reach or feature scope.

## Communication/status format

Use one concise update per milestone or blocking question:

- **Completed:** behavior and evidence, not class/file existence alone.
- **Files changed:** exact paths.
- **Decisions made:** IDs/approval source; distinguish proposal from accepted decision.
- **Assumptions:** labeled and time-bounded.
- **Blockers/risks:** owner and required response.
- **Tests/evidence:** commands, result, device/API/build or deterministic scenario IDs.
- **Next tasks:** three or fewer, ordered by dependency.
- **Approvals needed:** exact decision and consequence of waiting.

No message should claim “toolchain/emulator working,” “feature complete,” “LAN verified,” or “polished” without reproducible evidence attached to the shared repository or report.

## Current coordination state

The handoff reports that Android tools/emulator work and that Unity is not installed; repository evidence does not independently confirm those environment facts. The workspace contains Java core/data scaffolding, but no battle resolver or UI loop was found. GPT's read-only audit found API 36 configured as `minSdk`, while the GDD's current default is Android 10+/API 29. DeepSeek should acknowledge these findings, provide a technical ADR for the chosen prototype/presentation path, and resolve the target-device floor before significant UI/content investment.
