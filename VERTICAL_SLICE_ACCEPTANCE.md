# Vertical Slice Acceptance

**Purpose:** Define the first genuinely playable HEXBOUND build. The screen is not the slice; an end-to-end player-controlled battle is. This preserves GDD §§22–24 and tests real tactical decisions with temporary presentation assets.

## Slice boundary

### Mandatory for acceptance

1. Launchable Android landscape app on the agreed minimum Android version and at least one wider/cutout configuration.
2. One real 5×10 axial arena using `HexGrid`; visible/selectable cells with stable `(q,r)` mapping.
3. 3 player units vs 3 AI units; Knight, Pyromancer and Hunter as playable classes; three documented enemies can use existing class kits or a distinct basic AI profile.
4. Legal deployment and cell occupancy; move preview and committed movement.
5. Alternating activations and initiative display, one voluntary move and one main action per eligible unit, end-round/status timing, terminal win/loss.
6. Basic Attack, one functioning Defense, Ultimate charge and one Ultimate for each slice class, Passive behavior, class resource loop and at least four shared statuses per GDD Phase 1 (Burning, Marked, Shielded and one selected control/debuff).
7. At least one functioning AI opponent/team that submits legal commands through the same command/simulation interface, takes visible turns, and has no hidden bonuses.
8. One valid 2–3 participant ritual with displayed participants/geometry/cost, simulation-side validation, visible effect, and at least one invalid ritual rejection.
9. Five equipment slots available in the pre-battle flow, with at least two test items per slot as GDD §23 specifies. At least one equipped item must change a displayed or resolved combat value/effect so item changes are observable in battle. Other test items may use distinct documented modifiers; no decorative-only completion.
10. Battle HUD with active unit, initiative, HP/shield/status/resource/charge, legal actions, range/AoE/ritual previews, event explanations, confirmation/cancel before commit, readable on phone.
11. Local save and reload of relevant campaign state (slice mission unlock/result, roster/class choices, equipment and settings). Midbattle resume is excluded unless separately approved.
12. Temporary but coherent, full-color anime-fantasy presentation. No final content volume is required; temporary shapes/portraits are acceptable during the greybox gate if roles and state remain clear.

### Can wait until after the first playable gate

- Four-region/20-mission campaign content, all four final bosses, voiced dialogue, final production character models, full class roster beyond the three slice kits, specializations, full 2–7 ritual catalog, complete economy, production equipment art, multiplayer LAN, matchmaking, co-op, live operations, and final localization. These remain in the broader roadmap; they are not removed from product scope.
- Full roster/equipment/campaign screens can start as a compact slice flow; do not build unrelated collection depth before the battle loop works.

## Acceptance checklist

| ID | Feature / expected behavior | Inputs | Required output | Test conditions | Definition of Done / evidence | Source |
|---|---|---|---|---|---|---|
| VS-01 | App launch and landscape | Launch on agreed Android device/API | Battle setup or main menu appears, landscape safe areas respected | Cold start, process relaunch, 16:9 + wide/cutout | Installable build launches without crash; screenshots/video and device/API recorded; no critical controls under cutouts | GDD §4, §17; UI_UX_SPEC |
| VS-02 | Board mapping | Tap logical cells | Touch maps to displayed `(q,r)`; invalid/outside taps do nothing | All 50 cells; rotate/scale/camera if supported | Every displayed cell selects its correct coordinate; all 50 cells distinguishable | HEX_GRID_SPEC; §24 |
| VS-03 | Setup/deployment | Choose 3 heroes and legal initial positions | Scenario starts with unique in-bounds cells on correct sides | Duplicate, out-of-bounds, wrong-side, valid 3v3 | Valid setup succeeds; each invalid setup rejects with reason; no overlapping units | COMBAT_RULES; GDD §7 |
| VS-04 | Movement | Select active unit, destination | Reachable cells preview; accepted move updates position once | Near/far, occupied, terrain blocked, pass-through off, invalid destination | State and HUD agree; rejected move has no partial state change/action spent; path respects shared grid rules | HEX_GRID_SPEC; COMBAT_RULES |
| VS-05 | Initiative and activation | Start round; act/pass | Correct order is shown and alternating-side policy is followed | Speed tie, unit death before activation, one side depleted | Each eligible living unit activates at most once; displayed order matches simulation events | COMBAT_RULES; GDD §8 |
| VS-06 | Basic attack | Active unit selects legal target | Correct class basic attack resolves once with events | In/out of range, LOS blocked/open, ally/enemy legality, target death | Legal effects and damage match preview; illegal target rejected; no duplicate resolution | VERTICAL_SLICE_CLASSES; COMBAT_RULES |
| VS-07 | Defense/passive/resource | Use class defense and trigger passive/resource | Shield/intercept/control/resource changes match class data | At least one normal and one boundary case per class | All three classes demonstrate their distinct kit; values/events are traceable to data | VERTICAL_SLICE_CLASSES; game_content schema |
| VS-08 | Ultimate | Build charge through allowed actions; use at cap | Charge shown; Ultimate becomes legal at declared threshold and resolves | Underfunded, ready, cooldown/target invalid | Underfunded/restricted command rejects; ready Ultimate resolves once with expected target/effect | VERTICAL_SLICE_CLASSES; COMBAT_RULES |
| VS-09 | Status lifecycle | Apply statuses by skill, end/start turns | Icons, duration, stacks and effects update at specified timing | Tick/expire/dispel/refresh/control cases; death with status | Simulation and display agree; deterministic expected outcomes pass | COMBAT_RULES status matrix; game_content |
| VS-10 | Ritual | Choose valid participants and pattern; commit | Preview matches host/simulation validation; cost and effect resolve | Valid pattern; wrong count/tag/geometry/range/resource; participant moved/controlled/killed if interruption is supported | Invalid ritual cannot start or spend; valid ritual triggers once; participants/cost/effect shown in event history | RITUAL_SYSTEM; RITUAL_CATALOG |
| VS-11 | AI turn | Complete player action; AI responds | AI issues legal command using visible state and telegraphed skills | Empty attack range, blocked LOS, low HP, ritual threat, no legal attack | No illegal command or hidden stat bonus; decision/event log explains chosen action at debug level | GDD §16; COMBAT_RULES |
| VS-12 | Victory/defeat | Eliminate final enemy or player team | One terminal result and results screen; rewards/unlock are persisted | A wins, B wins, simultaneous terminal batch as approved | Exactly one terminal event; correct result; no extra activation after finish | COMBAT_RULES; GDD §§8, 24 |
| VS-13 | Equipment | Equip/unequip test items in five slots | Previewed stats/effects update and battle uses them | Two items/slot, empty slot, replace item | All slots usable; item ownership/slot restrictions valid; at least one equipment modification is proven in battle state/event | GDD §§5, 7, 17, 23 |
| VS-14 | Save/reload | Win/lose, alter roster/equipment/settings, restart app | Intended local progress restores without partial battle corruption | Fresh save, overwrite, app kill/relaunch; invalid/old schema handling | Persisted values match; corrupted/unknown schema fails safely; no midbattle data silently treated as campaign progress | GDD §20.4, §23 |
| VS-15 | Preview and event log | Select move/skill/ritual; resolve effect | Previews explain expected legal targets/effects; event log records resolution/rejection | Blocked LOS, AoE edge, shield/damage, status, ritual | Preview uses same rules validator; events are ordered/stable; color never sole signal | UI_UX_SPEC; GDD §§17, 20.3 |
| VS-16 | Performance and readability | Play complete battle on reference devices | Stable interactions and readable board | Minimum supported device, 16:9 and wider/cutout; 3v3 now, stress 7v7 later | Record frame time/observed performance, memory/crash results and captures; Product/Tech review acceptance | GDD §§4, 7, 17, 18 |

## Required test evidence

- Automated JVM tests for all geometry rules and deterministic command/state scenarios, including rejection atomicity, status timing, activation fairness, ritual validation/interruption and terminal outcomes.
- Android instrumentation tests for launch, orientation/safe areas, touch-to-cell mapping, save/reload and one end-to-end battle path.
- A reproducible battle command log including content version and RNG seed; final state/event assertions.
- Manual captures or recording on a 16:9 phone and a wider/notched device, plus a short playtest noting whether movement, range, status, and ritual previews are understood.
- Build artifact/version, device model/API, test command/results and known defects recorded. A passing template test or visible button does not satisfy acceptance.

## Definition of Done for the slice

The build is accepted only when VS-01–VS-16 are evidenced or an explicit Product Owner-approved deferral is logged in DECISIONS.md. Any deferred item must state the reason, gameplay purpose preserved, affected documents/systems, owner and return milestone. No critical crash, illegal action accepted, preview/simulation mismatch, unrecoverable save corruption, or missing core battle mechanic is acceptable at this gate. Final art quality and the full campaign can mature later, but the prototype must already run the actual core tactical loop.
