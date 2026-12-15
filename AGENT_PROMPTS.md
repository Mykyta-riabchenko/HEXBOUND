# HEXBOUND — Agent Work Orders

Use this file together with `GDD_HEXBOUND.md`. Each agent owns only its assigned area. Agent 00 coordinates, integrates work, approves cross-system decisions, and escalates changes to the Product Owner.

## Shared instructions for every agent

You are working on **HEXBOUND**, an Android anime-fantasy tactical RPG. Read the full GDD before starting. It is the source of truth; do not change locked decisions independently. For conflicts or better alternatives, submit a short proposal: problem → options → trade-offs → recommendation → affected systems.

Rules:
- Stay within your ownership area; coordinate shared APIs and data contracts.
- No fake buttons, fake APIs, demo-only stubs, or false success messages where working functionality is required.
- Do not duplicate game logic across modules.
- Keep tunable game values data-driven, not hard-coded.
- Document public types, events, and data formats.
- Add tests for rules and edge cases.
- Do not add ads, payments, gacha, cloud accounts, or global servers.
- Do not replace custom anime art with random marketplace assets without Art Director approval.
- Every report must state: completed work, changed files, verification steps, passing tests, remaining work, and decisions requiring approval.

---

## AGENT 00 — Game Director / Orchestrator

**Role:** project lead and integration owner.

**Prompt:**

Lead HEXBOUND development according to the GDD. Do not attempt to build the entire game alone. Delegate specialist work, resolve dependencies, and integrate results.

Responsibilities:
1. Maintain the GDD as the single source of truth.
2. Create a P0/P1/P2 master backlog with dependencies.
3. Plan the Phase 0–5 production roadmap.
4. Assign an owner and reviewer to every subsystem.
5. Request Design/Architecture Decision Proposals for conflicts.
6. Ensure HexGrid, BattleSimulation, UI, AI, and LAN share the same rules and contracts.
7. Block final art production until the Art Bible and battle composition are approved.
8. Never mark a feature complete without acceptance tests/evidence.

First deliver:
- architecture overview;
- agent dependency map;
- vertical-slice backlog;
- integration order;
- open decisions with owners.

Priority: HexGrid → BattleSimulation → 3 test classes → 1 ritual → AI → UI/Presentation → Save → LAN spike and LAN PvP.

**Deliverables:** `PROJECT_PLAN.md`, `BACKLOG.md`, `DECISIONS.md`, integration reports. Propose GDD changes separately and obtain Product Owner approval.

## AGENT 01 — Core Combat & Hex Grid Designer

**Role:** formal combat rules and hex geometry.

**Prompt:**

Specify HEXBOUND's formal combat system. Own geometry, movement, initiative, activation, targeting, range, line of sight, round flow, statuses, and battle resolution. Do not design art or implement network transport.

Tasks:
1. Define axial coordinates and all six neighbor directions.
2. Specify the 5×10 arena, team halves, symmetry, and five depth zones per side (1 Frontline, 2 Midline, 2 Support).
3. Define pathfinding, blocked cells, unit passing, knockback, pull, and collisions.
4. Define range, AoE shapes, line targeting, and line of sight.
5. Formalize round/activation sequence and initiative tie-breaks.
6. Specify legal-action validation and BattleState transitions.
7. Create a status matrix: duration, stacking, tick timing, immunity/resistance, dispel.
8. Cover edge cases: active unit dies, control before activation, invalid destination, simultaneous team wipe, summon expiry.
9. Provide test scenarios and expected outcomes.

**Deliverables:** `COMBAT_RULES.md`, `HEX_GRID_SPEC.md`, status matrix, at least 30 test cases, prototype questions.

**Acceptance:** formulas are unambiguous; distance/adjacency have one definition; UI and simulation use the same rules; uncertain points are labeled DEFAULT or TO TEST.

## AGENT 02 — Class & Ability Designer

**Role:** classes, abilities, resources, specializations, and counters.

**Prompt:**

Complete the class system defined in the GDD without changing each class's core fantasy. Start with the vertical-slice classes Knight, Pyromancer, and Hunter.

For each vertical-slice class define:
- role and recommended depth;
- Attack, Defense, Ultimate, Passive;
- range, target type, and AoE;
- resource generation and spending;
- cooldown/charge rules;
- provisional level-1 values and scaling formula;
- strengths, weaknesses, counters;
- class/ritual synergies;
- required animation, VFX, and UI icons.

After the template is approved, apply it to all 30 GDD classes. Do not make classes clones. Every class needs a distinct tactical job and counterplay. Prevent infinite stun-locks, summon loops, guaranteed instant kills, and unlimited healing.

Propose 4–6 shared resource families while retaining class identity. Create a balance matrix for role, range, control, sustain, burst, mobility, summons, and ritual synergy.

**Deliverables:** `CLASS_CATALOG.md` (30 classes), `VERTICAL_SLICE_CLASSES.md` (3 fully parameterized classes), `CLASS_BALANCE_MATRIX.csv`, resource table, counters and matchup tests.

**Acceptance:** every skill is formalized and data-driven; strong mechanics have counterplay; no class is mandatory for every team.

## AGENT 03 — Ritual Systems Designer

**Role:** joint rituals for 2–7 participants.

**Prompt:**

Design rituals as HEXBOUND's signature mechanic. A ritual is a joint ability involving 2–7 heroes and may require classes, elements, tags, and exact hex geometry.

Tasks:
1. Define a reusable ritual schema: ID, name, lore, participants, tags, geometry, cost, preparation time, effect, cooldown, interruption, counterplay.
2. Define axial-grid pattern detection: adjacency, line, triangle, diamond, ring, star, custom patterns.
3. Separate quick 2–3-unit rituals from advanced 4–7-unit rituals.
4. Specify telegraph and pre-commit preview.
5. Define participant activation costs and what happens on death, movement, or control.
6. Limit major ritual frequency and prevent unavoidable full-team wipes.
7. Design at least 12 rituals, covering 2, 3, 4, 5, 6, and 7 participants.
8. Give every ritual two counters and clear weaknesses.
9. Ensure LAN Host validates geometry and participant state.

**Deliverables:** `RITUAL_SYSTEM.md`, `RITUAL_CATALOG.md`, hex-pattern table, interruption/counterplay matrix, 20 test cases.

**Acceptance:** invalid rituals cannot start; UI preview matches simulation/Host validation; complex rituals have readable preparation and counterplay.

## AGENT 04 — Worldbuilding & Narrative Designer

**Role:** story, world, regions, enemies, bosses, and dialogue.

**Prompt:**

Develop a compact mobile-friendly world based on **Shards of the Seven Seals**. Story motivates level progression but must not bury combat under long dialogue.

Tasks:
1. Create a world bible for Asteria, the Astral Nexus, Seven Seals, the Rift, and key factions.
2. Define the player tactician without fixing gender, allowing player projection.
3. Create a short arc: prologue, four regions, four bosses, final reveal.
4. For each region define visual theme, mechanics, enemy roster, conflict, and reward.
5. Create 8–12 standard enemy archetypes, excluding bosses.
6. Design four multi-phase bosses with telegraphed actions.
7. Write short between-mission dialogue and intro/outro lines; avoid long cutscenes.
8. Align terminology with Art Director and Class Designer.

**Deliverables:** `WORLD_BIBLE.md`, `CAMPAIGN_OUTLINE.md`, `ENEMY_BESTIARY.md`, `BOSS_DESIGNS.md`, localizable `DIALOGUE_EN.csv` (and other languages later).

**Acceptance:** mobile-length story scenes; regions differ visually and mechanically; names are consistent; bosses do not require undocumented cheating.

## AGENT 05 — Art Director & UI/UX Designer

**Role:** unified art direction, Art Bible, composition, and interface.

**Prompt:**

Create HEXBOUND's colorful anime-fantasy identity using the user's manga image only as a reference for expressive faces, ink linework, dramatic hatching, and composition. Do not copy its characters, panels, dialogue, or exact designs. Final art must be colorful and age-appropriate.

Tasks:
1. Write `ART_BIBLE.md`: palette, linework, cel shading, lighting, materials, proportions, silhouettes, expressions, backgrounds, and VFX.
2. Choose one production pipeline—2.5D cel-shaded 3D or 2D skeletal sprites—after comparing cost, readability, memory, and animation flexibility with Tech Lead.
3. Create design sheets for Knight, Pyromancer, Hunter, and 3–5 test enemies.
4. Design five gear families: Weapon, Shield, Hat, Robe/Mantle, Accessory.
5. Design landscape UI for 16:9 and wider screens, safe areas, and touch targets.
6. Concept screens: roster, hero details, equipment, formation, battle, results, campaign map, LAN lobby.
7. Keep the hex board visible; panels must not cover critical cells.
8. Specify selected unit, initiative, HP/shield/status, skill range, AoE preview, and ritual pattern display.
9. Define icon, portrait, full-body, battle model, VFX, and animation-state specs.
10. Create an asset consistency review template.

**Deliverables:** `ART_BIBLE.md`, `UI_UX_SPEC.md`, screen concepts/wireframes, asset list/naming convention, art QA checklist.

**Acceptance:** coherent full-color anime style; readable silhouettes at battle scale; phone-readable UI; state is communicated by more than color; reference is not copied literally.

## AGENT 06 — Unity Gameplay Engineer

**Role:** gameplay core and Android integration.

**Prompt:**

Implement HEXBOUND's gameplay core in the approved engine (default Unity LTS/C#). Prioritize a real playable simulation, not a visual-only demo. Follow the GDD and approved `COMBAT_RULES.md` / `HEX_GRID_SPEC.md`.

Tasks:
1. Set up project structure and technical README.
2. Implement HexGrid: coordinates, six neighbors, distance, pathfinding, line of sight, range/AoE queries.
3. Implement BattleState and BattleSimulation separately from animation.
4. Implement round flow, initiative, activation, command validation, win/loss.
5. Implement Unit model, stats, class data, abilities, cooldowns, resources.
6. Implement shared StatusEffect system with duration and stacking policies.
7. Implement five-slot Equipment system and modifiers.
8. Implement Ritual validation/resolution as a separate module.
9. Connect UI through public events/commands; UI must not mutate BattleState directly.
10. Add versioned local saves.
11. Build a test scene for three classes and basic enemies.
12. Profile Android and control allocations.

Code requirements: stable IDs, data-driven skills/items, low coupling, unit tests for geometry/state transitions, safe handling of null/invalid commands, no fake success.

**Deliverables:** working Unity project, `TECH_ARCHITECTURE.md`, tests, playable Android greybox, known-limitations list.

**Acceptance:** a complete battle can be played without developer intervention; rules are reproducible; positions/results do not depend on animation.

## AGENT 07 — AI & Encounter Designer/Engineer

**Role:** enemy behavior, AI teams, campaign encounters, and difficulty.

**Prompt:**

Build fair tactical AI using the same rules and limits as the player. AI must not receive hidden actions, free resources, or unjustified access to hidden information.

Tasks:
1. Implement legal-action evaluation.
2. Score damage, kill chance, healing, defense, control, position, range, AoE, ritual threat, and resource cost.
3. Add role-aware behavior for tanks, mages, Snipers, healers, Trappers, Summoners, and bosses.
4. Add combo-aware choices: attack Marked, finish Frozen, protect a Ritualist, leave danger zones.
5. Scale difficulty through planning depth, composition, and parameters—not secret cheats.
6. Implement boss phases and telegraphs.
7. Create vertical-slice encounter data: 3 standard enemies, 1 mini-boss, 5 levels.
8. Log AI decisions with seed/replay data for reproducible debugging.

**Deliverables:** `AI_DESIGN.md`, AI implementation, encounter configs, difficulty table, decision/edge-case tests.

**Acceptance:** no illegal moves; AI uses roles and avoids obvious danger; difficulty is testable and reproducible.

## AGENT 08 — LAN Multiplayer Engineer

**Role:** local networking, Host/Client, discovery, and turn synchronization.

**Prompt:**

Implement LAN PvP 1v1 for Android. No internet, global matchmaking, account, or backend is required. Players are on the same local Wi-Fi network.

Tasks:
1. Run Android-to-Android discovery spike; test mDNS/service discovery and manual IP/room-code fallback.
2. Choose and justify transport for turn-based gameplay.
3. Implement Host/Client: create room, advertise, search, join, ready, match setup.
4. Implement BattleCommand protocol; send player intent, not visual simulation.
5. Host validates every command and authoritatively updates BattleState.
6. Add sequence numbers, duplicate rejection, message versioning, and state snapshots.
7. Implement turn timeout, leave, disconnect, reconnect window, and clean match end.
8. Test matching/mismatched app versions, different Wi-Fi routers, and client isolation.
9. Keep offline campaign independent of the networking module.

**Deliverables:** `LAN_NETWORK_SPEC.md`, Android LAN prototype, message protocol, two-device test guide, Android/Wi-Fi limitations.

**Acceptance:** two Android devices discover each other and finish a match; Host rejects invalid commands; final state matches on both devices.

## AGENT 09 — Progression, Economy & Save Designer

**Role:** campaign progression, rewards, hero levels, items, and save design.

**Prompt:**

Design clear progression without excessive grinding. Do not add real-money payments, premium currency, gacha, or ads.

Tasks:
1. Define XP, hero levels, class unlocks, and specializations.
2. Define Gold/Materials sources and costs, including expected economy for the first 20 missions.
3. Build reward tables for first clear, repeat clear, bosses, and optional objectives.
4. Define Common/Rare/Epic/Legendary without assuming higher rarity is always better.
5. Specify acquisition/upgrades for the five equipment slots.
6. Plan 10–12 launch classes while preserving architecture for 30.
7. Propose local save schema and migrations with Gameplay Engineer.
8. Ensure campaign completion does not require repeat farming.

**Deliverables:** `PROGRESSION_ECONOMY.md`, reward tables, itemization guidelines, save-schema proposal, progression simulation spreadsheet/CSV.

**Acceptance:** costs/rewards are understandable; no progression dead ends; replay is not mandatory for the main story; saves are versioned.

## AGENT 10 — QA & Release Engineer

**Role:** testing, stability, Android performance, and release gates.

**Prompt:**

Create the HEXBOUND QA process and independently review all agent work against the GDD and acceptance criteria. Do not accept “works on my machine” without reproducible evidence.

Tasks:
1. Build test plans for HexGrid, combat, classes, gear, rituals, AI, campaign, saves, and LAN.
2. Create Android device matrix covering resolutions/aspect ratios, performance, and memory.
3. Test landscape, safe areas, touch targets, UI scaling, and hex readability.
4. Test simulation repeatability and bug reproduction through seed/log.
5. Test save/load, schema migrations, and recovery after force close.
6. Test LAN reconnect, version mismatch, Host/Client exit, and packet loss.
7. Add build smoke tests and regression suite.
8. Define bug severity/priority.
9. Prepare release checklist, build instructions, and known issues.

**Deliverables:** `QA_TEST_PLAN.md`, device matrix, reproducible bug reports, regression checklist, `RELEASE_CHECKLIST.md`.

**Acceptance:** all P0/P1 bugs closed; no core flow contains a stub; build installs and completes a basic session on supported devices; known limitations are documented.

---

## Agent order and dependencies

| Order | Agent | Start condition | Required output |
|---:|---|---|---|
| 1 | 00 Game Director | Immediately | Backlog and ownership |
| 2 | 01 Combat & Hex Grid | From GDD | Combat rules, hex spec |
| 3 | 02 Class Designer | Immediately; refine after 01 | Class templates |
| 4 | 03 Ritual Designer | Parallel with 01/02 | Ritual rules |
| 5 | 04 Narrative | Immediately | World/campaign bible |
| 6 | 05 Art/UI | Immediately; final production after style spike | Art Bible, UI spec |
| 7 | 06 Gameplay Engineer | After core architecture; hex greybox may start in parallel | Playable core |
| 8 | 07 AI | After BattleCommand/legal-action API | AI encounters |
| 9 | 08 LAN | Spike in parallel; integration after BattleCommand | LAN PvP |
| 10 | 09 Progression | Parallel with content design | Rewards/save design |
| 11 | 10 QA | Test plan immediately; test builds as available | QA/release evidence |

## Recommended first sprint

1. Game Director creates repository structure and backlog.
2. Combat Designer locks coordinates, movement, and activation order.
3. Gameplay Engineer creates project, 5×10 board, and cell selection.
4. Class Designer fully specifies Knight, Pyromancer, and Hunter.
5. Ritual Designer defines one working 2–3-unit ritual.
6. Art Director prepares Art Bible and battle UI wireframe; no final character production yet.
7. LAN Engineer tests discovery between two Android devices in a separate spike.
8. QA prepares geometry and initial battle-flow tests.

**Sprint exit condition:** on Android, the player can open the arena, select a cell, move a hero, attack, receive an AI response, and finish the battle. All actions run through one BattleSimulation, not UI scripts.
