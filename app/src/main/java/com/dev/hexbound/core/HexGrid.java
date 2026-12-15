package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Shared axial geometry per HEX_GRID_SPEC.md. Every movement, range, AoE, line,
 * LOS and ritual query in the project must go through this class.
 */
public final class HexGrid {
    public static final int Q_COUNT = 10;
    public static final int R_COUNT = 5;
    public static final int CELL_COUNT = Q_COUNT * R_COUNT;

    /** Stable direction IDs 0..5. */
    public static final int[][] DIRECTIONS = {
            {1, 0}, {1, -1}, {0, -1}, {-1, 0}, {-1, 1}, {0, 1}
    };

    public enum Side {
        A, B;

        public Side other() {
            return this == A ? B : A;
        }
    }

    public enum DepthZone {
        FRONTLINE, MIDLINE_A, MIDLINE_B, SUPPORT_A, SUPPORT_B
    }

    private static final List<HexCoord> ALL_CELLS;

    static {
        List<HexCoord> cells = new ArrayList<>(CELL_COUNT);
        for (int q = 0; q < Q_COUNT; q++) {
            for (int r = 0; r < R_COUNT; r++) {
                cells.add(new HexCoord(q, r));
            }
        }
        ALL_CELLS = Collections.unmodifiableList(cells);
    }

    private HexGrid() {
    }

    public static List<HexCoord> allCells() {
        return ALL_CELLS;
    }

    public static boolean inBounds(HexCoord c) {
        return c != null && c.q >= 0 && c.q < Q_COUNT && c.r >= 0 && c.r < R_COUNT;
    }

    public static boolean inBounds(int q, int r) {
        return q >= 0 && q < Q_COUNT && r >= 0 && r < R_COUNT;
    }

    public static int cellIndex(HexCoord c) {
        return c.q * R_COUNT + c.r;
    }

    /** Neighbor at direction 0..5. May be out of bounds. */
    public static HexCoord neighbor(HexCoord c, int directionId) {
        if (directionId < 0 || directionId > 5) {
            throw new IllegalArgumentException("directionId must be 0..5");
        }
        return c.step(directionId);
    }

    /** On-board neighbors in stable direction order 0..5. */
    public static List<HexCoord> neighbors(HexCoord c) {
        List<HexCoord> result = new ArrayList<>(6);
        for (int d = 0; d < 6; d++) {
            HexCoord n = c.step(d);
            if (inBounds(n)) result.add(n);
        }
        return result;
    }

    public static int distance(HexCoord a, HexCoord b) {
        int dq = a.q - b.q;
        int dr = a.r - b.r;
        return Math.max(Math.abs(dq), Math.max(Math.abs(dr), Math.abs(dq + dr)));
    }

    public static boolean adjacent(HexCoord a, HexCoord b) {
        return distance(a, b) == 1;
    }

    public static Side sideOf(HexCoord c) {
        return c.q <= 4 ? Side.A : Side.B;
    }

    public static DepthZone zoneOf(HexCoord c) {
        if (!inBounds(c)) throw new IllegalArgumentException("off-board cell " + c);
        return zoneOfColumn(c.q);
    }

    public static DepthZone zoneOfColumn(int q) {
        switch (q) {
            case 0:
            case 9:
                return DepthZone.SUPPORT_B;
            case 1:
            case 8:
                return DepthZone.SUPPORT_A;
            case 2:
            case 7:
                return DepthZone.MIDLINE_B;
            case 3:
            case 6:
                return DepthZone.MIDLINE_A;
            case 4:
            case 5:
                return DepthZone.FRONTLINE;
            default:
                throw new IllegalArgumentException("q out of bounds: " + q);
        }
    }

    /** 180-degree symmetry across the center seam: (q,r) -> (9-q, 4-r). */
    public static HexCoord reflect(HexCoord c) {
        return new HexCoord(Q_COUNT - 1 - c.q, R_COUNT - 1 - c.r);
    }

    // ---------------------------------------------------------------------
    // Shapes
    // ---------------------------------------------------------------------

    /** All on-board cells with axial distance <= radius, in stable board order. */
    public static List<HexCoord> radius(HexCoord center, int radius) {
        List<HexCoord> result = new ArrayList<>();
        if (radius < 0 || !inBounds(center)) return result;
        for (HexCoord c : ALL_CELLS) {
            if (distance(center, c) <= radius) result.add(c);
        }
        return result;
    }

    public static List<HexCoord> ring(HexCoord center, int radius) {
        List<HexCoord> result = new ArrayList<>();
        if (radius < 0 || !inBounds(center)) return result;
        for (HexCoord c : ALL_CELLS) {
            if (distance(center, c) == radius) result.add(c);
        }
        return result;
    }

    /**
     * Straight axial ray. Stops before the first out-of-bounds cell or opaque cell.
     * The origin cell is not included. Cells beyond an opaque cell are not returned.
     */
    public static List<HexCoord> line(HexCoord origin, int directionId, int length,
                                      Predicate<HexCoord> opaque) {
        List<HexCoord> result = new ArrayList<>();
        HexCoord cursor = origin;
        for (int i = 0; i < length; i++) {
            cursor = cursor.step(directionId);
            if (!inBounds(cursor)) break;
            if (opaque != null && opaque.test(cursor)) break;
            result.add(cursor);
        }
        return result;
    }

    public static List<HexCoord> customOffsets(HexCoord anchor, List<HexCoord> offsets) {
        List<HexCoord> result = new ArrayList<>();
        if (offsets == null) return result;
        for (HexCoord offset : offsets) {
            HexCoord c = new HexCoord(anchor.q + offset.q, anchor.r + offset.r);
            if (inBounds(c) && !result.contains(c)) result.add(c);
        }
        return result;
    }

    /**
     * Cells whose centers are within {@code radius} of a (possibly fractional)
     * cube coordinate. Used for the centroid of a unit triangle. Distance is the
     * continuous cube metric max(|dq|, |dr|, |ds|).
     */
    public static List<HexCoord> cellsNearCube(double cq, double cr, double cs, double radius) {
        List<HexCoord> result = new ArrayList<>();
        for (HexCoord c : ALL_CELLS) {
            double dq = Math.abs(c.q - cq);
            double dr = Math.abs(c.r - cr);
            double ds = Math.abs(c.s() - cs);
            if (Math.max(dq, Math.max(dr, ds)) <= radius + 1e-9) result.add(c);
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // Line of sight
    // ---------------------------------------------------------------------

    /**
     * Intermediate cells on the line from a to b (source and target excluded),
     * sampled with deterministic cube interpolation and tie-broken cube rounding.
     */
    public static List<HexCoord> losCells(HexCoord a, HexCoord b) {
        int n = distance(a, b);
        if (n <= 1) return Collections.emptyList();
        List<HexCoord> samples = new ArrayList<>();
        double aq = a.q, ar = a.r, as = a.s();
        double bq = b.q, br = b.r, bs = b.s();
        HexCoord previous = null;
        for (int i = 1; i < n; i++) {
            double t = (double) i / (double) n;
            double q = aq + (bq - aq) * t;
            double r = ar + (br - ar) * t;
            double s = as + (bs - as) * t;
            HexCoord cell = cubeRound(q, r, s);
            if (cell.equals(a) || cell.equals(b)) continue;
            if (previous == null || !cell.equals(previous)) {
                samples.add(cell);
                previous = cell;
            }
        }
        return samples;
    }

    /** Deterministic cube rounding. Exact error ties resolve correction order q, then r, then s. */
    public static HexCoord cubeRound(double q, double r, double s) {
        int rq = (int) Math.round(q);
        int rr = (int) Math.round(r);
        int rs = (int) Math.round(s);
        double dq = Math.abs(rq - q);
        double dr = Math.abs(rr - r);
        double ds = Math.abs(rs - s);
        // >= intentionally gives priority to q, then r, then s on exact ties.
        if (dq >= dr && dq >= ds) {
            rq = -rr - rs;
        } else if (dr >= ds) {
            rr = -rq - rs;
        } else {
            rs = -rq - rr;
        }
        return new HexCoord(rq, rr);
    }

    public static boolean hasLineOfSight(HexCoord from, HexCoord to, Predicate<HexCoord> blocksLos) {
        if (blocksLos == null) return true;
        for (HexCoord c : losCells(from, to)) {
            if (blocksLos.test(c)) return false;
        }
        return true;
    }

    /**
     * Line from {@code from} toward {@code to} using the cube-rounded hex of the
     * target direction. Used by line-shaped AoE previews.
     */
    public static int directionToward(HexCoord from, HexCoord to) {
        int dq = to.q - from.q;
        int dr = to.r - from.r;
        if (dq == 0 && dr == 0) return -1;
        int best = -1;
        double bestScore = Double.POSITIVE_INFINITY;
        // Pick the direction with the smallest angular/cube error; ties use direction ID.
        double len = Math.sqrt((double) dq * dq + (double) dr * dr + (double) (dq + dr) * (dq + dr));
        for (int d = 0; d < 6; d++) {
            int[] dir = DIRECTIONS[d];
            double dot = dq * dir[0] + dr * dir[1] + (dq + dr) * (dir[0] + dir[1]);
            double dl = Math.sqrt(2.0);
            double cos = dot / (len * dl);
            double score = -cos;
            if (score < bestScore - 1e-12) {
                bestScore = score;
                best = d;
            }
        }
        return best;
    }

    // ---------------------------------------------------------------------
    // Pathfinding
    // ---------------------------------------------------------------------

    public static final class Path {
        public final HexCoord destination;
        public final int cost;
        public final List<Integer> directions;
        public final List<HexCoord> cells; // includes start cell at index 0

        Path(HexCoord destination, int cost, List<Integer> directions, List<HexCoord> cells) {
            this.destination = destination;
            this.cost = cost;
            this.directions = Collections.unmodifiableList(new ArrayList<>(directions));
            this.cells = Collections.unmodifiableList(new ArrayList<>(cells));
        }

        public int stepCount() {
            return directions.size();
        }
    }

    public static final class Reachable {
        public final HexCoord origin;
        public final Map<HexCoord, Path> paths;
        public final Set<HexCoord> passThroughCells;

        Reachable(HexCoord origin, Map<HexCoord, Path> paths, Set<HexCoord> passThroughCells) {
            this.origin = origin;
            this.paths = Collections.unmodifiableMap(paths);
            this.passThroughCells = Collections.unmodifiableSet(passThroughCells);
        }

        /** Cells where a unit may legally end its move (start included). */
        public Set<HexCoord> destinations() {
            return paths.keySet();
        }

        public Path pathTo(HexCoord destination) {
            return paths.get(destination);
        }

        public boolean canReach(HexCoord destination) {
            return paths.containsKey(destination);
        }
    }

    private static final class SearchState {
        final HexCoord cell;
        final int cost;
        final List<Integer> dirs;
        final List<HexCoord> cells;
        final long visitedMask;
        final int lastDir;

        SearchState(HexCoord cell, int cost, List<Integer> dirs, List<HexCoord> cells,
                    long visitedMask, int lastDir) {
            this.cell = cell;
            this.cost = cost;
            this.dirs = dirs;
            this.cells = cells;
            this.visitedMask = visitedMask;
            this.lastDir = lastDir;
        }
    }

    private static int compareDirectionPaths(List<Integer> a, List<Integer> b) {
        int n = Math.min(a.size(), b.size());
        for (int i = 0; i < n; i++) {
            int cmp = Integer.compare(a.get(i), b.get(i));
            if (cmp != 0) return cmp;
        }
        return Integer.compare(a.size(), b.size());
    }

    /**
     * Dijkstra-style reachability search bounded by movement budget.
     *
     * Tie-break: among equal-cost paths, the lexicographically smallest sequence of
     * direction IDs wins. The search orders states by (cost, direction sequence) and
     * expands all states at the best cost for a cell, so variable terrain costs do
     * not invalidate the lexicographic guarantee. The board has only 50 cells.
     *
     * @param terrainCost positive integer entry cost of a cell
     * @param impassable  terrain that can never be entered
     * @param occupied    cells containing a blocking combatant (the mover must be excluded by the caller)
     * @param passThrough whether an ability allows traversing occupied cells (never ending on them)
     */
    public static Reachable findReachable(HexCoord origin, int budget,
                                          ToIntFunction<HexCoord> terrainCost,
                                          Predicate<HexCoord> impassable,
                                          Predicate<HexCoord> occupied,
                                          boolean passThrough) {
        if (!inBounds(origin)) throw new IllegalArgumentException("origin out of bounds");
        if (budget < 0) budget = 0;

        final Map<HexCoord, Integer> bestCost = new HashMap<>();
        final Map<HexCoord, Path> canonical = new LinkedHashMap<>();
        final Set<HexCoord> passThroughCells = new LinkedHashSet<>();

        PriorityQueue<SearchState> queue = new PriorityQueue<>(new Comparator<SearchState>() {
            @Override
            public int compare(SearchState a, SearchState b) {
                int byCost = Integer.compare(a.cost, b.cost);
                if (byCost != 0) return byCost;
                int byPath = compareDirectionPaths(a.dirs, b.dirs);
                if (byPath != 0) return byPath;
                return Integer.compare(a.lastDir, b.lastDir);
            }
        });

        long startMask = 1L << cellIndex(origin);
        queue.add(new SearchState(origin, 0, Collections.<Integer>emptyList(),
                Collections.singletonList(origin), startMask, -1));
        bestCost.put(origin, 0);

        while (!queue.isEmpty()) {
            SearchState current = queue.poll();
            Integer best = bestCost.get(current.cell);
            if (best != null && current.cost > best) continue; // strictly worse; equal-cost states still expand

            if (!canonical.containsKey(current.cell)) {
                canonical.put(current.cell, new Path(current.cell, current.cost, current.dirs, current.cells));
            }

            for (int d = 0; d < 6; d++) {
                HexCoord next = current.cell.step(d);
                if (!inBounds(next)) continue;
                long bit = 1L << cellIndex(next);
                if ((current.visitedMask & bit) != 0L) continue; // simple paths only; costs are positive
                if (impassable != null && impassable.test(next)) continue;
                boolean blockedByUnit = occupied != null && occupied.test(next);
                if (blockedByUnit && !passThrough) continue;
                int step = terrainCost == null ? 1 : terrainCost.applyAsInt(next);
                if (step <= 0) throw new IllegalArgumentException("terrain cost must be positive");
                int newCost = current.cost + step;
                if (newCost > budget) continue;
                Integer known = bestCost.get(next);
                if (known != null && newCost > known) continue;
                if (known == null || newCost < known) bestCost.put(next, newCost);

                List<Integer> newDirs = new ArrayList<>(current.dirs.size() + 1);
                newDirs.addAll(current.dirs);
                newDirs.add(d);
                List<HexCoord> newCells = new ArrayList<>(current.cells.size() + 1);
                newCells.addAll(current.cells);
                newCells.add(next);
                queue.add(new SearchState(next, newCost, newDirs, newCells, current.visitedMask | bit, d));
            }
        }

        // Filter pass-through occupancies from legal destinations.
        Map<HexCoord, Path> destinations = new LinkedHashMap<>();
        for (Map.Entry<HexCoord, Path> e : canonical.entrySet()) {
            if (occupied != null && occupied.test(e.getKey())) {
                passThroughCells.add(e.getKey());
                continue;
            }
            destinations.put(e.getKey(), e.getValue());
        }
        return new Reachable(origin, destinations, passThroughCells);
    }

    /**
     * One-step-at-a-time displacement (knockback/pull). Stops before board edge,
     * blocked terrain or occupied cell. Returns the number of steps actually moved.
     */
    public static int displace(UnitState unit, int directionId, int distance,
                               Predicate<HexCoord> blockedTerrain, Predicate<HexCoord> occupied) {
        int moved = 0;
        for (int i = 0; i < distance; i++) {
            HexCoord next = unit.position().step(directionId);
            if (!inBounds(next)) break;
            if (blockedTerrain != null && blockedTerrain.test(next)) break;
            if (occupied != null && occupied.test(next)) break;
            unit.setPosition(next);
            moved++;
        }
        return moved;
    }
}
