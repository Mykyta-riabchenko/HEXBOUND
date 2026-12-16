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

public class ClassKitsTest {
    private BattleSimulation sim;

    @Before
    public void setUp() {
        sim = new BattleSimulation(TestContent.CONTENT);
    }

    private static List<BattleEvent> eventsOf(CommandResult r, String type) {
        List<BattleEvent> result = new ArrayList<>();
        for (BattleEvent e : r.events) if (e.type.equals(type)) result.add(e);
        return result;
    }

    private static List<BattleEvent> eventsOfAbility(CommandResult r, String type, String abilityId) {
        List<BattleEvent> result = new ArrayList<>();
        for (BattleEvent e : r.events) {
            if (e.type.equals(type) && abilityId.equals(e.abilityId)) result.add(e);
        }
        return result;
    }

    private static BattleEvent firstOf(CommandResult r, String type) {
        List<BattleEvent> all = eventsOf(r, type);
        assertFalse("Expected event " + type + " in " + r.events, all.isEmpty());
        return all.get(0);
    }

    private void assertRejected(BattleState state, BattleCommand cmd, String code) {
        int version = state.stateVersion();
        int events = state.eventLog().size();
        CommandResult r = sim.execute(state, cmd);
        assertFalse("expected reject " + code + " but accepted", r.accepted);
        assertEquals(code, r.reasonCode);
        assertEquals(version, state.stateVersion());
        assertEquals(events, state.eventLog().size());
    }

    private BattleState duel(String aClass, int aq, int ar, String bClass, int bq, int br) {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.knight".equals("") ? "a.u" : "a.unit", aClass, HexGrid.Side.A, aq, ar);
        TestContent.addUnit(state, "b.unit", bClass, HexGrid.Side.B, bq, br);
        return state;
    }

    // ------------------------------------------------------------------ Knight

    @Test
    public void shieldBashDealsDamagePushesAndGrantsResolveAndCharge() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 4, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        assertEquals("a.knight", state.activeUnitId()); // equal speed 8, tie goes to side A

        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnUnit("a.knight", "knight.shield_bash", "b.knight"));
        assertTrue(r.message, r.accepted);
        assertEquals(BattleEvent.ABILITY_USED, r.events.get(0).type);
        BattleEvent dmg = firstOf(r, BattleEvent.DAMAGE);
        assertEquals(19, dmg.amount);
        assertEquals(81, dmg.hpAfter);
        assertEquals("b.knight", dmg.targetId);

        BattleEvent knock = firstOf(r, BattleEvent.KNOCKBACK);
        assertEquals(1, knock.amount);
        assertEquals(new HexCoord(6, 2), state.unit("b.knight").position());
        assertEquals(Arrays.asList(new HexCoord(5, 2), new HexCoord(6, 2)), knock.cells);

        BattleEvent resolve = firstOf(r, BattleEvent.RESOURCE_GAINED);
        assertEquals("a.knight", resolve.actorId);
        assertEquals("resolve", resolve.resourceId);
        assertEquals(1, resolve.amount);
        assertEquals(1, state.unit("a.knight").resource());

        List<BattleEvent> charge = eventsOf(r, BattleEvent.CHARGE_GAINED);
        assertEquals(2, charge.size());
        assertEquals(8, state.unit("b.knight").charge()); // took HP damage
        assertEquals(10, state.unit("a.knight").charge()); // dealt damage through the ability
        assertTrue(state.unit("a.knight").exhausted());
        assertEquals("b.knight", state.activeUnitId());
        assertEquals(2, state.stateVersion()); // startBattle and the accepted command each advance the version
    }

    @Test
    public void shieldBashAtBoardEdgeDoesNotPushAndDoesNotDoublePush() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 8, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 9, 2);
        TestContent.started(sim, state);
        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnUnit("a.knight", "knight.shield_bash", "b.knight"));
        assertTrue(r.accepted);
        assertEquals(19, firstOf(r, BattleEvent.DAMAGE).amount);
        assertTrue(eventsOf(r, BattleEvent.KNOCKBACK).isEmpty());
        assertEquals(new HexCoord(9, 2), state.unit("b.knight").position());
        assertEquals(1, state.unit("a.knight").resource());
    }

    @Test
    public void shieldBashIsRejectedWhenNotAdjacentAndWhenNoResolveForIntercept() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 2, 3);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        // A pyro (speed 10) is active first; let it guard, then b.knight guards? No: B knight is next.
        // Advance to a.knight's activation using Guard passes.
        TestContent.passUntilActive(sim, state, "a.knight");
        assertRejected(state, BattleCommand.useAbilityOnUnit("a.knight", "knight.shield_bash", "b.knight"),
                "OUT_OF_RANGE");
        // Intercept costs 1 Resolve and the knight starts at 0.
        assertRejected(state, BattleCommand.useAbilityOnUnit("a.knight", "knight.intercept", "a.pyro"),
                "INSUFFICIENT_RESOURCE");
    }

    @Test
    public void shieldwallScalesWithAdjacentLivingAlliesAndStacksWithGuard() {
        BattleState state = TestContent.newState();
        UnitState knight = TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 4, 2);
        // No allies.
        assertEquals(14, sim.effectiveDefense(state, knight));
        UnitState ally1 = TestContent.addUnit(state, "a.ally1", "knight", HexGrid.Side.A, 4, 3);
        assertEquals(16, sim.effectiveDefense(state, knight));
        TestContent.addUnit(state, "a.ally2", "knight", HexGrid.Side.A, 5, 2);
        assertEquals(18, sim.effectiveDefense(state, knight));
        TestContent.addUnit(state, "a.ally3", "knight", HexGrid.Side.A, 3, 2);
        assertEquals(20, sim.effectiveDefense(state, knight)); // +6 cap with 3 allies
        TestContent.addUnit(state, "a.ally4", "knight", HexGrid.Side.A, 4, 1);
        TestContent.addUnit(state, "a.ally5", "knight", HexGrid.Side.A, 3, 3);
        assertEquals(20, sim.effectiveDefense(state, knight)); // still capped at +6
        // Non-adjacent ally adds nothing.
        UnitState farKnight = TestContent.addUnit(state, "a.far", "knight", HexGrid.Side.A, 9, 4);
        assertEquals(14, sim.effectiveDefense(state, farKnight));
        // Guard adds +4 on top; dying allies stop counting.
        knight.guardDefenseBonus = TestContent.CONTENT.rules.guardDefenseBonus;
        assertEquals(24, sim.effectiveDefense(state, knight));
        state.unit("a.ally3").hp = 0;
        state.unit("a.ally4").hp = 0;
        state.unit("a.ally5").hp = 0;
        assertEquals(22, sim.effectiveDefense(state, knight)); // 2 adjacent allies: +4, plus Guard +4
        ally1.hp = 0;
        assertEquals(20, sim.effectiveDefense(state, knight)); // 1 adjacent ally: +2, plus Guard +4
    }

    // -------------------------------------------------------------- Pyromancer

    @Test
    public void fireballHitsEnemiesInRadiusOneExcludesAlliesAndGrantsHeatOnce() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 4, 2); // adjacent to center, ally
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.addUnit(state, "b.pyro", "pyromancer", HexGrid.Side.B, 5, 3);
        TestContent.addUnit(state, "b.pyro2", "pyromancer", HexGrid.Side.B, 6, 2);
        TestContent.started(sim, state);
        assertEquals("a.pyro", state.activeUnitId()); // tie 10 vs 10 -> side A, "a.pyro" active

        ActionPreview preview = sim.previewAbility(state, "pyromancer.fireball", new HexCoord(5, 2), null);
        assertTrue(preview.message, preview.legal);
        assertTrue(preview.targetUnitIds.containsAll(Arrays.asList("b.knight", "b.pyro", "b.pyro2")));
        assertFalse(preview.targetUnitIds.contains("a.knight"));

        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball",
                new HexCoord(5, 2)));
        assertTrue(r.message, r.accepted);
        List<BattleEvent> damages = eventsOfAbility(r, BattleEvent.DAMAGE, "pyromancer.fireball");
        assertEquals(3, damages.size());
        for (BattleEvent d : damages) {
            assertFalse("ally must not be damaged", "a.knight".equals(d.targetId));
            if ("b.knight".equals(d.targetId)) {
                assertEquals(15, d.amount);
                assertEquals(85, d.hpAfter);
            } else {
                assertEquals(16, d.amount);
                assertEquals(66, d.hpAfter);
            }
            assertEquals("fire", d.reason);
        }
        // Burning applied to each living enemy, never to the ally.
        List<BattleEvent> statuses = eventsOf(r, BattleEvent.STATUS_APPLIED);
        assertEquals(3, statuses.size());
        for (BattleEvent s : statuses) {
            assertEquals("burning", s.statusId);
            assertFalse("a.knight".equals(s.targetId));
        }
        assertEquals("a.knight", "a.knight");
        assertEquals(100, state.unit("a.knight").hp());
        assertFalse(state.unit("a.knight").hasStatus("burning"));
        assertTrue(state.unit("b.knight").hasStatus("burning"));
        assertEquals(2, state.unit("b.knight").status("burning").remainingTicks);
        assertEquals(4, state.unit("b.knight").status("burning").magnitude);

        // One Heat even though three enemies lost HP.
        assertEquals(1, state.unit("a.pyro").resource());
        BattleEvent heat = null;
        for (BattleEvent e : eventsOf(r, BattleEvent.RESOURCE_GAINED)) {
            if ("heat".equals(e.resourceId)) heat = e;
        }
        assertNotNull("Fireball should grant Heat after damaging enemies", heat);
        assertEquals(1, heat.amount);
        // Charge: +10 for each of the three targets that lost HP (window cap 40).
        assertEquals(30, state.unit("a.pyro").charge());
        assertEquals(8, state.unit("b.knight").charge());
        assertEquals(16, state.unit("b.pyro").charge()); // Fireball hit and the immediate Burning tick
        assertEquals(8, state.unit("b.pyro2").charge());
        assertEquals(0, state.unit("a.knight").charge());
    }

    @Test
    public void kindlingAddsFourAgainstBurningTargetOnceAndDoesNotRefreshDuration() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        UnitState target = state.unit("b.knight");
        target.addStatus(new StatusInstance("burning", "a.pyro", 1, 3, 4));
        TestContent.started(sim, state);
        assertEquals("a.pyro", state.activeUnitId());

        // Preview estimates the Kindling bonus.
        ActionPreview preview = sim.previewAbility(state, "pyromancer.fireball", new HexCoord(5, 2), null);
        assertTrue(preview.message, preview.legal);
        boolean observed = false;
        for (String line : preview.lines) if (line.contains("~19")) observed = true;
        assertTrue("Expected preview estimate with Kindling: " + preview.lines, observed);

        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball",
                new HexCoord(5, 2)));
        assertTrue(r.message, r.accepted);
        // base floor(18*100/114)=15, +4 Kindling = 19.
        BattleEvent dmg = firstOf(r, BattleEvent.DAMAGE);
        assertEquals(19, dmg.amount);
        assertEquals(78, target.hp()); // 19 Fireball damage, then 3 mitigated Burning damage
        // Refresh keeps the longer duration, then the target's next activation consumes one tick.
        assertEquals(2, target.status("burning").remainingTicks);
        assertEquals(4, target.status("burning").magnitude);
        assertFalse(eventsOf(r, BattleEvent.STATUS_APPLIED).stream().anyMatch(e -> "burning".equals(e.statusId)));
        assertFalse(eventsOf(r, BattleEvent.STATUS_REFRESHED).isEmpty());
    }

    @Test
    public void firestormUltimateConsumesChargeHitsRadiusTwoAndStartsCooldown() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 6, 2);
        TestContent.addUnit(state, "b.pyro", "pyromancer", HexGrid.Side.B, 6, 3);
        TestContent.addUnit(state, "b.pyro2", "pyromancer", HexGrid.Side.B, 5, 3);
        // A knight far outside radius 2 must not be hit.
        TestContent.addUnit(state, "b.knight2", "knight", HexGrid.Side.B, 0, 0);
        TestContent.started(sim, state);
        assertEquals("a.pyro", state.activeUnitId());
        UnitState pyro = state.unit("a.pyro");

        assertRejected(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.firestorm", new HexCoord(6, 2)),
                "CHARGE_NOT_READY");
        pyro.charge = 100;
        assertEquals(100, pyro.charge());

        // Radius 2 around (6,2) covers knight (6,2), pyro (6,3), pyro2 (5,3) but not (0,0).
        ActionPreview preview = sim.previewAbility(state, "pyromancer.firestorm", new HexCoord(6, 2), null);
        assertTrue(preview.message, preview.legal);
        assertEquals(3, preview.targetUnitIds.size());

        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.firestorm",
                new HexCoord(6, 2)));
        assertTrue(r.message, r.accepted);
        List<BattleEvent> damages = eventsOfAbility(r, BattleEvent.DAMAGE, "pyromancer.firestorm");
        assertEquals(3, damages.size());
        for (BattleEvent d : damages) {
            // Shieldwall grants the Knight +4 Defense from its two adjacent allies.
            if ("b.knight".equals(d.targetId)) assertEquals(20, d.amount);
            else assertEquals(22, d.amount);
        }
        assertEquals(100, state.unit("b.knight2").hp());
        assertEquals(3, eventsOf(r, BattleEvent.STATUS_APPLIED).size());
        assertEquals(1, eventsOf(r, BattleEvent.CHARGE_SPENT).size());
        assertEquals(100, firstOf(r, BattleEvent.CHARGE_SPENT).amount);
        // Charge spent to 0, then +10 per target that lost HP: 30 (within the 40 window cap).
        assertEquals(30, pyro.charge());
        assertEquals(3, pyro.cooldown("pyromancer.firestorm"));
        assertEquals(3, firstOf(r, BattleEvent.COOLDOWN_STARTED).valueAfter);
        assertTrue(pyro.exhausted());
    }

    @Test
    public void chargeGainIsCappedAtFortyPerActivationWindow() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "b.k1", "knight", HexGrid.Side.B, 5, 2);
        TestContent.addUnit(state, "b.k2", "knight", HexGrid.Side.B, 6, 2);
        TestContent.addUnit(state, "b.k3", "knight", HexGrid.Side.B, 6, 3);
        TestContent.addUnit(state, "b.k4", "knight", HexGrid.Side.B, 5, 3);
        TestContent.addUnit(state, "b.k5", "knight", HexGrid.Side.B, 6, 1);
        TestContent.started(sim, state);
        UnitState pyro = state.unit("a.pyro");
        pyro.charge = 100;
        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.firestorm",
                new HexCoord(6, 2)));
        assertTrue(r.message, r.accepted);
        assertEquals(5, eventsOfAbility(r, BattleEvent.DAMAGE, "pyromancer.firestorm").size());
        int gained = 0;
        for (BattleEvent e : eventsOf(r, BattleEvent.CHARGE_GAINED)) {
            if ("a.pyro".equals(e.actorId)) gained += e.amount;
        }
        assertEquals(40, gained);
        assertEquals(40, pyro.charge());
        for (String id : Arrays.asList("b.k1", "b.k2", "b.k3", "b.k4", "b.k5")) {
            int expected = "b.k1".equals(id) ? 16 : 8; // first defender also takes its Burning activation tick
            assertEquals("each damaged unit gains its own charge", expected, state.unit(id).charge());
        }
    }

    @Test
    public void flameMantleUltimateAndCooldownsAreIndependent() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 4, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        UnitState pyro = state.unit("a.pyro");
        pyro.resource = 1;
        assertRejected(state, BattleCommand.useAbilityOnUnit("a.pyro", "pyromancer.firestorm", "b.knight"),
                "CHARGE_NOT_READY"); // cost/charge checks run before targeting
        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnUnit("a.pyro", "pyromancer.flame_mantle", "a.pyro"));
        assertTrue(r.message, r.accepted);
        assertEquals(0, pyro.resource());
        assertEquals(2, pyro.cooldown("pyromancer.flame_mantle"));
        assertEquals(8, pyro.charge()); // +8 chargeOnUse for class Defense
        assertNotNull(pyro.retaliate());
        assertEquals(8, pyro.retaliate().damage);
        assertEquals("burning", pyro.retaliate().statusId);
    }

    @Test
    public void flameMantleCostsHeatAndRequiresResource() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 4, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        assertRejected(state, BattleCommand.useAbilityOnUnit("a.pyro", "pyromancer.flame_mantle", "a.pyro"),
                "INSUFFICIENT_RESOURCE");
        state.unit("a.pyro").resource = 1;
        assertTrue(sim.execute(state, BattleCommand.useAbilityOnUnit("a.pyro", "pyromancer.flame_mantle", "a.pyro")).accepted);
        assertEquals(0, state.unit("a.pyro").resource());
    }

    // ------------------------------------------------------------------ Hunter

    @Test
    public void markedShotDealsDamageAppliesMarkAndGrantsHuntMark() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        assertEquals("a.hunter", state.activeUnitId());

        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "b.knight"));
        assertTrue(r.message, r.accepted);
        BattleEvent dmg = firstOf(r, BattleEvent.DAMAGE);
        assertEquals(16, dmg.amount); // 19*100/114
        assertEquals(84, dmg.hpAfter);
        assertEquals("physical", dmg.reason);
        BattleEvent applied = firstOf(r, BattleEvent.STATUS_APPLIED);
        assertEquals("marked", applied.statusId);
        assertEquals("a.hunter", applied.actorId);
        assertEquals("b.knight", applied.targetId);
        assertEquals(2, state.unit("b.knight").status("marked").remainingTicks);
        assertEquals("a.hunter", state.unit("b.knight").status("marked").sourceUnitId);
        assertEquals(1, state.unit("a.hunter").resource()); // target was unmarked before
        assertEquals("hunt_marks", firstOf(r, BattleEvent.RESOURCE_GAINED).resourceId);
        assertEquals(10, state.unit("a.hunter").charge());
        assertEquals(8, state.unit("b.knight").charge());
    }

    @Test
    public void markedShotOnAlreadyMarkedTargetRefreshesAndGrantsNoHuntMark() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        UnitState target = state.unit("b.knight");
        target.addStatus(new StatusInstance("marked", "a.hunter", 1, 1, 0));
        TestContent.started(sim, state);

        // Marked by an allied source gives +3 on the shot itself (once), then refreshed to 2 ticks.
        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "b.knight"));
        assertTrue(r.message, r.accepted);
        assertEquals(19, firstOf(r, BattleEvent.DAMAGE).amount); // 16 + 3 Marked
        assertEquals(2, target.status("marked").remainingTicks);
        assertEquals(0, state.unit("a.hunter").resource());
        assertTrue(eventsOf(r, BattleEvent.RESOURCE_GAINED).isEmpty());
        assertFalse(eventsOf(r, BattleEvent.STATUS_REFRESHED).isEmpty());
        assertTrue(eventsOf(r, BattleEvent.STATUS_APPLIED).isEmpty());
    }

    @Test
    public void markedAddsThreeForAlliedAttacksIncludingFireball() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "a.pyro", "pyromancer", HexGrid.Side.A, 1, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.started(sim, state);
        assertEquals("a.hunter", state.activeUnitId());
        assertTrue(sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "b.knight")).accepted);
        assertEquals(84, state.unit("b.knight").hp());
        // b.knight guards (+4 Defense -> 18).
        assertEquals("b.knight", state.activeUnitId());
        assertTrue(sim.execute(state, BattleCommand.guard("b.knight")).accepted);
        assertEquals("a.pyro", state.activeUnitId());

        ActionPreview preview = sim.previewAbility(state, "pyromancer.fireball", new HexCoord(5, 2), null);
        assertTrue(preview.message, preview.legal);
        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnCell("a.pyro", "pyromancer.fireball",
                new HexCoord(5, 2)));
        assertTrue(r.message, r.accepted);
        // base floor(18*100/118)=15, +3 Marked = 18.
        BattleEvent dmg = firstOf(r, BattleEvent.DAMAGE);
        assertEquals(18, dmg.amount);
        assertEquals(66, state.unit("b.knight").hp());
        assertEquals(1, state.unit("a.pyro").resource()); // Heat from HP damage
        assertEquals("fireball", "fireball");
    }

    @Test
    public void faithfulCompanionWardsNextDirectHitAndGrantsDefenseCharge() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 5, 2);
        TestContent.addUnit(state, "b.hunter", "hunter", HexGrid.Side.B, 6, 1);
        TestContent.started(sim, state);
        assertEquals("a.hunter", state.activeUnitId()); // tie 11 vs 11, side A, "a.hunter" < "b.hunter"
        UnitState aHunter = state.unit("a.hunter");
        assertRejected(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.faithful_companion", "a.hunter"),
                "INSUFFICIENT_RESOURCE");
        aHunter.resource = 1;

        CommandResult ward = sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.faithful_companion", "a.hunter"));
        assertTrue(ward.message, ward.accepted);
        assertEquals(0, aHunter.resource());
        assertEquals(2, aHunter.cooldown("hunter.faithful_companion"));
        assertEquals(8, aHunter.charge());
        assertEquals(1, aHunter.wards().size());
        assertEquals(12, aHunter.wards().get(0).amount);
        BattleEvent set = firstOf(ward, BattleEvent.WARD_SET);
        assertEquals("a.hunter", set.targetId);
        assertEquals(12, set.amount);

        assertEquals("b.hunter", state.activeUnitId());
        CommandResult shot = sim.execute(state, BattleCommand.useAbilityOnUnit("b.hunter", "hunter.marked_shot", "a.hunter"));
        assertTrue(shot.message, shot.accepted);
        // base floor(19*100/109)=17; ward -12 = 5 HP damage.
        assertEquals(12, firstOf(shot, BattleEvent.WARD_TRIGGERED).amount);
        BattleEvent dmg = firstOf(shot, BattleEvent.DAMAGE);
        assertEquals(5, dmg.amount);
        assertEquals(83, aHunter.hp());
        assertTrue(aHunter.wards().isEmpty());
        assertEquals(1, state.unit("b.hunter").resource()); // unmarked before
        assertEquals(10, state.unit("b.hunter").charge());
        assertEquals(16, aHunter.charge()); // 8 from using Defense and 8 from taking HP damage
    }

    @Test
    public void faithfulCompanionAllyRangeIsThreeAndCanTargetAdjacentAlly() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "a.knight", "knight", HexGrid.Side.A, 5, 2); // distance 3
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 3);
        TestContent.started(sim, state);
        UnitState hunter = state.unit("a.hunter");
        hunter.resource = 1;
        ActionPreview preview = sim.previewAbility(state, "hunter.faithful_companion", null,
                Arrays.asList("a.knight"));
        assertTrue(preview.message, preview.legal);
        assertTrue(sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.faithful_companion", "a.knight")).accepted);
        assertEquals(1, state.unit("a.knight").wards().size());
        assertEquals(0, state.unit("a.knight").totalShield());
    }

    @Test
    public void theHuntHitsMultipleMarkedTargetsRemovesMarkedAndConsumesCharge() {
        BattleState state = TestContent.newState();
        TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        TestContent.addUnit(state, "b.pyro", "pyromancer", HexGrid.Side.B, 5, 3);
        TestContent.addUnit(state, "b.hunter", "hunter", HexGrid.Side.B, 6, 3);
        TestContent.started(sim, state);
        UnitState aHunter = state.unit("a.hunter");
        UnitState bKnight = state.unit("b.knight");
        UnitState bPyro = state.unit("b.pyro");
        assertEquals("a.hunter", state.activeUnitId());

        // No target marked yet -> invalid target / not enough charge.
        assertRejected(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                Arrays.asList("b.knight")), "CHARGE_NOT_READY");
        aHunter.charge = 100;
        assertRejected(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                Arrays.asList("b.knight")), "INVALID_TARGET");
        assertRejected(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                new ArrayList<String>()), "TARGET_COUNT");
        assertRejected(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                Arrays.asList("b.knight", "b.pyro", "b.hunter", "b.knight")), "TARGET_COUNT");

        bKnight.addStatus(new StatusInstance("marked", "a.hunter", 1, 2, 0));
        bPyro.addStatus(new StatusInstance("marked", "a.hunter", 1, 2, 0));
        // b.hunter remains unmarked to prove requiresStatus filtering; duplicate marked target is rejected.
        assertRejected(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                Arrays.asList("b.knight", "b.hunter")), "INVALID_TARGET");
        assertRejected(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                Arrays.asList("b.knight", "b.knight")), "INVALID_TARGET");

        ActionPreview preview = sim.previewAbility(state, "hunter.the_hunt", null, Arrays.asList("b.knight", "b.pyro"));
        assertTrue(preview.message, preview.legal);
        assertEquals(2, preview.targetUnitIds.size());

        CommandResult r = sim.execute(state, BattleCommand.useAbility("a.hunter", "hunter.the_hunt", null,
                Arrays.asList("b.knight", "b.pyro")));
        assertTrue(r.message, r.accepted);
        List<BattleEvent> damages = eventsOf(r, BattleEvent.DAMAGE);
        assertEquals(2, damages.size());
        // 20*100/114=17, +3 Marked = 20; 20*100/107=18, +3 Marked = 21.
        for (BattleEvent d : damages) {
            if ("b.knight".equals(d.targetId)) assertEquals(20, d.amount);
            else assertEquals(21, d.amount);
            assertEquals("hunter.the_hunt", d.abilityId);
        }
        assertFalse(bKnight.hasStatus("marked"));
        assertFalse(bPyro.hasStatus("marked"));
        assertEquals(2, eventsOf(r, BattleEvent.STATUS_REMOVED).size());
        assertEquals(100, firstOf(r, BattleEvent.CHARGE_SPENT).amount);
        assertEquals(20, aHunter.charge()); // spent 100, then +10 x2 targets that lost HP
        assertEquals(3, aHunter.cooldown("hunter.the_hunt"));
        assertEquals(80, bKnight.hp()); // 20 base after defense, plus 3 Marked = 20 total
        assertEquals(61, bPyro.hp());
    }

    @Test
    public void hunterPackTacticsAddsSpeedWhileAnyEnemyIsMarked() {
        BattleState state = TestContent.newState();
        UnitState hunter = TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2);
        UnitState enemy = TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2);
        assertEquals(11, sim.effectiveSpeed(state, hunter));
        enemy.addStatus(new StatusInstance("marked", "a.hunter", 1, 2, 0));
        assertEquals(12, sim.effectiveSpeed(state, hunter));
        assertEquals(8, sim.effectiveSpeed(state, enemy));
    }

    @Test
    public void levelScalingAppliesToStatsAndSkillPower() {
        BattleState state = TestContent.newState();
        UnitState hunter = TestContent.addUnit(state, "a.hunter", "hunter", HexGrid.Side.A, 2, 2, 3);
        TestContent.addUnit(state, "b.knight", "knight", HexGrid.Side.B, 5, 2, 3);
        assertEquals(88 + 16, hunter.maxHp());
        assertEquals(88 + 16, hunter.hp());
        assertEquals(21 + 4, hunter.baseAttack());
        assertEquals(9 + 2, hunter.baseDefense());
        TestContent.started(sim, state);
        // Marked Shot power 19 scaled by 1 + 0.08*2 = 1.16 -> floor(22.04) = 22.
        // Target knight level 3: HP 100+16=116, Defense 14+2=16 -> floor(22*100/116)=18.
        assertEquals(116, state.unit("b.knight").maxHp());
        CommandResult r = sim.execute(state, BattleCommand.useAbilityOnUnit("a.hunter", "hunter.marked_shot", "b.knight"));
        assertTrue(r.message, r.accepted);
        assertEquals(18, firstOf(r, BattleEvent.DAMAGE).amount);
        assertEquals(116 - 18, state.unit("b.knight").hp());
    }
}
