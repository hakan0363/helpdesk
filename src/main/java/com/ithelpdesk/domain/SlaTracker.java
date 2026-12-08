package com.ithelpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class SlaTracker {
	private final Map<UUID, Map<Instant, Breach>> breachesByTicket = new HashMap<>();

	/** Call after the ticket has successfully entered IN_PROGRESS, using the transition time. */
	ResponseDeadline recordFirstResponse(UUID ticketId, ResponseDeadline deadline, Clock responseClock) {
		evaluate(ticketId, deadline, responseClock);
		return deadline.recordFirstResponse();
	}

	synchronized void evaluate(UUID ticketId, ResponseDeadline deadline, Clock clock) {
		if (!deadline.isOverdue(clock)) {
			return;
		}
		var cycleStartedAt = deadline.cycleStartedAt();
		var ticketBreaches = breachesByTicket.computeIfAbsent(ticketId, id -> new LinkedHashMap<>());
		ticketBreaches.putIfAbsent(cycleStartedAt, new Breach(cycleStartedAt, deadline.deadlineAt()));
	}

	synchronized List<Breach> getBreachesFor(UUID ticketId) {
		return List.copyOf(breachesByTicket.getOrDefault(ticketId, Map.of()).values());
	}

	record Breach(Instant cycleStartedAt, Instant deadlineAt) {
	}
}
