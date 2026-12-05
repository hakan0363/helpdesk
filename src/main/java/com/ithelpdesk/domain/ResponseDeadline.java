package com.ithelpdesk.domain;

import java.time.Clock;
import java.time.Instant;

final class ResponseDeadline {
	static ResponseDeadline start(Instant cycleStartedAt, TicketPriority priority) {
		return new ResponseDeadline();
	}

	boolean isOverdue(Clock clock) {
		return false;
	}

	Instant deadlineAt() {
		return Instant.EPOCH;
	}

	ResponseDeadline recordFirstResponse() {
		return this;
	}

	ResponseDeadline changePriority(TicketPriority priority) {
		return this;
	}

	ResponseDeadline restartOnReopen(Instant reopenedAt) {
		return this;
	}
}
