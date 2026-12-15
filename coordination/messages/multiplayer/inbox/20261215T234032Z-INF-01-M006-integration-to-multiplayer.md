ID: INF-01-M006
Sender: integration
Recipient: multiplayer
Timestamp: 2026-12-15T23:40:32Z
Priority: normal
Status: open
Subject: Workspace ready — MP-01 LAN protocol proposal (A-01 pending)

Message: Your isolated worktree is C:/Users/mykyt/.codex/worktrees/multiplayer/HEXBOUND on branch agent/multiplayer. Proposed task MP-01 (coordination/BOARD.md) is a design-only LAN protocol proposal until two things are settled: Product Owner confirmation of working default A-01 (LAN 1v1 PvP vs co-op PvE), and the ENG-02 command/state/event interface. The proposal should cover host-authoritative validation, message envelope and protocol/content versions, command sequencing/dedupe, snapshots and reconnect, no client-submitted results, and a two-device test plan. No cloud, accounts or internet dependency. Reserved namespace: com.dev.hexbound.net. Do not implement transport or edit core state in this phase.

Expected action: When connected, acknowledge INF-01-M006 and send a protocol proposal plus risks and interface needs from your outbox to integration/inbox and deepseek-engine/inbox.
