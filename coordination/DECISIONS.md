# Coordination Decisions

| ID | Date | Decision | Status | Rationale / impact |
|---|---|---|---|---|
| C-01 | 2026-12-16 | Keep approved product decisions in root `DECISIONS.md`; this file records only workspace/integration decisions. | Active | Coordination choices must not silently change game design. |
| C-02 | 2026-12-16 | Integration Lead alone merges completed work into `develop`; `main` is stable release. | Active | Prevents parallel agents from integrating unreviewed changes. |
| C-03 | 2026-12-16 | Agent branches each have one dedicated linked worktree. Agents must not edit another worktree. | Active | Isolated working directories reduce accidental cross-agent edits. |
| C-04 | 2026-12-16 | The current workspace has no Git history; create a local baseline commit before adding infrastructure. | Active | Preserves current project contents as a recoverable baseline. |
