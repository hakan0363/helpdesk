package com.ithelpdesk.domain;

/** Thrown when a comment is added to a CLOSED ticket (SR-14, HD-33). */
public class TicketClosedException extends IllegalStateException {

	public TicketClosedException() {
		super("A closed ticket accepts no comments.");
	}
}
