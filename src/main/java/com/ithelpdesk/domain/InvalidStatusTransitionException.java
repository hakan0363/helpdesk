package com.ithelpdesk.domain;

/** Thrown when a status change is not in the decision table (SR-05, HD-7). */
public class InvalidStatusTransitionException extends IllegalStateException {

	public InvalidStatusTransitionException(TicketStatus from, TicketStatus to) {
		super("Transition " + from + " -> " + to + " is not allowed.");
	}
}