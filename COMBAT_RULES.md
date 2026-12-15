# HEXBOUND Combat Rules

Status: Prototype contract, **DEFAULT** unless marked **TO TEST**. Source: GDD v1.1 §§8–9, 24 and DECISIONS A-03/A-04. Simulation is authoritative; UI, AI, replay, and LAN Host must use these same validation and resolution rules. Numerical skill balance remains data-driven and is outside this contract.

## Battle state and command contract

`BattleState` contains round, phase, active side/unit, per-unit position/HP/shield/resources/statuses/cooldowns/charge/alive/committed/exhausted flags, terrain and board objects, initiative order, objective progress, deterministic RNG state, and event sequence. Commands express intent (`unitId`, `actionId`, optional destination/target IDs/cells, sequence); simulation validates against current state, resolves atomically, and emits accepted/rejected result plus ordered events. A rejected command has no state changes and does not spend action, movement, resource, cooldown, or RNG. Presentation never mutates state.

Phases: Setup → RoundStart → ActivationSelection → Activation (Move then MainAction) → RoundEnd → Finished. Setup validates roster and deployment. `Finished` is terminal. Victory/defeat/objective checks occur at setup completion, after every atomic command/effect batch, and round end; first terminal result is recorded once.

## Round and activation sequence

1. RoundStart increments round, applies start-tick statuses/periodic effects, expires statuses due before actions, refreshes per-round cooldowns/limits, then checks terminal objectives. **DEFAULT tick convention:** status applied in round R with duration N is active immediately; its round-start tick occurs at the start of each subsequent round and it expires after the Nth such tick. A status may override tick timing explicitly.
2. Build each side's eligible queue from living, unexhausted units. Sort each side by effective Speed descending, then stable unit ID ascending. Speed is snapshot for the round after start effects; changes during a round affect next round unless an explicit event says re-sort (default: never re-sort mid-round).
3. First side is the side whose next eligible unit has higher effective Speed. Tie-break: lower stable side ID (A before B). Thereafter sides alternate, choosing the next eligible unit from that side's queue. If a side has none, the other uses all remaining activations. Units killed/controlled before their queued turn are skipped according to control rules; no replacement activation is granted.
4. On activation, active unit may take one voluntary move (including no move), then one main action. Move and main action can be taken in either order only if action definition permits; **DEFAULT:** move precedes action. Movement granted by an action is part of that action and does not grant another activation. A unit may not voluntarily move more than once per activation.
5. Main action is one of basic Attack, Defense, Special/Ultimate, Ritual, or Guard. Passive effects are not actions. Validate and pay costs immediately before resolution. On successful action, mark unit exhausted. End activation after action/effect chain completes.
6. RoundEnd resolves end-tick effects, duration expirations due then, objective checks, and advances to next RoundStart if not terminal.

## Legal actions and movement

Every command must match phase, active unit/side, living and uncommitted unit, legal target/action, resource/cooldown/charge availability, board bounds, movement budget, occupancy, and ability targeting predicates. Error codes are stable (`WRONG_PHASE`, `NOT_ACTIVE_UNIT`, `UNIT_DEAD`, `UNIT_CONTROLLED`, `OUT_OF_BOUNDS`, `OCCUPIED`, `UNREACHABLE`, `OUT_OF_RANGE`, `NO_LOS`, `INVALID_TARGET`, `INSUFFICIENT_RESOURCE`, `COOLDOWN`, `ALREADY_ACTED`, `RITUAL_COMMITTED`). Rejected commands do not change state.

Movement follows `HEX_GRID_SPEC.md`. A controlled unit cannot voluntarily move; it may still use legal nonmovement actions unless status specifies action denial. Rooted blocks voluntary and action-granted displacement by default, but not attacks. Invalid destination rejects the move only; player may select another destination or pass. Once move is committed, it is not rolled back because subsequent main action is invalid. If active unit dies during a reaction before its main action, activation ends and unit is exhausted/dead.

Knockback/pull, occupancy, collision, pathfinding, range, line/AoE and LOS exactly follow `HEX_GRID_SPEC.md`. If an effect would displace a unit into an illegal cell, it stops at the last legal cell; no collision damage absent explicit ability data. Death immediately removes unit from occupancy and target eligibility; lingering statuses/effects follow their own source-removal rules.

## Actions, costs, and targeting

Attack/Defense/Ultimate definitions declare target relation/type, min/max range, shape, LOS requirement, costs, cooldown/charges, status interactions, and effects. Basic attacks may be free per class data. Defense consumes the main action. Ultimate requires its individual charge threshold. Guard consumes the main action and applies a declared temporary defense modifier through the end of the current round (DEFAULT; tune with data). Ritual is one main action by the initiator and follows ritual-specific contract; participants are reserved and cannot act while committed.

Target previews are pure queries over current state. At resolution, validate again; stale or illegal targets reject. Random effects draw only from stored deterministic RNG after validation and are recorded in events. Damage resolves in order: base calculation → attacker modifiers → target vulnerability/weakening modifiers → shields → HP → death. Heal is capped at max HP. Shield absorption is consumed before HP; separate shield instances consume oldest-first (creation sequence), unless source data defines priority. Any attack/effect batch completes in documented effect order before victory is checked.

## Status rules

Each status instance has stable ID, source, application round/order, remaining duration or charges, stacks/intensity, and data-defined tick phase. Resistance/immunity is tested before application; immunity rejects, resistance modifies magnitude/duration by configured factor, never silently converts to another effect. Dispel removes statuses explicitly tagged dispellable, oldest-first within selected family. Boss control resistance modifies duration/strength using encounter data, never blanket immunity by default. **DEFAULT:** repeated statuses follow table below; source death does not remove a status unless listed source-bound.

| Status | Default effect / stacking | Duration & tick | Control, immunity, dispel |
|---|---|---|---|
| Burning | Fire damage; refresh duration, retain strongest magnitude (no stack) | Start of affected unit's activation; expires after duration ticks | Boss duration resistance; dispellable; fire immunity blocks |
| Poison | Periodic damage; stacks to 3, each stack has own source/duration; added stacks refresh only their own timer | Round start | Poison immunity; dispellable |
| Bleed | Physical periodic damage; stacks to 3; no movement/attack rider in baseline | Start of affected activation | Bleed immunity; dispellable |
| Frozen | Prevents voluntary movement and main action | Until end of affected unit's next activation or duration ends; skip activation | Boss resistance; dispellable; freeze immunity |
| Stunned | Forfeits main action, movement allowed | Next activation only; then expires | Boss resistance; dispellable; stun immunity |
| Rooted | Prevents voluntary and forced movement; actions allowed | Duration ticks at round start | Root immunity; dispellable |
| Shielded | Shield HP pool; absorbs before HP | Shield lasts until depleted or declared duration expires | Not dispellable as status by default; cleanse may remove only if effect says so |
| Vulnerable | Increased incoming damage; refresh duration, retain strongest magnitude | Duration ticks at round start | Dispellable; cap magnitude in ability data |
| Marked | Enables specified bonus attacks; refresh, no stack | Duration ticks at round start | Dispellable; source-bound only if ability says so |
| Silenced | Blocks abilities tagged non-basic; basic attack/Guard remain legal | Duration ticks at round start | Dispellable; silence immunity |
| Haste | Initiative/movement bonus; refresh, strongest value only | Applied immediately; affects next round initiative, movement if active | Dispellable; magnitude cap in data |
| Weakened | Reduces damage dealt; refresh, strongest value only | Duration ticks at round start | Dispellable; magnitude cap in data |

Order priority for same timestamp: status tick → damage/heal → death/removal → expiry → victory check. Effects scheduled from a tick resolve in event sequence order. Applied status duration starts at application; it does not retroactively tick in the current phase unless its row explicitly says “immediately.” Control before activation: frozen skips move and action, stunned skips action but allows move; both mark exhausted when skipped. A skipped controlled unit is still considered its one activation for the round.

## Death, summons, victory, and disconnect

Death is immediate at HP ≤ 0: clamp HP to 0, emit death, clear occupancy and active targeting, cancel that unit's pending activation, and resolve source-bound effects. Summons use normal occupancy and activation eligibility only if their data grants activations; expiry removes them after the specified phase and frees the cell. Expiry never triggers ordinary death rewards unless configured. If ritual participant dies, ritual interruption rules cancel/resolve according to ritual schema; default is cancel before effect, release surviving participants, consume the initiator's action and costs, and emit interruption events.

After each atomic effect batch, evaluate standard elimination and scenario objectives. If both teams are eliminated in the same batch, result is **DRAW** (proposal/default needed: GDD does not define simultaneous wipe; this avoids side-order bias). Otherwise the surviving side wins. Objective priority: explicit scenario success/failure predicates first, then standard elimination. Terminal outcome fires once.

Disconnect is transport/session behavior, not a simulation turn effect. **DEFAULT:** Host pauses at a command boundary during the documented reconnect window; no command is fabricated. If recovery fails, match ends as forfeited by disconnected side; campaign save is not modified. Exact timeout belongs to LAN contract.

## Defaults, proposals, open questions

- **DEFAULT:** speed and stable ID sort within each side; higher next speed selects opening side; A wins ties. **TO TEST:** fairness and pace in 3v3/7v7.
- **DEFAULT:** control consumes that unit's activation when its turn arrives, avoiding extra activation grants.
- **DEFAULT:** simultaneous team wipe is a draw. GDD §8.5 is silent; alternatives are priority-side win or last damage attribution, both introduce order bias. Recommendation: draw. Affects match result, campaign encounter, LAN/UI.
- **TO TEST:** status tick windows, frozen/stun duration and control limits in prototype; final class values belong to ability data.
- **TO TEST:** disconnect grace duration with LAN owner.
- Dependencies: `HEX_GRID_SPEC.md`; Agent 02 ability data; Agent 03 ritual interruption contract; LAN Host command authority; UI event contract.

## Deterministic acceptance scenarios (expected results)

The following are design tests against the stated contract, not claims of executable test runs.

| # | Setup / command | Expected outcome |
|---:|---|---|
| 1 | `(0,0)` neighbor direction 0 | `(1,0)`, distance 1 |
| 2 | `(3,2)` neighbor direction 1 | `(4,1)`, distance 1 |
| 3 | `(3,2)` neighbor direction 2 | `(3,1)`, distance 1 |
| 4 | `(3,2)` neighbor direction 3 | `(2,2)`, distance 1 |
| 5 | `(3,2)` neighbor direction 4 | `(2,3)`, distance 1 |
| 6 | `(3,2)` neighbor direction 5 | `(3,3)`, distance 1 |
| 7 | Distance `(0,0)` to `(4,3)` | 7 |
| 8 | Query `(-1,0)` on standard board | Out of bounds; no cell |
| 9 | Side A setup unit at q=5 | Setup rejected |
| 10 | Side B setup unit at q=4 | Setup rejected |
| 11 | Reflect `(2,1)` across seam | `(7,3)`; valid board cell |
| 12 | Reflect adjacent pair by `(q,r)->(9-q,4-r)` | Pair remains distance 1 |
| 13 | Move cost 2 with budget 1 | Destination absent from reachable set |
| 14 | Shortest path equal-cost alternatives | Direction-ID lexicographic path selected |
| 15 | Friendly unit occupies destination | Move rejected `OCCUPIED` |
| 16 | Enemy blocks only route | Path cannot traverse occupied cell |
| 17 | Passing ability through unit, end beyond | Legal iff ability permits passing and destination free |
| 18 | Passing ability ends on occupied unit | Rejected `OCCUPIED` |
| 19 | Knockback toward occupied next cell | Target remains in current cell; no extra damage by default |
| 20 | Pull toward edge with requested 3 steps | Stops at last in-bounds legal cell |
| 21 | Swap where one final cell is blocked | Rejected atomically; neither unit moves |
| 22 | Target distance equals max range | In range if LOS/target predicates pass |
| 23 | Target one beyond max range | Rejected `OUT_OF_RANGE` |
| 24 | LOS has opaque intermediate cell | Rejected `NO_LOS` |
| 25 | LOS has unit only in intermediate cell | Allowed by default |
| 26 | Radius-1 AoE at board edge | Includes only in-bounds cells, no errors |
| 27 | Line ray reaches opaque terrain | Stops before opaque cell; no cells beyond |
| 28 | Two units setup on same cell | Setup rejected |
| 29 | Submit command for inactive unit | Rejected `NOT_ACTIVE_UNIT`; state unchanged |
| 30 | Submit illegal target | Rejected; costs/actions/RNG unchanged |
| 31 | Submit same rejected command again | Same rejection and same state |
| 32 | Unit moves then main action target invalid | Move remains; action rejected without consuming main action |
| 33 | Unit activates twice in round | Second activation unavailable; `ALREADY_ACTED` |
| 34 | Equal Speed units on same side IDs 4 and 9 | ID 4 precedes ID 9 |
| 35 | Side A and B opening candidates tie in Speed | Side A opens |
| 36 | Side A has no eligible unit, B has two | B takes both remaining activations |
| 37 | Unit frozen before its activation | No move/action; marked exhausted for round |
| 38 | Unit stunned before activation | May move, skips main action, marked exhausted |
| 39 | Rooted unit attacks at legal range | Attack legal; move/displacement unavailable |
| 40 | Status duration 1 applied during round | Active immediately; ticks/expires according to status row next eligible tick |
| 41 | Poison already at 3 stacks; apply another | Remains capped at 3; existing stacks unchanged except per-source refresh rules |
| 42 | Shield absorbs less than incoming damage | Shield depleted; remaining damage reduces HP |
| 43 | Two shield instances available | Oldest shield absorbs first |
| 44 | Damage reduces HP to zero mid-batch | Unit removed immediately; later effects cannot target it |
| 45 | Both teams eliminated in one atomic batch | Draw; terminal event emitted once |
| 46 | Summon reaches configured expiry | Removed at expiry phase; cell freed; no death reward by default |
| 47 | Ritual participant dies before ritual effect | Ritual cancels, survivors released, initiator costs/action consumed by default |
| 48 | Disconnect between commands | Host pauses at boundary; no simulated action or state mutation |

## Status report

- Completed: combat and geometry rule contract; 12-status matrix; 48 deterministic expected-outcome scenarios.
- Files changed: `COMBAT_RULES.md`, `HEX_GRID_SPEC.md`.
- Decisions made: explicit grid-to-zone mapping, tie-breaks, status defaults, rejection atomicity, collision behavior, simultaneous-wipe draw recommendation.
- Assumptions: axial board cells follow q/r bounds; battle results are simulation events; status durations are data-driven.
- Blockers: no technical or design blocker for greybox; listed TO TEST items require prototype.
- Tests/evidence: deterministic test specification included; no executable implementation exists in this design task, so scenarios are not run tests.
- Next tasks: Gameplay Engineer implement shared query/validation APIs; Class and Ritual Designers consume this contract; playtest initiative/status defaults.
- Approvals needed: Game Director review defaults; Product Owner approval if adopting simultaneous-wipe draw as a locked product rule.
