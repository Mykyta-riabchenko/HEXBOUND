# Work Board

Integration Lead maintains this board. Status values: Planned, Ready, In Progress, Review, Blocked, Done.

| Task ID | Owner | Description | Inputs | Expected output | Dependencies | Acceptance criteria | Status | Target branch |
|---|---|---|---|---|---|---|---|---|
| INF-01 | Integration Lead | Establish local Git baseline, branches, worktrees, and communication structure | Existing HEXBOUND workspace and infrastructure brief | Baseline commit, role branches/worktrees, coordination docs | None | All branches and paths verified; existing files preserved | Done (local) | develop |
| ENG-01 | DeepSeek | Implement deterministic battle setup and command resolution using BattleCommand | GDD, COMBAT_RULES, HEX_GRID_SPEC, VERTICAL_SLICE_ACCEPTANCE, core models | Simulation resolver and focused tests | ENG-02 interface review | legal/illegal command scenarios, state/event outputs, deterministic tests pass | Planned | agent/deepseek-engine |
| ENG-02 | DeepSeek | Reconcile simulation phase, LOS, path, and content contracts | Existing core models and design reviews | Interface proposal in INTERFACES.md | None | Conflicts and compatibility rules documented | Planned | agent/deepseek-engine |
| AI-01 | AI | Propose legal command selection contract for PvE AI | BattleCommand, COMBAT_RULES | AI interface proposal | ENG-02 | Inputs/outputs and decision observability agreed | Planned | agent/ai |
| ART-01 | Art | Define original asset export pipeline consistent with ART_BIBLE | ART_BIBLE, current app | Asset pipeline and first original asset brief | Renderer spike | Formats, dimensions, licensing and review criteria recorded | Planned | agent/art |
| UI-01 | UI/UX | Specify landscape battle screen flow for first playable | UI_UX_SPEC, VERTICAL_SLICE_ACCEPTANCE | Battle screen implementation spec | Renderer/simulation interface | All VS battle controls and status visibility mapped | Planned | agent/ui-ux |
| QA-01 | QA | Replace template-only validation with gameplay acceptance coverage plan | VERTICAL_SLICE_ACCEPTANCE | Test matrix and automation plan | ENG-02 | VS-01–VS-16 mapped to evidence | Planned | agent/qa |

Agent task rows are proposals until an agent is actually assigned. No external agent session is currently connected.
