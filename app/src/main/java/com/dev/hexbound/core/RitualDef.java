package com.dev.hexbound.core;

import java.util.List;

/** Data definition for a team ritual recipe. Greybox implements QUICK rituals only. */
public final class RitualDef {
    public static final String PATTERN_ADJACENT_CONNECTED = "adjacent_pair_connected";
    public static final String PATTERN_UNIT_TRIANGLE = "unit_triangle";

    public static final String COST_FIXED_RESOURCE = "fixed_resource";
    public static final String COST_CLASS_RESOURCE = "class_resource";

    public static final String EFFECT_DAMAGE_STATUS = "ritual_damage_status";
    public static final String EFFECT_TRIANGLE_SHIELD = "ritual_triangle_shield";

    public final String id;
    public final String name;
    public final String description;
    public final String kind; // QUICK
    public final int participantCount;
    public final List<String> participantTags;
    public final String patternType;
    public final String costType;
    public final String costResource; // "class" or a fixed resource ID
    public final int costAmount;
    public final int cooldownRounds;
    public final String effectType;

    // ritual_damage_status
    public final int power;
    public final String damageType;
    public final String statusId;
    public final int statusDurationTicks;
    public final int statusMagnitude;
    public final int targetRange;
    public final boolean losFromFirst;
    public final int damageCapPercent;

    // ritual_triangle_shield
    public final int shieldAmount;
    public final int shieldDurationTicks;
    public final double areaRadius;
    public final int maxShieldTargets;

    public RitualDef(String id, String name, String description, String kind, int participantCount,
                     List<String> participantTags, String patternType, String costType, String costResource,
                     int costAmount, int cooldownRounds, String effectType, int power, String damageType,
                     String statusId, int statusDurationTicks, int statusMagnitude, int targetRange,
                     boolean losFromFirst, int damageCapPercent, int shieldAmount, int shieldDurationTicks,
                     double areaRadius, int maxShieldTargets) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.kind = kind;
        this.participantCount = participantCount;
        this.participantTags = participantTags;
        this.patternType = patternType;
        this.costType = costType;
        this.costResource = costResource;
        this.costAmount = costAmount;
        this.cooldownRounds = cooldownRounds;
        this.effectType = effectType;
        this.power = power;
        this.damageType = damageType;
        this.statusId = statusId;
        this.statusDurationTicks = statusDurationTicks;
        this.statusMagnitude = statusMagnitude;
        this.targetRange = targetRange;
        this.losFromFirst = losFromFirst;
        this.damageCapPercent = damageCapPercent;
        this.shieldAmount = shieldAmount;
        this.shieldDurationTicks = shieldDurationTicks;
        this.areaRadius = areaRadius;
        this.maxShieldTargets = maxShieldTargets;
    }
}
