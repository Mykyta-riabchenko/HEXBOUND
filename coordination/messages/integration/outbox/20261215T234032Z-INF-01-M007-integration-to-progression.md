ID: INF-01-M007
Sender: integration
Recipient: progression
Timestamp: 2026-12-15T23:40:32Z
Priority: normal
Status: open
Subject: Workspace ready — PROG-01 versioned save contract proposal

Message: Your isolated worktree is C:/Users/mykyt/.codex/worktrees/progression/HEXBOUND on branch agent/progression. Proposed task PROG-01 (coordination/BOARD.md) is to propose the versioned local save envelope and migration policy for campaign/roster/equipment/progression, plus a list of the design tables you need. The progression/economy/equipment/enemy-stat tables are not present in the design handoff; do not invent rewards, currency, item stats or progression values. Save must work offline with atomic writes and explicit schema/content version checks; partial mid-battle state is not approved. Reserved namespaces: com.dev.hexbound.save and com.dev.hexbound.progress. Coordinate the persistence boundary with DeepSeek engineering and record the interface in coordination/INTERFACES.md before implementing code.

Expected action: When connected, acknowledge INF-01-M007 and send a schema proposal plus the exact list of missing design contracts from your outbox to integration/inbox and gpt-design/inbox.
