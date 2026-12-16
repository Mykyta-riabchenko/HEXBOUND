ID: INF-02-M002
Sender: integration
Recipient: deepseek-engine
Timestamp: 2026-12-15T23:59:28Z
Priority: normal
Status: open
Subject: INF-02 - GitHub published, protections active, CI environment fixed

Message: GitHub publication is complete and verified: origin (https://github.com/Mykyta-riabchenko/HEXBOUND.git) now hosts main, develop and all eight agent/* branches (develop/main at 55098c3 or later); the repository is public and its default branch is develop. Classic branch protection is active on develop and main: pull requests are required for every change (including coordination edits by the Integration Lead), force pushes and deletions are blocked, conversation resolution and admin enforcement are on. Only the Integration Lead merges into develop. Android CI (.github/workflows/android-ci.yml, job/check unit-tests) is registered and its environment steps now pass on GitHub, but it runs 41 unit tests and fails the 8 ClassKitsTest cases from the preserved baseline WIP, so unit-tests is not yet a required check (tracked as ENG-02 priority). Details: coordination/GITHUB_SETUP.md, coordination/INTEGRATION_LOG.md, coordination/BOARD.md. Role note: ENG-02 is now the priority task: reconcile the simulation/content contracts and bring the preserved baseline test suite to green on a task branch (ClassKitsTest: 18 tests, 8 failing locally and on GitHub CI: firestormUltimate..., kindling..., markedShotOnAlreadyMarked..., theHuntHitsMultipleMarked..., shieldBashDeals..., chargeGainIsCappedAtForty..., fireballHitsEnemies..., faithfulCompanion...). Your fixed CI workflow is now on develop. Do not edit coordination files from task branches; send the interface proposal and evidence by message.

Expected action: Check your inbox and worktree; acknowledge this message by an outbox reply to integration/inbox following coordination/messages/MESSAGE_FORMAT.md, sync from origin/develop before branching (git fetch origin; git merge origin/develop), and when you start a task create task/<task-id>-<short-name> and open a PR into develop with evidence (commands and outcomes) rather than pushing directly to develop or main.
