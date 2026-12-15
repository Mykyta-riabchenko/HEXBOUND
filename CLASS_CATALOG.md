# Class Catalog (30-class architecture)

Status: template application, not balance lock. Class identity and signature actions follow GDD v1.1. Numeric effects, ranges, cooldowns and progression remain DEFAULT / TO TEST pending the three-class prototype. Shared contract: every class has one Attack, one Defense, one Ultimate, one Passive and one individual resource; use stable IDs and data-driven targeting/cost/effect fields. Skill specs inherit common legal-target, LOS, cooldown and status rules from COMBAT_RULES.md once approved. Launch target remains 10–12 polished classes; listing all 30 preserves architecture and identity.

## Resource families (proposed 5)

| Family | Class variants | UX loop | Guardrail |
|---|---|---|---|
| Momentum | Warrior Momentum, Duelist Combo, Gladiator Fame, Commander Morale, Strategist Tactics | Earn through successful action, positioning or team protection; spend on tactical payoff | Per-activation gain cap; no ally-generated recursive loops |
| Elemental | Mage Mana, Pyromancer Heat, Cryomancer Cold, Stormcaller Charge, Runologist Rune Marks, Graviturgist Gravity Charge | Earn from matching element/action; spend to enhance spell/control | Per-class cap and explicit expiry; no universal mana pool |
| Focus | Assassin Marks/Combo, Hunter Hunt Marks, Ranger/Sniper Focus, Trapper Charges | Build through target setup, aim, or trap placement; spend on precision | Limit mark stacks and repeated gain per activation |
| Support | Priest Grace, Bard Notes, Alchemist Reagents, Druid Nature Energy, Oracle Prophecy, Chronomancer Time Energy | Earn from healing, varied actions, prediction, or waiting; spend on mitigation/support | Healing and foresight have per-round limits; no infinite sustain |
| Bond / Construct | Summoner Bond, Necromancer Souls, Puppeteer Strings, Spirit Medium Bond, Engineer Parts, Ritualist Ritual Energy | Earn through active summon/link/device/ritual state; spend on those systems | Shared summon/object caps; death triggers capped; rituals remain interruptible |

Resource labels remain class-specific in UI; family grouping is for teaching and implementation, not a shared pool. Proposed universal safety rails: cap gains per activation, cap active summons/constructs, no resource gain from self-inflicted damage, and no trigger from recursively generated events.

## Roster reference

| # | Class | Role / recommended depth | Resource | Attack / Defense / Ultimate / Passive identity | Counters and synergies |
|---:|---|---|---|---|---|
| 1 | Warrior | flexible melee / Midline A | Momentum | Slash / Battle Stance / War Fury / ally-adjacency bonus | Kite or control; pairs with Knight protection |
| 2 | Knight | protector / Frontline | Resolve | Shield Bash / Intercept / Impenetrable Fortress / adjacent-ally defense | Displacement and spread formations; protects ritual setup |
| 3 | Berserker | low-HP bruiser / Frontline | Rage | Breaker / HP-for-defense Frenzy / Blood Harvest / low-HP damage | Focus fire or kite; support healing stabilizes risk |
| 4 | Duelist | isolated-target specialist / Midline A | Combo | Double Lunge / frontal Parry / Last Dance / isolated bonus | Bodyguard adjacency; Mark helps secure focus target |
| 5 | Gladiator | surrounded tank / Frontline | Fame | Sweeping Strike / Arena Guard / Arena Challenge / gain Fame under pressure | Ranged focus/spread; Knight enables durable lane hold |
| 6 | Mage | general caster / Support B | Elemental (Mana) | Arcane Bolt / Mana Shield / Arcane Explosion / prepare while stationary | Flank or interrupt setup; appreciates Knight screen |
| 7 | Pyromancer | AoE and zone pressure / Support B | Heat | Fireball / Flame Mantle / Firestorm / bonus to Burning | Spread, cleanse, LOS blockers; Hunter marks focus targets |
| 8 | Cryomancer | slow/control / Support B | Elemental (Cold) | Ice Shard / Ice Armor / Eternal Winter / bonus vs slowed | Control resistance and ranged pressure; setup for area rituals |
| 9 | Stormcaller | chain damage / Support B | Elemental (Charge) | Lightning / Electric Field / Wrath of Heaven / chain empowers next hit | Spread units and avoid chain adjacency; Mark creates priority |
| 10 | Runologist | prepared cell control / Support A/B | Elemental (Rune Marks) | Rune Bolt / Ward Rune / Grand Inscription / adjacent runes empower | Displacement clears setups; Engineer may defend rune cells |
| 11 | Assassin | priority elimination / Midline A | Focus (Marks/Combo) | Deadly Cut / Smoke Veil / Execute / flank or isolation bonus | Bodyguard, shields, reveal; Knight and Priest protect targets |
| 12 | Hunter | mark and companion / Midline B | Focus (Hunt Marks) | Marked Shot / Faithful Companion / The Hunt / bonus vs Marked | Cleanse, LOS denial, focus Hunter; Pyromancer exploits marks |
| 13 | Ranger | mobile lane control / Midline B | Focus | Piercing Arrow / Retreat / Volley / reposition then attack | Obstructions and pinning; benefits from Knight-created space |
| 14 | Sniper | long-range precision / Support B | Focus | Aimed Shot / Take Aim / Lethal Shot / clear-LOS range bonus | Flank, LOS blockers, displacement; Commander protects aim turns |
| 15 | Trapper | path denial / Midline B | Focus (Trap Charges) | Throwing Knife / Snare Trap / Killing Ground / stronger vs rooted/marked | Scouts and alternate routes; Cryomancer funnels movement |
| 16 | Priest | healing/cleanse / Support B | Support (Grace) | Light Beam / Blessing / Divine Intervention / stronger on low HP | Burst beyond heal cap, silence; Knight buys sustain time |
| 17 | Bard | area buffs / Support A | Support (Notes) | Sonic Wave / Melody of Resolve / War Symphony / adjacent aura | Separate formation, disrupt concentration; Commander overlaps buffs (diminishing returns) |
| 18 | Alchemist | debuff and delayed sustain / Midline B | Support (Reagents) | Acid Flask / Regeneration Potion / Grand Experiment / varied-action reagents | Cleanse/pressure setup; pairs with control and predictable boss phases |
| 19 | Druid | roots and healing zones / Support A | Support (Nature Energy) | Entangling Roots / Living Bark / Forest Spirit / adjacent plants empower | Displacement and object removal; roots support traps/rituals |
| 20 | Oracle | telegraph foresight / Support B | Support (Prophecy) | Foretold Strike / Foresight / Fate Shift / reveal some AI telegraphs | Bait limited prevention; synergizes with slow planning actions |
| 21 | Summoner | temporary helper control / Support A | Bond (Summon Bond) | Arcane Projectile / Guardian Summon / Summoning Army / capped summon scaling | AoE and summon cap; Knight protects summoner |
| 22 | Necromancer | bounded fallen-unit resource / Support B | Bond (Souls) | Necrotic Bolt / Bone Shell / Army of the Dead / capped death gains | Deny eligible bodies and pressure; summons must expire and cap |
| 23 | Puppeteer | linked manipulation / Midline B | Bond (Strings) | Pain Strings / legal ally Swap / limited boss-weakened Puppet / link interactions | Break range/link, cleanse; Graviturgist displacement creates payoff |
| 24 | Spirit Medium | spirit protection/helper / Support A | Bond (Spirit Bond) | Ghost Strike / Guardian Spirit / Ancient Spirit / bounded fallen-ally benefit | Remove spirit or pressure owner; pairs with Priest without death-farming |
| 25 | Engineer | devices and barriers / Support A | Bond (Parts) | Mechanical Bolt / Automated Barrier / War Machine / connected constructs strengthen | Clear devices and force movement; Runologist shares cell-control needs |
| 26 | Commander | team formation / Midline B | Momentum (Morale) | Command Strike / Hold Formation / Coordinated Assault / maintain formation | Break pattern and interrupt; avoid extra-attack recursion or ultimate reuse |
| 27 | Strategist | ally reposition / Midline B | Momentum (Tactics) | Tactical Strike / bounded ally Reposition / Perfect Plan / preset-formation bonus | Punish grouped destination; enables rituals but costs action/economy |
| 28 | Chronomancer | initiative / Support B | Support (Time Energy) | Temporal Pulse / delay-or-weaken / limited Rewind / energy from waiting | Cannot indefinitely deny activations; pair with slow telegraphed setup |
| 29 | Graviturgist | displacement / Midline B | Elemental (Gravity Charge) | Gravity Strike / Weightlessness shift / bounded Black Hole pull / reward successful displacement | Anchor/brace, collision limits; traps and AoE exploit clustering |
| 30 | Ritualist | ritual enablement / Support B | Bond (Ritual Energy) | Sigil of Ruin / Sigil of Unity / Great Sacrifice / lower cost or improve stability | Displacement, interruption, forced movement; Knight/Strategist protect setup |

## Data schema minimum

`classId`, `displayNameKey`, `roleTags[]`, `recommendedDepth[]`, `resourceId`, `resourceCap`, `statsByLevel`, `attack`, `defense`, `ultimate`, `passive`, `animationSetId`. Every ability includes `abilityId`, target team/type, min/max range, LOS rule, area template, power/effect IDs, resource cost/gain triggers, cooldown/charges, status duration/stack policy, telegraph, and invalidation behavior. Runtime validates; UI preview consumes the same area and target query. Balance values live in data, not behavior branches.

## Balance safeguards and open items

- Control: Frozen/Stunned/Rooted have common diminishing-return or immunity windows (Agent 01 contract); bosses reduce control rather than blanket-ignore classes.
- Summons/constructs: propose max 2 controllable objects per owner; cap active allied summons; expiry cannot activate if owner's faction has no legal turn. Needs combat-rule approval.
- Healing: proposed per-target maximum 30% max HP from a single action; delayed healing may not exceed missing HP and cannot revive. TO TEST.
- Execute: never guaranteed instant kill; apply a threshold bonus or capped extra damage only.
- Extra-attack effects: no chained extra activations, no free ultimate, and each target can be hit at most once per ability unless the ability explicitly describes a bounded multi-hit.
- Open: specific 30 class level curves, resource costs, and damage numbers depend on vertical-slice telemetry; select 10–12 launch classes after cost/readability review. Formal targeting, status ticks and cooldown boundaries depend on COMBAT_RULES.md.

Status report: completed CLASS_CATALOG.md and proposed five resource families. Assumptions: class summary fantasy follows GDD; roles/depth and counters are starting guidance. Dependencies: shared combat/status/action contracts and ritual schema. Acceptance evidence: 30 entries each state role/depth/resource/actions/passive/counter-synergy; safeguards address control locks, summons, instant kills, unlimited healing. Approval needed: family grouping, summon cap, healing cap, and launch roster.
