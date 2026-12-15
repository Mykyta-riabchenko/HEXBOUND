package com.dev.hexbound.core;

/**
 * Data-defined effect attached to an ability. The simulation owns the mechanics
 * for each stable {@code type}; values are always supplied by content data.
 */
public final class EffectDef {
    public final String type;

    // damage
    public final int power;
    public final String damageType;
    public final boolean directSingleTarget;
    public final boolean areaEnemies;

    // apply_status
    public final String statusId;
    public final int durationTicks;
    public final int magnitude;

    // push
    public final int distance;

    // gain_resource
    public final int amount;
    public final boolean oncePerActivation;
    public final String condition;

    // grant_shield
    public final boolean selfAsTarget;
    public final int radius;
    public final int selfAmount;
    public final int durationRounds;
    public final boolean replaceOnlyIfLarger;

    // intercept / ward
    public final int redirectPercent;
    public final boolean directOnly;
    public final boolean requireAdjacent;
    public final boolean untilCasterNextActivation;
    public final boolean untilTargetNextActivation;

    // retaliate
    // damage, damageType, statusId, durationTicks, magnitude, requireAdjacent reused

    EffectDef(Builder b) {
        this.type = b.type;
        this.power = b.power;
        this.damageType = b.damageType;
        this.directSingleTarget = b.directSingleTarget;
        this.areaEnemies = b.areaEnemies;
        this.statusId = b.statusId;
        this.durationTicks = b.durationTicks;
        this.magnitude = b.magnitude;
        this.distance = b.distance;
        this.amount = b.amount;
        this.oncePerActivation = b.oncePerActivation;
        this.condition = b.condition;
        this.selfAsTarget = b.selfAsTarget;
        this.radius = b.radius;
        this.selfAmount = b.selfAmount;
        this.durationRounds = b.durationRounds;
        this.replaceOnlyIfLarger = b.replaceOnlyIfLarger;
        this.redirectPercent = b.redirectPercent;
        this.directOnly = b.directOnly;
        this.requireAdjacent = b.requireAdjacent;
        this.untilCasterNextActivation = b.untilCasterNextActivation;
        this.untilTargetNextActivation = b.untilTargetNextActivation;
    }

    public static final class Builder {
        final String type;
        int power;
        String damageType = "physical";
        boolean directSingleTarget;
        boolean areaEnemies;
        String statusId;
        int durationTicks;
        int magnitude;
        int distance;
        int amount;
        boolean oncePerActivation;
        String condition = "always";
        boolean selfAsTarget;
        int radius;
        int selfAmount;
        int durationRounds;
        boolean replaceOnlyIfLarger;
        int redirectPercent;
        boolean directOnly = true;
        boolean requireAdjacent = true;
        boolean untilCasterNextActivation = true;
        boolean untilTargetNextActivation = true;

        public Builder(String type) {
            this.type = type;
        }
    }
}
