package com.dev.hexbound.core;

/** Flame Mantle retaliation, triggered once by an adjacent direct-HP attacker. */
public final class RetaliateEffect {
    public final int damage;
    public final String damageType;
    public final String statusId;
    public final int statusDurationTicks;
    public final int statusMagnitude;

    public RetaliateEffect(int damage, String damageType, String statusId, int statusDurationTicks, int statusMagnitude) {
        this.damage = damage;
        this.damageType = damageType;
        this.statusId = statusId;
        this.statusDurationTicks = statusDurationTicks;
        this.statusMagnitude = statusMagnitude;
    }

    public RetaliateEffect copy() {
        return new RetaliateEffect(damage, damageType, statusId, statusDurationTicks, statusMagnitude);
    }
}
