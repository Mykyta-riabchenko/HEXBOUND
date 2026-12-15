# HEXBOUND Backlog

Priority order follows the GDD and approved vertical-slice direction. “Blocked by” items are gates, not permission to invent missing product decisions.

| ID | Priority | Work item | Owner | Reviewer | Depends on | Acceptance evidence |
|---|---|---|---|---|---|---|
| B-01 | P0 | Define axial grid, 5×10 representation, zones, movement, LOS and targeting contract | Agent 01 | Game Director | GDD §6 | HEX_GRID_SPEC.md; deterministic geometry cases |
| B-02 | P0 | Define combat flow, legal actions, states, status timing and edge cases | Agent 01 | Game Director | B-01 | COMBAT_RULES.md; 30 deterministic scenarios |
| B-03 | P0 | Specify vertical-slice class data schema and Knight/Pyromancer/Hunter | Agent 02 | Game Director | B-02 | VERTICAL_SLICE_CLASSES.md; sample data and matchup evidence |
| B-04 | P0 | Define ritual schema, geometry, interruption and validation | Agent 03 | Game Director | B-01, B-02 | RITUAL_SYSTEM.md; 20 validation scenarios |
| B-05 | P0 | Specify 12+ rituals for participant counts 2–7 | Agent 03 | Game Director | B-04 | RITUAL_CATALOG.md; counters and readable telegraphs |
| B-06 | P0 | Produce art direction and landscape UI contracts/concepts | Agent 05 | Game Director + Technical Lead | GDD §17–18 | ART_BIBLE.md, UI_UX_SPEC.md, wireframes, asset specs |
| B-07 | P1 | Complete 30-class catalog, balance matrix, shared resource families | Agent 02 | Game Director | B-03 | Catalog/matrix; counterplay and resource table |
| B-08 | P1 | Establish world bible, four-region arc, enemies and four bosses | Agent 04 | Game Director | GDD §14; combat contracts | World/campaign/bestiary/boss documents, localized dialogue CSV |
| B-09 | P1 | Compare art pipelines with Technical Lead | Agent 05 + Technical Lead | Game Director | B-06 | Cost/readability/memory/animation comparison and recommendation |
| B-10 | P1 | Technical architecture and command/action/event contracts | Technical Lead (DeepSeek) | Game Director | M0 design contracts | ADRs and implementation plan aligned to specs |
| B-11 | P2 | Implement 5×10 3v3 greybox and initial classes/ritual | Technical Lead | Game Director | B-01–B-04, B-10 | Playable build and acceptance evidence |
| B-12 | P2 | Validate LAN discovery/reconnect spike | Technical Lead | Game Director | GDD §21; B-10 | Two-device spike report; retain A-01 pending PO decision |

## Status
Design work is in progress. No implementation item is complete until deliverables and verification evidence are reviewed.

## Current delivery state

All specialist design draft files in the M0 table of `PROJECT_PLAN.md` are present. They have been reviewed for alignment with the GDD at a document level. They are **not implementation complete**: proposed numbers and disputed/default rules still need approval or prototype evidence, and no simulator, LAN host, production art, or device validation has been supplied. Next gate is cross-contract reconciliation with the Technical Lead.
