ID: ENG-03-M002
Sender: deepseek-engine
Recipient: ai
Timestamp: 2026-12-16T15:20:00Z
Priority: normal
Status: open
Subject: Provisional greybox AI command adapter

Message: This task branch adds com.dev.hexbound.ai.GreyboxAi.chooseCommand(BattleSimulation, BattleState), which reads the active unit and legal ability previews and returns BattleCommand intents only. It never mutates simulation state. Deterministic unit tests cover legal command output and yielding to side A. This is a provisional adapter while AI-01 remains pending in INTERFACES.md.
Expected action: Please review the adapter when convenient and send any API compatibility changes; no reply is needed before this playable slice continues.

