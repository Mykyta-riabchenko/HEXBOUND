# HEXBOUND Agent Ownership

| Agent / role | Owns | Must not change | Reviewer | Status |
|---|---|---|---|---|
| Agent 00 — Game Director (GPT) | Product coherence, approvals, project plan, backlog, decision log coordination, review gates | GDD locked decisions without Product Owner approval | Product Owner | Active |
| Agent 01 — Core Combat & Hex Grid | COMBAT_RULES.md, HEX_GRID_SPEC.md, status matrix, deterministic combat/grid scenarios | Art and network transport; unrelated systems | Game Director | Delivered; document review complete; implementation evidence pending |
| Agent 02 — Class & Ability | VERTICAL_SLICE_CLASSES.md, CLASS_CATALOG.md, CLASS_BALANCE_MATRIX.csv, resource/counter/test materials | Unrelated systems; class fantasy without proposal | Game Director | Delivered; document review complete; implementation evidence pending |
| Agent 03 — Ritual Systems | RITUAL_SYSTEM.md, RITUAL_CATALOG.md, patterns, interruption/counterplay, tests | Unrelated systems; simulation authority contract | Game Director | Delivered; document review complete; implementation evidence pending |
| Agent 04 — Worldbuilding & Narrative | WORLD_BIBLE.md, CAMPAIGN_OUTLINE.md, ENEMY_BESTIARY.md, BOSS_DESIGNS.md, DIALOGUE_EN.csv | Combat rules and art pipeline | Game Director | Delivered; document review complete |
| Agent 05 — Art Director & UI/UX | ART_BIBLE.md, UI_UX_SPEC.md, wireframes, asset specs and QA checklist | Combat rules and network transport | Game Director + Technical Lead | Delivered; document review complete |
| DeepSeek Technical Lead | Technical architecture, implementation plan, engine/packages/version, technical spikes and implementation | Product rules, class fantasy, art direction, scope without written approval | Game Director | Not engaged in this workspace |

Each role reports completed work, files changed, decisions made, assumptions, blockers, tests/evidence, next tasks, and approvals needed. Owners must read the GDD and DECISIONS before delivery and cite relevant sections rather than duplicating the GDD.


