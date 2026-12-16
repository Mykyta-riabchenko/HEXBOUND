package com.dev.hexbound.core;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RitualPracticeTest {
    @Test
    public void emberArcPracticeStartsWithLegalParticipantsAndPaysAuthoredCost() {
        BattleSimulation simulation = new BattleSimulation(TestContent.CONTENT);
        BattleState state = simulation.createBattle("ember_arc_practice");

        assertEquals(1, state.unit("a.pyromancer").resource());
        assertEquals(1, state.unit("a.pyromancer2").resource());
        assertTrue(simulation.startBattle(state).accepted);
        assertEquals("a.pyromancer", state.activeUnitId());

        java.util.List<String> participants = Arrays.asList("a.pyromancer", "a.pyromancer2");
        java.util.List<String> targets = Collections.singletonList("b.pyromancer");
        ActionPreview preview = simulation.previewRitual(state, "ritual.ember_arc", participants, null, targets);
        assertTrue(preview.message, preview.legal);

        CommandResult result = simulation.execute(state,
                BattleCommand.ritual("a.pyromancer", "ritual.ember_arc", participants, null, targets));
        assertTrue(result.message, result.accepted);
        assertEquals(0, state.unit("a.pyromancer").resource());
        assertEquals(0, state.unit("a.pyromancer2").resource());
    }
}
