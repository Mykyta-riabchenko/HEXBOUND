package com.dev.hexbound.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authoritative battle state. Public API is read-only; fields and mutators are
 * package-private so UI, AI and LAN code cannot edit state directly.
 */
public final class BattleState {
    public enum Phase {
        SETUP, ROUND_START, ACTIVATION, ROUND_END, FINISHED
    }

    public enum Outcome {
        NONE, SIDE_A_VICTORY, SIDE_B_VICTORY, DRAW
    }

    String scenarioId;
    int contentSchemaVersion;
    String contentVersion;
    int round;
    Phase phase = Phase.SETUP;
    HexGrid.Side activeSide;
    String activeUnitId;
    final Map<HexGrid.Side, ArrayDeque<String>> queues = new EnumMap<>(HexGrid.Side.class);
    final Map<String, UnitState> units = new LinkedHashMap<>();
    int stateVersion;
    long eventSeq;
    long rngState;
    Outcome outcome = Outcome.NONE;
    String outcomeReason = "";
    long nextShieldSeq = 1;
    final List<BattleEvent> events = new ArrayList<>();

    BattleState(String scenarioId, int contentSchemaVersion, String contentVersion, long seed) {
        this.scenarioId = scenarioId;
        this.contentSchemaVersion = contentSchemaVersion;
        this.contentVersion = contentVersion;
        this.rngState = seed;
        queues.put(HexGrid.Side.A, new ArrayDeque<String>());
        queues.put(HexGrid.Side.B, new ArrayDeque<String>());
    }

    public BattleState copy() {
        BattleState c = new BattleState(scenarioId, contentSchemaVersion, contentVersion, rngState);
        c.round = round;
        c.phase = phase;
        c.activeSide = activeSide;
        c.activeUnitId = activeUnitId;
        for (HexGrid.Side side : HexGrid.Side.values()) {
            c.queues.put(side, new ArrayDeque<>(queues.get(side)));
        }
        for (UnitState u : units.values()) c.units.put(u.id(), u.copy());
        c.stateVersion = stateVersion;
        c.eventSeq = eventSeq;
        c.outcome = outcome;
        c.outcomeReason = outcomeReason;
        c.nextShieldSeq = nextShieldSeq;
        c.events.addAll(events);
        return c;
    }

    // ----- read-only API -----

    public String scenarioId() { return scenarioId; }
    public int contentSchemaVersion() { return contentSchemaVersion; }
    public String contentVersion() { return contentVersion; }
    public int round() { return round; }
    public Phase phase() { return phase; }
    public HexGrid.Side activeSide() { return activeSide; }
    public String activeUnitId() { return activeUnitId; }
    public int stateVersion() { return stateVersion; }
    public long rngState() { return rngState; }
    public Outcome outcome() { return outcome; }
    public String outcomeReason() { return outcomeReason; }
    public long nextShieldSequence() { return nextShieldSeq; }

    public boolean isTerminal() {
        return phase == Phase.FINISHED;
    }

    public UnitState activeUnit() {
        return activeUnitId == null ? null : units.get(activeUnitId);
    }

    public UnitState unit(String unitId) {
        return unitId == null ? null : units.get(unitId);
    }

    /** Units in stable id order. */
    public List<UnitState> units() {
        List<UnitState> result = new ArrayList<>(units.values());
        Collections.sort(result, Comparator.comparing(UnitState::id));
        return Collections.unmodifiableList(result);
    }

    public List<UnitState> unitsOfSide(HexGrid.Side side, boolean livingOnly) {
        List<UnitState> result = new ArrayList<>();
        for (UnitState u : units.values()) {
            if (u.side() == side && (!livingOnly || u.isAlive())) result.add(u);
        }
        Collections.sort(result, Comparator.comparing(UnitState::id));
        return Collections.unmodifiableList(result);
    }

    public int livingCount(HexGrid.Side side) {
        int n = 0;
        for (UnitState u : units.values()) if (u.side() == side && u.isAlive()) n++;
        return n;
    }

    public UnitState unitAt(HexCoord cell) {
        for (UnitState u : units.values()) {
            if (u.isAlive() && u.position().equals(cell)) return u;
        }
        return null;
    }

    /** Remaining queued unit IDs for a side this round (stable order). */
    public List<String> remainingQueue(HexGrid.Side side) {
        return Collections.unmodifiableList(new ArrayList<>(queues.get(side)));
    }

    public List<BattleEvent> eventLog() {
        return Collections.unmodifiableList(events);
    }

    // ----- package-private mutation -----

    ArrayDeque<String> queue(HexGrid.Side side) {
        return queues.get(side);
    }

    void putUnit(UnitState unit) {
        units.put(unit.id(), unit);
    }

    void addEvent(BattleEvent event) {
        events.add(event);
        eventSeq = event.seq;
    }

    void bumpVersion() {
        stateVersion++;
    }
}
