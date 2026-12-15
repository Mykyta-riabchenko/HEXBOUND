package com.dev.hexbound.core;

/** A separate shield HP pool. Older shields absorb first (lowest creation sequence). */
public final class ShieldInstance {
    public final long creationSeq;
    public final String sourceUnitId;
    public int amount;
    public int remainingRoundTicks;

    public ShieldInstance(long creationSeq, String sourceUnitId, int amount, int remainingRoundTicks) {
        this.creationSeq = creationSeq;
        this.sourceUnitId = sourceUnitId;
        this.amount = amount;
        this.remainingRoundTicks = remainingRoundTicks;
    }

    public ShieldInstance copy() {
        return new ShieldInstance(creationSeq, sourceUnitId, amount, remainingRoundTicks);
    }
}
