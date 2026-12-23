package com.ithelpdesk.service;

import com.ithelpdesk.domain.AssignmentRejection;

/** Thrown when an assignment breaks SR-10; the ticket and its history are not changed (HD-62). */
public class AssignmentRejectedException extends IllegalStateException {
	private final AssignmentRejection reason;

	public AssignmentRejectedException(AssignmentRejection reason) {
		super("Assignment rejected: " + reason);
		this.reason = reason;
	}

	public AssignmentRejection reason() {
		return reason;
	}
}
