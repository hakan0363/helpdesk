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
		if (candidate.id().equals(ticket.requesterId())) {
			return AssignmentDecision.reject(AssignmentRejection.OWN_TICKET);
		}
		if (candidate.id().equals(ticket.assigneeId())) {
			return AssignmentDecision.reject(AssignmentRejection.SAME_TECHNICIAN);
		}
		if (!candidate.isQualifiedFor(ticket.category())) {
			return AssignmentDecision.reject(AssignmentRejection.NOT_QUALIFIED);
		}
		if (candidateActiveTickets >= maxActiveTickets) {
			return AssignmentDecision.reject(AssignmentRejection.CAPACITY_REACHED);
		}
		return AssignmentDecision.accept();
	}
}
