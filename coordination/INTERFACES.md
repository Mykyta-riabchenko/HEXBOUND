# Shared Interfaces

No additional cross-agent interface is locked yet.

## Existing technical contracts to review

- `BattleCommand` is the intended player/AI/LAN intent boundary.
- `BattleState` is the authoritative mutable simulation snapshot with read-only public access.
- `CommandResult` returns acceptance, reason, state version, and events.
- `BattleEvent` is the event history boundary.
- `HexCoord` and `HexGrid` define coordinate and grid operations.

These are existing model contracts, not proof of a functioning resolver. Reconcile command legality and phase transitions before dependent AI or networking work begins. Proposed changes need owner review and a decision record here before implementation crosses module boundaries.
