package com.ithelpdesk.domain;

/** Thrown when a reopen breaks SR-13; the ticket is not changed (HD-10). */
public class ReopenRejectedException extends IllegalStateException {
	private final ReopenRejection reason;

	public ReopenRejectedException(ReopenRejection reason) {
		super("Reopen rejected: " + reason);
		this.reason = reason;
	}

	public ReopenRejection reason() {
		return reason;
	}
}
