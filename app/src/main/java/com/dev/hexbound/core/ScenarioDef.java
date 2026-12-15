package com.dev.hexbound.core;

import java.util.Collections;
import java.util.List;

/** Encounter/scenario data: arena, units and deployment. */
public final class ScenarioDef {
    public static final class UnitSpec {
        public final String id;
        public final String name;
        public final String classId;
        public final int q;
        public final int r;
        public final int level;
        public final HexGrid.Side side;

        public UnitSpec(String id, String name, String classId, int q, int r, int level, HexGrid.Side side) {
            this.id = id;
            this.name = name;
            this.classId = classId;
            this.q = q;
            this.r = r;
            this.level = level;
            this.side = side;
        }

        public HexCoord cell() {
            return new HexCoord(q, r);
        }
    }

    public final String id;
    public final String name;
    public final String description;
    public final String arenaId;
    public final String rulesetNote;
    public final List<UnitSpec> units;

    public ScenarioDef(String id, String name, String description, String arenaId,
                       String rulesetNote, List<UnitSpec> units) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.arenaId = arenaId;
        this.rulesetNote = rulesetNote;
        this.units = Collections.unmodifiableList(units);
    }
}
