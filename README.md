# HEXBOUND — Development Handoff

English handoff package for the Android tactical RPG project.

- `GDD_HEXBOUND.md` — main Game Design Document and single source of requirements.
- `AGENT_PROMPTS.md` — work orders for Game Director and 10 specialist agents.
- `DECISIONS.md` — locked decisions, working defaults, and open questions.

## Recommended execution order

1. Assign Agent 00 (Game Director).
2. Start Agents 01–05 in parallel for combat, classes, rituals, narrative, and art/UI specifications.
3. Agent 06 starts the greybox after the core hex/combat rules are agreed; the basic board prototype may run in parallel.
4. Connect AI and LAN through the shared `BattleCommand` API.
5. Add content only after the core battle loop is playable and testable.

## Important defaults to confirm

- LAN is currently specified as 1v1 PvP, not co-op PvE.
- Numerical balance, minimum Android version, exact engine/package versions, and 2D vs 2.5D art pipeline require validation.
- The first playable build targets 3 heroes vs 3 AI, 3 classes, one ritual, and one arena. The first public version targets 10–12 classes; architecture should support all 30.

## Art direction

Use full-color anime fantasy with manga-inspired ink linework, expressive faces, detailed costumes, dramatic but readable effects, and cohesive environments. The supplied manga image is a style reference only; do not copy characters, panels, or dialogue.

## Multi-agent workspace

Development uses one isolated Git worktree per role (GPT design, DeepSeek engineering, art, UI/UX, AI, multiplayer, progression, QA) plus an Integration Lead worktree on `develop`. Read `AGENTS.md` for the working agreement and branch rules, `coordination/README.md` for the board/message/interface/decision protocol, and `coordination/GITHUB_SETUP.md` for remote publication and branch-protection steps. Run `scripts/verify-workspaces.ps1` to check the local worktree topology.
