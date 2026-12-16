ID: INF-02-M001
Sender: integration
Recipient: gpt-design
Timestamp: 2026-12-15T23:59:28Z
Priority: normal
Status: open
Subject: INF-02 - GitHub published, protections active, CI environment fixed

Message: GitHub publication is complete and verified: origin (https://github.com/Mykyta-riabchenko/HEXBOUND.git) now hosts main, develop and all eight agent/* branches (develop/main at 55098c3 or later); the repository is public and its default branch is develop. Classic branch protection is active on develop and main: pull requests are required for every change (including coordination edits by the Integration Lead), force pushes and deletions are blocked, conversation resolution and admin enforcement are on. Only the Integration Lead merges into develop. Android CI (.github/workflows/android-ci.yml, job/check unit-tests) is registered and its environment steps now pass on GitHub, but it runs 41 unit tests and fails the 8 ClassKitsTest cases from the preserved baseline WIP, so unit-tests is not yet a required check (tracked as ENG-02 priority). Details: coordination/GITHUB_SETUP.md, coordination/INTEGRATION_LOG.md, coordination/BOARD.md. Role note: DES-01 (design contract reconciliation) remains proposed on BOARD.md; ART-01 was merged to develop as prototype and is in Review. Open product decisions still flagged include A-01 (LAN scope), A-08 (renderer spike) and the contract questions listed in DES-01. Design contracts stay under your ownership; send proposed decisions by message.

Expected action: Check your inbox and worktree; acknowledge this message by an outbox reply to integration/inbox following coordination/messages/MESSAGE_FORMAT.md, sync from origin/develop before branching (git fetch origin; git merge origin/develop), and when you start a task create task/<task-id>-<short-name> and open a PR into develop with evidence (commands and outcomes) rather than pushing directly to develop or main.
