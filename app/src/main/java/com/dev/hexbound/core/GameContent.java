package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable, data-driven content repository. All tunable numbers come from
 * assets/data/game_content.json (schemaVersion 1); simulation code contains only
 * rule mechanics keyed by stable effect/type IDs.
 */
public final class GameContent {
    public static final int SCHEMA_VERSION = 1;

    public static final class ContentRules {
        public final int chargeMax;
        public final int chargeCapPerActivation;
        public final int chargeDamageDealt;
        public final int chargeHpDamageTaken;
        public final int chargeDefenseUse;
        public final int chargeStatusOrProtect;
        public final int guardDefenseBonus;
        public final int ritualDamageCapPercent;
        public final int ritualShieldCapPercent;

        public ContentRules(int chargeMax, int chargeCapPerActivation, int chargeDamageDealt,
                            int chargeHpDamageTaken, int chargeDefenseUse, int chargeStatusOrProtect,
                            int guardDefenseBonus, int ritualDamageCapPercent, int ritualShieldCapPercent) {
            this.chargeMax = chargeMax;
            this.chargeCapPerActivation = chargeCapPerActivation;
            this.chargeDamageDealt = chargeDamageDealt;
            this.chargeHpDamageTaken = chargeHpDamageTaken;
            this.chargeDefenseUse = chargeDefenseUse;
            this.chargeStatusOrProtect = chargeStatusOrProtect;
            this.guardDefenseBonus = guardDefenseBonus;
            this.ritualDamageCapPercent = ritualDamageCapPercent;
            this.ritualShieldCapPercent = ritualShieldCapPercent;
        }
    }

    public final int schemaVersion;
    public final String contentVersion;
    public final ContentRules rules;
    public final Map<String, StatusDef> statuses;
    public final Map<String, ClassDef> classes;
    public final Map<String, AbilityDef> abilities;
    public final Map<String, RitualDef> rituals;
    public final Map<String, ScenarioDef> scenarios;

    GameContent(int schemaVersion, String contentVersion, ContentRules rules,
                Map<String, StatusDef> statuses, Map<String, ClassDef> classes,
                Map<String, AbilityDef> abilities, Map<String, RitualDef> rituals,
                Map<String, ScenarioDef> scenarios) {
        this.schemaVersion = schemaVersion;
        this.contentVersion = contentVersion;
        this.rules = rules;
        this.statuses = Collections.unmodifiableMap(new LinkedHashMap<>(statuses));
        this.classes = Collections.unmodifiableMap(new LinkedHashMap<>(classes));
        this.abilities = Collections.unmodifiableMap(new LinkedHashMap<>(abilities));
        this.rituals = Collections.unmodifiableMap(new LinkedHashMap<>(rituals));
        this.scenarios = Collections.unmodifiableMap(new LinkedHashMap<>(scenarios));
    }

    public StatusDef status(String id) {
        StatusDef s = statuses.get(id);
        if (s == null) throw new IllegalArgumentException("Unknown status id: " + id);
        return s;
    }

    public ClassDef classDef(String id) {
        ClassDef c = classes.get(id);
        if (c == null) throw new IllegalArgumentException("Unknown class id: " + id);
        return c;
    }

    public AbilityDef ability(String id) {
        AbilityDef a = abilities.get(id);
        if (a == null) throw new IllegalArgumentException("Unknown ability id: " + id);
        return a;
    }

    public RitualDef ritual(String id) {
        RitualDef r = rituals.get(id);
        if (r == null) throw new IllegalArgumentException("Unknown ritual id: " + id);
        return r;
    }

    public ScenarioDef scenario(String id) {
        ScenarioDef s = scenarios.get(id);
        if (s == null) throw new IllegalArgumentException("Unknown scenario id: " + id);
        return s;
    }

    public List<RitualDef> allRituals() {
        return Collections.unmodifiableList(new ArrayList<>(rituals.values()));
    }

    /** Runtime validation for loaded content; throws with a precise message on bad references. */
    public void validate() {
        if (schemaVersion != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Unsupported content schemaVersion " + schemaVersion);
        }
        for (ClassDef c : classes.values()) {
            if (c.abilities.size() != 3) {
                throw new IllegalArgumentException("Class " + c.id + " must define Attack, Defense and Ultimate");
            }
            for (String abilityId : c.abilities) {
                if (!abilities.containsKey(abilityId)) {
                    throw new IllegalArgumentException("Class " + c.id + " references unknown ability " + abilityId);
                }
            }
            for (PassiveDef p : c.passives) {
                if (p.statusId != null && !statuses.containsKey(p.statusId)) {
                    throw new IllegalArgumentException("Passive references unknown status " + p.statusId);
                }
            }
            if (!statuses.isEmpty() && c.resourceId == null) {
                throw new IllegalArgumentException("Class " + c.id + " has no resource");
            }
        }
        for (AbilityDef a : abilities.values()) {
            for (EffectDef e : a.effects) {
                if (e.statusId != null && !statuses.containsKey(e.statusId)) {
                    throw new IllegalArgumentException("Ability " + a.id + " references unknown status " + e.statusId);
                }
            }
            if (a.requiresStatus != null && !statuses.containsKey(a.requiresStatus)) {
                throw new IllegalArgumentException("Ability " + a.id + " requires unknown status " + a.requiresStatus);
            }
        }
        for (RitualDef r : rituals.values()) {
            if (r.statusId != null && !statuses.containsKey(r.statusId)) {
                throw new IllegalArgumentException("Ritual " + r.id + " references unknown status " + r.statusId);
            }
            if (!"QUICK".equals(r.kind)) {
                throw new IllegalArgumentException("Ritual " + r.id + " is not QUICK; advanced rituals are not implemented in greybox");
            }
        }
        for (ScenarioDef s : scenarios.values()) {
            for (ScenarioDef.UnitSpec u : s.units) {
                if (!classes.containsKey(u.classId)) {
                    throw new IllegalArgumentException("Scenario " + s.id + " references unknown class " + u.classId);
                }
                ClassDef unitClass = classes.get(u.classId);
                if (u.resourceInitial > unitClass.resourceCap) {
                    throw new IllegalArgumentException("Scenario " + s.id + " gives " + u.id
                            + " more resource than its class cap");
                }
            }
        }
    }
}
