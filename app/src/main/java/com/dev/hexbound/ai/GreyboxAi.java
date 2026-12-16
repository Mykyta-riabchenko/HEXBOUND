package com.dev.hexbound.ai;

import com.dev.hexbound.core.AbilityDef;
import com.dev.hexbound.core.BattleCommand;
import com.dev.hexbound.core.BattleSimulation;
import com.dev.hexbound.core.BattleState;
import com.dev.hexbound.core.ClassDef;
import com.dev.hexbound.core.GameContent;
import com.dev.hexbound.core.HexCoord;
import com.dev.hexbound.core.HexGrid;
import com.dev.hexbound.core.UnitState;
import com.dev.hexbound.core.ActionPreview;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Small, deterministic greybox opponent. It only submits validated BattleCommands. */
public final class GreyboxAi {
    private GreyboxAi() {
    }

    public static BattleCommand chooseCommand(BattleSimulation simulation, BattleState state) {
        if (simulation == null || state == null || state.isTerminal()
                || state.activeUnit() == null || state.activeSide() != HexGrid.Side.B) return null;

        UnitState actor = state.activeUnit();
        BattleCommand ability = chooseAbility(simulation, state, actor);
        if (ability != null) return ability;

        if (!actor.movedThisActivation() && !simulation.hasStatusFlag(actor, "preventsVoluntaryMovement")) {
            HexGrid.Reachable reachable = simulation.reachableCells(state, actor);
            List<HexCoord> destinations = new ArrayList<>(reachable.destinations());
            destinations.remove(actor.position());
            Collections.sort(destinations, Comparator
                    .comparingInt((HexCoord cell) -> nearestEnemyDistance(state, actor, cell))
                    .thenComparing(HexCoord::compareTo));

            HexCoord approach = null;
            int currentDistance = nearestEnemyDistance(state, actor, actor.position());
            for (HexCoord destination : destinations) {
                int distance = nearestEnemyDistance(state, actor, destination);
                if (distance >= currentDistance) continue;
                if (approach == null) approach = destination;

                BattleState afterMove = simulation.copyForSimulation(state);
                if (!simulation.execute(afterMove, BattleCommand.move(actor.id(), destination)).accepted) continue;
                UnitState movedActor = afterMove.unit(actor.id());
                if (chooseAbility(simulation, afterMove, movedActor) != null) {
                    return BattleCommand.move(actor.id(), destination);
                }
            }
            if (approach != null) return BattleCommand.move(actor.id(), approach);
        }

        return BattleCommand.guard(actor.id());
    }

    private static BattleCommand chooseAbility(BattleSimulation simulation, BattleState state, UnitState actor) {
        GameContent content = simulation.content();
        ClassDef cls = content.classDef(actor.classId());
        BattleCommand best = null;
        int bestScore = Integer.MIN_VALUE;

        for (String abilityId : cls.abilities) {
            AbilityDef ability = content.ability(abilityId);
            if ("SELF".equals(ability.targetType)) {
                BattleCommand command = BattleCommand.useAbility(actor.id(), ability.id, null,
                        Collections.<String>emptyList());
                ActionPreview preview = simulation.previewAbility(state, ability.id, null,
                        Collections.<String>emptyList());
                if (preview.legal) {
                    int score = score(ability, preview);
                    if (score > bestScore) { best = command; bestScore = score; }
                }
            } else if ("CELL".equals(ability.targetType)) {
                for (HexCoord cell : HexGrid.allCells()) {
                    ActionPreview preview = simulation.previewAbility(state, ability.id, cell,
                            Collections.<String>emptyList());
                    if (!preview.legal) continue;
                    int score = score(ability, preview);
                    if (score > bestScore) {
                        best = BattleCommand.useAbilityOnCell(actor.id(), ability.id, cell);
                        bestScore = score;
                    }
                }
            } else if ("ENEMY_UNIT".equals(ability.targetType)
                    || "ALLY_UNIT".equals(ability.targetType)) {
                HexGrid.Side targetSide = "ALLY_UNIT".equals(ability.targetType)
                        ? actor.side() : actor.side().other();
                for (UnitState target : state.unitsOfSide(targetSide, true)) {
                    List<String> ids = Collections.singletonList(target.id());
                    ActionPreview preview = simulation.previewAbility(state, ability.id, null, ids);
                    if (!preview.legal) continue;
                    int score = score(ability, preview);
                    if (score > bestScore) {
                        best = BattleCommand.useAbility(actor.id(), ability.id, null, ids);
                        bestScore = score;
                    }
                }
            } else if ("ENEMY_UNITS".equals(ability.targetType)) {
                List<String> candidates = new ArrayList<>();
                for (UnitState target : state.unitsOfSide(actor.side().other(), true)) {
                    if (ability.requiresStatus == null || target.hasStatus(ability.requiresStatus)) {
                        candidates.add(target.id());
                    }
                }
                int count = Math.min(ability.targetUnitMax, candidates.size());
                while (count >= ability.targetUnitMin) {
                    List<String> ids = new ArrayList<>(candidates.subList(0, count));
                    ActionPreview preview = simulation.previewAbility(state, ability.id, null, ids);
                    if (preview.legal) {
                        int score = score(ability, preview);
                        if (score > bestScore) {
                            best = BattleCommand.useAbility(actor.id(), ability.id, null, ids);
                            bestScore = score;
                        }
                        break;
                    }
                    count--;
                }
            }
        }
        return best;
    }

    private static int score(AbilityDef ability, ActionPreview preview) {
        int damage = 0;
        for (com.dev.hexbound.core.EffectDef effect : ability.effects) {
            if ("damage".equals(effect.type)) damage += Math.max(1, effect.power);
        }
        int targets = Math.max(1, preview.targetUnitIds.size());
        int score = damage * targets;
        if (ability.isUltimate()) score += 12;
        if ("DEFENSE".equals(ability.kind)) score += 4;
        if (ability.resourceCost > 0) score -= 2;
        return score;
    }

    private static int nearestEnemyDistance(BattleState state, UnitState actor, HexCoord from) {
        int nearest = Integer.MAX_VALUE;
        for (UnitState enemy : state.unitsOfSide(actor.side().other(), true)) {
            nearest = Math.min(nearest, HexGrid.distance(from, enemy.position()));
        }
        return nearest;
    }
}
