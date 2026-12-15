# HEXBOUND Agent Working Agreement

## Project and source of truth

HEXBOUND is an Android tactical RPG. `GDD_HEXBOUND.md` is the product source of truth; `DECISIONS.md` records locked decisions and working defaults. Read both plus your task inputs before changing code or content. Do not silently change approved design decisions.

## Roles and workspaces

Role branches: `agent/gpt-design`, `agent/deepseek-engine`, `agent/art`, `agent/ui-ux`, `agent/ai`, `agent/multiplayer`, `agent/progression`, and `agent/qa`. Integration Lead owns `develop` and is the only role authorized to merge completed agent work into it. `main` is the stable release branch.

Use only your assigned worktree under `C:/Users/mykyt/.codex/worktrees/<role>/HEXBOUND`. Do not edit the root checkout or another role's worktree while assigned to an agent workspace. Worktree registry and task ownership are in `coordination/AGENT_REGISTRY.md` and `coordination/BOARD.md`.

## Tasks and communication

Every task on BOARD.md needs an ID, owner, description, inputs, outputs, dependencies, acceptance criteria, status, and target branch. Check your inbox before starting and before finishing. Write messages as separate files under `coordination/messages/<role>/outbox/`; never rewrite another agent's messages. The Integration Lead updates the board and common message board. Record shared API agreements in `coordination/INTERFACES.md` and decisions in `coordination/DECISIONS.md`.

## Ownership

- GPT design: GDD, combat/class/ritual/world design, art direction; propose changes, do not silently lock product changes.
- DeepSeek engineering: architecture, Android, simulation, integration/build/release.
- Art: original art source and art assets.
- UI/UX: interface specifications and UI assets.
- AI: enemy decision logic.
- Multiplayer: LAN protocol, transport, synchronization.
- Progression: campaign progression, equipment progression, rewards, persistence.
- QA: tests, validation, performance and release evidence.
- Integration Lead: coordination files, shared contracts, branch integration and merge log.

If work crosses module ownership, first send the owner a message and record the interface in INTERFACES.md. Avoid editing shared coordination files from agent branches; submit proposed updates for Integration Lead to apply.

## Git and pull requests

Use task branches named `task/<id>-<short-name>` off your assigned role branch when a task needs independent review. Commit only your work. Open a PR targeting `develop` with summary, rationale, changed files, tests, limitations, and dependencies. Only Integration Lead merges. Never force-push shared branches or delete `main`/`develop`.

## Validation and release

Run the relevant existing tests and build checks for code changes. Add gameplay tests for new rules. Report exact commands and outcomes; distinguish compilation from gameplay and device verification. Update DEVELOPMENT_STATUS.md, TEST_REPORT.md, and BUILD_AND_RELEASE.md with evidence. Do not claim device, multiplayer, or release verification without evidence.
