package com.dev.hexbound.core;

/** Faithful Companion ward: reduces the next direct single-target damage instance. */
public final class WardEffect {
    public final String sourceUnitId;
    public final int amount;

    public WardEffect(String sourceUnitId, int amount) {
        this.sourceUnitId = sourceUnitId;
        this.amount = amount;
    }

    public WardEffect copy() {
        return new WardEffect(sourceUnitId, amount);
    }
}
