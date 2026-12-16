package com.ithelpdesk.domain;

/**
 * Decides who may move a ticket to another status (SR-06, HD-8).
 *
 * <p>Whether the transition itself is allowed is decided by {@link StatusTransitionRule} (HD-7).
 */
public final class StatusChangePermission {

	public boolean allows(User actor, Ticket ticket, TicketStatus to, TransitionReason reason) {
		throw new UnsupportedOperationException("HD-8: not implemented yet");
	}
}
