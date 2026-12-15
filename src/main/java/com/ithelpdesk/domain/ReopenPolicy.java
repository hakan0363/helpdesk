package com.ithelpdesk.domain;

import java.time.Clock;

/** HD-10 skeleton: decides whether a RESOLVED or CLOSED ticket may be reopened (SR-13). */
public final class ReopenPolicy {

	public ReopenResult reopen(Ticket ticket, ReopenHistory history, Clock clock) {
		throw new UnsupportedOperationException("HD-10: not implemented yet");
	}
}
