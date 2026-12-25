package com.ithelpdesk.domain;

/** Decides who may add and read the comments of a ticket (SR-14, HD-33). */
public final class CommentPermission {

	public boolean allows(User actor, Ticket ticket) {
		return actor.role() == Role.IT_MANAGER || isAssignedTechnician(actor, ticket) || isRequester(actor, ticket);
	}

	private static boolean isAssignedTechnician(User actor, Ticket ticket) {
		return actor.role() == Role.TECHNICIAN && actor.id().equals(ticket.assigneeId());
	}

	/** The user ID decides, not the role: a technician may be the requester of a ticket (CR-02). */
	private static boolean isRequester(User actor, Ticket ticket) {
		return actor.id().equals(ticket.requesterId());
	}
}
