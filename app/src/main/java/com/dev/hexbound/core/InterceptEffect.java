package com.dev.hexbound.core;

/** Knight Intercept link attached to a protected ally. */
public final class InterceptEffect {
    public final String knightId;
    public final String protectedUnitId;
    public final int redirectPercent;

    public InterceptEffect(String knightId, String protectedUnitId, int redirectPercent) {
        this.knightId = knightId;
        this.protectedUnitId = protectedUnitId;
        this.redirectPercent = redirectPercent;
    }

    public InterceptEffect copy() {
        return new InterceptEffect(knightId, protectedUnitId, redirectPercent);
    }
}
