package com.dev.hexbound.core;

import java.util.Collections;
import java.util.List;

/** Immutable class ability definition loaded from content data. */
public final class AbilityDef {
    public final String id;
    public final String name;
    public final String description;
    public final String kind;          // ATTACK, DEFENSE, ULTIMATE
    public final boolean attackTag;    // counts as an attack for passives such as Kindling
    public final boolean nonBasic;     // blocked by Silenced
    public final String targetType;    // ENEMY_UNIT, ALLY_UNIT, SELF, CELL, ENEMY_UNITS
    public final int minRange;
    public final int maxRange;
    public final boolean requiresLos;
    public final int radius;           // AoE preview radius; 0 for single target
    public final boolean centerNotAlly;
    public final int targetUnitMin;
    public final int targetUnitMax;
    public final String requiresStatus;
    public final int resourceCost;
    public final int chargeCost;
    public final int cooldown;
    public final int chargeOnUse;
    public final boolean chargeOnHpDamage;
    public final List<EffectDef> effects;

    public AbilityDef(String id, String name, String description, String kind, boolean attackTag,
                      boolean nonBasic, String targetType, int minRange, int maxRange, boolean requiresLos,
                      int radius, boolean centerNotAlly, int targetUnitMin, int targetUnitMax,
                      String requiresStatus, int resourceCost, int chargeCost, int cooldown,
                      int chargeOnUse, boolean chargeOnHpDamage, List<EffectDef> effects) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.kind = kind;
        this.attackTag = attackTag;
        this.nonBasic = nonBasic;
        this.targetType = targetType;
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.requiresLos = requiresLos;
        this.radius = radius;
        this.centerNotAlly = centerNotAlly;
        this.targetUnitMin = targetUnitMin;
        this.targetUnitMax = targetUnitMax;
        this.requiresStatus = requiresStatus;
        this.resourceCost = resourceCost;
        this.chargeCost = chargeCost;
        this.cooldown = cooldown;
        this.chargeOnUse = chargeOnUse;
        this.chargeOnHpDamage = chargeOnHpDamage;
        this.effects = Collections.unmodifiableList(effects);
    }

    public boolean isUltimate() {
        return "ULTIMATE".equals(kind);
    }
}
