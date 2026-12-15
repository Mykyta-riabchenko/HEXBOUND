package com.dev.hexbound.core;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertTrue;

/** Shared content loader and battle builders for JVM unit tests (same package for white-box helpers). */
final class TestContent {
    static final GameContent CONTENT = loadContent();

    private TestContent() {
    }

    static GameContent loadContent() {
        File file = new File("src/main/assets/data/game_content.json");
        if (!file.exists()) file = new File("app/src/main/assets/data/game_content.json");
        assertTrue("game_content.json not found at " + file.getAbsolutePath(), file.exists());
        try {
            String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            return ContentLoader.load(json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static BattleState newState() {
        return new BattleState("test", CONTENT.schemaVersion, CONTENT.contentVersion, 42L);
    }

    static UnitState addUnit(BattleState state, String id, String classId, HexGrid.Side side, int q, int r) {
        return addUnit(state, id, classId, side, q, r, 1);
    }

    static UnitState addUnit(BattleState state, String id, String classId, HexGrid.Side side, int q, int r,
                             int level) {
        ClassDef cls = CONTENT.classDef(classId);
        int levels = level - 1;
        UnitState unit = new UnitState(id, id, classId, side, level, new HexCoord(q, r),
                cls.baseHp + cls.hpPerLevel * levels,
                cls.baseAttack + cls.attackPerLevel * levels,
                cls.baseDefense + cls.defensePerLevel * levels,
                cls.baseMovement, cls.baseSpeed, cls.resourceId, cls.resourceCap, cls.resourceInitial,
                cls.chargeMax, cls.chargeInitial);
        state.putUnit(unit);
        return unit;
    }

    static BattleState started(BattleSimulation sim, BattleState state) {
        CommandResult result = sim.startBattle(state);
        assertTrue("startBattle rejected: " + result.reasonCode + " " + result.message, result.accepted);
        return state;
    }

    /** Ends activations with Guard (and stunned skip-moves) until unitId is active. */
    static void passUntilActive(BattleSimulation sim, BattleState state, String unitId) {
        for (int guard = 0; guard < 60; guard++) {
            if (unitId.equals(state.activeUnitId())) return;
            UnitState active = state.activeUnit();
            CommandResult r;
            if (active.skipMainActionActivation()) {
                r = sim.execute(state, BattleCommand.move(active.id(), active.position()));
            } else {
                r = sim.execute(state, BattleCommand.guard(active.id()));
            }
            assertTrue("pass command rejected: " + r.reasonCode + " " + r.message, r.accepted);
        }
        throw new AssertionError("Unit " + unitId + " never became active");
    }

    static void attackWith(TestContent ignored) {
        // placeholder to keep utility class non-instantiable patterns obvious
    }
}
