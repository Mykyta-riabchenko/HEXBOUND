# HEXBOUND — Decision Log v1.1

This file prevents agents from interpreting the concept differently.

## Locked decisions

| ID | Decision | Rationale |
|---|---|---|
| D-01 | Android-first | Primary platform is Android. |
| D-02 | Landscape | Hex battlefield and tactical panels need horizontal space. |
| D-03 | Offline PvE campaign vs AI | Main single-player mode uses levels, bots, and a short story. |
| D-04 | Hex grid | All positions and distances use hex coordinates. |
| D-05 | Five depth rows per side | 1 Frontline + 2 Midline + 2 Support. |
| D-06 | Five equipment slots | Weapon, Shield, Hat, Robe/Mantle, Accessory. |
| D-07 | Rituals use 2–7 units | Core differentiating mechanic. |
| D-08 | Full-color anime fantasy | Manga-inspired linework; final game is not monochrome. |
| D-09 | Offline single-player | Campaign works without internet or account. |

## Working defaults — validate before locking

| ID | Default | Validation |
|---|---|---|
| A-01 | LAN starts as 1v1 PvP | Product Owner must confirm whether “play with a friend” means duel or co-op PvE. |
| A-02 | Up to 7 heroes per team | Test readability on real phones; early missions may use 3–5. |
| A-03 | Standard board is 5×10 axial cells | Test cell size, movement, and camera on phones. |
| A-04 | Alternating side activations; one Move + one main Action per activation | Test pace and control. |
| A-05 | No shared team mana; classes use individual resources | Keep resource UX to 4–6 understandable families. |
| A-06 | First public version has 10–12 classes; architecture supports 30 | Validate production cost and animation/balance quality. |
| A-07 | Unity LTS + C# + URP | Tech Lead runs a spike and records exact versions. |
| A-08 | 2.5D cel-shaded 3D or 2D skeletal art | Art Director + Tech Lead compare production cost, readability, memory, and animation flexibility; choose one pipeline. |
| A-09 | 4 regions × 5 missions + 4 bosses | Re-estimate after vertical slice and content-team review. |

## Open questions — do not block greybox

1. Is LAN definitely 1v1 PvP, or is co-op PvE required in the first version?
2. Can each hero unlock alternate classes, or is class fixed? Current recommendation: choose from the hero's unlocked classes before battle; one class per hero per match.
3. Are characters 2D skeletal sprites or cel-shaded 3D? Compare production cost and readability.
4. What exact minimum Android version and reference device should be supported? Confirm at production start.
5. Is a shared tactical-card deck needed? Current recommendation: exclude from MVP; first build combat around heroes, gear, and class abilities.
6. Monetization is undefined. Agents must not add monetization without a separate approval.

## Change process

An agent submits: problem → options → pros/cons → impact on other modules → recommendation. Game Director reviews impact; Product Owner approves changes. Then update both GDD and this log.

## Coordination record — 2026-12-15

- Game Director created PROJECT_PLAN.md, BACKLOG.md, and AGENT_OWNERSHIP.md to organize the existing GDD scope.
- Agents 01–03 are preparing combat/grid, class, and ritual specifications against GDD v1.1.
- No new product decision is made by this record. Existing locked decisions, working defaults, and open questions above remain in force.

## Delivery state — 2026-12-15

Agents 01–05 have delivered their assigned design drafts in the workspace. Game Director reviewed them at document level against GDD v1.1 and DECISIONS v1.1. Status remains design-draft/reviewed; acceptance evidence requiring simulation, LAN host behavior, production art, or Android device checks remains outstanding. The Technical Lead is not connected in this workspace; technical coordination and the art pipeline spike are pending that handoff.

## Engineering review record — 2026-12-16

- **Proposal, not a locked product decision:** retain pure Java for the deterministic simulation core; keep native Android presentation time-boxed to a greybox until a documented renderer/pipeline spike compares native Android with Unity or a 2D engine. Rationale and migration boundaries: `GAME_DIRECTOR_REVIEW.md`, `ENGINEERING_DESIGN_REVIEW.md`.
- **Confirmed repository mismatch:** `app/build.gradle.kts` currently sets `minSdk = 36`; GDD §4 currently says Android 10+/API 29 as a default to verify. No target-floor change is approved by this note. Resolve through device/business requirements and record the result.
- **Implementation audit:** no BattleSimulation command resolver or playable Android Activity/UI was found; current tests are templates. Do not mark the vertical slice complete based on model/data presence.
- **New acceptance reference:** `VERTICAL_SLICE_ACCEPTANCE.md` defines the actual playable-loop gate. It does not remove any GDD scope; it separates first-playable requirements from later campaign/presentation breadth.
- **Open technical/design reconciliation:** `BattleState.Phase` versus ActivationSelection, LOS blocking-cell target semantics, pass-through path tie behavior, quick-only greybox ritual data versus 2–7 product scope, and provisional simultaneous-wipe DRAW rule.
