package com.ithelpdesk.domain;

/** HD-6 skeleton: decides whether a technician may take a ticket (SR-10). */
public final class AssignmentPolicy {

	public AssignmentPolicy(int maxActiveTickets) {
	}

	public AssignmentDecision decide(Ticket ticket, Technician candidate, int candidateActiveTickets) {
		throw new UnsupportedOperationException("HD-6: not implemented yet");
	}
}
