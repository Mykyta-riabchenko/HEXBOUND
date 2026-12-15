# HEXBOUND Coordination

This directory is owned and maintained by the Integration Lead. Agent task branches must not edit files in it directly; propose changes by message.

| File | Purpose | Maintainer |
|---|---|---|
| `BOARD.md` | Shared task board: IDs, owners, inputs, outputs, dependencies, acceptance criteria, status, target branch | Integration Lead |
| `MESSAGE_BOARD.md` | Summary index of messages and broadcasts | Integration Lead |
| `AGENT_REGISTRY.md` | Role branches, worktree paths, ownership, verification and connection status | Integration Lead |
| `DECISIONS.md` | Workspace and integration decisions (not game design decisions) | Integration Lead |
| `INTERFACES.md` | Cross-agent API agreements, path ownership, reserved namespaces and interface change process | Integration Lead with module owners |
| `INTEGRATION_LOG.md` | Chronological record of bootstrap, verification, merges and integration checks | Integration Lead |
| `GITHUB_SETUP.md` | Manual GitHub publication and branch-protection steps pending owner access | Integration Lead |
| `messages/MESSAGE_FORMAT.md` | Required message schema and filename convention | Integration Lead |
| `messages/<role>/{inbox,outbox}/` | Per-role incoming and outgoing message files | Each role writes only its own outbox; delivery copies go to the recipient inbox |

## Roles

Role directory names: `integration`, `gpt-design`, `deepseek-engine`, `art`, `ui-ux`, `ai`, `multiplayer`, `progression`, `qa`.

## Workflow summary

1. Read `AGENTS.md`, `GDD_HEXBOUND.md`, `DECISIONS.md`, the latest items in `messages/<role>/inbox/`, your assigned task row in `BOARD.md`, and `INTERFACES.md`.
2. Start a session with a message to the Integration Lead (`outbox/`, copy in `messages/integration/inbox/`) naming the task ID you are taking.
3. Sync your role branch, create `task/<task-id>-<short-name>`, implement, test, commit, and push when remote publication is available.
4. Send an outbox message with your evidence summary (commit hash, commands, outcomes, limitations) and open a PR into `develop` once GitHub is published.
5. The Integration Lead records the outcome on `BOARD.md`, updates `MESSAGE_BOARD.md`, and merges into `develop`; the merge is logged in `INTEGRATION_LOG.md`.

## Message delivery without a server

Messages are files in Git:

- Sender creates `coordination/messages/<sender>/outbox/<timestamp>-<id>-<sender>-to-<recipient>.md`.
- Sender copies the identical file to `coordination/messages/<recipient>/inbox/`.
- Recipients read `inbox/`; they mark nothing inside the message file. Status changes are new messages or Integration Lead updates on `MESSAGE_BOARD.md`.
- On conflict, never delete another agent's file; re-deliver a new message.

See `messages/MESSAGE_FORMAT.md` for the required fields.

## Workspace checks

Run `scripts/verify-workspaces.ps1` from any checkout to confirm branches, worktrees, clean state, remote URL, coordination files and message directories.
