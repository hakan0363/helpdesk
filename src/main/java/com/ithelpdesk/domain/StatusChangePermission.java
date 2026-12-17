package com.ithelpdesk.domain;

/**
 * Decides who may move a ticket to another status (SR-06, HD-8).
 *
 * <p>Only the target status matters here; the rows of the "Who may do it" column in
 * docs/architecture/status-transition-decision-table.md are grouped by it. Whether the
 * transition itself is allowed is decided by {@link StatusTransitionRule} (HD-7).
 */
public final class StatusChangePermission {

	public boolean allows(User actor, Ticket ticket, TicketStatus to, TransitionReason reason) {
		return switch (to) {
			// Rows 1, 2, 4, 9: assign and reassign.
			case ASSIGNED -> isItManager(actor);
			// Rows 3, 5: start work and resolve.
			case IN_PROGRESS, RESOLVED -> isAssignedTechnician(actor, ticket);
			// Rows 6, 7, 8: close and reopen.
			case CLOSED, REOPENED -> isOriginalRequester(actor, ticket);
			// Rows 10, 11: back to OPEN only through a category change (SR-15).
			case OPEN -> isItManager(actor) && reason == TransitionReason.CATEGORY_CHANGE;
		};
	}

	private static boolean isItManager(User actor) {
		return actor.role() == Role.IT_MANAGER;
	}

	private static boolean isAssignedTechnician(User actor, Ticket ticket) {
		return actor.role() == Role.TECHNICIAN && actor.id().equals(ticket.assigneeId());
	}

	private static boolean isOriginalRequester(User actor, Ticket ticket) {
		return actor.role() == Role.REQUESTER && actor.id().equals(ticket.requesterId());
	}
}
