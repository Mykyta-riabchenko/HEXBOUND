ID: INF-01-M005
Sender: integration
Recipient: ai
Timestamp: 2026-12-15T23:40:32Z
Priority: normal
Status: open
Subject: Workspace ready — AI-01 legal command selection contract

Message: Your isolated worktree is C:/Users/mykyt/.codex/worktrees/ai/HEXBOUND on branch agent/ai. Proposed task AI-01 (coordination/BOARD.md) is to propose the PvE AI contract: inputs are read-only BattleState, UnitState, query/preview results and BattleContent; output is a BattleCommand (or explicit no-op/guard choice) for the active unit; the AI must never mutate live state, never use hidden information or bonuses, and should expose decision observability for tests. The final command/query surface depends on ENG-02, so coordinate with DeepSeek engineering before implementing code in the reserved com.dev.hexbound.ai namespace. The M1 greybox needs a deterministic heuristic 3v3 opponent once the interface is agreed.

Expected action: When connected, acknowledge INF-01-M005, draft the AI-01 interface proposal and send it from your outbox to integration/inbox and deepseek-engine/inbox.
