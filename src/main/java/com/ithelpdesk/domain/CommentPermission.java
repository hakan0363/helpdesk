package com.ithelpdesk.domain;

/** HD-33 skeleton: decides who may add and read the comments of a ticket (SR-14). */
public final class CommentPermission {

	public boolean allows(User actor, Ticket ticket) {
		throw new UnsupportedOperationException("HD-33: not implemented yet");
	}
}
