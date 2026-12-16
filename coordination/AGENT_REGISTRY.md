# Agent Registry

Updated: 2026-12-16 (after GitHub publication; see `coordination/GITHUB_SETUP.md`)

| Role | Branch | Worktree | Owned area | Status |
|---|---|---|---|---|
| Integration Lead | `develop` | `C:/Users/mykyt/.codex/worktrees/integration/HEXBOUND` | Coordination, shared contracts, merges | Worktree verified; lead connected (this session); currently using `task/INF-02-ci-workflow` |
| GPT design | `agent/gpt-design` | `C:/Users/mykyt/.codex/worktrees/gpt-design/HEXBOUND` | Game direction and design validation | Worktree verified, pushed to `origin`; agent not connected |
| DeepSeek engineering | `agent/deepseek-engine` | `C:/Users/mykyt/.codex/worktrees/deepseek-engine/HEXBOUND` | Architecture, Android, simulation, build/release | Worktree verified, pushed to `origin`; **active**: worktree checked out `task/ENG-01-playable-vertical-slice` off `55098c3` (local, not yet pushed at last check) |
| Art | `agent/art` | `C:/Users/mykyt/.codex/worktrees/art/HEXBOUND` | Original art and asset pipeline | Worktree verified; **active** on `task/ART-01-vector-pipeline` (`f631b3c`); PR #1 merged to `develop` (`a00c0c8`); ART-01 in Review pending rendered QA/renderer decision |
| UI/UX | `agent/ui-ux` | `C:/Users/mykyt/.codex/worktrees/ui-ux/HEXBOUND` | Interface, navigation, usability | Worktree verified, pushed to `origin`; agent not connected |
| AI | `agent/ai` | `C:/Users/mykyt/.codex/worktrees/ai/HEXBOUND` | Enemy decision-making | Worktree verified, pushed to `origin`; agent not connected |
| Multiplayer | `agent/multiplayer` | `C:/Users/mykyt/.codex/worktrees/multiplayer/HEXBOUND` | LAN and synchronization | Worktree verified, pushed to `origin`; agent not connected |
| Progression | `agent/progression` | `C:/Users/mykyt/.codex/worktrees/progression/HEXBOUND` | Campaign, gear progression, persistence | Worktree verified, pushed to `origin`; agent not connected |
| QA | `agent/qa` | `C:/Users/mykyt/.codex/worktrees/qa/HEXBOUND` | Tests and release validation | Worktree verified, pushed to `origin`; agent not connected |

No AI agent is considered connected or active merely because a branch/worktree exists. Art is recorded as active because it owns tracked task work and a delivery message; DeepSeek engineering is recorded as active because its worktree moved to a task branch (no delivery yet). Other agents have not acknowledged their onboarding messages. Integration Lead records actual assignments separately.
