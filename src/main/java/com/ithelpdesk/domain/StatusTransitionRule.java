package com.ithelpdesk.domain;

/** Decides whether a ticket may move from one status to another (SR-05, HD-7). */
public final class StatusTransitionRule {

	public boolean allows(TicketStatus from, TicketStatus to, TransitionReason reason) {
		if (from == TicketStatus.IN_PROGRESS && to == TicketStatus.RESOLVED) {
			return true;
		}

		if (to == TicketStatus.ASSIGNED
				&& (from == TicketStatus.ASSIGNED || from == TicketStatus.IN_PROGRESS)) {
			return true;
		}

		if (to == TicketStatus.OPEN
				&& (from == TicketStatus.ASSIGNED || from == TicketStatus.IN_PROGRESS)
				&& reason == TransitionReason.CATEGORY_CHANGE) {
			return true;
		}

		return false;
	}
}