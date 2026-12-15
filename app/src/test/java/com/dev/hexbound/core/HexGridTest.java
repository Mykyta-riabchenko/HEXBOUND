package com.dev.hexbound.core;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class HexGridTest {

    @Test
    public void boardIsTenByFiveAndReflectionIsAxial() {
        assertEquals(50, HexGrid.allCells().size());
        assertEquals(10, HexGrid.Q_COUNT);
        assertEquals(5, HexGrid.R_COUNT);
        for (HexCoord c : HexGrid.allCells()) {
            HexCoord r = HexGrid.reflect(c);
            assertTrue(HexGrid.inBounds(r));
            assertEquals(9 - c.q, r.q);
            assertEquals(4 - c.r, r.r);
            assertEquals(c, HexGrid.reflect(r));
        }
        assertFalse(HexGrid.inBounds(new HexCoord(-1, 0)));
        assertFalse(HexGrid.inBounds(new HexCoord(10, 0)));
        assertFalse(HexGrid.inBounds(new HexCoord(0, 5)));
        assertFalse(HexGrid.inBounds(null));
    }

    @Test
    public void axialDistanceAndNeighbors() {
        assertEquals(1, HexGrid.distance(new HexCoord(4, 2), new HexCoord(5, 2)));
        assertEquals(1, HexGrid.distance(new HexCoord(4, 2), new HexCoord(4, 3)));
        assertEquals(1, HexGrid.distance(new HexCoord(4, 2), new HexCoord(5, 1)));
        assertEquals(2, HexGrid.distance(new HexCoord(4, 2), new HexCoord(6, 2)));
        assertEquals(3, HexGrid.distance(new HexCoord(3, 3), new HexCoord(6, 2)));
        assertEquals(4, HexGrid.distance(new HexCoord(2, 2), new HexCoord(6, 2)));

        List<HexCoord> neighbors = HexGrid.neighbors(new HexCoord(4, 2));
        assertEquals(6, neighbors.size());
        assertEquals(new HexCoord(5, 2), neighbors.get(0));
        assertEquals(new HexCoord(5, 1), HexGrid.neighbor(new HexCoord(4, 2), 1));
        assertEquals(new HexCoord(4, 1), HexGrid.neighbor(new HexCoord(4, 2), 2));
        assertEquals(new HexCoord(3, 2), HexGrid.neighbor(new HexCoord(4, 2), 3));
        assertEquals(new HexCoord(3, 3), HexGrid.neighbor(new HexCoord(4, 2), 4));
        assertEquals(new HexCoord(4, 3), HexGrid.neighbor(new HexCoord(4, 2), 5));
        // Staggered-rectangle corners have 2 on-board neighbours.
        assertEquals(2, HexGrid.neighbors(new HexCoord(0, 0)).size());
        assertEquals(2, HexGrid.neighbors(new HexCoord(9, 4)).size());
        assertEquals(new HexCoord(1, 0), HexGrid.neighbor(new HexCoord(0, 0), 0));
        assertEquals(new HexCoord(0, 1), HexGrid.neighbor(new HexCoord(0, 0), 5));
    }

    @Test
    public void radiusClipsAtBoardEdgesAndUsesBoardOrder() {
        List<HexCoord> corner = HexGrid.radius(new HexCoord(0, 0), 2);
        Set<HexCoord> cornerSet = new HashSet<>(corner);
        assertEquals(6, corner.size());
        assertTrue(cornerSet.contains(new HexCoord(0, 0)));
        assertTrue(cornerSet.contains(new HexCoord(2, 0)));
        assertTrue(cornerSet.contains(new HexCoord(0, 2)));
        assertFalse(cornerSet.contains(new HexCoord(2, 2)));
        // Board order: q-major then r.
        for (int i = 1; i < corner.size(); i++) {
            assertTrue(corner.get(i - 1).compareTo(corner.get(i)) < 0);
        }
        // Center radius 1 is 7 cells; radius 0 is the center only.
        assertEquals(7, HexGrid.radius(new HexCoord(4, 2), 1).size());
        assertEquals(1, HexGrid.radius(new HexCoord(4, 2), 0).size());
        assertEquals(6, HexGrid.ring(new HexCoord(4, 2), 1).size());
    }

    @Test
    public void lineOfSightUsesCubeInterpolationAndSkipsEndpoints() {
        List<HexCoord> mid = HexGrid.losCells(new HexCoord(3, 2), new HexCoord(6, 2));
        assertEquals(2, mid.size());
        assertEquals(new HexCoord(4, 2), mid.get(0));
        assertEquals(new HexCoord(5, 2), mid.get(1));
        assertTrue(HexGrid.losCells(new HexCoord(3, 2), new HexCoord(4, 2)).isEmpty());
        assertTrue(HexGrid.losCells(new HexCoord(4, 2), new HexCoord(4, 2)).isEmpty());
        // LOS is blocked by the first opaque intermediate cell.
        assertFalse(HexGrid.hasLineOfSight(new HexCoord(3, 2), new HexCoord(6, 2),
                c -> c.equals(new HexCoord(4, 2))));
        assertTrue(HexGrid.hasLineOfSight(new HexCoord(3, 2), new HexCoord(6, 2),
                c -> c.equals(new HexCoord(3, 2)))); // endpoints are not intermediate cells
    }

    @Test
    public void cubeRoundingTieBreakIsDeterministic() {
        // Exact tie at (0.5, 0.5, -1.0): correction priority q, then r, then s.
        HexCoord rounded = HexGrid.cubeRound(0.5, 0.5, -1.0);
        assertEquals(0, rounded.q + rounded.r + rounded.s());
        assertEquals(0, rounded.q);
        assertEquals(1, rounded.r);
        assertEquals(new HexCoord(0, 1), rounded);
    }

    @Test
    public void directionTowardUsesSixStableDirections() {
        HexCoord origin = new HexCoord(4, 2);
        assertEquals(0, HexGrid.directionToward(origin, new HexCoord(6, 2)));
        assertEquals(1, HexGrid.directionToward(origin, new HexCoord(6, 0)));
        assertEquals(2, HexGrid.directionToward(origin, new HexCoord(4, 0)));
        assertEquals(3, HexGrid.directionToward(origin, new HexCoord(2, 2)));
        assertEquals(4, HexGrid.directionToward(origin, new HexCoord(2, 4)));
        assertEquals(5, HexGrid.directionToward(origin, new HexCoord(4, 4)));
        assertEquals(-1, HexGrid.directionToward(origin, origin));
        // A non-collinear direction resolves to the nearest direction; exact ties use the lower direction ID.
        assertEquals(0, HexGrid.directionToward(origin, new HexCoord(6, 1)));
    }

    @Test
    public void reachablePrefersFewestStepsThenLexicographicallySmallestDirections() {
        HexCoord origin = new HexCoord(4, 2);
        HexGrid.Reachable reach = HexGrid.findReachable(origin, 3, null, null, null, false);
        assertTrue(reach.canReach(new HexCoord(7, 2)));
        assertEquals(3, reach.pathTo(new HexCoord(7, 2)).cost);
        assertEquals(Arrays.asList(0, 0, 0), reach.pathTo(new HexCoord(7, 2)).directions);
        // (5,3) can be reached in two steps: 0 then 5, or 5 then 0. 0,5 wins lexicographically.
        assertEquals(Arrays.asList(0, 5), reach.pathTo(new HexCoord(5, 3)).directions);
        assertFalse(reach.canReach(new HexCoord(8, 2)));
        assertEquals(HexGrid.Q_COUNT * HexGrid.R_COUNT, 50);
        // Origin is always a destination at cost 0.
        assertTrue(reach.canReach(origin));
        assertEquals(0, reach.pathTo(origin).cost);
    }

    @Test
    public void reachableTreatsOccupiedCellsAsBlockingAndSupportsPassThrough() {
        HexCoord origin = new HexCoord(4, 2);
        HexCoord blocked = new HexCoord(5, 2);
        HexGrid.Reachable noPass = HexGrid.findReachable(origin, 3, null, null, blocked::equals, false);
        assertFalse(noPass.canReach(blocked));
        // (6,2) requires 3 steps around the blocker (not 2 straight through it).
        assertEquals(3, noPass.pathTo(new HexCoord(6, 2)).cost);

        HexGrid.Reachable pass = HexGrid.findReachable(origin, 3, null, null, blocked::equals, true);
        assertFalse(pass.canReach(blocked)); // cannot stop on an occupied cell
        assertTrue(pass.passThroughCells.contains(blocked));
        assertEquals(2, pass.pathTo(new HexCoord(6, 2)).cost);
        assertEquals(Arrays.asList(0, 0), pass.pathTo(new HexCoord(6, 2)).directions);
    }

    @Test
    public void cellsNearCubeImplementsR03CentroidRadius() {
        // Unit triangle (4,2), (4,3), (3,3) has centroid (11/3, 8/3, -19/3).
        double cq = 11.0 / 3.0;
        double cr = 8.0 / 3.0;
        double cs = -(cq + cr);
        List<HexCoord> allowed = HexGrid.cellsNearCube(cq, cr, cs, 2.0);
        assertTrue(allowed.contains(new HexCoord(4, 2)));
        assertTrue(allowed.contains(new HexCoord(4, 3)));
        assertTrue(allowed.contains(new HexCoord(3, 3)));
        assertTrue(allowed.contains(new HexCoord(5, 2)));
        assertTrue(allowed.contains(new HexCoord(2, 3)));
        assertFalse(allowed.contains(new HexCoord(6, 2)));
        assertFalse(allowed.contains(new HexCoord(0, 0)));
        assertFalse(allowed.contains(new HexCoord(9, 4)));
    }

    @Test
    public void displaceStopsBeforeEdgeTerrainAndOccupancy() {
        UnitState mover = new UnitState("u", "U", "knight", HexGrid.Side.A, 1, new HexCoord(8, 2),
                100, 20, 14, 3, 8, "resolve", 3, 0, 100, 0);
        int moved = HexGrid.displace(mover, 0, 2, null, null);
        assertEquals(1, moved);
        assertEquals(new HexCoord(9, 2), mover.position());

        UnitState blockedByUnit = new UnitState("u", "U", "knight", HexGrid.Side.A, 1, new HexCoord(4, 2),
                100, 20, 14, 3, 8, "resolve", 3, 0, 100, 0);
        int moved2 = HexGrid.displace(blockedByUnit, 0, 2, null, c -> c.equals(new HexCoord(5, 2)));
        assertEquals(0, moved2);
        assertEquals(new HexCoord(4, 2), blockedByUnit.position());

        UnitState blockedByTerrain = new UnitState("u", "U", "knight", HexGrid.Side.A, 1, new HexCoord(4, 2),
                100, 20, 14, 3, 8, "resolve", 3, 0, 100, 0);
        int moved3 = HexGrid.displace(blockedByTerrain, 5, 1, c -> c.equals(new HexCoord(4, 3)), null);
        assertEquals(0, moved3);
    }

    @Test
    public void contentLoadsWithExpectedIds() {
        assertNotNull(TestContent.CONTENT);
        assertEquals("greybox-0.1.0", TestContent.CONTENT.contentVersion);
        assertEquals(9, TestContent.CONTENT.abilities.size());
        assertEquals(3, TestContent.CONTENT.classes.size());
        assertEquals(2, TestContent.CONTENT.rituals.size());
        assertEquals(4, TestContent.CONTENT.rules.guardDefenseBonus);
        assertNull(TestContent.CONTENT.abilities.get("unknown"));
    }
}
