package com.dev.hexbound.core;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BattleFlowTest {
    private static final String SCENARIO = "ashen_marches_greybox";
    private BattleSimulation sim;

    @Before
    public void setUp() {
        sim = new BattleSimulation(TestContent.CONTENT);
    }

    private static List<String> eventTypes(CommandResult result) {
        List<String> types = new ArrayList<>();
        for (BattleEvent e : result.events) types.add(e.type);
        return types;
    }

    private void assertRejectedUnchanged(BattleState state, BattleCommand command, String expectedCode) {
        int version = state.stateVersion();
        int events = state.eventLog().size();
        CommandResult result = sim.execute(state, command);
        assertFalse("expected rejection " + expectedCode, result.accepted);
        assertEquals(expectedCode, result.reasonCode);
        assertEquals(version, state.stateVersion());
        assertEquals(events, state.eventLog().size());
        assertTrue(result.events.isEmpty());
    }

    @Test
    public void scenarioStartsInSetupThenRoundOneWithSpeedOrder() {
        BattleState state = sim.createBattle(SCENARIO, 7L);
        assertEquals(BattleState.Phase.SETUP, state.phase());
        assertEquals(6, state.units().size());
        assertEquals(0, state.round());
        assertEquals(7L, state.rngState());
        // Deployed mirror positions.
        assertEquals(new HexCoord(4, 2), state.unit("a.knight").position());
        assertEquals(new HexCoord(3, 2), state.unit("a.pyromancer").position());
        assertEquals(new HexCoord(3, 3), state.unit("a.hunter").position());
        assertEquals(new HexCoord(5, 2), state.unit("b.knight").position());
        assertEquals(new HexCoord(6, 2), state.unit("b.pyromancer").position());
        assertEquals(new HexCoord(6, 1), state.unit("b.hunter").position());
        assertEquals(100, state.unit("a.knight").hp());
        assertEquals(82, state.unit("a.pyromancer").hp());
        assertEquals(88, state.unit("a.hunter").hp());
        assertNull(state.activeUnit());

        // Commands before start are rejected.
        CommandResult early = sim.execute(state, BattleCommand.guard("a.hunter"));
        assertFalse(early.accepted);
        assertEquals("WRONG_PHASE", early.reasonCode);

        int before = state.eventLog().size();
        CommandResult start = sim.startBattle(state);
        assertTrue(start.accepted);
        assertEquals(1, state.stateVersion());
        assertEquals(1, state.round());
        assertEquals(BattleState.Phase.ACTIVATION, state.phase());
        assertEquals(HexGrid.Side.A, state.activeSide());
        assertEquals("a.hunter", state.activeUnitId());
        assertEquals(Arrays.asList(BattleEvent.BATTLE_STARTED, BattleEvent.ROUND_STARTED,
                BattleEvent.ACTIVATION_STARTED), eventTypes(start));
        assertEquals(before + 3, state.eventLog().size());

        // Starting twice is rejected without side effects.
        CommandResult again = sim.startBattle(state);
        assertFalse(again.accepted);
        assertEquals("WRONG_PHASE", again.reasonCode);
        assertEquals(1, state.stateVersion());
    }

    @Test
    public void roundOneAlternatesSidesInSpeedThenIdOrder() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        String[] expected = {"a.hunter", "b.hunter", "a.pyromancer", "b.pyromancer", "a.knight", "b.knight"};
        for (int i = 0; i < expected.length; i++) {
            assertEquals("activation " + i, expected[i], state.activeUnitId());
            assertEquals(i < 4 ? (i % 2 == 0 ? HexGrid.Side.A : HexGrid.Side.B)
                    : (i % 2 == 0 ? HexGrid.Side.A : HexGrid.Side.B), state.activeSide());
            assertFalse(state.unit(expected[i]).hasStatus("rooted"));
            CommandResult guard = sim.execute(state, BattleCommand.guard(expected[i]));
            assertTrue(guard.reasonCode, guard.accepted);
            assertEquals("GUARD_USED", guard.events.get(0).type);
            if (i < expected.length - 1) assertTrue(state.unit(expected[i]).exhausted());
        }
        // After the last unit guards, the next round starts with the same opening unit.
        assertEquals(2, state.round());
        assertEquals(BattleState.Phase.ACTIVATION, state.phase());
        assertEquals("a.hunter", state.activeUnitId());
        assertEquals(7, state.stateVersion());
        assertFalse(state.unit("a.hunter").exhausted());
        assertFalse(state.unit("b.knight").exhausted());
        // Guard bonus resets with the new round.
        for (UnitState u : state.units()) assertEquals(0, u.guardDefenseBonus());
    }

    @Test
    public void guardRaisesEffectiveDefenseUntilRoundEnds() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        UnitState hunter = state.unit("a.hunter");
        assertEquals(9, sim.effectiveDefense(state, hunter));
        CommandResult r = sim.execute(state, BattleCommand.guard("a.hunter"));
        assertTrue(r.accepted);
        assertEquals(4, hunter.guardDefenseBonus());
        assertEquals(13, sim.effectiveDefense(state, hunter));
        // Guard spends the activation: no second main action.
        assertRejectedUnchanged(state, BattleCommand.guard("a.hunter"), "NOT_ACTIVE_UNIT");

        // Advance to a.hunter's next activation (round 2); bonus is cleared at round start.
        TestContent.passUntilActive(sim, state, "a.hunter");
        assertEquals(2, state.round());
        assertEquals(0, hunter.guardDefenseBonus());
        assertEquals(9, sim.effectiveDefense(state, hunter));
    }

    @Test
    public void onlyActiveUnitMayCommand() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        assertRejectedUnchanged(state, BattleCommand.guard("b.hunter"), "NOT_ACTIVE_UNIT");
        assertRejectedUnchanged(state, BattleCommand.move("b.knight", new HexCoord(4, 2)), "NOT_ACTIVE_UNIT");
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnCell("b.pyromancer",
                "pyromancer.fireball", new HexCoord(4, 2)), "NOT_ACTIVE_UNIT");
        assertRejectedUnchanged(state, BattleCommand.guard(null), "INVALID_COMMAND");
        assertRejectedUnchanged(state, BattleCommand.guard("nobody"), "NOT_ACTIVE_UNIT");
        assertRejectedUnchanged(state, null, "INVALID_COMMAND");
    }

    @Test
    public void moveValidationAndAtomicity() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        UnitState hunter = state.unit("a.hunter");

        assertRejectedUnchanged(state, BattleCommand.move("a.hunter", new HexCoord(3, 0)), "UNREACHABLE");
        assertRejectedUnchanged(state, BattleCommand.move("a.hunter", new HexCoord(-1, 0)), "OUT_OF_BOUNDS");
        // Occupied by ally a.pyromancer at (3,2).
        assertRejectedUnchanged(state, BattleCommand.move("a.hunter", new HexCoord(3, 2)), "OCCUPIED");

        // Move 2 cells: (3,3) -> (4,2)? occupied by a.knight; use (5,3): 2 steps, path [0,5] or ...
        CommandResult move = sim.execute(state, BattleCommand.move("a.hunter", new HexCoord(5, 3)));
        assertTrue(move.reasonCode, move.accepted);
        assertEquals("UNIT_MOVED", move.events.get(0).type);
        assertEquals(new HexCoord(5, 3), hunter.position());
        assertTrue(hunter.movedThisActivation());
        assertFalse(hunter.exhausted());
        assertEquals("a.hunter", state.activeUnitId());
        HexCoord[] path = move.events.get(0).cells.toArray(new HexCoord[0]);
        assertEquals(new HexCoord(3, 3), path[0]);
        assertEquals(new HexCoord(5, 3), path[path.length - 1]);

        // No second voluntary move.
        assertRejectedUnchanged(state, BattleCommand.move("a.hunter", new HexCoord(5, 2)), "ALREADY_MOVED");
        assertRejectedUnchanged(state, BattleCommand.move("a.hunter", new HexCoord(4, 3)), "ALREADY_MOVED");

        // Main action remains available after moving.
        CommandResult guard = sim.execute(state, BattleCommand.guard("a.hunter"));
        assertTrue(guard.accepted);
        assertTrue(hunter.exhausted());
        assertEquals("b.hunter", state.activeUnitId());
        // Guard would be immune to ALREADY_ACTED because activation moved on; direct check on next unit not needed.
    }

    @Test
    public void moveToOwnCellIsLegalPassAndConsumesMove() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        UnitState hunter = state.unit("a.hunter");
        CommandResult r = sim.execute(state, BattleCommand.move("a.hunter", new HexCoord(3, 3)));
        assertTrue(r.accepted);
        assertTrue(r.events.isEmpty());
        assertTrue(hunter.movedThisActivation());
        assertEquals("a.hunter", state.activeUnitId());
        assertRejectedUnchanged(state, BattleCommand.move("a.hunter", new HexCoord(4, 3)), "ALREADY_MOVED");
        assertTrue(sim.execute(state, BattleCommand.guard("a.hunter")).accepted);
    }

    @Test
    public void abilityValidationRejectionsAreAtomic() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        // a.hunter active at (3,3); b.knight at (5,2) distance 2, b.pyromancer at (6,2) distance 4, b.hunter (6,1) distance 4.
        assertRejectedUnchanged(state, BattleCommand.useAbility("a.hunter", "no.such.ability", null, null),
                "UNKNOWN_ABILITY");
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnUnit("a.hunter", "pyromancer.fireball", "b.knight"),
                "INVALID_COMMAND");
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "a.knight"),
                "INVALID_TARGET");
        assertRejectedUnchanged(state, BattleCommand.useAbility("a.hunter", "hunter.marked_shot", null,
                Arrays.asList("b.knight", "b.pyromancer")), "INVALID_TARGET");
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "nobody"),
                "UNKNOWN_UNIT");
    }

    @Test
    public void outOfRangeRejections() {
        BattleSimulation s = new BattleSimulation(TestContent.CONTENT);
        // Hunter at (0,0) (range 5), enemy knight at (7,1): distance max(7,1,8) = 8 > 5.
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 0, 0);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 7, 1);
        TestContent.addUnit(state, "b.pyromancer", "pyromancer", HexGrid.Side.B, 9, 4);
        TestContent.started(s, state);
        assertEquals("a.hunter", state.activeUnitId());
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "b.knight"),
                "OUT_OF_RANGE");

        // Pyromancer range 4, cell at distance 5.
        BattleState state2 = TestContent.newState();
        TestContent.addUnit(state2, "a.pyro", "pyromancer", HexGrid.Side.A, 0, 0);
        TestContent.addUnit(state2, "b.knight", "knight", HexGrid.Side.B, 9, 0);
        TestContent.started(s, state2);
        assertRejectedUnchanged(state2, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball",
                new HexCoord(5, 0)), "OUT_OF_RANGE");
        // Distance 4 is inside range.
        ActionPreview ok = s.previewAbility(state2, "pyromancer.fireball", new HexCoord(4, 0), null);
        assertTrue(ok.message, ok.legal);
    }

    @Test
    public void cellAbilityRejectsAllyCenteredAndOutOfBoundsTargets() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 3, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        assertEquals("a.pyro", state.activeUnitId());
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball",
                new HexCoord(3, 2)), "INVALID_TARGET");
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball",
                new HexCoord(10, 2)), "OUT_OF_BOUNDS");
        assertRejectedUnchanged(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball", null),
                "INVALID_TARGET");
        // Empty cell at (3,3), distance 1, is legal.
        ActionPreview preview = sim.previewAbility(state, "pyromancer.fireball", new HexCoord(3, 3), null);
        assertTrue(preview.message, preview.legal);
        assertEquals(new HexCoord(3, 3), preview.centerCell);
        assertTrue(preview.affectedCells.contains(new HexCoord(3, 2))); // ally in AoE is fine
        assertTrue(preview.lines.size() >= 2);
    }

    @Test
    public void killingLastEnemyFinishesBattleOnce() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 3, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        UnitState target = state.unit("b.knight");
        target.hp = 5;
        CommandResult kill = sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "b.knight"));
        assertTrue(kill.reasonCode, kill.accepted);
        assertTrue(state.isTerminal());
        assertEquals(BattleState.Phase.FINISHED, state.phase());
        assertEquals(BattleState.Outcome.SIDE_A_VICTORY, state.outcome());
        assertNull(state.activeUnitId());
        assertNull(state.activeSide());
        List<String> types = eventTypes(kill);
        assertTrue(types.contains(BattleEvent.DAMAGE));
        assertTrue(types.contains(BattleEvent.UNIT_DIED));
        assertEquals(BattleEvent.BATTLE_ENDED, types.get(types.size() - 1));
        assertEquals(1, state.livingCount(HexGrid.Side.A));
        assertEquals(0, state.livingCount(HexGrid.Side.B));

        int version = state.stateVersion();
        CommandResult after = sim.execute(state, BattleCommand.guard("a.hunter"));
        assertFalse(after.accepted);
        assertEquals("WRONG_PHASE", after.reasonCode);
        assertEquals(version, state.stateVersion());
        // No duplicate BATTLE_ENDED event.
        int ended = 0;
        for (BattleEvent e : state.eventLog()) if (e.type.equals(BattleEvent.BATTLE_ENDED)) ended++;
        assertEquals(1, ended);
    }

    @Test
    public void statesAreDeepCopyableForAiSimulation() {
        BattleState state = sim.createBattle(SCENARIO);
        sim.startBattle(state);
        BattleState copy = state.copy();
        assertEquals(state.stateVersion(), copy.stateVersion());
        assertEquals(state.activeUnitId(), copy.activeUnitId());
        sim.execute(state, BattleCommand.guard("a.hunter"));
        // Original advanced; copy did not.
        assertEquals("b.hunter", state.activeUnitId());
        assertEquals("a.hunter", copy.activeUnitId());
        assertEquals(0, copy.unit("a.hunter").guardDefenseBonus());
        assertTrue(state.unit("a.hunter").guardDefenseBonus() > 0);
        assertTrue(copy.eventLog().size() < state.eventLog().size());
    }
}
