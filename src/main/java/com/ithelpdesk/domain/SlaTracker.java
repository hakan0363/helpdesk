package com.ithelpdesk.domain;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

final class SlaTracker {
	void evaluate(UUID ticketId, ResponseDeadline deadline, Clock clock) {
		// Compile-only scaffold for the Red test.
	}

	List<?> getBreachesFor(UUID ticketId) {
		return List.of();
	}
}
