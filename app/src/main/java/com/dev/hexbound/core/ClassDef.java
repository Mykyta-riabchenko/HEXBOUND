package com.dev.hexbound.core;

import java.util.Collections;
import java.util.List;

/** Data definition of a class and its level-1 stats, resource and kit. */
public final class ClassDef {
    public final String id;
    public final String name;
    public final String role;
    public final List<String> tags;
    public final int baseHp;
    public final int baseAttack;
    public final int baseDefense;
    public final int baseMovement;
    public final int baseSpeed;
    public final int hpPerLevel;
    public final int attackPerLevel;
    public final int defensePerLevel;
    public final double skillScalePerLevel;
    public final String resourceId;
    public final String resourceName;
    public final int resourceCap;
    public final int resourceInitial;
    public final int chargeInitial;
    public final int chargeMax;
    public final List<String> abilities; // Attack, Defense, Ultimate in UI order
    public final List<PassiveDef> passives;

    public ClassDef(String id, String name, String role, List<String> tags,
                    int baseHp, int baseAttack, int baseDefense, int baseMovement, int baseSpeed,
                    int hpPerLevel, int attackPerLevel, int defensePerLevel, double skillScalePerLevel,
                    String resourceId, String resourceName, int resourceCap, int resourceInitial,
                    int chargeInitial, int chargeMax, List<String> abilities, List<PassiveDef> passives) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.tags = Collections.unmodifiableList(tags);
        this.baseHp = baseHp;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.baseMovement = baseMovement;
        this.baseSpeed = baseSpeed;
        this.hpPerLevel = hpPerLevel;
        this.attackPerLevel = attackPerLevel;
        this.defensePerLevel = defensePerLevel;
        this.skillScalePerLevel = skillScalePerLevel;
        this.resourceId = resourceId;
        this.resourceName = resourceName;
        this.resourceCap = resourceCap;
        this.resourceInitial = resourceInitial;
        this.chargeInitial = chargeInitial;
        this.chargeMax = chargeMax;
        this.abilities = Collections.unmodifiableList(abilities);
        this.passives = Collections.unmodifiableList(passives);
    }

    public boolean hasTag(String tag) {
        return tags.contains(tag);
    }
}
