package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ordered, rules-neutral presentation event emitted by the simulation. */
public final class BattleEvent {
    public static final String BATTLE_STARTED = "BATTLE_STARTED";
    public static final String ROUND_STARTED = "ROUND_STARTED";
    public static final String ACTIVATION_STARTED = "ACTIVATION_STARTED";
    public static final String ACTIVATION_SKIPPED = "ACTIVATION_SKIPPED";
    public static final String UNIT_MOVED = "UNIT_MOVED";
    public static final String ABILITY_USED = "ABILITY_USED";
    public static final String GUARD_USED = "GUARD_USED";
    public static final String DAMAGE = "DAMAGE";
    public static final String SHIELD_ABSORBED = "SHIELD_ABSORBED";
    public static final String HEAL = "HEAL";
    public static final String STATUS_APPLIED = "STATUS_APPLIED";
    public static final String STATUS_REFRESHED = "STATUS_REFRESHED";
    public static final String STATUS_REMOVED = "STATUS_REMOVED";
    public static final String STATUS_TICK = "STATUS_TICK";
    public static final String SHIELD_GRANTED = "SHIELD_GRANTED";
    public static final String SHIELD_EXPIRED = "SHIELD_EXPIRED";
    public static final String RESOURCE_GAINED = "RESOURCE_GAINED";
    public static final String RESOURCE_SPENT = "RESOURCE_SPENT";
    public static final String CHARGE_GAINED = "CHARGE_GAINED";
    public static final String CHARGE_SPENT = "CHARGE_SPENT";
    public static final String COOLDOWN_STARTED = "COOLDOWN_STARTED";
    public static final String INTERCEPT_SET = "INTERCEPT_SET";
    public static final String WARD_SET = "WARD_SET";
    public static final String RETALIATE_SET = "RETALIATE_SET";
    public static final String INTERCEPT_TRIGGERED = "INTERCEPT_TRIGGERED";
    public static final String WARD_TRIGGERED = "WARD_TRIGGERED";
    public static final String RETALIATE_TRIGGERED = "RETALIATE_TRIGGERED";
    public static final String KNOCKBACK = "KNOCKBACK";
    public static final String RITUAL_COMMITTED = "RITUAL_COMMITTED";
    public static final String RITUAL_RESOLVED = "RITUAL_RESOLVED";
    public static final String UNIT_DIED = "UNIT_DIED";
    public static final String ROUND_ENDED = "ROUND_ENDED";
    public static final String BATTLE_ENDED = "BATTLE_ENDED";

    public final long seq;
    public final String type;
    public final int round;
    public final String actorId;
    public final String targetId;
    public final String abilityId;
    public final String statusId;
    public final String resourceId;
    public final String reason;
    public final int amount;
    public final int hpAfter;
    public final int shieldAfter;
    public final int valueAfter;
    public final HexCoord cell;
    public final List<HexCoord> cells;
    public final String message;

    private BattleEvent(Builder b) {
        this.seq = b.seq;
        this.type = b.type;
        this.round = b.round;
        this.actorId = b.actorId;
        this.targetId = b.targetId;
        this.abilityId = b.abilityId;
        this.statusId = b.statusId;
        this.resourceId = b.resourceId;
        this.reason = b.reason;
        this.amount = b.amount;
        this.hpAfter = b.hpAfter;
        this.shieldAfter = b.shieldAfter;
        this.valueAfter = b.valueAfter;
        this.cell = b.cell;
        this.cells = Collections.unmodifiableList(new ArrayList<>(b.cells));
        this.message = b.message;
    }

    public static final class Builder {
        final long seq;
        final String type;
        final int round;
        String actorId;
        String targetId;
        String abilityId;
        String statusId;
        String resourceId;
        String reason;
        int amount;
        int hpAfter = -1;
        int shieldAfter = -1;
        int valueAfter = -1;
        HexCoord cell;
        List<HexCoord> cells = new ArrayList<>();
        String message = "";

        public Builder(long seq, String type, int round) {
            this.seq = seq;
            this.type = type;
            this.round = round;
        }

        public Builder actor(String v) { actorId = v; return this; }
        public Builder target(String v) { targetId = v; return this; }
        public Builder ability(String v) { abilityId = v; return this; }
        public Builder status(String v) { statusId = v; return this; }
        public Builder resource(String v) { resourceId = v; return this; }
        public Builder reason(String v) { reason = v; return this; }
        public Builder amount(int v) { amount = v; return this; }
        public Builder hpAfter(int v) { hpAfter = v; return this; }
        public Builder shieldAfter(int v) { shieldAfter = v; return this; }
        public Builder valueAfter(int v) { valueAfter = v; return this; }
        public Builder cell(HexCoord v) { cell = v; return this; }
        public Builder cells(List<HexCoord> v) { if (v != null) cells = new ArrayList<>(v); return this; }
        public Builder message(String v) { message = v == null ? "" : v; return this; }

        public BattleEvent build() {
            return new BattleEvent(this);
        }
    }
}
