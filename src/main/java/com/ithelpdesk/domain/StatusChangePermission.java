package com.ithelpdesk.domain;

/**
 * Decides who may move a ticket to another status (SR-06, HD-8).
 *
 * <p>Whether the transition itself is allowed is decided by {@link StatusTransitionRule} (HD-7).
 */
public final class StatusChangePermission {

	public boolean allows(User actor, Ticket ticket, TicketStatus to, TransitionReason reason) {
		switch (to) {
			case ASSIGNED:
				return actor.role() == Role.IT_MANAGER;
			case IN_PROGRESS:
			case RESOLVED:
				return actor.role() == Role.TECHNICIAN && actor.id().equals(ticket.assigneeId());
			case CLOSED:
			case REOPENED:
				return actor.role() == Role.REQUESTER && actor.id().equals(ticket.requesterId());
			case OPEN:
				return actor.role() == Role.IT_MANAGER && reason == TransitionReason.CATEGORY_CHANGE;
			default:
				return false;
		}
	}
}
