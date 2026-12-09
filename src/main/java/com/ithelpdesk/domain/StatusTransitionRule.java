package com.ithelpdesk.domain;

/** Decides whether a ticket may move from one status to another (SR-05, HD-7). */
public final class StatusTransitionRule {

	public boolean allows(TicketStatus from, TicketStatus to, TransitionReason reason) {
		return false;
	}
}