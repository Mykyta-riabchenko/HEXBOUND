# HEXBOUND — Game Design Document

**Version:** GDD v1.1 (English handoff)  
**Platform:** Android, landscape, touch-first  
**Genre:** Anime-fantasy tactical, turn-based RPG  
**Modes:** Offline single-player campaign vs AI; local Wi-Fi multiplayer  
**Status:** Core concept and defaults defined; combat numbers require prototyping.

## 0. Document rules

This GDD is the single source of truth. If an agent prompt conflicts with it, follow the GDD and escalate the conflict to the Game Director.

- **LOCKED:** approved direction; change only with Product Owner approval.
- **DEFAULT:** recommended starting point; alternatives require rationale and impact analysis.
- **TO TEST:** validate through prototype, playtest, or technical spike.
- **LATER:** outside the first playable build.

Agents must document proposals as: problem → options → trade-offs → recommendation → affected systems.

## 1. High concept

**HEXBOUND** is a colorful anime-fantasy tactical RPG. Players recruit distinctive heroes, assign each a class, equip five item slots, arrange a formation, and fight on a symmetrical hex battlefield. Victory depends on positioning, range, facing/attack lanes, class synergies, status effects, and joint rituals involving 2–7 allies—not stats alone.

Three core experiences:
1. **Pre-battle planning:** choose heroes, classes, gear, and formation.
2. **Tactical combat:** move across hexes, manage range and line of sight, exploit terrain and status effects, and choose activation order.
3. **Team rituals:** coordinate multiple heroes and their positions to trigger powerful, interruptible group abilities.

This is not primarily a card battler. Cards may be considered later as optional tactical modifiers, but combat is built around heroes physically occupying the board and using class abilities.

**Pitch:** Build a team of up to seven heroes, equip and position them on a hex grid, then defeat the enemy through class abilities, formation tactics, and rituals whose geometry matters.

## 2. Design pillars

- **Position is power:** frontline units hold space; duelists isolate targets; snipers benefit from distance; engineers need protected build locations; ritualists need specific patterns.
- **Every class changes decisions:** class affects preferred position, resource loop, actions, and team interactions—not only stats.
- **Gear creates builds:** items alter skills, status effects, range, triggers, and playstyle, rather than providing only flat stat increases.
- **Rituals reward coordination:** 2–7-unit rituals are the signature mechanic. They must be powerful, readable, and counterable.
- **Anime presentation, tactical readability:** expressive characters and spectacular effects must never hide turn order, target selection, danger zones, damage previews, or effect logic.

## 3. Audience and product constraints

- Audience: players of mobile tactical RPGs, turn-based strategy, and anime fantasy.
- Target session: 8–15 minutes per standard battle (**TO TEST**).
- Campaign must work offline, without account or server login.
- LAN play requires both devices on the same local network; internet must not be required.
- UI must support localization. Initial languages: English and Russian (**DEFAULT**).
- Keep content suitable for a teen audience. No graphic gore, explicit content, or sexualized depictions of underage characters.

## 4. Platform and technical baseline

**LOCKED:** Android-first, landscape, touch-first.

**DEFAULT:** Unity LTS + C# + URP, unless a technical spike provides a strong reason to choose otherwise. Keep battle simulation independent of Unity scenes and presentation code wherever practical.

Targets to validate on real devices:
- Android 10+ as the initial minimum (**DEFAULT; verify before release**).
- Stable 30 FPS on the minimum supported device; 60 FPS on stronger devices.
- Support 16:9 and wider landscape screens, including notches and safe areas.
- Design for phones, not tablets only.
- Keep up to 7 allies and 7 enemies readable.
- Avoid recurring allocations, expensive post-processing, and excessive particles.

Tech Lead chooses exact engine, packages, SDK, and build versions and records them in the project README/ADRs.

## 5. Core terminology

- **Hero / Unit:** player- or AI-controlled battle entity; visually a character or creature.
- **Species / Origin:** identity, appearance, base stats, and racial passive; distinct from class.
- **Class:** combat archetype with Attack, Defense, Ultimate, Passive, resource mechanic, and role.
- **Equipment:** five items that modify stats and/or abilities.
- **Formation:** hero placement before battle.
- **Hex:** one board cell.
- **Activation:** one unit's turn within a round.
- **Round:** cycle in which each eligible unit can activate once.
- **Ritual:** joint action by 2–7 allies with participant and/or position requirements.
- **Status:** temporary effect such as Burning, Frozen, Poison, or Shielded.
- **Telegraph:** visual warning of an upcoming area attack or prepared effect.

### Hero, class, and equipment separation

A hero owns its appearance, species/origin, base stats, and racial passive. Class defines combat role and skills. Equipment adds modifiers. A hero may unlock alternate classes through progression, but may use only one selected class per battle.

**DEFAULT:** one starting class per hero; alternate classes unlock later. Class and gear cannot be changed during combat.

## 6. Battlefield and hex geometry

### 6.1 Standard arena

**DEFAULT prototype:** a 5 × 10 axial hex grid: 10 columns of depth (`q = 0..9`) and 5 lateral rows (`r = 0..4`), for 50 cells total. Each side owns 25 starting cells.

Use axial coordinates as the source of truth:
- `q` = depth, left to right; `r` = lateral row.
- Side A starts in `q=0..4`; Side B starts in `q=5..9`.
- Side A zones: `q=0,1` Support; `q=2,3` Midline; `q=4` Frontline.
- Side B is mirrored: `q=5` Frontline; `q=6,7` Midline; `q=8,9` Support.

The rendered board must follow real hex geometry. Screen offsets must never affect game coordinates. Arena is symmetrical around the center. Maps may vary obstacles or width later, but must preserve the baseline depth logic unless a scenario explicitly says otherwise.

### 6.2 Five depth rows per side

From the center toward each team's own edge:
1. **Frontline (1 row):** tanks, Knights, Gladiators, Berserkers; first contact zone.
2. **Midline A (1 row):** mobile fighters, Duelists, Assassins, close-range mages.
3. **Midline B (1 row):** Hunters, Rangers, Alchemists, flexible units.
4. **Support A (1 row):** Summoners, Bards, Engineers, Druids.
5. **Support B (1 row):** long-range mages, Snipers, Priests, Necromancers, Ritualists.

These are recommended zones, not hard class restrictions. Any hero may occupy a free legal cell unless a map/scenario says otherwise. Skills and passives may reward specific depths.

### 6.3 Coordinate rules

Use axial or cube coordinates as the sole authority for hex operations. Never calculate adjacency from screen-space offsets.

Axial distance: `max(abs(dq), abs(dr), abs(dq + dr))`.

- Exactly six neighbor directions; use one shared implementation everywhere.
- Movement, range, AoE, line targeting, and pathfinding must use the same HexGrid module.
- Two normal units cannot occupy one hex.
- Summons, turrets, traps, and other objects must have explicit occupancy rules.

### 6.4 Movement and terrain

Each hero has a Movement value (hexes per activation). Movement follows adjacent, traversable cells. Special terrain may increase movement cost.

- Units block movement unless a skill explicitly allows passing through them.
- Obstacles may block movement, line of sight, or both.
- Knockback/pull moves a unit only if the destination is legal; otherwise apply a documented collision rule.
- Crossing the center line is allowed after combat begins by default; deployment is restricted to the team's own half (**TO TEST**).

### 6.5 Range and line of sight

Ranged targeting checks: hex distance, hex line of sight, target type (unit/area/line/chain/ally), and relevant obstacles. Do not add complex elevation or cover modifiers in v1. Large objects may block line of sight.

### 6.6 Cell overlays

Cells may show selected unit, legal movement, ability range, AoE, enemy danger zones, ritual pattern, obstacle/trap/building, or temporary cell status. Never communicate state by color alone: add outline, icon, or animation.

## 7. Team and formation

- Maximum team: **7 heroes**.
- Scenario minimum varies; early campaign usually uses 3–5, later missions 5–7.
- Before battle, choose each hero's class, equip five items, and set formation.
- During battle, units may reposition only under activation rules.
- Class, gear, and roster are locked after battle starts.
- Campaign may store multiple saved formations.

**TO TEST:** verify readability of 7 vs 7 on small phones. If crowded, use smaller teams for standard encounters while retaining 7-unit maximum for late-game and rituals.

## 8. Combat system

### 8.1 Core model

**DEFAULT:** turn-based combat with alternating side activations.

- Determine initiative at round start using Speed and modifiers.
- Alternate available activations between sides so one player cannot use all seven units before the AI responds.
- Each living unit may activate once per round.
- During an activation, a unit may move within Movement range, then perform one main action.
- Main actions: Attack, Defense skill, Special/Ultimate, team Ritual, or Guard.
- Movement included in a skill follows normal movement rules and does not grant another activation.
- After acting, a unit is Exhausted until the next round.

### 8.2 Round flow

1. Round start: tick/refresh statuses, apply periodic damage/healing, refresh cooldowns as defined.
2. Check victory, defeat, and scenario conditions.
3. Build the initiative queue; use a stable tie-break rule.
4. Alternate eligible activations between sides.
5. When no activations remain, resolve end-of-round effects and begin the next round.

If one side runs out of eligible units first, the other side may use its remaining activations.

### 8.3 Unit actions

- **Basic Attack:** usually free; range and effect depend on class and weapon.
- **Defense:** active skill that may shield, block, counter, protect an ally, move, trap, or change a state. It is a real alternative to attacking, not an automatic free action.
- **Ultimate:** powerful class skill unlocked by filling an individual charge meter. Charge comes from class-themed actions (damage dealt/received, healing, control, building use, souls, etc.). It should not be available every round.
- **Passive:** persistent class/hero rule; does not consume the main action.
- **Guard:** give up the attack for a temporary defensive bonus until the next activation or end of round.

### 8.4 Resources and cooldowns

Do not use one global mana pool for all heroes in the base game. Classes use individual resources such as Rage, Souls, Reagents, Notes, Parts, Time Energy, or Runes. Keep v1 to 4–6 understandable resource families; other classes may use variants.

Defense/Special skills may use round cooldowns, charges, or trigger limits. Show all restrictions on the skill button and tooltip.

### 8.5 Win and loss

Standard victory: eliminate all enemy combat units. Standard defeat: all player combat units are eliminated.

Campaign scenarios may add objectives: survive N rounds, defend an object, eliminate a commander, hold cells, interrupt a ritual, or defeat a boss before a limit. Eliminate all enemies remains the common baseline objective.

### 8.6 Telegraphs and fairness

Players and AI must receive clear warnings for AoE, target, known effect type/strength, danger cells, enemy Ultimate charge, ritual progress, and interruption windows. AI must not perform an untelegraphed hidden attack.

## 9. Status effects

Every status needs duration, stacking policy, source, tick timing, and interaction rules. Initial set:

| Status | Effect | Notes |
|---|---|---|
| Burning | Periodic fire damage | May spread or be amplified |
| Poison | Periodic damage | Capped stacks |
| Bleed | Periodic physical damage | Designer chooses movement/attack interaction |
| Frozen | Prevents movement or action | Strong control; resistance/limits required |
| Stunned | Loses/forfeits action | Short duration; high control value |
| Rooted | Prevents movement | Does not block all actions |
| Shielded | Absorbs damage | Separate shield HP |
| Vulnerable | Takes increased damage | Capped stacks |
| Marked | Takes bonus damage from certain attacks | Hunter/Sniper mechanic |
| Silenced | Blocks selected abilities | Does not block basic movement |
| Haste | Initiative/movement bonus | Limited duration |
| Weakened | Deals reduced damage | Show source |

Build one shared StatusEffect system with stacking and interaction tests. Do not implement effects separately inside each class.

## 10. Class system

### 10.1 Required class template

Each class specification must include role, recommended depth, resource, Attack, Defense, Ultimate, Passive, strengths, weaknesses, counters, synergies/anti-synergies, and animation/VFX/UI needs. No class should dominate in every situation; every strong mechanic needs counterplay.

### 10.2 Thirty-class catalogue

#### A. Martial classes

**1. Warrior —** flexible melee fighter. Attack: Slash, single-target physical hit. Defense: Battle Stance, reduce next incoming damage. Ultimate: War Fury, a multi-hit sequence against one or adjacent targets. Passive: small bonus near an ally. Resource: Combat Momentum from successful activations.

**2. Knight —** protector/interceptor. Attack: Shield Bash, damage and knockback. Defense: Intercept, take part of the next hit aimed at an adjacent ally. Ultimate: Impenetrable Fortress, shield allies in an area. Passive: more defense per adjacent ally. Resource: Resolve gained by blocking.

**3. Berserker —** high-risk fighter who thrives at low HP. Attack: Breaker, heavy hit. Defense: Frenzy, convert some HP into temporary defense/damage (exact formula TBD). Ultimate: Blood Harvest, strike adjacent enemies. Passive: damage rises as own HP falls. Resource: Rage.

**4. Duelist —** single-target specialist. Attack: Double Lunge, two hits on one target. Defense: Parry, reduce/cancel the next frontal attack and counter. Ultimate: Last Dance, a combo against a selected target. Passive: bonus against isolated targets. Resource: Combo built by consecutive hits on one target.

**5. Gladiator —** benefits from being surrounded. Attack: Sweeping Strike, hit adjacent cells. Defense: Arena Guard, briefly improve defense from multiple directions. Ultimate: Arena Challenge, taunt enemies in an area and gain a bonus when they hit. Passive: gain Fame by surviving damage. Resource: Fame.

#### B. Magic classes

**6. Mage —** general ranged caster. Attack: Arcane Bolt. Defense: Mana Shield, absorb some magic damage. Ultimate: Arcane Explosion, AoE at a selected area. Passive: strengthen a spell after preparing/staying still. Resource: Mana.

**7. Pyromancer —** fire and zone control. Attack: Fireball, damage plus Burning. Defense: Flame Mantle, return fire damage to attackers. Ultimate: Firestorm, ignite multiple cells. Passive: bonus damage to Burning targets. Resource: Heat from fire hits.

**8. Cryomancer —** slow and restrict movement. Attack: Ice Shard, damage and Chill. Defense: Ice Armor, shield and Chill attackers. Ultimate: Eternal Winter, slow/freeze an area with boss limits. Passive: extra effect against slowed targets. Resource: Cold.

**9. Stormcaller —** chain attacks and electric effects. Attack: Lightning, may jump to an adjacent target. Defense: Electric Field, trigger a counter-discharge under defined conditions. Ultimate: Wrath of Heaven, strikes several selected cells. Passive: chain hits empower the next discharge. Resource: Charge.

**10. Runologist —** rune preparation and cell control. Attack: Rune Bolt. Defense: Ward Rune, place a damage-reducing rune. Ultimate: Grand Inscription, activate all runes on the field. Passive: adjacent runes empower each other. Resource: Rune Marks.

#### C. Hunter classes

**11. Assassin —** eliminate priority targets. Attack: Deadly Cut, high critical potential. Defense: Smoke Veil, reduce targeting chance/grant evasion; not invulnerability. Ultimate: Execute, high damage to low-HP target. Passive: flank/isolated-target bonus. Resource: Combo or Assassin Marks.

**12. Hunter —** marks and pet. Attack: Marked Shot. Defense: Faithful Companion, pet intercepts part of next hit or occupies an adjacent hex. Ultimate: The Hunt, pet attacks all marked targets. Passive: bonus damage to Marked enemies. Resource: Hunt Marks.

**13. Ranger —** mobility and lane control. Attack: Piercing Arrow, travels through multiple targets in a line. Defense: Retreat, move to a free adjacent hex and evade. Ultimate: Volley, hit a line/cone of hexes. Passive: bonus after repositioning before an attack. Resource: Focus.

**14. Sniper —** long-range single-target damage. Attack: Aimed Shot, ignores part of defense. Defense: Take Aim, gain evasion/accuracy while stationary. Ultimate: Lethal Shot, powerful attack along a line. Passive: range/damage bonus with clear line of sight. Resource: Focus.

**15. Trapper —** traps and movement control. Attack: Throwing Knife. Defense: Snare Trap, place a trap on a nearby legal cell. Ultimate: Killing Ground, place several traps. Passive: traps are stronger against rooted/marked targets. Resource: Trap Charges.

#### D. Support classes

**16. Priest —** healing and cleansing. Attack: Light Beam. Defense: Blessing, heal or lightly shield an ally. Ultimate: Divine Intervention, team-wide heal and cleanse. Passive: stronger healing on low-HP targets. Resource: Grace.

**17. Bard —** team buffs through music. Attack: Sonic Wave. Defense: Melody of Resolve, reduce damage to allies in an area. Ultimate: War Symphony, improve team attack/initiative/resources. Passive: adjacent allies receive a small aura. Resource: Notes; note sequences strengthen effects.

**18. Alchemist —** potions and reactive mixtures. Attack: Acid Flask, damage and defense reduction. Defense: Regeneration Potion, delayed heal. Ultimate: Grand Experiment, selected powerful effect or controlled risk/reward effect; never fully random in competitive play. Passive: gain Reagents from using different action types. Resource: Reagents.

**19. Druid —** nature, roots, and healing zones. Attack: Entangling Roots, damage and Rooted/slow. Defense: Living Bark, absorb physical damage. Ultimate: Forest Spirit, create a healing area or summon a spirit. Passive: plant objects empower each other when adjacent. Resource: Nature Energy.

**20. Oracle —** foresight and outcome manipulation. Attack: Foretold Strike, delayed effect. Defense: Foresight, reduce an ally's next hit in advance. Ultimate: Fate Shift, cancel/mitigate one major negative event within strict limits. Passive: reveal some upcoming AI actions/telegraphs. Resource: Prophecy.

#### E. Summoning and construct classes

**21. Summoner —** creates combat helpers. Attack: Arcane Projectile. Defense: Guardian Summon, create a temporary defender on a free hex. Ultimate: Summoning Army, call several time-limited creatures. Passive: each active summon strengthens the next within a cap. Resource: Summon Bond.

**22. Necromancer —** uses fallen units as a resource. Attack: Necrotic Bolt. Defense: Bone Shell, shield strengthened by Souls. Ultimate: Army of the Dead, raise temporary minions from eligible sources. Passive: gain Souls when units die; no infinite scaling. Resource: Souls.

**23. Puppeteer —** links and manipulates movement/actions. Attack: Pain Strings, damage a linked target. Defense: Swap, exchange position with an ally if both cells are legal. Ultimate: Puppet, force an enemy to perform a limited basic action against a legal target; weakened against bosses. Passive: linked targets interact when one moves or takes damage. Resource: Strings.

**24. Spirit Medium —** spirit bonds and protective entities. Attack: Ghost Strike. Defense: Guardian Spirit, create a spiritual barrier. Ultimate: Ancient Spirit, summon a spirit that attacks/supports for several rounds. Passive: gain power from fallen allies without making intentional deaths the only viable strategy. Resource: Spirit Bond.

**25. Engineer —** turrets, barriers, and mechanisms. Attack: Quick Shot/Mechanical Bolt. Defense: Automated Barrier, place a defensive device on a cell. Ultimate: War Machine, deploy a temporary robot/turret. Passive: constructs strengthen when connected. Resource: Parts.

#### F. Tactical classes

**26. Commander —** supports team formation. Attack: Command Strike. Defense: Hold Formation, reduce damage to allies in a valid pattern. Ultimate: Coordinated Assault, selected allies perform limited extra attacks; cannot repeat Ultimates. Passive: bonus for maintaining formation. Resource: Morale.

**27. Strategist —** repositions allies. Attack: Tactical Strike. Defense: Reposition, swap two allies within a range limit. Ultimate: Perfect Plan, grant several allies a limited bonus to their next activation. Passive: benefits from a preset formation. Resource: Tactics Points.

**28. Chronomancer —** manipulates time and initiative. Attack: Temporal Pulse. Defense: Slow, delay or weaken an enemy's next activation without locking it out indefinitely. Ultimate: Rewind, restore part of an ally's HP/state to a recorded snapshot; cannot resurrect or undo the entire battle. Passive: gain Time Energy by waiting/skipping. Resource: Time Energy.

**29. Graviturgist —** moves units through gravity. Attack: Gravity Strike. Defense: Weightlessness, reduce/evade next hit and shift position. Ultimate: Black Hole, pull eligible enemies toward a central hex; bosses are shifted/weakened rather than fully controlled. Passive: bonus after successfully moving an enemy. Resource: Gravity Charge.

**30. Ritualist —** specialist in team rituals. Attack: Sigil of Ruin. Defense: Sigil of Unity, temporarily distribute/mitigate part of damage among linked allies. Ultimate: Great Sacrifice, powerful effect based on participant classes/positions, with explicit cost and counterplay. Passive: reduce ritual cost or improve stability. Resource: Ritual Energy.

### 10.3 Class balance rules

- Every class has at least one natural counter.
- No class is mandatory for every viable team.
- AoE/control Ultimates need telegraphs and counterplay.
- Control must not remove enemy turns for long periods.
- Summons have caps and lifetimes.
- Boss control effects may be reduced where needed, not made universally irrelevant.
- Balance by total contribution, not DPS alone.
- Early numbers are placeholders and must live in data, not code.

## 11. Equipment and builds

### 11.1 Five slots

1. **Weapon:** changes basic attack, range, damage type, or effect.
2. **Shield:** block, reflect, protect allies; may be unavailable with two-handed weapons.
3. **Hat:** magic power, focus, critical chance, initiative, or resource bonuses.
4. **Robe/Mantle:** defense, resistances, control resistance, regeneration.
5. **Accessory:** unique effect, synergy, or Ultimate modifier.

### 11.2 Item rules

Items need a clear purpose and meaningful trade-off. Avoid items that simply increase every stat. An item may change a skill, add a status, change target type, or modify a conditional passive. Show slot, rarity, level, core stats, and comparison with equipped item. Gear cannot be changed mid-battle.

### 11.3 Rarity and acquisition

**DEFAULT:** Common, Rare, Epic, Legendary. Rarity means distinctiveness/complexity, not automatic superiority.

Sources: mission rewards, bosses, quests, crafting, and in-game merchants. No required gacha/loot boxes in the base design. Monetization is undefined and must not be added without approval.

## 12. Ritual system — signature mechanic

### 12.1 Rules

A Ritual is a joint action by **2–7 allies**. Requirements may include class/type tags, elemental tags, adjacency, line, triangle, diamond, ring, star/custom geometry, a free center cell, sufficient resource/charge, and participants being ready.

### 12.2 Cost, risk, and interruption

- All participants spend their activation or become Committed until the ritual resolves.
- A ritual may be interrupted by killing, displacing, controlling, or using an explicit disruption effect against a participant, where specified.
- Before confirmation, show exact pattern, participants, cost, area, expected effects, and risks.
- **DEFAULT:** a team may complete at most one major ritual per round; test this limit.
- No ritual should automatically wipe a full enemy team without a response window.

### 12.3 Initial ritual examples

| Ritual | Units | Requirement | Effect |
|---|---:|---|---|
| Flame Circle | 2 | Two fire tags; adjacent cells | Area blast between participants |
| Sacred Union | 3 | Priest/light tag; triangle | Heal and cleanse allies in area |
| Black Seal | 3 | Necro/dark tags | Curse enemies in marked zone |
| Ice Prison | 4 | Cryo tag; diamond/contour | Slow and partially freeze an area |
| Ancient Awakening | 5 | Summoner + other tags | Temporarily summon an ancient creature |
| Eclipse | 6 | Mixed magic tags | Weaken enemies and alter the field for several rounds |
| Seven Seals | 7 | All alive; specific pattern | Powerful, long-prepared, highly counterable scenario effect |

Names and compositions are starting ideas, not final lore. Ritual Designer must create the full recipe, limit, and counterplay matrix.

## 13. Progression

### 13.1 Player and hero levels

- Player level unlocks chapters/modes and base features.
- Hero levels raise base stats and unlock improvements gradually.
- Class progression is separate from hero level; choose upgrades/modifiers at milestones.
- Main campaign must not require endless grinding.

### 13.2 Specializations

Plan three branches per class as long-term directions, not 90 full subclasses at launch. Examples: Warrior—Defender/Destroyer/Tactician; Knight—Guardian/Paladin/Shield Duelist; Berserker—Blooded/Unbroken/Roaring; Mage—Arcanist/Elementalist/Controller; Priest—Healer/Exorcist/Inquisitor; Summoner—Beastmaster/Demonologist/Constructor.

For first release, one specialization or two branches per class are enough; remaining branches belong on the roadmap.

### 13.3 Economy

- **Gold:** standard currency for items and basic upgrades.
- **Materials:** mission/boss crafting resources.
- **Hero XP:** character progression.
- **Class Tokens:** optional unlock currency for alternate classes/specializations.

Keep economy transparent. Do not add premium currency, ads, subscriptions, or payments without a separate product decision.

## 14. Story and world

### 14.1 Working story: Shards of the Seven Seals

The world of **Asteria** was protected by an ancient mechanism called the **Astral Nexus**. Seven Seals bound magical currents and kept creatures from the **Rift** out of the material world. During an unknown ritual, the Nexus was damaged and the Seals shattered. Regions began changing under unstable magic.

The player is a young tactician who can see links between creatures, elements, and hex patterns. They gather heroes, investigate the broken Seals, and attempt to restore the Nexus. The truth: the catastrophe was deliberate; someone tried to rewrite the boundaries between life, memory, and time.

Tone: adventure, mystery, friendship, heroic fantasy. Deliver story through short dialogue, illustrated scenes, and boss introductions; it must not interrupt the tactical loop with long cutscenes.

### 14.2 Campaign structure

**DEFAULT full campaign target:** 4 regions × 5 missions = 20 standard levels, plus 4 bosses and a prologue. This is a content estimate, not a commitment until production is scoped.

1. **Ashen Marches:** teaches core rules, Warriors, fire, and traps.
2. **Glasswood:** nature effects, poison, summons, and cell manipulation.
3. **Frozen Archive:** cryomancy, time, initiative control, and advanced patterns.
4. **Hollow Cathedral:** necromancy, 5–7-unit rituals, and final bosses.

Each region includes standard fights, a special-objective fight, an elite encounter, and a boss. Introduce one new mechanic at a time.

### 14.3 Bosses

Bosses are dedicated AI encounters with phases, large telegraphed actions, and special control rules. Do not invalidate entire classes with blanket immunity; prefer reducing control duration/strength.

## 15. Game modes

### 15.1 PvE campaign — launch requirement

- Fully playable offline.
- Chapter and level map.
- Win unlocks the next level; optional objectives provide extra rewards.
- AI teams reflect each level's theme.
- Replay rewards are limited resources/materials; replay must not be mandatory grinding.
- Difficulty modes: Story/Normal/Challenge (**TO TEST**; unlock flow TBD).

### 15.2 Local Wi-Fi multiplayer — product requirement

**Working assumption:** LAN means **1v1 PvP**: two players control opposing teams of up to seven heroes. Confirm this before freezing the network protocol. If the intended mode is co-op against AI, that is a separate Co-op PvE mode with different team ownership and turn rules.

Starting LAN mode: 1v1 PvP, each player controls one team of up to seven heroes.

Requirements:
- Both Android devices on the same local Wi-Fi network.
- One player hosts; the other discovers and joins.
- Discover via local service discovery (e.g. mDNS), with manual IP/room-code fallback.
- Host validates commands and authoritatively resolves BattleState.
- Transmit player commands, not frame-by-frame animation.
- Both clients receive the same BattleState/result after each command.
- Show a reconnect window after brief disconnect; if recovery fails, end match cleanly without corrupting campaign saves.
- No account, backend, or internet required.
- Friendly match options: preset teams, map, turn timer, boss rules on/off.

**LATER:** 2-player co-op boss raids, spectators, rematches, local tournaments.

### 15.3 Later modes

Challenge tower with modifiers, offline boss challenges, limited-roster mode, and LAN co-op PvE. Do not begin these until campaign, core combat, and LAN PvP work.

## 16. Enemy AI

AI must feel tactical without cheating.

1. **Basic:** chooses legal attacks against nearby/weak targets.
2. **Role-aware:** tanks protect threatened allies; Snipers keep distance; healers heal at thresholds; Trappers place traps on likely paths.
3. **Combo-aware:** uses Marks, Frozen targets, ritual threats, and synergies.
4. **Boss scripting:** phases, telegraphs, and unique actions.

AI evaluation should consider expected damage/kill chance, healing, protection, control, ritual threats, distance/line of sight, post-move danger, resource cost, and Ultimate readiness.

Difficulty is adjusted through team composition, parameters, information access, and planning depth—not hidden cheats. No undocumented accuracy/damage bonuses.

## 17. UI/UX and screens

### 17.1 Navigation

Main Menu; Campaign Map; Roster/Collection; Hero Detail; Equipment Inventory; Formation/Pre-Battle; Battle; Battle Results; LAN Lobby; Settings.

### 17.2 Pre-battle flow

Players must be able to choose up to seven heroes, assign classes, inspect class details, equip Weapon/Shield/Hat/Robe/Accessory, preview stat and ability changes, arrange the mini hex formation, see invalid slots/placements, and start battle.

### 17.3 Battle screen

- Board occupies most of the screen.
- Active unit is highlighted.
- HP, shield, statuses, and initiative are readable.
- Selected unit panel shows its three core skills.
- Ultimate displays charge.
- Skill selection previews range and AoE before confirmation.
- Activation queue is visible.
- Recent event log/explanations show why effects triggered.
- End/skip controls appear only when legal.

### 17.4 Accessibility and usability

Large touch targets; confirmation for rituals and irreversible actions; cancel selection before commit; adjustable animation speed/combat log; preview deterministic damage/effect conditions; never rely on color alone.

## 18. Art direction

### 18.1 Style

Colorful anime fantasy with manga-inspired ink linework. Combine expressive faces/emotions, crisp outlines and selective hatching, cel shading with soft secondary lighting, detailed hair/clothing/weapons, dynamic readable silhouettes, colorful magic, distinct team colors, and fantasy ruins/forests/temples/ice/fire biomes.

The user's manga image is a style reference for linework, facial expressiveness, and atmosphere only. Do not copy its characters, panels, dialogue, or exact designs. Final game must be full color and age-appropriate.

### 18.2 Color roles

- Allies: cool blue/cyan/purple indicators.
- Enemies: red/crimson indicators.
- Rituals: purple or gold by ritual type.
- Danger zones: high-contrast color plus warning symbol.
- Neutral interactable cells: light outline.

Keep colors consistent with the world and class. Do not turn the whole board into neon outlines.

### 18.3 MVP art package

- 10 class/hero concepts with portraits and full-body references.
- 10 battle models/sprites with required directions/states.
- 5 equipment-slot item families, expandable later.
- 4 base biomes for the full campaign; 1 for vertical slice.
- Vertical-slice enemies: 3 standard, 1 elite, 1 boss.
- VFX: basic attack, shield, heal, fire, ice, lightning, poison, summon, movement, ritual.
- UI icons for statuses, classes, equipment, and rituals.

### 18.4 Production approach

**DEFAULT:** 2.5D battlefield with isometric/tilted camera and either cel-shaded 3D characters or production-ready 2D skeletal sprites. Art Director and Tech Lead must run a short production spike comparing cost, readability, memory, and animation flexibility, then choose one pipeline. Do not mix incompatible styles casually.

### 18.5 Avoid

Unreadable silhouettes/tiny units; duplicate class silhouettes; excessive bloom; UI lost against background; random mixtures of realistic 3D, chibi, pixel art, and unrelated anime styles; placeholder imagery in release builds.

## 19. Audio and feedback

Distinct audio for unit/cell selection, skill use, hit, block, heal, critical hit, status, and round end. Rituals need a shared build-up plus participant-specific contributions. Short voice/emotional lines are optional and do not block MVP. Sound must never be the only signal for a critical event.

## 20. Development architecture

### 20.1 Suggested modules

- `Core`: IDs, events, config, logging.
- `HexGrid`: coordinates, neighbors, distance, pathfinding, line of sight, AoE.
- `BattleSimulation`: BattleState, rounds, activations, action resolution.
- `Units`: hero, origin, class, stats.
- `Abilities`: Attack/Defense/Ultimate, targeting, cost, cooldown.
- `StatusEffects`: duration, stacks, sources, event handlers.
- `Equipment`: slots, items, modifiers.
- `Rituals`: requirements, geometry, participants, interruption, resolution.
- `AI`: state evaluation and action selection.
- `Campaign`: chapters, levels, rewards, bosses.
- `Progression`: XP, levels, economy, unlocks.
- `LocalMultiplayer`: rooms, discovery, commands, host authority, sync.
- `UI`: screens, panels, localization, accessibility.
- `Presentation`: animation, VFX, audio, camera.
- `SaveSystem`: versioned local saves and migrations.

### 20.2 Data-driven design

Classes, items, abilities, statuses, rituals, enemies, and levels must be data-driven, not long hard-coded `if` chains. Every entity has a stable ID. Saves and network messages use IDs and command parameters, never UI display names.

### 20.3 Battle state and replayability

Simulation is separate from animation. BattleState contains positions, HP, shields, statuses, resources, cooldowns, initiative, ritual participants, RNG seed/state, and event history.

Player input becomes a `BattleCommand`, is validated, resolved by simulation, and emits `BattleEvent` records. UI displays state/events only; VFX must not change rules. LAN requires host authority and deterministic or serializable state.

### 20.4 Save system

Persist campaign progress, hero roster/XP, unlocked classes/specializations, inventory/gear, formations, settings, and schema version. Do not treat partial battle state as campaign progress unless separately approved. Add schema migrations.

## 21. LAN architecture

Preferred model: one Android Host and one Client. Host validates legal actions and authoritatively resolves the battle.

Protocol objects:
- `RoomAdvertisement`: ID, game version, room name, map, player slot.
- `JoinRequest`, `JoinAccept`, `JoinReject`.
- `MatchSetup`: map, rules, teams, seed.
- `BattleCommand`: player action, unit ID, ability ID, target hex/unit, sequence number.
- `CommandResult`: accepted/rejected and reason.
- `BattleStateSnapshot`: reconnect recovery.
- `BattleEventBatch`: presentation events.
- `MatchEnd`: result and reason.

Reliability:
- Check game version before match.
- Host validates every command; never trust client coordinates/results.
- Use sequence numbers and deduplication.
- Configurable turn timer.
- Handle leave/disconnect cleanly.
- Keep animation and authoritative BattleState in sync.

Mandatory spike: test discovery on real Android devices, Wi-Fi client isolation, version mismatch, and reconnect.

## 22. Production phases

**Phase 0 — Pre-production/architecture:** finalize GDD/terms; choose engine and 2D/2.5D approach; build hex prototype; test phone landscape UI; LAN discovery spike; prepare 3 test classes and 1 ritual.

**Phase 1 — Greybox combat:** 5×10 axial board; 3 allies vs 3 AI; movement/range/LOS; activation/initiative/win-loss; HP/shield/4 statuses; 3 non-final-art classes.

**Phase 2 — Vertical slice:** 8–10 playable classes in working content set; 1 biome, 5 normal levels, 1 boss; five equipment slots; 3–5 rituals; battle UI/basic animations; local save.

**Phase 3 — Content/progression:** expand to 10–12 launch classes; heroes, gear, chapters, rewards, specializations; improve AI, difficulty, and economy.

**Phase 4 — LAN release candidate:** 1v1 LAN PvP; host/client, discovery, reconnect, synchronization; test multiple Android devices/Wi-Fi networks.

**Phase 5 — Release polish:** optimization, localization, accessibility, audio, regression/device matrix, release build, privacy/permissions review, crash-reporting decision.

## 23. MVP scope

### First playable build — required

- Android landscape.
- 5×10 axial board.
- 3 playable heroes vs AI.
- 3 working classes: Knight, Pyromancer, Hunter (**DEFAULT vertical slice**).
- Each class: Attack, Defense, Ultimate, Passive.
- Movement, range, AoE, line of sight.
- Five equipment slots in UI; at least two test items per slot.
- One 2–3-participant ritual.
- One arena, 3 standard enemies, 1 mini-boss.
- AI, win/loss, local save.

### First public version — target, refine after vertical slice

Full campaign; 10–12 classes; up to 7 heroes per team; rituals for 2–7 participants (several small and one major); five gear slots and multiple builds; LAN PvP 1v1.

### Out of MVP

Online servers/global matchmaking; guilds/clans/chat; gacha/loot boxes/payment economy; ranked PvP/season passes; LAN co-op raids; 30 fully animated/balanced classes; user level editor; complex elevation/vertical board.

## 24. Acceptance criteria

**Hex Grid:** all six neighbors pass unit tests; distance matches axial metric; pathfinding avoids blocked cells; AoE/line targeting share one geometry implementation; selected visual cell matches BattleState coordinate.

**Combat:** each unit activates at most once per round; initiative order is displayed and resolved consistently; illegal targets/cells are rejected; death/control/movement cannot leave invalid unit states; win/loss triggers once.

**Classes/Gear:** every class has Attack/Defense/Ultimate/Passive/Resource; every skill defines targeting, cooldown/resource, and description; items modify only documented values; equipment changes recalculate stats/UI.

**Rituals:** wrong participant count is rejected; geometry is validated by simulation, not UI; a participant cannot take another action while committed; interrupt/kill/displacement resolves or cancels correctly; preview shows cost, participants, and effect.

**AI:** no illegal commands; uses threat and available skills; no hidden damage at the same difficulty; difficulty levels differ transparently.

**LAN:** two Android devices discover a room; Host rejects invalid Client commands; both clients reach identical BattleState after each command; duplicate sequence numbers are ignored; disconnect never corrupts campaign save.

**UI/Art:** landscape and safe areas supported; battle shows selected unit, HP, statuses, range, and queue; colors have shape/icon support; no placeholder in release build.

## 25. Main risks

| Risk | Why it matters | Mitigation |
|---|---|---|
| Too many classes | Content and balance cost | Prototype 3; expand to 8–12; architecture supports 30 |
| 7v7 on phones | Board becomes unreadable | Landscape, camera scaling, compact UI, device tests |
| Complex rituals | Players may not understand requirements | Pattern templates, previews, gradual tutorial |
| Excessive control | Turns become unusable | Diminishing returns/limits; boss-specific rules |
| LAN desync | Match breaks | Host authority, commands, validation, LAN spike |
| Inconsistent art | Looks like asset collage | Art Bible and asset review |
| Scope growth | MVP never finishes | Must/Should/Later; Game Director approves features |

## 26. Required agent deliverables

Each agent must provide working source files in the agreed structure, a launch/use README, changed-file list, decisions/assumptions, known issues/TODOs, tests and acceptance evidence. No empty stubs, fake buttons, or false success messages.

## 27. Project governance

1. GDD is the single source of requirements; escalate conflicts to Game Director.
2. Build working simulation/prototype before expensive final art.
3. Keep all game parameters data-driven.
4. UI is not the rules authority; `BattleSimulation` is.
5. LAN must not break offline play.
6. No monetization or online services without separate approval.
7. Every new feature needs purpose, cost, risks, and acceptance criteria.
8. Every class must create a distinct playstyle and remain counterable.

---

**End of GDD v1.1.** See `AGENT_PROMPTS.md` for role-specific work orders.
