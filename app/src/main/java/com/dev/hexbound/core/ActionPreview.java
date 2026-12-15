package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pure query result used by UI previews; never mutates BattleState. */
public final class ActionPreview {
    public final boolean legal;
    public final String reasonCode;
    public final String message;
    public final HexCoord centerCell;
    public final List<HexCoord> affectedCells;
    public final List<String> targetUnitIds;
    public final List<String> lines;

    public ActionPreview(boolean legal, String reasonCode, String message, HexCoord centerCell,
                         List<HexCoord> affectedCells, List<String> targetUnitIds, List<String> lines) {
        this.legal = legal;
        this.reasonCode = reasonCode == null ? "OK" : reasonCode;
        this.message = message == null ? "" : message;
        this.centerCell = centerCell;
        this.affectedCells = Collections.unmodifiableList(new ArrayList<>(affectedCells));
        this.targetUnitIds = Collections.unmodifiableList(new ArrayList<>(targetUnitIds));
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
    }

    public static ActionPreview rejected(String code, String message) {
        return new ActionPreview(false, code, message, null, Collections.<HexCoord>emptyList(),
                Collections.<String>emptyList(), Collections.<String>emptyList());
    }
}
