# Vertical Slice Classes

Status: design proposal; all numeric values are DEFAULT / TO TEST. Shared formulas are deliberately provisional until combat rules and greybox telemetry exist.

## Shared level-1 model

Use normalized level-1 stats: HP 100, Attack 20, Defense 10, Movement 3, Speed 10, Ultimate charge 0/100. For each hero level above 1, proposed stat growth is HP +8, Attack +2, Defense +1; skill base values scale by `1 + 0.08 × (level − 1)`. These are starting values only; balance should compare equal-level units. Damage proposal: `max(1, floor(Power × (100/(100+Defense))))`. Shield absorbs damage before HP; no critical random rolls for these three starter kits. Equipment modifiers are additive after base growth. Accuracy is guaranteed when target is legal and visible.

### Shared action and charge rules

One activation per living unit each round; up to Movement movement then one main action. Basic Attack costs no class resource. Ultimate requires 100 individual charge, consumes all charge, then starts 3-round cooldown; charge gains are capped at 40 per activation and cannot trigger from self-damage, repeated hits on a shield, or summons. DEFAULT charge awards: deal damage 10, take HP damage 8, use class Defense 8, remove a status/protect an ally 8. Resource caps are 3 for Heat / Hunt Marks / Resolve. Main skill cooldowns stated in rounds; cooldown decrements at the start of the owner's activation. Status control uses the common status rules, with bosses subject to control limits.

## Knight

**Job / depth:** protector and bodyguard; Frontline (`q=4` Side A / `q=5` Side B), can deploy elsewhere. 100 HP / 20 Attack / 14 Defense / 3 Move / 8 Speed. Resource: Resolve, cap 3; gain 1 when an adjacent ally takes HP damage, max once per round; Intercepting prevents Resolve gain from shield-only damage. Role strength: deny focus fire and hold a lane. Weakness: low reach and modest damage when ignored. Counterplay: separate the Knight from allies, use displacement, attack from multiple lanes, or force its reaction before the main threat.

- **Attack — Shield Bash:** range 1, enemy unit, single target, requires clear adjacent cell; physical Power 22. Push target 1 hex directly away if the resulting cell is legal; otherwise no push and no collision damage. Generates 1 Resolve on hit, max 1/activation. No cooldown.
- **Defense — Intercept:** range 1, ally unit, single target; cost 1 Resolve, cooldown 2 rounds. Until the Knight's next activation, the first direct damage instance against the selected adjacent ally is redirected 50% to the Knight (round down); the remainder hits ally. Does not redirect area damage, damage-over-time, or damage already redirected. Ends if separation exceeds 1 hex. Reaction uses no additional activation.
- **Ultimate — Impenetrable Fortress:** self-centered radius 2, allied units only, AoE; cost 100 charge, cooldown 3 rounds; grant each ally 24 shield for 1 round. The Knight gains 32 shield. Does not stack: replace only if new shield is larger. Telegraph and preview affected cells.
- **Passive — Shieldwall:** gain +2 Defense per adjacent living ally, maximum +6; update immediately with occupancy.
- **Synergies:** Hunter mark focus and ritual formations benefit from protected setup. Anti-synergy: spread formations and displacement-heavy allies reduce adjacency bonus.
- **Art/UI:** bash windup and impact, clear push arrow, intercept tether from protected ally, gold/blue shield dome; icons for Resolve pips, redirect status, shield amount and duration. Readable kite shield silhouette; low camera shake.

## Pyromancer

**Job / depth:** ranged area damage and zone pressure; Support B, can deploy elsewhere. 82 HP / 23 Attack / 7 Defense / 3 Move / 10 Speed. Resource: Heat, cap 3; gain 1 when a fire ability deals HP damage, max 1 per activation. Weakness: fragile, short defensive uptime; counter with flank pressure, breaking LOS, or fire-resistant gear/status. Strength: pressure grouped enemies and punish enemies already Burning.

- **Attack — Fireball:** range 4, enemy unit or empty cell, radius-1 hex AoE centered on target cell; LOS required to center. Power 18 fire damage to each enemy in area; apply Burning for 2 owner-round ticks (DEFAULT tick at start of afflicted unit activation), 4 damage/tick. Allies take no damage. Gain 1 Heat if any target loses HP. No cooldown; cannot target outside board.
- **Defense — Flame Mantle:** self, no target; costs 1 Heat, cooldown 2 rounds. Until next activation, first adjacent attacker that deals direct HP damage receives 8 fire damage and Burning for 1 tick. Triggers once and cannot trigger on damage-over-time or another reflection.
- **Ultimate — Firestorm:** range 4, target cell, radius-2 AoE; LOS to center; consume 100 charge, cooldown 3 rounds. Enemies in affected cells take 24 fire damage and Burning 2 ticks. Each cell is affected once; no terrain ignition in v1. Preview exact cells and damage.
- **Passive — Kindling:** deal +4 damage with an attack to a target that currently has Burning, once per target per action. Does not refresh Burning duration.
- **Synergies:** Hunter's Mark lets team focus one target before Firestorm; Ritualist patterns can hold targets in telegraphed zones. Anti-synergy: allies that rely on close clustering are threatened by opponent area attacks; fire immunity negates status but not base damage (TO TEST).
- **Art/UI:** compact flame orb, range arc, hex-ring AoE preview, distinct Burning icon and remaining ticks, mantle flare with one-trigger indicator. Warm orange flame with bright center and dark outline, no persistent screen bloom.

## Hunter

**Job / depth:** ranged mark-and-focus specialist with companion protection; Midline B. 88 HP / 21 Attack / 9 Defense / 3 Move / 11 Speed. Resource: Hunt Marks, cap 3; gain 1 when Marked Shot hits an enemy without Marked, max once per activation. Strong setup and coordinated focus; weaker against cleanse, line-of-sight blockers, and rapidly shifting targets. Pet is a non-occupying visual companion in v1 to avoid extra unit/turn complexity.

- **Attack — Marked Shot:** range 5, enemy unit, single target, LOS; Power 19 physical damage; apply Marked for 2 rounds. Hunter and allied units deal +3 damage to that marked target (once per attack); no stacking. On legal hit against previously unmarked enemy, gain 1 Hunt Mark. No cooldown.
- **Defense — Faithful Companion:** range 3, ally unit including self, single target; cost 1 Hunt Mark; cooldown 2 rounds. Until the protected ally's next activation, reduce the next direct damage instance by 12. Does not trigger on periodic or area damage; companion does not occupy a hex, block movement/LOS, or trigger traps.
- **Ultimate — The Hunt:** range 5, select up to 3 Marked enemy units, LOS checked per target; consume 100 charge; cooldown 3 rounds. Companion strikes each selected unit for 20 physical damage; remove Marked from targets hit. If target becomes illegal before resolution, it is skipped; charge is still spent once committed. Cannot select same unit twice.
- **Passive — Pack Tactics:** +3 damage against Marked targets (included with Marked Shot's team bonus? Clarification: Hunter's own attacks get +3 total, allies +3 total; not additive twice). Hunter gains +1 Speed while at least one enemy is Marked, max +1.
- **Synergies:** Pyromancer can exploit focus fire, Knight helps Hunter retain safe line of sight; rituals with Hunter/Tracker tags may consume the Mark only if recipe says so. Counters: cleanse Marked, block LOS, pressure Hunter's Support, force movement/displacement.
- **Art/UI:** companion tracks Hunter outside cell occupancy; shot line and target Mark icon, distinct companion guard tether, ultimate multi-target selector with per-target LOS status and mark-consumption preview.

## Matchup and implementation checks

1. Knight Intercept redirects exactly half of one direct hit, floors split, and triggers once.
2. Knight Intercept expires at next activation and on separation >1.
3. Knight does not redirect AoE or periodic damage.
4. Shieldwall recalculates when ally becomes adjacent/leaves/dies; cap +6.
5. Fireball applies Burning once per target; ally units are excluded.
6. Fireball cannot pass through an LOS blocker to center cell.
7. Firestorm preview cell set equals simulation affected cell set.
8. Kindling adds exactly +4 once to a Burning target; no duration refresh.
9. Flame Mantle triggers at most once and cannot reflect reflected damage.
10. Hunter Marked Shot does not stack Marked or its bonus.
11. Marked is removed only when The Hunt hits, not when selected but invalidated.
12. Hunt Marks cannot exceed 3; one gain per activation.
13. Hunter pet has no occupancy, movement, LOS, or trap interactions.
14. All ultimates reject use below 100 charge / during cooldown.
15. On equal level, tests record damage dealt/taken, turns to KO, and defensive action value.

## Assumptions, dependencies, open questions

- Assumes Agent 01 formalizes LOS, Burning timing, status durations, shield absorption, and exact area radius semantics; terms above must be reconciled before implementation.
- Assumes one main action and move per activation, individual ultimate charge, and alternating side activations (GDD DEFAULT).
- DEFAULT: damage formula, skill numbers, stack behavior, status durations, cooldowns, charge awards, radius interpretation, pet non-occupancy. All require greybox tuning.
- Open: Can gear modify ally damage/skill range? What does armor penetration mean? Is fire resistance a v1 status/stat? What is the approved status duration convention (rounds versus owner activations)?
- Acceptance evidence: every skill declares target/range/LOS/AoE/cost/cooldown/effect; twelve matching rule checks above plus three-class data schema examples; playtest metrics required before balance lock.
