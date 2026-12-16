package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Deterministic, UI-independent battle rules engine.
 *
 * <p>All commands are validated completely before any mutation. Rejections do not
 * change state, spend resources or emit events. Accepted commands bump
 * {@code stateVersion} exactly once and return the ordered events produced while
 * resolving the command.</p>
 */
public final class BattleSimulation {
    private final GameContent content;

    public BattleSimulation(GameContent content) {
        if (content == null) throw new IllegalArgumentException("content is required");
        this.content = content;
    }

    public GameContent content() {
        return content;
    }

    // =====================================================================
    // Setup
    // =====================================================================

    public BattleState createBattle(String scenarioId) {
        return createBattle(scenarioId, 0L);
    }

    public BattleState createBattle(String scenarioId, long seed) {
        ScenarioDef scenario = content.scenarios.get(scenarioId);
        if (scenario == null) {
            throw new IllegalArgumentException("Unknown scenario: " + scenarioId);
        }
        BattleState state = new BattleState(scenario.id, content.schemaVersion, content.contentVersion, seed);
        List<ScenarioDef.UnitSpec> specs = new ArrayList<>(scenario.units);
        Collections.sort(specs, Comparator.comparing(s -> s.id));
        Set<String> seen = new HashSet<>();
        Set<HexCoord> occupied = new HashSet<>();
        for (ScenarioDef.UnitSpec spec : specs) {
            if (!seen.add(spec.id)) {
                throw new IllegalArgumentException("Duplicate unit id in scenario " + scenario.id + ": " + spec.id);
            }
            ClassDef cls = content.classes.get(spec.classId);
            if (cls == null) {
                throw new IllegalArgumentException("Unknown class " + spec.classId + " for unit " + spec.id);
            }
            if (spec.level < 1) {
                throw new IllegalArgumentException("Unit " + spec.id + " has invalid level " + spec.level);
            }
            if (!HexGrid.inBounds(spec.q, spec.r)) {
                throw new IllegalArgumentException("Unit " + spec.id + " is placed out of bounds: " + spec.cell());
            }
            if (!occupied.add(spec.cell())) {
                throw new IllegalArgumentException("Duplicate deployment cell " + spec.cell() + " in scenario " + scenario.id);
            }
            int levels = spec.level - 1;
            int maxHp = cls.baseHp + cls.hpPerLevel * levels;
            int attack = cls.baseAttack + cls.attackPerLevel * levels;
            int defense = cls.baseDefense + cls.defensePerLevel * levels;
            int resource = clamp(spec.resourceInitial < 0 ? cls.resourceInitial : spec.resourceInitial,
                    0, cls.resourceCap);
            int charge = clamp(cls.chargeInitial, 0, Math.min(cls.chargeMax, content.rules.chargeMax));
            UnitState unit = new UnitState(spec.id, spec.name, cls.id, spec.side, spec.level, spec.cell(),
                    maxHp, attack, defense, cls.baseMovement, cls.baseSpeed,
                    cls.resourceId, cls.resourceCap, resource, cls.chargeMax, charge);
            state.putUnit(unit);
        }
        return state;
    }

    public CommandResult startBattle(BattleState state) {
        if (state == null) return CommandResult.rejected("INVALID_COMMAND", "State is null", 0);
        if (state.phase != BattleState.Phase.SETUP) {
            return CommandResult.rejected("WRONG_PHASE", "Battle has already started", state.stateVersion);
        }
        if (state.livingCount(HexGrid.Side.A) == 0 || state.livingCount(HexGrid.Side.B) == 0) {
            return CommandResult.rejected("EMPTY_ROSTER", "Both sides need at least one unit", state.stateVersion);
        }
        int start = state.events.size();
        emit(state, ev(state, BattleEvent.BATTLE_STARTED)
                .message("Battle started: " + state.scenarioId));
        runRoundStart(state);
        state.bumpVersion();
        return CommandResult.accepted("Battle started", state.stateVersion, eventsSince(state, start));
    }

    // =====================================================================
    // Command execution
    // =====================================================================

    public CommandResult execute(BattleState state, BattleCommand command) {
        if (state == null) return CommandResult.rejected("INVALID_COMMAND", "State is null", 0);
        if (command == null || command.type == null) {
            return CommandResult.rejected("INVALID_COMMAND", "Command is null", state.stateVersion);
        }
        if (state.phase == BattleState.Phase.FINISHED) {
            return CommandResult.rejected("WRONG_PHASE", "Battle is finished (" + state.outcome + ")",
                    state.stateVersion);
        }
        int start = state.events.size();
        String acceptedMessage;
        try {
            switch (command.type) {
                case MOVE: {
                    MovePlan plan = validateMove(state, command);
                    applyMove(state, plan);
                    acceptedMessage = "";
                    break;
                }
                case USE_ABILITY: {
                    AbilityPlan plan = validateAbilityCommand(state, command);
                    applyAbility(state, plan);
                    acceptedMessage = "";
                    break;
                }
                case GUARD: {
                    GuardPlan plan = validateGuard(state, command);
                    applyGuard(state, plan);
                    acceptedMessage = "";
                    break;
                }
                case RITUAL: {
                    RitualPlan plan = validateRitualCommand(state, command);
                    applyRitual(state, plan);
                    acceptedMessage = "";
                    break;
                }
                default:
                    throw new Rejection("INVALID_COMMAND", "Unsupported command type " + command.type);
            }
        } catch (Rejection r) {
            return CommandResult.rejected(r.code, r.getMessage(), state.stateVersion);
        }
        state.bumpVersion();
        return CommandResult.accepted(acceptedMessage, state.stateVersion, eventsSince(state, start));
    }

    // =====================================================================
    // Pure queries (UI / AI)
    // =====================================================================

    public int effectiveDefense(BattleState state, UnitState unit) {
        int defense = unit.baseDefense() + unit.guardDefenseBonus();
        ClassDef cls = content.classDef(unit.classId());
        for (PassiveDef p : cls.passives) {
            if (PassiveDef.ADJACENT_ALLY_DEFENSE.equals(p.type)) {
                int adjacentAllies = 0;
                for (UnitState ally : state.unitsOfSide(unit.side(), true)) {
                    if (!ally.id().equals(unit.id()) && HexGrid.adjacent(ally.position(), unit.position())) {
                        adjacentAllies++;
                    }
                }
                int bonus = adjacentAllies * p.perAlly;
                if (p.max > 0) bonus = Math.min(bonus, p.max);
                defense += bonus;
            }
        }
        return Math.max(0, defense);
    }

    public int effectiveSpeed(BattleState state, UnitState unit) {
        int speed = unit.baseSpeed();
        for (StatusInstance s : unit.statuses()) {
            speed += content.status(s.statusId).speedBonus;
        }
        ClassDef cls = content.classDef(unit.classId());
        for (PassiveDef p : cls.passives) {
            if (PassiveDef.SPEED_WHILE_ENEMY_HAS_STATUS.equals(p.type) && p.statusId != null) {
                for (UnitState enemy : state.unitsOfSide(unit.side().other(), true)) {
                    if (enemy.hasStatus(p.statusId)) {
                        speed += p.bonus;
                        break;
                    }
                }
            }
        }
        return Math.max(0, speed);
    }

    public int effectiveMovement(BattleState state, UnitState unit) {
        // No starter kit or implemented status modifies movement yet (Haste magnitude data is not supplied).
        return Math.max(0, unit.baseMovement());
    }

    public HexGrid.Reachable reachableCells(BattleState state, UnitState unit) {
        if (unit == null) throw new IllegalArgumentException("unit is required");
        final String unitId = unit.id();
        return HexGrid.findReachable(unit.position(), effectiveMovement(state, unit), null, null,
                cell -> {
                    UnitState occupant = state.unitAt(cell);
                    return occupant != null && !occupant.id().equals(unitId);
                }, false);
    }

    public boolean hasStatusFlag(UnitState unit, String flag) {
        for (StatusInstance s : unit.statuses()) {
            StatusDef def = content.status(s.statusId);
            switch (flag) {
                case "preventsMainAction": if (def.preventsMainAction) return true; break;
                case "skipsMainAction": if (def.skipsMainAction) return true; break;
                case "preventsVoluntaryMovement": if (def.preventsVoluntaryMovement) return true; break;
                case "preventsForcedMovement": if (def.preventsForcedMovement) return true; break;
                case "blocksNonBasicAbilities": if (def.blocksNonBasicAbilities) return true; break;
                default: throw new IllegalArgumentException("Unknown status flag " + flag);
            }
        }
        return false;
    }

    public ActionPreview previewAbility(BattleState state, String abilityId, HexCoord targetCell,
                                        List<String> targetUnitIds) {
        if (state == null) return ActionPreview.rejected("INVALID_COMMAND", "No battle state");
        if (state.phase() != BattleState.Phase.ACTIVATION || state.activeUnit() == null) {
            return ActionPreview.rejected("WRONG_PHASE", "No active activation");
        }
        UnitState actor = state.activeUnit();
        AbilityDef ability = abilityId == null ? null : content.abilities.get(abilityId);
        if (ability == null) return ActionPreview.rejected("UNKNOWN_ABILITY", "Unknown ability " + abilityId);
        try {
            TargetPlan plan = validateAbilityUse(state, actor, ability, targetCell,
                    targetUnitIds == null ? Collections.<String>emptyList() : targetUnitIds);
            List<String> lines = buildAbilityPreviewLines(state, actor, ability, plan);
            return new ActionPreview(true, "OK", ability.name + " is legal", plan.centerCell,
                    plan.affectedCells, plan.previewUnitIds, lines);
        } catch (Rejection r) {
            return ActionPreview.rejected(r.code, r.getMessage());
        }
    }

    public ActionPreview previewRitual(BattleState state, String ritualId, List<String> participantIds,
                                       HexCoord targetCell, List<String> targetUnitIds) {
        if (state == null) return ActionPreview.rejected("INVALID_COMMAND", "No battle state");
        if (state.phase() != BattleState.Phase.ACTIVATION || state.activeUnit() == null) {
            return ActionPreview.rejected("wrong_phase", "No active activation");
        }
        UnitState actor = state.activeUnit();
        try {
            RitualPlan plan = validateRitual(state, actor, ritualId, participantIds, targetUnitIds);
            List<String> lines = buildRitualPreviewLines(state, actor, plan);
            HexCoord center = plan.ritual.effectType.equals(RitualDef.EFFECT_DAMAGE_STATUS)
                    ? plan.targets.get(0).position() : actor.position();
            return new ActionPreview(true, "OK", plan.ritual.name + " is legal", center,
                    plan.affectedCells, plan.previewUnitIds, lines);
        } catch (Rejection r) {
            return ActionPreview.rejected(r.code, r.getMessage());
        }
    }

    // =====================================================================
    // Round / activation flow
    // =====================================================================

    private void runRoundStart(BattleState state) {
        state.phase = BattleState.Phase.ROUND_START;
        state.activeSide = null;
        state.activeUnitId = null;
        state.round++;
        for (HexGrid.Side side : HexGrid.Side.values()) state.queue(side).clear();
        emit(state, ev(state, BattleEvent.ROUND_STARTED).message("Round " + state.round + " begins"));

        for (UnitState u : state.units()) {
            u.exhausted = false;
            u.committed = false;
            u.movedThisActivation = false;
            u.actedThisActivation = false;
            u.skipAllActivation = false;
            u.skipMainActionActivation = false;
            u.guardDefenseBonus = 0;
            u.resourceGainsThisActivation.clear();
        }

        // 1. Round-start status ticks in stable unit-id order.
        for (UnitState u : state.units()) {
            if (u.isAlive()) tickStatuses(state, u, StatusDef.PHASE_ROUND_START);
        }

        // 2. Shield duration ticks (after periodic damage).
        for (UnitState u : state.units()) {
            if (!u.isAlive() || u.shields().isEmpty()) continue;
            List<ShieldInstance> shieldSnapshot = new ArrayList<>(u.shields());
            for (ShieldInstance sh : shieldSnapshot) {
                if (!u.shields().contains(sh)) continue;
                sh.remainingRoundTicks--;
                if (sh.remainingRoundTicks <= 0) {
                    u.removeShield(sh);
                    emit(state, ev(state, BattleEvent.SHIELD_EXPIRED)
                            .actor(u.id()).target(u.id()).amount(sh.amount).shieldAfter(u.totalShield())
                            .reason("duration")
                            .message(u.name() + "'s " + sh.amount + " shield expires"));
                }
            }
        }

        if (maybeFinishBattle(state)) return;

        // 3. Build eligible queues: effective Speed descending, then stable unit id ascending.
        for (HexGrid.Side side : HexGrid.Side.values()) {
            List<UnitState> living = new ArrayList<>(state.unitsOfSide(side, true));
            Collections.sort(living, (a, b) -> {
                int bySpeed = Integer.compare(effectiveSpeed(state, b), effectiveSpeed(state, a));
                if (bySpeed != 0) return bySpeed;
                return a.id().compareTo(b.id());
            });
            for (UnitState u : living) state.queue(side).addLast(u.id());
        }

        // 4. Opening side: higher speed of next eligible unit; tie goes to side A.
        HexGrid.Side opening = openingSide(state);
        HexGrid.Side next = pickNextSide(state, opening);
        if (next == null) {
            // Defensive: no eligible units at all (should have finished above).
            maybeFinishBattle(state);
            return;
        }
        state.activeSide = next;
        String unitId = state.queue(next).pollFirst();
        startActivation(state, state.unit(unitId));
    }

    private HexGrid.Side openingSide(BattleState state) {
        UnitState a = state.unit(state.queue(HexGrid.Side.A).peekFirst());
        UnitState b = state.unit(state.queue(HexGrid.Side.B).peekFirst());
        if (a == null && b == null) return HexGrid.Side.A;
        if (a == null) return HexGrid.Side.B;
        if (b == null) return HexGrid.Side.A;
        int speedA = effectiveSpeed(state, a);
        int speedB = effectiveSpeed(state, b);
        return speedA >= speedB ? HexGrid.Side.A : HexGrid.Side.B;
    }

    private void cleanQueue(BattleState state, HexGrid.Side side) {
        while (!state.queue(side).isEmpty()) {
            UnitState u = state.unit(state.queue(side).peekFirst());
            if (u == null || !u.isAlive() || u.exhausted) {
                state.queue(side).pollFirst();
            } else {
                break;
            }
        }
    }

    private HexGrid.Side pickNextSide(BattleState state, HexGrid.Side preferred) {
        cleanQueue(state, preferred);
        cleanQueue(state, preferred.other());
        if (!state.queue(preferred).isEmpty()) return preferred;
        if (!state.queue(preferred.other()).isEmpty()) return preferred.other();
        return null;
    }

    private void startActivation(BattleState state, UnitState unit) {
        state.phase = BattleState.Phase.ACTIVATION;
        state.activeSide = unit.side();
        state.activeUnitId = unit.id();

        // Cooldowns decrement at the start of the owner's activation.
        for (Map.Entry<String, Integer> e : unit.cooldowns.entrySet()) {
            if (e.getValue() > 0) e.setValue(e.getValue() - 1);
        }
        for (Map.Entry<String, Integer> e : unit.ritualCooldowns.entrySet()) {
            if (e.getValue() > 0) e.setValue(e.getValue() - 1);
        }

        // "Until caster's next activation" effects sourced by this unit end now.
        for (UnitState other : state.units()) {
            other.intercepts.removeIf(link -> link.knightId.equals(unit.id()));
        }
        unit.retaliate = null;
        // "Until target's next activation" ward ends now.
        unit.wards.clear();

        // Per-activation flags and charge window reset.
        unit.movedThisActivation = false;
        unit.actedThisActivation = false;
        unit.skipAllActivation = false;
        unit.skipMainActionActivation = false;
        unit.committed = false;
        unit.resourceGainsThisActivation.clear();
        unit.chargeGainedThisWindow = 0;

        emit(state, ev(state, BattleEvent.ACTIVATION_STARTED)
                .actor(unit.id()).cell(unit.position()).amount(effectiveSpeed(state, unit))
                .message(unit.name() + " (" + unit.side() + ") activates"));

        tickStatuses(state, unit, StatusDef.PHASE_OWNER_ACTIVATION_START);
        if (!unit.isAlive()) {
            concludeActivation(state, unit);
            return;
        }

        if (hasStatusFlag(unit, "preventsMainAction")) {
            unit.skipAllActivation = true;
            emit(state, ev(state, BattleEvent.ACTIVATION_SKIPPED)
                    .actor(unit.id()).reason("frozen")
                    .message(unit.name() + " is Frozen and skips this activation"));
            concludeActivation(state, unit);
            return;
        }
        if (hasStatusFlag(unit, "skipsMainAction")) {
            unit.skipMainActionActivation = true;
        }
    }

    private void concludeActivation(BattleState state, UnitState unit) {
        if (state.phase == BattleState.Phase.FINISHED) return;
        HexGrid.Side previousSide = unit.side();
        if (unit.isAlive()) {
            tickStatuses(state, unit, StatusDef.PHASE_OWNER_ACTIVATION_END);
            unit.exhausted = true;
        }
        state.activeUnitId = null;
        state.activeSide = null;
        advanceAfterActivation(state, previousSide);
    }

    private void advanceAfterActivation(BattleState state, HexGrid.Side previousSide) {
        if (maybeFinishBattle(state)) return;
        HexGrid.Side preferred = previousSide == null ? HexGrid.Side.A : previousSide.other();
        HexGrid.Side next = pickNextSide(state, preferred);
        if (next == null) {
            state.phase = BattleState.Phase.ROUND_END;
            emit(state, ev(state, BattleEvent.ROUND_ENDED).message("Round " + state.round + " ends"));
            if (maybeFinishBattle(state)) return;
            runRoundStart(state);
            return;
        }
        state.activeSide = next;
        String unitId = state.queue(next).pollFirst();
        startActivation(state, state.unit(unitId));
    }

    private boolean maybeFinishBattle(BattleState state) {
        if (state.phase == BattleState.Phase.FINISHED) return true;
        boolean aAlive = state.livingCount(HexGrid.Side.A) > 0;
        boolean bAlive = state.livingCount(HexGrid.Side.B) > 0;
        if (aAlive && bAlive) return false;
        BattleState.Outcome outcome;
        String text;
        if (!aAlive && !bAlive) {
            outcome = BattleState.Outcome.DRAW;
            text = "Draw — both sides are defeated";
        } else if (!aAlive) {
            outcome = BattleState.Outcome.SIDE_B_VICTORY;
            text = "Side B wins";
        } else {
            outcome = BattleState.Outcome.SIDE_A_VICTORY;
            text = "Side A wins";
        }
        state.outcome = outcome;
        state.phase = BattleState.Phase.FINISHED;
        state.outcomeReason = text;
        state.activeUnitId = null;
        state.activeSide = null;
        for (HexGrid.Side side : HexGrid.Side.values()) state.queue(side).clear();
        emit(state, ev(state, BattleEvent.BATTLE_ENDED).reason(outcome.name()).message(text));
        return true;
    }

    // =====================================================================
    // Status ticking and expiry
    // =====================================================================

    private void tickStatuses(BattleState state, UnitState unit, String phase) {
        List<StatusInstance> snapshot = new ArrayList<>(unit.statuses());
        for (StatusInstance inst : snapshot) {
            if (!unit.isAlive()) break;
            if (!unit.statuses().contains(inst)) continue;
            StatusDef def = content.status(inst.statusId);
            // Round-start statuses do not retroactively consume a duration tick
            // in the same round they were applied. Activation-timed effects such
            // as Burning and Frozen still resolve at the owner's next activation.
            if (StatusDef.PHASE_ROUND_START.equals(phase) && inst.appliedRound >= state.round) continue;
            if (!phase.equals(def.tickPhase)) continue;
            if (def.periodic) {
                UnitState source = inst.sourceUnitId == null ? null : state.unit(inst.sourceUnitId);
                emit(state, ev(state, BattleEvent.STATUS_TICK)
                        .actor(inst.sourceUnitId != null ? inst.sourceUnitId : unit.id())
                        .target(unit.id()).status(inst.statusId).amount(inst.magnitude)
                        .cell(unit.position())
                        .message(unit.name() + " takes " + inst.magnitude + " " + inst.statusId + " tick"));
                DamageSpec spec = new DamageSpec();
                spec.source = source;
                spec.sourceId = inst.sourceUnitId;
                spec.target = unit;
                spec.power = Math.max(1, inst.magnitude);
                spec.damageType = def.damageType;
                spec.attack = false;
                spec.directSingleTarget = false;
                spec.allowIntercept = false;
                spec.allowWard = false;
                spec.canRetaliate = false;
                spec.creditAbilityDamage = false;
                spec.percentCap = 0;
                applyDamage(state, spec);
                if (!unit.isAlive()) break;
            }
            inst.remainingTicks--;
            if (inst.remainingTicks <= 0) {
                unit.removeStatusInstance(inst);
                emit(state, ev(state, BattleEvent.STATUS_REMOVED)
                        .actor(unit.id()).target(unit.id()).status(inst.statusId).reason("expired")
                        .message(unit.name() + ": " + def.name + " expires"));
            }
        }
    }

    private void applyStatus(BattleState state, String sourceUnitId, UnitState target, String statusId,
                             int durationTicks, int magnitude, String abilityId) {
        if (target == null || !target.isAlive() || durationTicks <= 0) return;
        StatusDef def = content.status(statusId);
        String sourceId = sourceUnitId == null ? target.id() : sourceUnitId;
        if (StatusDef.STACK_INDEPENDENT.equals(def.stackPolicy)) {
            int count = target.statusCount(statusId);
            if (count < Math.max(1, def.maxStacks)) {
                StatusInstance added = new StatusInstance(statusId, sourceId, state.round, durationTicks, magnitude);
                target.addStatus(added);
                emit(state, ev(state, BattleEvent.STATUS_APPLIED)
                        .actor(sourceId).target(target.id()).status(statusId).ability(abilityId)
                        .amount(durationTicks).valueAfter(added.remainingTicks)
                        .message(target.name() + " gains " + def.name + " (" + durationTicks + " ticks, "
                                + magnitude + ")"));
            } else {
                StatusInstance oldest = null;
                for (StatusInstance s : target.statuses()) {
                    if (s.statusId.equals(statusId)) {
                        oldest = s;
                        break;
                    }
                }
                if (oldest != null) {
                    oldest.remainingTicks = Math.max(oldest.remainingTicks, durationTicks);
                    oldest.magnitude = Math.max(oldest.magnitude, magnitude);
                    emit(state, ev(state, BattleEvent.STATUS_REFRESHED)
                            .actor(sourceId).target(target.id()).status(statusId).ability(abilityId)
                            .amount(durationTicks).valueAfter(oldest.remainingTicks)
                            .message(target.name() + ": " + def.name + " stack refreshed (max stacks)"));
                }
            }
            return;
        }
        // refresh / refresh_strongest policies: one instance, keep longest duration and strongest magnitude.
        StatusInstance existing = target.status(statusId);
        if (existing != null) {
            existing.remainingTicks = Math.max(existing.remainingTicks, durationTicks);
            existing.magnitude = Math.max(existing.magnitude, magnitude);
            emit(state, ev(state, BattleEvent.STATUS_REFRESHED)
                    .actor(sourceId).target(target.id()).status(statusId).ability(abilityId)
                    .amount(durationTicks).valueAfter(existing.remainingTicks)
                    .message(target.name() + ": " + def.name + " refreshed (" + existing.remainingTicks + " ticks)"));
        } else {
            StatusInstance added = new StatusInstance(statusId, sourceId, state.round, durationTicks, magnitude);
            target.addStatus(added);
            emit(state, ev(state, BattleEvent.STATUS_APPLIED)
                    .actor(sourceId).target(target.id()).status(statusId).ability(abilityId)
                    .amount(durationTicks).valueAfter(added.remainingTicks)
                    .message(target.name() + " gains " + def.name + " (" + durationTicks + " ticks"
                            + (magnitude > 0 ? ", " + magnitude + ")" : ")")));
        }
    }

    // =====================================================================
    // MOVE
    // =====================================================================

    private void applyMove(BattleState state, MovePlan plan) {
        UnitState actor = plan.actor;
        if (!plan.stay) {
            HexCoord from = actor.position();
            actor.setPosition(plan.destination);
            emit(state, ev(state, BattleEvent.UNIT_MOVED)
                    .actor(actor.id()).cell(plan.destination).cells(plan.path.cells)
                    .amount(plan.path.stepCount())
                    .message(actor.name() + " moves " + from + " -> " + plan.destination));
            purgeBrokenIntercepts(state);
        }
        actor.movedThisActivation = true;
        if (actor.skipMainActionActivation) {
            // Stunned units may only move; any legal move (including staying put) ends their activation.
            concludeActivation(state, actor);
        }
    }

    private MovePlan validateMove(BattleState state, BattleCommand cmd) throws Rejection {
        UnitState actor = requireActiveActor(state, cmd.unitId);
        if (actor.committed()) {
            throw new Rejection("RITUAL_COMMITTED", actor.name() + " is committed to a ritual");
        }
        if (actor.movedThisActivation()) {
            throw new Rejection("ALREADY_MOVED", actor.name() + " has already moved this activation");
        }
        if (hasStatusFlag(actor, "preventsVoluntaryMovement")) {
            throw new Rejection("UNIT_CONTROLLED", actor.name() + " cannot move voluntarily (Rooted/Frozen)");
        }
        HexCoord destination = cmd.targetCell;
        if (destination == null) {
            throw new Rejection("INVALID_DESTINATION", "A destination cell is required");
        }
        if (!HexGrid.inBounds(destination)) {
            throw new Rejection("OUT_OF_BOUNDS", "Destination " + destination + " is outside the board");
        }
        UnitState occupant = state.unitAt(destination);
        if (occupant != null && !occupant.id().equals(actor.id())) {
            throw new Rejection("OCCUPIED", "Destination " + destination + " is occupied by " + occupant.name());
        }
        MovePlan plan = new MovePlan();
        plan.actor = actor;
        plan.destination = destination;
        if (destination.equals(actor.position())) {
            plan.stay = true;
            return plan;
        }
        HexGrid.Reachable reach = reachableCells(state, actor);
        HexGrid.Path path = reach.pathTo(destination);
        if (path == null) {
            throw new Rejection("UNREACHABLE", actor.name() + " cannot reach " + destination
                    + " with Movement " + effectiveMovement(state, actor));
        }
        plan.path = path;
        return plan;
    }

    // =====================================================================
    // GUARD
    // =====================================================================

    private GuardPlan validateGuard(BattleState state, BattleCommand cmd) throws Rejection {
        UnitState actor = requireActiveActor(state, cmd.unitId);
        requireMainAction(actor);
        GuardPlan plan = new GuardPlan();
        plan.actor = actor;
        return plan;
    }

    private void applyGuard(BattleState state, GuardPlan plan) {
        UnitState actor = plan.actor;
        actor.actedThisActivation = true;
        actor.guardDefenseBonus = content.rules.guardDefenseBonus;
        emit(state, ev(state, BattleEvent.GUARD_USED)
                .actor(actor.id()).amount(actor.guardDefenseBonus)
                .valueAfter(effectiveDefense(state, actor))
                .message(actor.name() + " guards (+" + actor.guardDefenseBonus + " Defense until end of round)"));
        concludeActivation(state, actor);
    }

    // =====================================================================
    // USE_ABILITY validation
    // =====================================================================

    private UnitState requireActiveActor(BattleState state, String unitId) throws Rejection {
        if (state.phase != BattleState.Phase.ACTIVATION || state.activeUnitId == null) {
            throw new Rejection("WRONG_PHASE", "No unit is currently active");
        }
        UnitState active = state.activeUnit();
        if (active == null) throw new Rejection("WRONG_PHASE", "No unit is currently active");
        if (unitId == null) throw new Rejection("INVALID_COMMAND", "unitId is required");
        if (!active.id().equals(unitId)) {
            throw new Rejection("NOT_ACTIVE_UNIT", "It is " + active.id() + "'s activation, not " + unitId);
        }
        if (!active.isAlive()) throw new Rejection("UNIT_DEAD", active.name() + " is dead");
        return active;
    }

    private void requireMainAction(UnitState actor) throws Rejection {
        if (actor.actedThisActivation()) {
            throw new Rejection("ALREADY_ACTED", actor.name() + " has already used a main action");
        }
        if (actor.skipMainActionActivation()) {
            throw new Rejection("UNIT_CONTROLLED", actor.name() + " is Stunned and forfeits its main action");
        }
    }

    private AbilityPlan validateAbilityCommand(BattleState state, BattleCommand cmd) throws Rejection {
        UnitState actor = requireActiveActor(state, cmd.unitId);
        AbilityDef ability = cmd.abilityId == null ? null : content.abilities.get(cmd.abilityId);
        if (ability == null) {
            throw new Rejection("UNKNOWN_ABILITY", "Unknown ability " + cmd.abilityId);
        }
        ClassDef cls = content.classDef(actor.classId());
        if (!cls.abilities.contains(ability.id)) {
            throw new Rejection("INVALID_COMMAND", ability.name + " is not in " + actor.name() + "'s kit");
        }
        if (actor.committed()) {
            throw new Rejection("RITUAL_COMMITTED", actor.name() + " is committed to a ritual");
        }
        TargetPlan plan = validateAbilityUse(state, actor, ability, cmd.targetCell, cmd.targetUnitIds);
        AbilityPlan result = new AbilityPlan();
        result.actor = actor;
        result.ability = ability;
        result.plan = plan;
        return result;
    }

    /**
     * Pure validation of using an ability with the given targeting. Does not mutate state.
     */
    private TargetPlan validateAbilityUse(BattleState state, UnitState actor, AbilityDef ability,
                                          HexCoord targetCell, List<String> targetUnitIds) throws Rejection {
        if (actor.committed()) {
            throw new Rejection("RITUAL_COMMITTED", actor.name() + " is committed to a ritual");
        }
        requireMainAction(actor);
        if (actor.cooldown(ability.id) > 0) {
            throw new Rejection("COOLDOWN", ability.name + " is on cooldown (" + actor.cooldown(ability.id) + ")");
        }
        if (ability.nonBasic && hasStatusFlag(actor, "blocksNonBasicAbilities")) {
            throw new Rejection("ABILITY_BLOCKED", actor.name() + " is Silenced and cannot use non-basic abilities");
        }
        if (actor.charge() < ability.chargeCost) {
            throw new Rejection("CHARGE_NOT_READY", ability.name + " needs " + ability.chargeCost
                    + " charge (" + actor.charge() + "/" + actor.chargeMax() + ")");
        }
        if (actor.resource() < ability.resourceCost) {
            throw new Rejection("INSUFFICIENT_RESOURCE", ability.name + " costs " + ability.resourceCost
                    + " " + actor.resourceId() + " (" + actor.resource() + " available)");
        }

        List<String> ids = targetUnitIds == null ? Collections.<String>emptyList() : targetUnitIds;
        TargetPlan plan = new TargetPlan();
        String type = ability.targetType;
        if ("SELF".equals(type)) {
            if (!ids.isEmpty() && !(ids.size() == 1 && actor.id().equals(ids.get(0)))) {
                throw new Rejection("INVALID_TARGET", ability.name + " targets self and takes no other target");
            }
            plan.centerCell = actor.position();
            plan.affectedCells.add(actor.position());
            plan.primaryTargets.add(actor);
            plan.primaryTargetIds.add(actor.id());
            plan.previewUnitIds.add(actor.id());
        } else if ("ENEMY_UNIT".equals(type)) {
            if (ids.size() != 1) {
                throw new Rejection("INVALID_TARGET", ability.name + " requires exactly one enemy target");
            }
            UnitState target = requireEnemyTarget(state, actor, ability, ids.get(0));
            plan.centerCell = target.position();
            plan.affectedCells.addAll(HexGrid.radius(target.position(), ability.radius));
            plan.primaryTargets.add(target);
            plan.primaryTargetIds.add(target.id());
            plan.previewUnitIds.add(target.id());
        } else if ("ENEMY_UNITS".equals(type)) {
            if (ids.size() < ability.targetUnitMin || ids.size() > ability.targetUnitMax) {
                throw new Rejection("TARGET_COUNT", ability.name + " requires " + ability.targetUnitMin
                        + "-" + ability.targetUnitMax + " targets (" + ids.size() + " given)");
            }
            Set<String> unique = new LinkedHashSet<>();
            for (String id : ids) {
                if (!unique.add(id)) {
                    throw new Rejection("INVALID_TARGET", "Target " + id + " was selected more than once");
                }
            }
            for (String id : ids) {
                UnitState target = requireEnemyTarget(state, actor, ability, id);
                plan.primaryTargets.add(target);
                plan.primaryTargetIds.add(target.id());
                plan.previewUnitIds.add(target.id());
                plan.affectedCells.add(target.position());
            }
            if (!plan.primaryTargets.isEmpty()) plan.centerCell = plan.primaryTargets.get(0).position();
        } else if ("ALLY_UNIT".equals(type)) {
            if (ids.size() != 1) {
                throw new Rejection("INVALID_TARGET", ability.name + " requires exactly one ally target");
            }
            String id = ids.get(0);
            UnitState target = id == null ? null : state.unit(id);
            if (target == null) throw new Rejection("UNKNOWN_UNIT", "Unknown unit " + id);
            if (!target.isAlive()) throw new Rejection("UNIT_DEAD", target.name() + " is dead");
            if (target.side() != actor.side()) {
                throw new Rejection("INVALID_TARGET", target.name() + " is not an ally");
            }
            checkRangeAndLos(actor, target, ability);
            plan.centerCell = target.position();
            plan.affectedCells.addAll(HexGrid.radius(target.position(), ability.radius));
            plan.primaryTargets.add(target);
            plan.primaryTargetIds.add(target.id());
            plan.previewUnitIds.add(target.id());
        } else if ("CELL".equals(type)) {
            if (!ids.isEmpty()) {
                throw new Rejection("INVALID_TARGET", ability.name + " is targeted at a cell, not units");
            }
            if (targetCell == null) throw new Rejection("INVALID_TARGET", "A target cell is required");
            if (!HexGrid.inBounds(targetCell)) {
                throw new Rejection("OUT_OF_BOUNDS", "Target cell " + targetCell + " is outside the board");
            }
            int dist = HexGrid.distance(actor.position(), targetCell);
            if (dist < ability.minRange || dist > ability.maxRange) {
                throw new Rejection("OUT_OF_RANGE", "Target cell " + targetCell + " is " + dist
                        + " hexes away (range " + ability.minRange + "-" + ability.maxRange + ")");
            }
            if (ability.requiresLos && !HexGrid.hasLineOfSight(actor.position(), targetCell, null)) {
                throw new Rejection("NO_LOS", "No line of sight to " + targetCell);
            }
            UnitState centerOccupant = state.unitAt(targetCell);
            if (centerOccupant != null) {
                if (ability.centerNotAlly && centerOccupant.side() == actor.side()) {
                    throw new Rejection("INVALID_TARGET", "Cannot center " + ability.name
                            + " on ally " + centerOccupant.name());
                }
                if (!ability.centerNotAlly) {
                    throw new Rejection("OCCUPIED", "Target cell " + targetCell + " is occupied");
                }
            }
            plan.centerCell = targetCell;
            plan.affectedCells.addAll(HexGrid.radius(targetCell, ability.radius));
            for (HexCoord c : plan.affectedCells) {
                UnitState occupant = state.unitAt(c);
                if (occupant != null && occupant.isAlive() && occupant.side() != actor.side()) {
                    plan.previewUnitIds.add(occupant.id());
                }
            }
        } else {
            throw new Rejection("UNKNOWN_ABILITY", "Unsupported target type " + type);
        }

        for (UnitState t : plan.primaryTargets) {
            plan.preActionStatuses.put(t.id(), snapshotStatusIds(t));
        }
        return plan;
    }

    private UnitState requireEnemyTarget(BattleState state, UnitState actor, AbilityDef ability, String id)
            throws Rejection {
        UnitState target = id == null ? null : state.unit(id);
        if (target == null) throw new Rejection("UNKNOWN_UNIT", "Unknown unit " + id);
        if (!target.isAlive()) throw new Rejection("UNIT_DEAD", target.name() + " is dead");
        if (target.side() == actor.side()) {
            throw new Rejection("INVALID_TARGET", target.name() + " is not an enemy");
        }
        if (ability.requiresStatus != null && !target.hasStatus(ability.requiresStatus)) {
            throw new Rejection("INVALID_TARGET", target.name() + " must have "
                    + content.status(ability.requiresStatus).name);
        }
        checkRangeAndLos(actor, target, ability);
        return target;
    }

    private void checkRangeAndLos(UnitState actor, UnitState target, AbilityDef ability) throws Rejection {
        int dist = HexGrid.distance(actor.position(), target.position());
        if (dist < ability.minRange || dist > ability.maxRange) {
            throw new Rejection("OUT_OF_RANGE", target.name() + " is " + dist + " hexes away (range "
                    + ability.minRange + "-" + ability.maxRange + ")");
        }
        if (ability.requiresLos && !HexGrid.hasLineOfSight(actor.position(), target.position(), null)) {
            throw new Rejection("NO_LOS", "No line of sight to " + target.name());
        }
    }

    private Set<String> snapshotStatusIds(UnitState unit) {
        Set<String> ids = new HashSet<>();
        for (StatusInstance s : unit.statuses()) ids.add(s.statusId);
        return ids;
    }

    // =====================================================================
    // USE_ABILITY resolution
    // =====================================================================

    private void applyAbility(BattleState state, AbilityPlan plan) {
        UnitState actor = plan.actor;
        AbilityDef ability = plan.ability;
        TargetPlan targetPlan = plan.plan;

        String firstTarget = targetPlan.primaryTargetIds.isEmpty() ? null : targetPlan.primaryTargetIds.get(0);
        emit(state, ev(state, BattleEvent.ABILITY_USED)
                .actor(actor.id()).ability(ability.id).target(firstTarget)
                .cell(targetPlan.centerCell).cells(targetPlan.affectedCells)
                .message(actor.name() + " uses " + ability.name));

        if (ability.resourceCost > 0) {
            actor.resource -= ability.resourceCost;
            emit(state, ev(state, BattleEvent.RESOURCE_SPENT)
                    .actor(actor.id()).resource(actor.resourceId()).ability(ability.id)
                    .amount(ability.resourceCost).valueAfter(actor.resource()).reason("ability")
                    .message(actor.name() + " spends " + ability.resourceCost + " " + actor.resourceId()));
        }
        if (ability.chargeCost > 0) {
            actor.charge -= ability.chargeCost;
            emit(state, ev(state, BattleEvent.CHARGE_SPENT)
                    .actor(actor.id()).ability(ability.id)
                    .amount(ability.chargeCost).valueAfter(actor.charge()).reason("ability")
                    .message(actor.name() + " spends " + ability.chargeCost + " charge"));
        }
        actor.actedThisActivation = true;
        if (ability.cooldown > 0) {
            actor.cooldowns.put(ability.id, ability.cooldown);
            emit(state, ev(state, BattleEvent.COOLDOWN_STARTED)
                    .actor(actor.id()).ability(ability.id).valueAfter(ability.cooldown)
                    .message(ability.name + " cooldown: " + ability.cooldown));
        }
        if (ability.chargeOnUse > 0) {
            addCharge(state, actor, ability.chargeOnUse, "defense_use");
        }

        ActionContext ctx = new ActionContext(actor, ability, targetPlan);
        for (int i = 0; i < ability.effects.size(); i++) {
            resolveEffect(state, ctx, i, ability.effects.get(i));
        }
        concludeActivation(state, actor);
    }

    private void resolveEffect(BattleState state, ActionContext ctx, int effectIndex, EffectDef effect) {
        UnitState actor = ctx.actor;
        switch (effect.type) {
            case "damage": {
                int power = scaleAbilityPower(actor, effect.power);
                for (UnitState target : effectTargets(state, ctx, effect)) {
                    if (!target.isAlive()) continue;
                    DamageSpec spec = new DamageSpec();
                    spec.source = actor;
                    spec.sourceId = actor.id();
                    spec.target = target;
                    spec.power = power;
                    spec.damageType = effect.damageType;
                    spec.attack = ctx.ability.attackTag;
                    spec.directSingleTarget = effect.directSingleTarget;
                    spec.allowIntercept = effect.directSingleTarget;
                    spec.allowWard = effect.directSingleTarget;
                    spec.canRetaliate = ctx.ability.attackTag && effect.directSingleTarget;
                    spec.creditAbilityDamage = ctx.ability.chargeOnHpDamage;
                    spec.percentCap = 0;
                    spec.abilityId = ctx.ability.id;
                    spec.ctx = ctx;
                    DamageOutcome outcome = applyDamage(state, spec);
                    if (outcome.hpDamage > 0) ctx.anyTargetLostHp = true;
                }
                break;
            }
            case "apply_status": {
                if (effect.statusId == null) break;
                for (UnitState target : effectTargets(state, ctx, effect)) {
                    if (!target.isAlive()) continue;
                    applyStatus(state, actor.id(), target, effect.statusId, effect.durationTicks,
                            effect.magnitude, ctx.ability.id);
                }
                break;
            }
            case "push": {
                for (UnitState target : new ArrayList<>(ctx.plan.primaryTargets)) {
                    if (!target.isAlive()) continue;
                    if (hasStatusFlag(target, "preventsForcedMovement")) continue;
                    int direction = HexGrid.directionToward(actor.position(), target.position());
                    if (direction < 0) continue;
                    HexCoord from = target.position();
                    final UnitState moving = target;
                    int moved = HexGrid.displace(target, direction, Math.max(1, effect.distance), null,
                            cell -> {
                                UnitState occ = state.unitAt(cell);
                                return occ != null && !occ.id().equals(moving.id());
                            });
                    if (moved > 0) {
                        List<HexCoord> path = new ArrayList<>();
                        HexCoord cursor = from;
                        path.add(cursor);
                        for (int s = 0; s < moved; s++) {
                            cursor = cursor.step(direction);
                            path.add(cursor);
                        }
                        emit(state, ev(state, BattleEvent.KNOCKBACK)
                                .actor(actor.id()).target(target.id()).ability(ctx.ability.id)
                                .amount(moved).cell(from).cells(path)
                                .message(target.name() + " is pushed " + moved + " hex" + (moved == 1 ? "" : "es")
                                        + " to " + target.position()));
                        purgeBrokenIntercepts(state);
                    }
                }
                break;
            }
            case "gain_resource": {
                if (!gainConditionMet(ctx, effect)) break;
                if (effect.oncePerActivation) {
                    String key = ctx.ability.id + "#" + effectIndex;
                    if (!ctx.actor.resourceGainsThisActivation.add(key)) break;
                }
                addResource(state, actor, effect.amount, "ability", ctx.ability.id);
                break;
            }
            case "grant_shield": {
                for (HexCoord c : HexGrid.radius(actor.position(), effect.radius)) {
                    UnitState ally = state.unitAt(c);
                    if (ally == null || !ally.isAlive() || ally.side() != actor.side()) continue;
                    int amount = (ally.id().equals(actor.id()) && effect.selfAmount > 0)
                            ? effect.selfAmount : effect.amount;
                    grantShield(state, actor.id(), ally, amount, effect.durationRounds,
                            effect.replaceOnlyIfLarger, ctx.ability.id);
                }
                break;
            }
            case "intercept": {
                for (UnitState target : ctx.plan.primaryTargets) {
                    if (!target.isAlive()) continue;
                    target.intercepts.removeIf(link -> link.knightId.equals(actor.id()));
                    target.intercepts.add(new InterceptEffect(actor.id(), target.id(), effect.redirectPercent));
                    emit(state, ev(state, BattleEvent.INTERCEPT_SET)
                            .actor(actor.id()).target(target.id()).ability(ctx.ability.id)
                            .amount(effect.redirectPercent).valueAfter(effect.redirectPercent)
                            .message(actor.name() + " will intercept " + effect.redirectPercent
                                    + "% of the next direct hit on " + target.name()));
                }
                break;
            }
            case "ward": {
                for (UnitState target : ctx.plan.primaryTargets) {
                    if (!target.isAlive()) continue;
                    target.wards.add(new WardEffect(actor.id(), effect.amount));
                    emit(state, ev(state, BattleEvent.WARD_SET)
                            .actor(actor.id()).target(target.id()).ability(ctx.ability.id)
                            .amount(effect.amount)
                            .message(target.name() + " is warded: next direct hit -" + effect.amount));
                }
                break;
            }
            case "retaliate": {
                actor.retaliate = new RetaliateEffect(effect.power, effect.damageType, effect.statusId,
                        effect.durationTicks, effect.magnitude);
                emit(state, ev(state, BattleEvent.RETALIATE_SET)
                        .actor(actor.id()).ability(ctx.ability.id).status(effect.statusId)
                        .amount(effect.power)
                        .message(actor.name() + " raises " + ctx.ability.name + " ("
                                + effect.power + " " + effect.damageType + " to the next adjacent direct attacker)"));
                break;
            }
            case "remove_status": {
                if (effect.statusId == null) break;
                for (UnitState target : effectTargets(state, ctx, effect)) {
                    if (!target.isAlive()) continue;
                    if (target.removeStatus(effect.statusId)) {
                        emit(state, ev(state, BattleEvent.STATUS_REMOVED)
                                .actor(actor.id()).target(target.id()).status(effect.statusId)
                                .ability(ctx.ability.id).reason("removed")
                                .message(target.name() + " loses " + content.status(effect.statusId).name));
                    }
                }
                break;
            }
            default:
                throw new IllegalStateException("Unsupported effect type in content: " + effect.type);
        }
    }

    private List<UnitState> effectTargets(BattleState state, ActionContext ctx, EffectDef effect) {
        List<UnitState> result = new ArrayList<>();
        if (effect.areaEnemies && "CELL".equals(ctx.ability.targetType)) {
            for (HexCoord c : ctx.plan.affectedCells) {
                UnitState occupant = state.unitAt(c);
                if (occupant != null && occupant.isAlive() && occupant.side() != ctx.actor.side()) {
                    result.add(occupant);
                }
            }
        } else {
            for (UnitState target : ctx.plan.primaryTargets) {
                if (target.isAlive()) result.add(target);
            }
        }
        return result;
    }

    private boolean gainConditionMet(ActionContext ctx, EffectDef effect) {
        String condition = effect.condition == null ? "always" : effect.condition;
        switch (condition) {
            case "on_hit":
            case "any_target_lost_hp":
                return ctx.anyTargetLostHp;
            case "target_was_unmarked_before": {
                for (UnitState target : ctx.plan.primaryTargets) {
                    Set<String> before = ctx.plan.preActionStatuses.get(target.id());
                    if (before == null || !before.contains("marked")) return true;
                }
                return false;
            }
            case "always":
                return true;
            default:
                throw new IllegalStateException("Unsupported gain_resource condition: " + condition);
        }
    }

    private int scaleAbilityPower(UnitState actor, int basePower) {
        ClassDef cls = content.classDef(actor.classId());
        double scale = 1.0 + cls.skillScalePerLevel * (actor.level() - 1);
        return Math.max(0, (int) Math.floor(basePower * scale + 1e-9));
    }

    private void grantShield(BattleState state, String sourceUnitId, UnitState target, int amount,
                             int durationRoundTicks, boolean replaceOnlyIfLarger, String abilityId) {
        if (target == null || !target.isAlive() || amount <= 0) return;
        if (replaceOnlyIfLarger) {
            if (target.totalShield() >= amount) return;
            target.clearShields();
        }
        long seq = state.nextShieldSeq++;
        target.addShield(new ShieldInstance(seq, sourceUnitId, amount, Math.max(1, durationRoundTicks)));
        emit(state, ev(state, BattleEvent.SHIELD_GRANTED)
                .actor(sourceUnitId).target(target.id()).ability(abilityId)
                .amount(amount).shieldAfter(target.totalShield()).valueAfter(durationRoundTicks)
                .message(target.name() + " gains " + amount + " shield ("
                        + target.totalShield() + " total, " + durationRoundTicks + " round tick"
                        + (durationRoundTicks == 1 ? "" : "s") + ")"));
    }

    // =====================================================================
    // Damage pipeline
    // =====================================================================

    private int computePreCapDamage(BattleState state, UnitState source, UnitState target, int power,
                                    boolean attack, ActionContext ctx) {
        int defense = effectiveDefense(state, target);
        int base = Math.max(1, (int) Math.floor(power * 100.0 / (100 + defense)));
        int bonus = 0;
        if (attack && source != null) {
            // Marked-style bonus: only from a source on the attacker's side; once per attack instance.
            for (StatusInstance s : target.statuses()) {
                StatusDef sd = content.status(s.statusId);
                if (sd.incomingDamageBonus != 0) {
                    UnitState statusSource = s.sourceUnitId == null ? null : state.unit(s.sourceUnitId);
                    if (statusSource != null && statusSource.side() == source.side()) {
                        bonus += sd.incomingDamageBonus;
                    }
                }
            }
            // Kindling-style passives: +N once per target per attacking action.
            ClassDef sourceClass = content.classDef(source.classId());
            for (PassiveDef p : sourceClass.passives) {
                if (PassiveDef.BONUS_VS_STATUS.equals(p.type) && p.statusId != null
                        && target.hasStatus(p.statusId)) {
                    String key = p.id + "#" + target.id();
                    boolean apply = ctx == null || ctx.kindlingApplied.add(key);
                    if (apply) bonus += p.amount;
                }
            }
        }
        int damage = base + bonus;
        double factor = 1.0;
        if (source != null) {
            for (StatusInstance s : source.statuses()) {
                double pct = content.status(s.statusId).outgoingDamagePercent;
                if (pct > 0) factor *= Math.max(0.0, 1.0 - pct);
            }
        }
        for (StatusInstance s : target.statuses()) {
            double pct = content.status(s.statusId).incomingDamagePercent;
            if (pct > 0) factor *= (1.0 + pct);
        }
        if (factor != 1.0) {
            damage = Math.max(1, (int) Math.floor(damage * factor + 1e-9));
        }
        return Math.max(1, damage);
    }

    private DamageOutcome applyDamage(BattleState state, DamageSpec spec) {
        DamageOutcome out = new DamageOutcome();
        UnitState target = spec.target;
        UnitState source = spec.source;
        if (target == null || !target.isAlive()) return out;
        String sourceId = spec.sourceId != null ? spec.sourceId : (source != null ? source.id() : target.id());

        int damage = computePreCapDamage(state, source, target, Math.max(1, spec.power), spec.attack, spec.ctx);
        if (spec.percentCap > 0) {
            int cap = Math.max(1, (int) Math.floor(target.maxHp() * spec.percentCap / 100.0));
            damage = Math.min(damage, cap);
        }

        // 1. Intercept: first direct single-target instance on a protected ally is split.
        if (spec.directSingleTarget && spec.allowIntercept) {
            purgeBrokenIntercepts(state);
            InterceptEffect link = target.intercepts().isEmpty() ? null : target.intercepts().get(0);
            if (link != null) {
                UnitState knight = state.unit(link.knightId);
                boolean valid = knight != null && knight.isAlive() && !knight.id().equals(target.id())
                        && HexGrid.adjacent(knight.position(), target.position());
                target.intercepts.remove(link);
                if (valid && link.redirectPercent > 0 && damage > 1) {
                    int redirected = (int) Math.floor(damage * link.redirectPercent / 100.0);
                    int remainder = damage - redirected;
                    emit(state, ev(state, BattleEvent.INTERCEPT_TRIGGERED)
                            .actor(knight.id()).target(target.id()).ability(spec.abilityId)
                            .amount(redirected).valueAfter(remainder)
                            .message(knight.name() + " intercepts " + redirected + " damage for " + target.name()));
                    if (redirected > 0) {
                        DamageSpec redirect = new DamageSpec();
                        redirect.source = source;
                        redirect.sourceId = sourceId;
                        redirect.target = knight;
                        redirect.power = 0; // final damage already computed
                        redirect.damageType = spec.damageType;
                        redirect.attack = false;
                        redirect.directSingleTarget = false;
                        redirect.allowIntercept = false;
                        redirect.allowWard = false;
                        redirect.canRetaliate = false;
                        redirect.creditAbilityDamage = false;
                        redirect.percentCap = 0;
                        redirect.abilityId = spec.abilityId;
                        DamageOutcome redirectOutcome = new DamageOutcome();
                        applyFinalDamage(state, source, sourceId, knight, redirected, spec.damageType,
                                spec.abilityId, redirect, redirectOutcome);
                    }
                    damage = remainder;
                }
            }
        }
        out.finalDamage = damage;

        // 2. Ward: reduces the next direct single-target instance on the warded unit.
        if (spec.directSingleTarget && spec.allowWard && !target.wards().isEmpty()) {
            WardEffect ward = target.wards.remove(0);
            int absorbed = Math.min(ward.amount, damage);
            damage -= absorbed;
            emit(state, ev(state, BattleEvent.WARD_TRIGGERED)
                    .actor(target.id()).target(target.id()).ability(spec.abilityId)
                    .amount(absorbed).valueAfter(damage)
                    .message(target.name() + "'s ward reduces the hit by " + absorbed));
        }

        // 3. Shields -> HP -> death.
        int hpLoss = applyFinalDamage(state, source, sourceId, target, damage, spec.damageType,
                spec.abilityId, spec, out);

        // 4. Retaliation (Flame Mantle): only after direct attack HP damage while target survives and attacker is adjacent.
        if (spec.canRetaliate && hpLoss > 0 && target.isAlive() && source != null && source.isAlive()
                && target.retaliate() != null && HexGrid.adjacent(source.position(), target.position())) {
            RetaliateEffect ret = target.retaliate();
            target.retaliate = null;
            emit(state, ev(state, BattleEvent.RETALIATE_TRIGGERED)
                    .actor(target.id()).target(source.id()).ability(spec.abilityId)
                    .status(ret.statusId).amount(ret.damage)
                    .message(target.name() + " retaliates against " + source.name() + " for " + ret.damage
                            + " " + ret.damageType));
            DamageSpec reflection = new DamageSpec();
            reflection.source = target;
            reflection.sourceId = target.id();
            reflection.target = source;
            reflection.power = ret.damage;
            reflection.damageType = ret.damageType;
            reflection.attack = false;
            reflection.directSingleTarget = false;
            reflection.allowIntercept = false;
            reflection.allowWard = false;
            reflection.canRetaliate = false;
            reflection.creditAbilityDamage = false;
            reflection.percentCap = 0;
            reflection.abilityId = spec.abilityId;
            applyDamage(state, reflection);
            if (source.isAlive() && ret.statusId != null) {
                applyStatus(state, target.id(), source, ret.statusId, ret.statusDurationTicks,
                        ret.statusMagnitude, spec.abilityId);
            }
        }
        return out;
    }

    /** Applies already-final damage to shields and HP (no intercept/ward/mitigation). */
    private int applyFinalDamage(BattleState state, UnitState source, String sourceId, UnitState target,
                                 int damage, String damageType, String abilityId, DamageSpec spec,
                                 DamageOutcome out) {
        int remaining = Math.max(0, damage);
        List<ShieldInstance> shields = new ArrayList<>(target.shields());
        Collections.sort(shields, Comparator.comparingLong(s -> s.creationSeq));
        for (ShieldInstance sh : shields) {
            if (remaining <= 0) break;
            if (sh.amount <= 0 || !target.shields().contains(sh)) continue;
            int absorbed = Math.min(sh.amount, remaining);
            sh.amount -= absorbed;
            remaining -= absorbed;
            out.shieldAbsorbed += absorbed;
            if (sh.amount <= 0) target.removeShield(sh);
            emit(state, ev(state, BattleEvent.SHIELD_ABSORBED)
                    .actor(target.id()).target(target.id()).ability(abilityId)
                    .amount(absorbed).shieldAfter(target.totalShield()).valueAfter(remaining)
                    .message(target.name() + "'s shield absorbs " + absorbed + " (" + target.totalShield()
                            + " shield left)"));
        }
        if (remaining <= 0) return 0;
        int hpLoss = Math.min(target.hp(), remaining);
        target.hp -= hpLoss;
        if (hpLoss > 0) {
            out.hpDamage += hpLoss;
            emit(state, ev(state, BattleEvent.DAMAGE)
                    .actor(sourceId).target(target.id()).ability(abilityId).reason(damageType)
                    .amount(hpLoss).hpAfter(target.hp()).shieldAfter(target.totalShield())
                    .valueAfter(spec.power)
                    .message(target.name() + " takes " + hpLoss + " " + damageType + " damage (HP "
                            + target.hp() + "/" + target.maxHp() + ")"));
            addCharge(state, target, content.rules.chargeHpDamageTaken, "hp_damage_taken");
            if (spec.creditAbilityDamage && spec.ctx != null && source != null && source.isAlive()
                    && spec.ctx.chargeCreditedTargets.add(target.id())) {
                addCharge(state, source, content.rules.chargeDamageDealt, "damage_dealt");
            }
            triggerAllyResolve(state, target);
            if (target.hp() <= 0) {
                onDeath(state, target, sourceId, abilityId);
            }
        }
        return hpLoss;
    }

    private void onDeath(BattleState state, UnitState unit, String killerId, String abilityId) {
        emit(state, ev(state, BattleEvent.UNIT_DIED)
                .actor(killerId).target(unit.id()).ability(abilityId)
                .cell(unit.position()).hpAfter(0).amount(unit.maxHp())
                .message(unit.name() + " is defeated"));
        unit.statuses.clear();
        unit.shields.clear();
        unit.wards.clear();
        unit.intercepts.clear();
        unit.retaliate = null;
        unit.guardDefenseBonus = 0;
        unit.skipAllActivation = false;
        unit.skipMainActionActivation = false;
        // Links sourced by a dead knight disappear.
        for (UnitState other : state.units()) {
            other.intercepts.removeIf(link -> link.knightId.equals(unit.id()));
        }
    }

    private void purgeBrokenIntercepts(BattleState state) {
        for (UnitState u : state.units()) {
            u.intercepts.removeIf(link -> {
                UnitState knight = state.unit(link.knightId);
                return knight == null || !knight.isAlive() || !u.isAlive()
                        || !HexGrid.adjacent(knight.position(), u.position());
            });
        }
    }

    private void triggerAllyResolve(BattleState state, UnitState damagedAlly) {
        for (UnitState knight : state.unitsOfSide(damagedAlly.side(), true)) {
            if (knight.id().equals(damagedAlly.id())) continue;
            if (!HexGrid.adjacent(knight.position(), damagedAlly.position())) continue;
            ClassDef cls = content.classDef(knight.classId());
            for (PassiveDef p : cls.passives) {
                if (PassiveDef.ADJACENT_ALLY_HP_DAMAGE_RESOLVE.equals(p.type)) {
                    if (p.max > 0 && knight.passiveAllyResolveRound == state.round) continue;
                    knight.passiveAllyResolveRound = state.round;
                    addResource(state, knight, p.amount, "ally_hp_damage", null);
                }
            }
        }
    }

    private void addResource(BattleState state, UnitState unit, int amount, String reason, String abilityId) {
        if (unit == null || !unit.isAlive() || amount <= 0) return;
        int room = unit.resourceCap() - unit.resource();
        if (room <= 0) return;
        int gained = Math.min(amount, room);
        unit.resource += gained;
        emit(state, ev(state, BattleEvent.RESOURCE_GAINED)
                .actor(unit.id()).resource(unit.resourceId()).ability(abilityId).reason(reason)
                .amount(gained).valueAfter(unit.resource())
                .message(unit.name() + " gains " + gained + " " + unit.resourceId()
                        + " (" + unit.resource() + "/" + unit.resourceCap() + ")"));
    }

    private void addCharge(BattleState state, UnitState unit, int amount, String reason) {
        if (unit == null || !unit.isAlive() || amount <= 0) return;
        int maxCharge = Math.min(unit.chargeMax(), content.rules.chargeMax);
        int room = Math.min(maxCharge - unit.charge(),
                content.rules.chargeCapPerActivation - unit.chargeGainedThisWindow);
        if (room <= 0) return;
        int gained = Math.min(amount, room);
        unit.charge += gained;
        unit.chargeGainedThisWindow += gained;
        emit(state, ev(state, BattleEvent.CHARGE_GAINED)
                .actor(unit.id()).target(unit.id()).reason(reason)
                .amount(gained).valueAfter(unit.charge())
                .message(unit.name() + " gains " + gained + " charge (" + unit.charge()
                        + "/" + maxCharge + ")"));
    }

    // =====================================================================
    // RITUAL (QUICK only, greybox R01 / R03)
    // =====================================================================

    private RitualPlan validateRitualCommand(BattleState state, BattleCommand cmd) throws Rejection {
        UnitState actor = requireActiveActor(state, cmd.unitId);
        if (actor.committed()) {
            throw new Rejection("RITUAL_COMMITTED", actor.name() + " is committed to a ritual");
        }
        requireMainAction(actor);
        return validateRitual(state, actor, cmd.ritualId, cmd.participantIds, cmd.targetUnitIds);
    }

    private RitualPlan validateRitual(BattleState state, UnitState actor, String ritualId,
                                      List<String> participantIds, List<String> targetUnitIds)
            throws Rejection {
        RitualDef ritual = ritualId == null ? null : content.rituals.get(ritualId);
        if (ritual == null || !"QUICK".equals(ritual.kind)) {
            throw new Rejection("unknown_recipe", "Unknown or unsupported ritual " + ritualId);
        }
        List<String> pids = participantIds == null ? Collections.<String>emptyList() : participantIds;
        if (pids.size() != ritual.participantCount) {
            throw new Rejection("wrong_count", ritual.name + " requires exactly " + ritual.participantCount
                    + " participants (" + pids.size() + " given)");
        }
        Set<String> unique = new HashSet<>();
        for (String id : pids) {
            if (!unique.add(id)) {
                throw new Rejection("duplicate_participant", "Participant " + id + " is listed more than once");
            }
        }
        List<UnitState> participants = new ArrayList<>();
        for (String id : pids) {
            UnitState u = id == null ? null : state.unit(id);
            if (u == null || u.side() != actor.side()) {
                throw new Rejection("not_owned", "Participant " + id + " is not an allied unit in this battle");
            }
            if (!u.isAlive()) {
                throw new Rejection("dead_participant", u.name() + " is dead and cannot participate");
            }
            if (u.exhausted() || u.committed()) {
                throw new Rejection("participant_busy", u.name() + " has already acted or is committed");
            }
            if (hasStatusFlag(u, "preventsMainAction") || hasStatusFlag(u, "skipsMainAction")) {
                throw new Rejection("participant_controlled", u.name() + " is controlled and cannot commit");
            }
            participants.add(u);
        }
        for (int i = 0; i < participants.size(); i++) {
            String requiredTag = ritual.participantTags.get(i);
            if (requiredTag == null || "any".equals(requiredTag)) continue;
            ClassDef cls = content.classDef(participants.get(i).classId());
            if (!cls.hasTag(requiredTag)) {
                throw new Rejection("tag_mismatch", participants.get(i).name() + " lacks required tag '"
                        + requiredTag + "' for slot " + (i + 1));
            }
        }
        if (!participants.get(0).id().equals(actor.id())) {
            throw new Rejection("pattern_invalid", "The initiator must be the first participant");
        }
        if (RitualDef.PATTERN_ADJACENT_CONNECTED.equals(ritual.patternType)) {
            boolean ok = participants.size() == 2
                    && HexGrid.adjacent(participants.get(0).position(), participants.get(1).position());
            if (!ok) {
                throw new Rejection("pattern_invalid", "Participants must be two adjacent allies");
            }
        } else if (RitualDef.PATTERN_UNIT_TRIANGLE.equals(ritual.patternType)) {
            boolean ok = participants.size() == 3
                    && HexGrid.adjacent(participants.get(0).position(), participants.get(1).position())
                    && HexGrid.adjacent(participants.get(1).position(), participants.get(2).position())
                    && HexGrid.adjacent(participants.get(0).position(), participants.get(2).position());
            if (!ok) {
                throw new Rejection("pattern_invalid", "Participants must form an equilateral unit triangle (pairwise distance 1)");
            }
        } else {
            throw new Rejection("pattern_invalid", "Unsupported ritual pattern " + ritual.patternType);
        }

        RitualPlan plan = new RitualPlan();
        plan.actor = actor;
        plan.ritual = ritual;
        plan.participants = participants;
        List<String> tids = targetUnitIds == null ? Collections.<String>emptyList() : targetUnitIds;

        if (RitualDef.EFFECT_DAMAGE_STATUS.equals(ritual.effectType)) {
            if (tids.size() != 1) {
                throw new Rejection("target_invalid", ritual.name + " requires exactly one enemy target");
            }
            UnitState target = tids.get(0) == null ? null : state.unit(tids.get(0));
            if (target == null || !target.isAlive() || target.side() == actor.side()) {
                throw new Rejection("target_invalid", "Target must be a living enemy unit");
            }
            int best = Integer.MAX_VALUE;
            for (UnitState p : participants) {
                best = Math.min(best, HexGrid.distance(p.position(), target.position()));
            }
            if (best > ritual.targetRange) {
                throw new Rejection("target_invalid", target.name() + " is " + best
                        + " hexes from the nearest participant (max " + ritual.targetRange + ")");
            }
            if (ritual.losFromFirst
                    && !HexGrid.hasLineOfSight(participants.get(0).position(), target.position(), null)) {
                throw new Rejection("target_invalid", "No line of sight from the first participant to " + target.name());
            }
            plan.targets.add(target);
            plan.targetIds.add(target.id());
            plan.previewUnitIds.add(target.id());
            plan.affectedCells.add(target.position());
        } else if (RitualDef.EFFECT_TRIANGLE_SHIELD.equals(ritual.effectType)) {
            if (tids.isEmpty() || tids.size() > ritual.maxShieldTargets) {
                throw new Rejection("target_invalid", ritual.name + " requires 1-" + ritual.maxShieldTargets
                        + " ally targets (" + tids.size() + " given)");
            }
            Set<String> seen = new HashSet<>();
            for (String id : tids) {
                if (!seen.add(id)) {
                    throw new Rejection("target_invalid", "Target " + id + " is listed more than once");
                }
            }
            double cq = (participants.get(0).position().q + participants.get(1).position().q
                    + participants.get(2).position().q) / 3.0;
            double cr = (participants.get(0).position().r + participants.get(1).position().r
                    + participants.get(2).position().r) / 3.0;
            double cs = -(cq + cr);
            List<HexCoord> eligibleCells = HexGrid.cellsNearCube(cq, cr, cs, ritual.areaRadius);
            for (String id : tids) {
                UnitState target = id == null ? null : state.unit(id);
                if (target == null || !target.isAlive() || target.side() != actor.side()) {
                    throw new Rejection("target_invalid", "Target " + id + " must be a living ally");
                }
                if (!eligibleCells.contains(target.position())) {
                    throw new Rejection("target_invalid", target.name() + " is outside radius "
                            + ritual.areaRadius + " of the ritual centroid");
                }
                plan.targets.add(target);
                plan.targetIds.add(target.id());
                plan.previewUnitIds.add(target.id());
                plan.affectedCells.add(target.position());
            }
        } else {
            throw new Rejection("unknown_recipe", "Unsupported ritual effect " + ritual.effectType);
        }

        // Costs for every participant.
        boolean insufficient = false;
        String missing = "";
        for (UnitState p : participants) {
            if (RitualDef.COST_FIXED_RESOURCE.equals(ritual.costType)) {
                if (!p.resourceId().equals(ritual.costResource) || p.resource() < ritual.costAmount) {
                    insufficient = true;
                    missing = p.name() + " cannot pay " + ritual.costAmount + " " + ritual.costResource;
                    break;
                }
            } else {
                if (p.resource() < ritual.costAmount) {
                    insufficient = true;
                    missing = p.name() + " has " + p.resource() + " " + p.resourceId()
                            + ", needs " + ritual.costAmount;
                    break;
                }
            }
        }
        if (insufficient) throw new Rejection("insufficient_resource", missing);

        if (actor.ritualCooldown(ritual.id) > 0) {
            throw new Rejection("cooldown", ritual.name + " is on cooldown ("
                    + actor.ritualCooldown(ritual.id) + ")");
        }
        return plan;
    }

    private void applyRitual(BattleState state, RitualPlan plan) {
        UnitState actor = plan.actor;
        RitualDef ritual = plan.ritual;
        String firstTarget = plan.targetIds.isEmpty() ? null : plan.targetIds.get(0);
        emit(state, ev(state, BattleEvent.RITUAL_COMMITTED)
                .actor(actor.id()).ability(ritual.id).target(firstTarget)
                .cell(plan.affectedCells.isEmpty() ? null : plan.affectedCells.get(0))
                .cells(plan.affectedCells)
                .amount(ritual.costAmount * plan.participants.size())
                .message(ritual.name + " committed by " + actor.name() + " with "
                        + plan.participants.size() + " participants"));

        // Every participant pays and spends its activation.
        for (UnitState p : plan.participants) {
            int cost = ritual.costAmount;
            p.resource -= cost;
            p.actedThisActivation = true;
            p.exhausted = true;
            emit(state, ev(state, BattleEvent.RESOURCE_SPENT)
                    .actor(p.id()).resource(p.resourceId()).ability(ritual.id).reason("ritual")
                    .amount(cost).valueAfter(p.resource())
                    .message(p.name() + " pays " + cost + " " + p.resourceId() + " for " + ritual.name));
            if (!p.id().equals(actor.id())) {
                // Non-initiator participants spend their queued activation for this round.
                p.movedThisActivation = false;
            }
        }
        actor.ritualCooldowns.put(ritual.id, ritual.cooldownRounds);
        emit(state, ev(state, BattleEvent.COOLDOWN_STARTED)
                .actor(actor.id()).ability(ritual.id).valueAfter(ritual.cooldownRounds)
                .message(ritual.name + " cooldown: " + ritual.cooldownRounds));

        int resolvedAmount = 0;
        if (RitualDef.EFFECT_DAMAGE_STATUS.equals(ritual.effectType)) {
            UnitState target = plan.targets.get(0);
            DamageSpec spec = new DamageSpec();
            spec.source = actor;
            spec.sourceId = actor.id();
            spec.target = target;
            spec.power = ritual.power;
            spec.damageType = ritual.damageType;
            spec.attack = false;
            spec.directSingleTarget = true; // R01 is a direct single-target instance (Ward/Intercept apply)
            spec.allowIntercept = true;
            spec.allowWard = true;
            spec.canRetaliate = false;
            spec.creditAbilityDamage = false;
            spec.percentCap = ritual.damageCapPercent;
            spec.abilityId = ritual.id;
            DamageOutcome outcome = applyDamage(state, spec);
            resolvedAmount = outcome.hpDamage;
            if (target.isAlive() && ritual.statusId != null) {
                applyStatus(state, actor.id(), target, ritual.statusId, ritual.statusDurationTicks,
                        ritual.statusMagnitude, ritual.id);
            }
        } else if (RitualDef.EFFECT_TRIANGLE_SHIELD.equals(ritual.effectType)) {
            int totalGranted = 0;
            for (UnitState target : plan.targets) {
                if (!target.isAlive()) continue;
                int cap = Math.max(1, (int) Math.floor(
                        target.maxHp() * content.rules.ritualShieldCapPercent / 100.0));
                int room = Math.max(0, cap - target.totalShield());
                int amount = Math.min(ritual.shieldAmount, room);
                if (amount <= 0) continue;
                int before = target.totalShield();
                grantShield(state, actor.id(), target, amount, ritual.shieldDurationTicks, false, ritual.id);
                totalGranted += target.totalShield() - before;
            }
            resolvedAmount = totalGranted;
        }

        emit(state, ev(state, BattleEvent.RITUAL_RESOLVED)
                .actor(actor.id()).ability(ritual.id).target(firstTarget)
                .cell(plan.affectedCells.isEmpty() ? null : plan.affectedCells.get(0))
                .cells(plan.affectedCells).amount(resolvedAmount)
                .message(ritual.name + " resolves"));
        concludeActivation(state, actor);
    }

    // =====================================================================
    // Preview helpers
    // =====================================================================

    private List<String> buildAbilityPreviewLines(BattleState state, UnitState actor, AbilityDef ability,
                                                  TargetPlan plan) {
        List<String> lines = new ArrayList<>();
        lines.add(ability.name + ": " + ability.description);
        if (ability.resourceCost > 0) {
            ClassDef cls = content.classDef(actor.classId());
            lines.add("Cost: " + ability.resourceCost + " " + cls.resourceName + " (have " + actor.resource() + ")");
        }
        if (ability.chargeCost > 0) {
            lines.add("Charge: " + ability.chargeCost + " (have " + actor.charge() + "/" + actor.chargeMax() + ")");
        }
        if (ability.cooldown > 0) {
            lines.add("Cooldown: " + ability.cooldown + " rounds");
        }
        for (EffectDef effect : ability.effects) {
            if ("damage".equals(effect.type)) {
                int power = scaleAbilityPower(actor, effect.power);
                List<UnitState> targets = new ArrayList<>();
                if (effect.areaEnemies && "CELL".equals(ability.targetType)) {
                    for (HexCoord c : plan.affectedCells) {
                        UnitState u = state.unitAt(c);
                        if (u != null && u.isAlive() && u.side() != actor.side()) targets.add(u);
                    }
                } else {
                    targets.addAll(plan.primaryTargets);
                }
                if (targets.isEmpty()) {
                    lines.add("No enemy in affected cells");
                }
                for (UnitState t : targets) {
                    int dmg = computePreCapDamage(state, actor, t, power, ability.attackTag, null);
                    String extra = "";
                    if (effect.directSingleTarget) {
                        if (!t.intercepts().isEmpty()) extra += " [Intercept]";
                        if (!t.wards().isEmpty()) extra += " [Ward]";
                    }
                    if (t.totalShield() > 0) extra += " [Shield " + t.totalShield() + "]";
                    lines.add("~" + dmg + " " + effect.damageType + " to " + t.name() + " (HP " + t.hp() + "/"
                            + t.maxHp() + ")" + extra);
                }
            } else if ("apply_status".equals(effect.type) && effect.statusId != null) {
                lines.add("Apply " + content.status(effect.statusId).name + ": " + effect.durationTicks
                        + " ticks" + (effect.magnitude > 0 ? ", " + effect.magnitude + " damage/tick" : ""));
            } else if ("push".equals(effect.type)) {
                lines.add("Push " + effect.distance + " hex away");
            } else if ("gain_resource".equals(effect.type)) {
                String cls = content.classDef(actor.classId()).resourceName;
                lines.add("Gain " + effect.amount + " " + cls + " if " + effect.condition);
            } else if ("grant_shield".equals(effect.type)) {
                lines.add("Shield " + effect.amount + " to allies in radius " + effect.radius
                        + (effect.selfAmount > 0 ? " (self " + effect.selfAmount + ")" : "")
                        + " for " + effect.durationRounds + " round tick" + (effect.durationRounds == 1 ? "" : "s"));
            } else if ("remove_status".equals(effect.type) && effect.statusId != null) {
                lines.add("Remove " + content.status(effect.statusId).name + " from targets");
            }
        }
        return lines;
    }

    private List<String> buildRitualPreviewLines(BattleState state, UnitState actor, RitualPlan plan) {
        RitualDef ritual = plan.ritual;
        List<String> lines = new ArrayList<>();
        lines.add(ritual.name + " (QUICK): " + ritual.description);
        StringBuilder sb = new StringBuilder("Participants:");
        for (int i = 0; i < plan.participants.size(); i++) {
            UnitState p = plan.participants.get(i);
            if (i > 0) sb.append(",");
            sb.append(" ").append(p.name()).append(" [").append(ritual.participantTags.get(i)).append("] -1 ")
                    .append(p.resourceId());
        }
        lines.add(sb.toString());
        lines.add("All participants spend their activation; resolves immediately; initiator cooldown "
                + ritual.cooldownRounds + " rounds");
        if (RitualDef.EFFECT_DAMAGE_STATUS.equals(ritual.effectType)) {
            UnitState target = plan.targets.get(0);
            int base = Math.max(1, (int) Math.floor(ritual.power * 100.0
                    / (100 + effectiveDefense(state, target))));
            int cap = Math.max(1, (int) Math.floor(target.maxHp() * ritual.damageCapPercent / 100.0));
            lines.add("~" + Math.min(base, cap) + " " + ritual.damageType + " damage to " + target.name()
                    + " (cap " + cap + " = " + ritual.damageCapPercent + "% max HP)"
                    + (target.totalShield() > 0 ? " [Shield " + target.totalShield() + "]" : ""));
            if (ritual.statusId != null) {
                lines.add("Apply " + content.status(ritual.statusId).name + " " + ritual.statusDurationTicks
                        + " tick, " + ritual.statusMagnitude + " damage");
            }
        } else {
            StringBuilder tb = new StringBuilder("Shield " + ritual.shieldAmount + " (cap "
                    + content.rules.ritualShieldCapPercent + "% max HP) for "
                    + ritual.shieldDurationTicks + " round ticks to:");
            for (UnitState t : plan.targets) {
                tb.append(" ").append(t.name()).append(" (HP ").append(t.hp()).append("/").append(t.maxHp())
                        .append(", shield ").append(t.totalShield()).append(")");
            }
            lines.add(tb.toString());
        }
        return lines;
    }

    // =====================================================================
    // Small utilities
    // =====================================================================

    private BattleEvent.Builder ev(BattleState state, String type) {
        return new BattleEvent.Builder(state.eventSeq + 1, type, state.round);
    }

    private void emit(BattleState state, BattleEvent.Builder builder) {
        state.addEvent(builder.build());
    }

    private List<BattleEvent> eventsSince(BattleState state, int startIndex) {
        return new ArrayList<>(state.events.subList(startIndex, state.events.size()));
    }

    public BattleState copyForSimulation(BattleState state) {
        return state.copy();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // =====================================================================
    // Internal plan / context types
    // =====================================================================

    private static final class Rejection extends Exception {
        final String code;

        Rejection(String code, String message) {
            super(message);
            this.code = code;
        }
    }

    private static final class MovePlan {
        UnitState actor;
        HexCoord destination;
        boolean stay;
        HexGrid.Path path;
    }

    private static final class GuardPlan {
        UnitState actor;
    }

    private static final class TargetPlan {
        HexCoord centerCell;
        final List<HexCoord> affectedCells = new ArrayList<>();
        final List<UnitState> primaryTargets = new ArrayList<>();
        final List<String> primaryTargetIds = new ArrayList<>();
        final List<String> previewUnitIds = new ArrayList<>();
        final Map<String, Set<String>> preActionStatuses = new HashMap<>();
    }

    private static final class AbilityPlan {
        UnitState actor;
        AbilityDef ability;
        TargetPlan plan;
    }

    private static final class RitualPlan {
        UnitState actor;
        RitualDef ritual;
        List<UnitState> participants;
        final List<Integer> costs = new ArrayList<>();
        final List<UnitState> targets = new ArrayList<>();
        final List<String> targetIds = new ArrayList<>();
        final List<String> previewUnitIds = new ArrayList<>();
        final List<HexCoord> affectedCells = new ArrayList<>();
    }

    private static final class ActionContext {
        final UnitState actor;
        final AbilityDef ability;
        final TargetPlan plan;
        final Set<String> kindlingApplied = new HashSet<>();
        final Set<String> chargeCreditedTargets = new HashSet<>();
        boolean anyTargetLostHp;

        ActionContext(UnitState actor, AbilityDef ability, TargetPlan plan) {
            this.actor = actor;
            this.ability = ability;
            this.plan = plan;
        }
    }

    private static final class DamageSpec {
        UnitState source;
        String sourceId;
        UnitState target;
        int power;
        String damageType;
        boolean attack;
        boolean directSingleTarget;
        boolean allowIntercept = true;
        boolean allowWard = true;
        boolean canRetaliate;
        boolean creditAbilityDamage;
        int percentCap;
        String abilityId;
        ActionContext ctx;
    }

    private static final class DamageOutcome {
        int finalDamage;
        int shieldAbsorbed;
        int hpDamage;
    }
}
