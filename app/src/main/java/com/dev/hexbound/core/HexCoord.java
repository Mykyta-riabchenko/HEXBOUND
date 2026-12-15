package com.dev.hexbound.core;

/**
 * Immutable axial hex coordinate. This is the single logical position type used
 * by simulation, AI and previews. Rendering must never feed pixel positions back
 * into game logic.
 */
public final class HexCoord implements Comparable<HexCoord> {
    public final int q;
    public final int r;

    public HexCoord(int q, int r) {
        this.q = q;
        this.r = r;
    }

    public static HexCoord of(int q, int r) {
        return new HexCoord(q, r);
    }

    public int s() {
        return -q - r;
    }

    public HexCoord step(int directionId) {
        int[] d = HexGrid.DIRECTIONS[directionId];
        return new HexCoord(q + d[0], r + d[1]);
    }

    @Override
    public int compareTo(HexCoord other) {
        int byQ = Integer.compare(q, other.q);
        return byQ != 0 ? byQ : Integer.compare(r, other.r);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HexCoord)) return false;
        HexCoord other = (HexCoord) o;
        return q == other.q && r == other.r;
    }

    @Override
    public int hashCode() {
        return 31 * q + r;
    }

    @Override
    public String toString() {
        return "(" + q + "," + r + ")";
    }
}
