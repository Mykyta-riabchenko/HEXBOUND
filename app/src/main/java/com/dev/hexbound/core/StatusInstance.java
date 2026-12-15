package com.dev.hexbound.core;

/** One live status instance. Supports refreshing or independent stacks per StatusDef. */
public final class StatusInstance {
    public final String statusId;
    public final String sourceUnitId;
    public final int appliedRound;
    public int remainingTicks;
    public int magnitude;

    public StatusInstance(String statusId, String sourceUnitId, int appliedRound, int remainingTicks, int magnitude) {
        this.statusId = statusId;
        this.sourceUnitId = sourceUnitId;
        this.appliedRound = appliedRound;
        this.remainingTicks = remainingTicks;
        this.magnitude = magnitude;
    }

    public StatusInstance copy() {
        return new StatusInstance(statusId, sourceUnitId, appliedRound, remainingTicks, magnitude);
    }
}
