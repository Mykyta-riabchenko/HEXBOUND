package com.dev.hexbound.core;

/** Passive rule descriptor; mechanics are generic and keyed by {@code type}. */
public final class PassiveDef {
    public static final String ADJACENT_ALLY_DEFENSE = "adjacent_ally_defense";
    public static final String ADJACENT_ALLY_HP_DAMAGE_RESOLVE = "adjacent_ally_hp_damage_resolve";
    public static final String BONUS_VS_STATUS = "bonus_vs_status";
    public static final String SPEED_WHILE_ENEMY_HAS_STATUS = "speed_while_enemy_has_status";
    public static final String MARK_TEAM_BONUS_DOCUMENTED = "mark_team_bonus";

    public final String id;
    public final String name;
    public final String description;
    public final String type;
    public final String statusId;
    public final int perAlly;
    public final int max;
    public final int amount;
    public final int bonus;

    public PassiveDef(String id, String name, String description, String type, String statusId,
                      int perAlly, int max, int amount, int bonus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.statusId = statusId;
        this.perAlly = perAlly;
        this.max = max;
        this.amount = amount;
        this.bonus = bonus;
    }
}
