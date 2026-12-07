package com.ithelpdesk.domain;

/**
 * Decides whether a technician may take a ticket (SR-10).
 *
 * <p>The limit comes from configuration, not from this class, so the customer can change it
 * without a code change. The number of active tickets is counted by the caller.
 */
public final class AssignmentPolicy {
	private final int maxActiveTickets;

	public AssignmentPolicy(int maxActiveTickets) {
		this.maxActiveTickets = maxActiveTickets;
	}

	public AssignmentDecision decide(Ticket ticket, Technician candidate, int candidateActiveTickets) {
		if (!candidate.categories().contains(ticket.category())) {
			return new AssignmentDecision(false, AssignmentRejection.NOT_QUALIFIED);
		}
		if (candidateActiveTickets >= maxActiveTickets) {
			return new AssignmentDecision(false, AssignmentRejection.CAPACITY_REACHED);
		}
		return new AssignmentDecision(true, null);
	}
}
