package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mutable battle entity. Mutators are package-private: only BattleSimulation
 * (same package) may change authoritative state; UI/AI packages read getters.
 */
public final class UnitState {
    final String id;
    final String name;
    final String classId;
    final HexGrid.Side side;
    final int level;

    HexCoord position;
    int maxHp;
    int hp;
    final int baseAttack;
    final int baseDefense;
    final int baseMovement;
    final int baseSpeed;

    final String resourceId;
    final int resourceCap;
    int resource;

    final int chargeMax;
    int charge;

    boolean exhausted;
    boolean committed;
    boolean movedThisActivation;
    boolean actedThisActivation;
    boolean skipAllActivation;
    boolean skipMainActionActivation;

    final Map<String, Integer> cooldowns = new LinkedHashMap<>();
    final Map<String, Integer> ritualCooldowns = new LinkedHashMap<>();
    final List<StatusInstance> statuses = new ArrayList<>();
    final List<ShieldInstance> shields = new ArrayList<>();
    final List<InterceptEffect> intercepts = new ArrayList<>();
    final List<WardEffect> wards = new ArrayList<>();
    RetaliateEffect retaliate;

    final Set<String> resourceGainsThisActivation = new HashSet<>();
    int chargeGainedThisWindow;
    int passiveAllyResolveRound = -1;
    int guardDefenseBonus;

    UnitState(String id, String name, String classId, HexGrid.Side side, int level, HexCoord position,
              int maxHp, int baseAttack, int baseDefense, int baseMovement, int baseSpeed,
              String resourceId, int resourceCap, int resource, int chargeMax, int charge) {
        this.id = id;
        this.name = name;
        this.classId = classId;
        this.side = side;
        this.level = level;
        this.position = position;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.baseMovement = baseMovement;
        this.baseSpeed = baseSpeed;
        this.resourceId = resourceId;
        this.resourceCap = resourceCap;
        this.resource = resource;
        this.chargeMax = chargeMax;
        this.charge = charge;
    }

    UnitState copy() {
        UnitState c = new UnitState(id, name, classId, side, level, position, maxHp, baseAttack,
                baseDefense, baseMovement, baseSpeed, resourceId, resourceCap, resource, chargeMax, charge);
        c.hp = hp;
        c.exhausted = exhausted;
        c.committed = committed;
        c.movedThisActivation = movedThisActivation;
        c.actedThisActivation = actedThisActivation;
        c.skipAllActivation = skipAllActivation;
        c.skipMainActionActivation = skipMainActionActivation;
        c.cooldowns.putAll(cooldowns);
        c.ritualCooldowns.putAll(ritualCooldowns);
        for (StatusInstance s : statuses) c.statuses.add(s.copy());
        for (ShieldInstance s : shields) c.shields.add(s.copy());
        for (InterceptEffect i : intercepts) c.intercepts.add(i.copy());
        for (WardEffect w : wards) c.wards.add(w.copy());
        c.retaliate = retaliate == null ? null : retaliate.copy();
        c.resourceGainsThisActivation.addAll(resourceGainsThisActivation);
        c.chargeGainedThisWindow = chargeGainedThisWindow;
        c.passiveAllyResolveRound = passiveAllyResolveRound;
        c.guardDefenseBonus = guardDefenseBonus;
        return c;
    }

    // ----- read-only public API -----

    public String id() { return id; }
    public String name() { return name; }
    public String classId() { return classId; }
    public HexGrid.Side side() { return side; }
    public int level() { return level; }
    public HexCoord position() { return position; }
    public int maxHp() { return maxHp; }
    public int hp() { return hp; }
    public int baseAttack() { return baseAttack; }
    public int baseDefense() { return baseDefense; }
    public int baseMovement() { return baseMovement; }
    public int baseSpeed() { return baseSpeed; }
    public String resourceId() { return resourceId; }
    public int resourceCap() { return resourceCap; }
    public int resource() { return resource; }
    public int chargeMax() { return chargeMax; }
    public int charge() { return charge; }
    public boolean exhausted() { return exhausted; }
    public boolean committed() { return committed; }
    public boolean movedThisActivation() { return movedThisActivation; }
    public boolean actedThisActivation() { return actedThisActivation; }
    public boolean skipAllActivation() { return skipAllActivation; }
    public boolean skipMainActionActivation() { return skipMainActionActivation; }
    public int guardDefenseBonus() { return guardDefenseBonus; }

    public boolean isAlive() {
        return hp > 0;
    }

    public int cooldown(String abilityId) {
        Integer cd = cooldowns.get(abilityId);
        return cd == null ? 0 : cd;
    }

    public int ritualCooldown(String ritualId) {
        Integer cd = ritualCooldowns.get(ritualId);
        return cd == null ? 0 : cd;
    }

    public List<StatusInstance> statuses() {
        return Collections.unmodifiableList(statuses);
    }

    public StatusInstance status(String statusId) {
        for (StatusInstance s : statuses) {
            if (s.statusId.equals(statusId)) return s;
        }
        return null;
    }

    public boolean hasStatus(String statusId) {
        return status(statusId) != null;
    }

    public int statusCount(String statusId) {
        int n = 0;
        for (StatusInstance s : statuses) if (s.statusId.equals(statusId)) n++;
        return n;
    }

    public List<ShieldInstance> shields() {
        return Collections.unmodifiableList(shields);
    }

    public int totalShield() {
        int total = 0;
        for (ShieldInstance s : shields) total += s.amount;
        return total;
    }

    public List<InterceptEffect> intercepts() {
        return Collections.unmodifiableList(intercepts);
    }

    public List<WardEffect> wards() {
        return Collections.unmodifiableList(wards);
    }

    public RetaliateEffect retaliate() {
        return retaliate;
    }

    /** Exposed read-only for tests and diagnostics; do not mutate externally. */
    public Map<String, Integer> cooldownView() {
        return Collections.unmodifiableMap(new HashMap<>(cooldowns));
    }

    // ----- package-private mutation used by BattleSimulation -----

    void setPosition(HexCoord position) {
        this.position = position;
    }

    void addStatus(StatusInstance s) {
        statuses.add(s);
    }

    void removeStatusInstance(StatusInstance s) {
        statuses.remove(s);
    }

    boolean removeStatus(String statusId) {
        return statuses.removeIf(s -> s.statusId.equals(statusId));
    }

    void addShield(ShieldInstance s) {
        shields.add(s);
    }

    void removeShield(ShieldInstance s) {
        shields.remove(s);
    }

    void clearShields() {
        shields.clear();
    }

    void addIntercept(InterceptEffect i) {
        intercepts.add(i);
    }

    void addWard(WardEffect w) {
        wards.add(w);
    }
}
