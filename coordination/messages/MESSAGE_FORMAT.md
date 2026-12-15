# Message Format

Create one uniquely named Markdown file per message under the sender's `outbox/` or recipient's `inbox/`, e.g. `20261216T153000Z-INF-01-integration-to-qa.md`.

```markdown
ID: INF-01-M001
Sender: integration
Recipient: qa
Timestamp: 2026-12-16T15:30:00Z
Priority: normal
Status: open
Subject: Example subject

Message: What needs coordination.
Expected action: Specific response or deliverable.
```

Messages are append-only. Correct an earlier message by sending a new message that references its ID.
