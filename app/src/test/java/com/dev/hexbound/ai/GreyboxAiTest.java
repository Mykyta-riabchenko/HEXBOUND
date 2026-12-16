package com.dev.hexbound.ai;

import com.dev.hexbound.core.BattleCommand;
import com.dev.hexbound.core.BattleSimulation;
import com.dev.hexbound.core.BattleState;
import com.dev.hexbound.core.CommandResult;
import com.dev.hexbound.core.ContentLoader;
import com.dev.hexbound.core.GameContent;
import com.dev.hexbound.core.HexGrid;
import com.dev.hexbound.core.UnitState;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class GreyboxAiTest {
    @Test
    public void greyboxOpponentSubmitsLegalCommandsUntilPlayerTurn() throws Exception {
        File file = new File("src/main/assets/data/game_content.json");
        if (!file.exists()) file = new File("app/src/main/assets/data/game_content.json");
        GameContent content = ContentLoader.load(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        BattleSimulation simulation = new BattleSimulation(content);
        BattleState state = simulation.createBattle("ashen_marches_greybox", 17L);
        assertTrue(simulation.startBattle(state).accepted);

        int guardCount = 0;
        while (state.activeSide() == HexGrid.Side.A && guardCount++ < 10) {
            UnitState active = state.activeUnit();
            assertNotNull(active);
            assertTrue(simulation.execute(state, BattleCommand.guard(active.id())).accepted);
        }
        assertTrue("Scenario should pass the turn to the AI", state.activeSide() == HexGrid.Side.B);

        boolean acted = false;
        int commandCount = 0;
        while (!state.isTerminal() && state.activeSide() == HexGrid.Side.B && commandCount++ < 30) {
            BattleCommand command = GreyboxAi.chooseCommand(simulation, state);
            assertNotNull("AI must return a command for its active unit", command);
            CommandResult result = simulation.execute(state, command);
            assertTrue(result.message, result.accepted);
            acted |= !result.events.isEmpty();
        }

        assertTrue("AI should resolve an action before yielding", acted);
        assertTrue("AI turn should yield to Side A or finish the battle",
                state.isTerminal() || state.activeSide() == HexGrid.Side.A);
    }
}
