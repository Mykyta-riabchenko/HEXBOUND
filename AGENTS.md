# HEXBOUND Agent Working Agreement

## Project and source of truth

HEXBOUND is an Android tactical RPG. `GDD_HEXBOUND.md` is the product source of truth; `DECISIONS.md` records locked decisions and working defaults. Read both, plus your `coordination/BOARD.md` task inputs, before changing code or content. M0 design contracts are reviewed drafts and are not all implementation-locked; see `PROJECT_PLAN.md`.

## Project structure

| Path | Contents |
|---|---|
| `GDD_HEXBOUND.md`, `DECISIONS.md`, `COMBAT_RULES.md`, `HEX_GRID_SPEC.md`, `VERTICAL_SLICE_CLASSES.md`, `CLASS_CATALOG.md`, `CLASS_BALANCE_MATRIX.csv`, `RITUAL_SYSTEM.md`, `RITUAL_CATALOG.md`, `WORLD_BIBLE.md`, `CAMPAIGN_OUTLINE.md`, `ENEMY_BESTIARY.md`, `BOSS_DESIGNS.md`, `DIALOGUE_EN.csv`, `ART_BIBLE.md`, `UI_UX_SPEC.md` | Product and design contracts (design owners; see Ownership) |
| `PROJECT_PLAN.md`, `BACKLOG.md`, `AGENT_OWNERSHIP.md`, `VERTICAL_SLICE_ACCEPTANCE.md`, `GAME_DIRECTOR_REVIEW.md`, `ENGINEERING_DESIGN_REVIEW.md`, `DEVELOPMENT_STATUS.md`, `TEST_REPORT.md`, `BUILD_AND_RELEASE.md` | Planning, review and status records |
| `app/` | Android application: `com.dev.hexbound.core` rules engine, `app/src/main/assets/data/game_content.json`, unit/device tests |
| `gradle/`, `*.gradle.kts`, `gradlew*`, `settings.gradle.kts` | Gradle build |
| `coordination/` | Integration Lead-owned board, registry, decisions, interfaces, message bus and logs |
| `.github/` | PR template, Android CI workflow, branch-protection payloads |
| `scripts/` | Workspace verification helpers |

## Roles and workspaces

| Role | Branch | Local worktree |
|---|---|---|
| Integration Lead | `develop` | `C:/Users/mykyt/.codex/worktrees/integration/HEXBOUND` |
| GPT design | `agent/gpt-design` | `C:/Users/mykyt/.codex/worktrees/gpt-design/HEXBOUND` |
| DeepSeek engineering | `agent/deepseek-engine` | `C:/Users/mykyt/.codex/worktrees/deepseek-engine/HEXBOUND` |
| Art | `agent/art` | `C:/Users/mykyt/.codex/worktrees/art/HEXBOUND` |
| UI/UX | `agent/ui-ux` | `C:/Users/mykyt/.codex/worktrees/ui-ux/HEXBOUND` |
| AI | `agent/ai` | `C:/Users/mykyt/.codex/worktrees/ai/HEXBOUND` |
| Multiplayer | `agent/multiplayer` | `C:/Users/mykyt/.codex/worktrees/multiplayer/HEXBOUND` |
| Progression | `agent/progression` | `C:/Users/mykyt/.codex/worktrees/progression/HEXBOUND` |
| QA | `agent/qa` | `C:/Users/mykyt/.codex/worktrees/qa/HEXBOUND` |

- `main` is the stable release branch and is checked out only in the root checkout `C:/Users/mykyt/AndroidStudioProjects/HEXBOUND`.
- `develop` is the integration branch, owned by the Integration Lead and checked out only in the integration worktree.
- Each role works only in its assigned linked worktree above. Do not edit the root checkout or another role's worktree while assigned to an agent workspace.
- Worktree registry and assignment status live in `coordination/AGENT_REGISTRY.md`; run `scripts/verify-workspaces.ps1` to check the topology.

## Tasks and communication

Every task on `coordination/BOARD.md` needs an ID, owner, description, inputs, expected output, dependencies, acceptance criteria, status, and target branch. Proposed rows are not assignments until the Integration Lead records the owner in `AGENT_REGISTRY.md` and a connected session accepts the task.

- Check your inbox (`coordination/messages/<role>/inbox/`) before starting a task and before finishing it.
- Write each message as its own immutable Markdown file in `coordination/messages/<role>/outbox/`, following `coordination/messages/MESSAGE_FORMAT.md`. Deliver an identical copy into the recipient's `inbox/`. Never rewrite, move or delete an already-sent message; correct it with a new message that references the previous ID.
- Agent task branches must not edit shared coordination files. Send proposed board/registry/interface/decision/log updates to the Integration Lead; the Integration Lead applies them.
- Record shared API agreements in `coordination/INTERFACES.md` and workspace/integration decisions in `coordination/DECISIONS.md`. Product decisions stay in root `DECISIONS.md` through the GDD change process.
- Do not allow multiple agents to write the same shared file concurrently. Message files are unique per message, so append-only delivery never collides.

## Ownership

| Role | Owns | Must not change without agreement |
|---|---|---|
| GPT design | GDD, combat/class/ritual/world/art/UX design contracts, design values in `game_content.json` | Approved product rules without the GDD change process |
| DeepSeek engineering | Technical architecture, `com.dev.hexbound.core`, content schema and loader, Gradle build, Android presentation implementation, build/release records | Gameplay numbers and rules owned by design contracts |
| Art | Original art sources and exported art assets, `ART_BIBLE.md` | Combat code, core data schema, UI code |
| UI/UX | `UI_UX_SPEC.md`, wireframes, UX copy and UI visual assets | Core code, build files, design rules |
| AI | Enemy decision logic (reserved `com.dev.hexbound.ai` namespace) | Core simulation state, design rules |
| Multiplayer | LAN protocol, transport and synchronization (reserved `com.dev.hexbound.net` namespace) | Core simulation state, design rules |
| Progression | Campaign progression, equipment progression, rewards, versioned save (reserved `com.dev.hexbound.save` / `.progress` namespaces) | Core simulation state, invented economy or reward values |
| QA | Test strategy, acceptance and regression suites, `TEST_REPORT.md` | Implementation code owned by other roles |
| Integration Lead | `coordination/**`, `AGENTS.md`, `.github/**`, `scripts/**`, `README.md`, branch integration and `INTEGRATION_LOG.md` | Product rules owned by GPT or the Product Owner |

The detailed path ownership table, reserved namespaces and interface-change process are in `coordination/INTERFACES.md`. If work crosses module ownership, first send the owner a message and record the interface in `INTERFACES.md`; implement only after the contract is agreed and recorded.

## Git, task branches and pull requests

- Start from your role branch in your own worktree. Bring in integrated work with `git fetch origin` and `git merge origin/develop` (or `git merge develop` while working locally) before branching.
- Create a task branch named `task/<task-id>-<short-name>` off your role branch, e.g. `task/ENG-01-battle-resolver`. Never work directly on `main`, `develop` or a shared role branch for task changes.
- Commit only your work with clear messages. Do not commit build outputs, `local.properties`, credentials or IDE files.
- Push your role and task branches to `origin` (GitHub publication is enabled; see `coordination/GITHUB_SETUP.md`). Never commit credentials, tokens, `local.properties`, build outputs or IDE files.
- Open one pull request per task targeting `develop` (never directly into `main`) using `.github/PULL_REQUEST_TEMPLATE.md`. Every PR must describe: what changed, why it changed, files affected, task ID, tests performed with exact commands and outcomes, remaining limitations, and dependencies on other agents.
- Only the Integration Lead merges completed work into `develop`; `main` receives release merges from `develop`. Never force-push shared branches (`main`, `develop`, `agent/*`) or delete `main`/`develop`. Both `develop` and `main` are protected: pull requests are required, force pushes and deletions are blocked, and administrators are enforced. Consequently even the Integration Lead updates shared coordination files through an Integration Lead `task/INF-...` branch and PR.
- CI check: `unit-tests` from `.github/workflows/android-ci.yml` runs on every PR and on pushes to `develop`/`main`. The required-check rule is pending until the baseline test suite is green (ENG-02); meanwhile the Integration Lead must not merge a PR with failing tests except an explicitly documented baseline/infrastructure repair.

## Validation and release

- Run the relevant existing tests and build checks for code changes. Add deterministic gameplay tests for new rules; never present placeholders, template tests or unrun scripts as verification.
- Report exact commands and outcomes; distinguish compilation, unit tests, device/emulator verification and manual play evidence. Do not claim device, multiplayer or release verification without evidence.
- Shared status files have primary owners: QA maintains `TEST_REPORT.md`, DeepSeek maintains `BUILD_AND_RELEASE.md`, and the Integration Lead maintains `DEVELOPMENT_STATUS.md` from owner-supplied evidence. Put your evidence in the PR and send it to the primary owner when it changes shared status.

## Rules for changing design decisions

- Do not silently change game rules, numbers, class/ritual scope, art direction or UX contracts. Design owners (GPT) own product/design contracts; DeepSeek owns technical architecture and implementation within them.
- If implementation conflicts with a contract or needs a new decision: state the conflict with the cited requirement and code paths, present options and trade-offs, label assumptions as provisional, and request review through your outbox to the owner and Integration Lead.
- Technical choices with no gameplay, UX or scope impact are recorded as ADRs. Changes with gameplay, UX, balance, platform-reach or scope impact need GPT recommendation and Product Owner approval recorded in `DECISIONS.md` before shipping.
- Missing contracts are blocked work or an explicitly labeled technical spike; never invent game rules, balance data or economy values.
