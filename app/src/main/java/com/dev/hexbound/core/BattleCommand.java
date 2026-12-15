package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Player/AI/LAN intent. Commands never carry authoritative results; the
 * simulation validates and resolves them against current state.
 */
public final class BattleCommand {
    public enum Type {
        MOVE,
        USE_ABILITY,
        GUARD,
        RITUAL
    }

    public final Type type;
    public final String unitId;
    public final String abilityId;
    public final String ritualId;
    public final HexCoord targetCell;
    public final List<String> participantIds;
    public final List<String> targetUnitIds;
    public final long sequence;

    public BattleCommand(Type type, String unitId, String abilityId, String ritualId,
                         HexCoord targetCell, List<String> participantIds, List<String> targetUnitIds,
                         long sequence) {
        this.type = type;
        this.unitId = unitId;
        this.abilityId = abilityId;
        this.ritualId = ritualId;
        this.targetCell = targetCell;
        this.participantIds = participantIds == null ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(participantIds));
        this.targetUnitIds = targetUnitIds == null ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(targetUnitIds));
        this.sequence = sequence;
    }

    public static BattleCommand move(String unitId, HexCoord destination) {
        return new BattleCommand(Type.MOVE, unitId, null, null, destination, null, null, 0);
    }

    public static BattleCommand useAbility(String unitId, String abilityId, HexCoord targetCell,
                                           List<String> targetUnitIds) {
        return new BattleCommand(Type.USE_ABILITY, unitId, abilityId, null, targetCell, null,
                targetUnitIds, 0);
    }

    public static BattleCommand useAbilityOnUnit(String unitId, String abilityId, String targetUnitId) {
        return useAbility(unitId, abilityId, null, Collections.singletonList(targetUnitId));
    }

    public static BattleCommand useAbilityOnCell(String unitId, String abilityId, HexCoord targetCell) {
        return useAbility(unitId, abilityId, targetCell, null);
    }

    public static BattleCommand guard(String unitId) {
        return new BattleCommand(Type.GUARD, unitId, null, null, null, null, null, 0);
    }

    public static BattleCommand ritual(String initiatorId, String ritualId, List<String> participantIds,
                                       HexCoord targetCell, List<String> targetUnitIds) {
        return new BattleCommand(Type.RITUAL, initiatorId, null, ritualId, targetCell,
                participantIds, targetUnitIds, 0);
    }
}
