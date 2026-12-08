package com.ithelpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SlaTracker {
	private final BreachStore breaches;

	public SlaTracker(BreachStore breaches) {
		this.breaches = breaches;
	}

	/** Call after the ticket has successfully entered IN_PROGRESS, using the transition time. */
	public ResponseDeadline recordFirstResponse(UUID ticketId, ResponseDeadline deadline, Clock responseClock) {
		evaluate(ticketId, deadline, responseClock);
		return deadline.recordFirstResponse();
	}

	public void evaluate(UUID ticketId, ResponseDeadline deadline, Clock clock) {
		if (!deadline.isOverdue(clock)) {
			return;
		}
		breaches.recordIfAbsent(ticketId, new Breach(deadline.cycleStartedAt(), deadline.deadlineAt()));
	}

	public List<Breach> getBreachesFor(UUID ticketId) {
		return breaches.findByTicket(ticketId);
	}

	public record Breach(Instant cycleStartedAt, Instant deadlineAt) {
	}

	public interface BreachStore {
		void recordIfAbsent(UUID ticketId, Breach breach);

		List<Breach> findByTicket(UUID ticketId);
	}
}
