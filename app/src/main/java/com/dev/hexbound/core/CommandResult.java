package com.dev.hexbound.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Result of a command submission. Rejections carry no events and change no state. */
public final class CommandResult {
    public static final String OK = "OK";

    public final boolean accepted;
    public final String reasonCode;
    public final String message;
    public final int stateVersion;
    public final List<BattleEvent> events;

    private CommandResult(boolean accepted, String reasonCode, String message, int stateVersion,
                          List<BattleEvent> events) {
        this.accepted = accepted;
        this.reasonCode = reasonCode;
        this.message = message == null ? "" : message;
        this.stateVersion = stateVersion;
        this.events = Collections.unmodifiableList(new ArrayList<>(events));
    }

    public static CommandResult accepted(String message, int stateVersion, List<BattleEvent> events) {
        return new CommandResult(true, OK, message, stateVersion, events);
    }

    public static CommandResult rejected(String reasonCode, String message, int stateVersion) {
        return new CommandResult(false, reasonCode, message, stateVersion, Collections.<BattleEvent>emptyList());
    }
}
