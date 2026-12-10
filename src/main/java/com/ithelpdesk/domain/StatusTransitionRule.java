package com.ithelpdesk.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Decides whether a ticket may move from one status to another (SR-05, HD-7). */
public final class StatusTransitionRule {

    /** Rows 1–9 of the decision table, grouped by source status. */
    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED =
            new EnumMap<>(TicketStatus.class);

    static {
        ALLOWED.put(TicketStatus.OPEN, EnumSet.of(TicketStatus.ASSIGNED));
        ALLOWED.put(TicketStatus.ASSIGNED,
                EnumSet.of(TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS));
        ALLOWED.put(TicketStatus.IN_PROGRESS,
                EnumSet.of(TicketStatus.ASSIGNED, TicketStatus.RESOLVED));
        ALLOWED.put(TicketStatus.RESOLVED,
                EnumSet.of(TicketStatus.CLOSED, TicketStatus.REOPENED));
        ALLOWED.put(TicketStatus.CLOSED, EnumSet.of(TicketStatus.REOPENED));
        ALLOWED.put(TicketStatus.REOPENED, EnumSet.of(TicketStatus.ASSIGNED));
    }

    public boolean allows(TicketStatus from, TicketStatus to, TransitionReason reason) {
        if (to == TicketStatus.OPEN
                && (from == TicketStatus.ASSIGNED || from == TicketStatus.IN_PROGRESS)
                && reason == TransitionReason.CATEGORY_CHANGE) {
            return true;
        }

        Set<TicketStatus> targets = ALLOWED.get(from);
        return targets != null && targets.contains(to);
    }
}