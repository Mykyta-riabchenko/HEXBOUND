package com.dev.hexbound.core;

/** Data definition for one shared status effect. */
public final class StatusDef {
    public static final String PHASE_ROUND_START = "round_start";
    public static final String PHASE_OWNER_ACTIVATION_START = "owner_activation_start";
    public static final String PHASE_OWNER_ACTIVATION_END = "owner_activation_end";

    public static final String STACK_REFRESH = "refresh";
    public static final String STACK_REFRESH_STRONGEST = "refresh_strongest";
    public static final String STACK_INDEPENDENT = "stack_independent";

    public final String id;
    public final String name;
    public final String description;
    public final String tickPhase;
    public final String stackPolicy;
    public final int maxStacks;
    public final boolean dispellable;
    public final boolean periodic;
    public final String damageType;
    public final boolean skipsMainAction;
    public final boolean preventsVoluntaryMovement;
    public final boolean preventsForcedMovement;
    public final boolean preventsMainAction;
    public final boolean blocksNonBasicAbilities;
    public final int incomingDamageBonus;
    public final int speedBonus;
    public final double incomingDamagePercent;
    public final double outgoingDamagePercent;

    public StatusDef(String id, String name, String description, String tickPhase, String stackPolicy,
                     int maxStacks, boolean dispellable, boolean periodic, String damageType,
                     boolean skipsMainAction, boolean preventsVoluntaryMovement, boolean preventsForcedMovement,
                     boolean preventsMainAction, boolean blocksNonBasicAbilities,
                     int incomingDamageBonus, int speedBonus,
                     double incomingDamagePercent, double outgoingDamagePercent) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.tickPhase = tickPhase;
        this.stackPolicy = stackPolicy;
        this.maxStacks = maxStacks;
        this.dispellable = dispellable;
        this.periodic = periodic;
        this.damageType = damageType;
        this.skipsMainAction = skipsMainAction;
        this.preventsVoluntaryMovement = preventsVoluntaryMovement;
        this.preventsForcedMovement = preventsForcedMovement;
        this.preventsMainAction = preventsMainAction;
        this.blocksNonBasicAbilities = blocksNonBasicAbilities;
        this.incomingDamageBonus = incomingDamageBonus;
        this.speedBonus = speedBonus;
        this.incomingDamagePercent = incomingDamagePercent;
        this.outgoingDamagePercent = outgoingDamagePercent;
    }

    public boolean ticksAtRoundStart() {
        return PHASE_ROUND_START.equals(tickPhase);
    }

    public boolean ticksAtOwnerStart() {
        return PHASE_OWNER_ACTIVATION_START.equals(tickPhase);
    }

    public boolean ticksAtOwnerEnd() {
        return PHASE_OWNER_ACTIVATION_END.equals(tickPhase);
    }
}
