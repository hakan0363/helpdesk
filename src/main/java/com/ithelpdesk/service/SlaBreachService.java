package com.ithelpdesk.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.ResponseDeadline;
import com.ithelpdesk.domain.SlaTracker;
import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.SlaTracker.BreachStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SlaBreachService {
	private final SlaTracker tracker;

	public SlaBreachService(BreachStore breaches) {
		tracker = new SlaTracker(breaches);
	}

	@Transactional
	public void evaluate(UUID ticketId, ResponseDeadline deadline, Instant evaluatedAt) {
		tracker.evaluate(ticketId, deadline, Clock.fixed(evaluatedAt, ZoneOffset.UTC));
	}

	/** Call within the transaction that accepts the ticket's transition to IN_PROGRESS. */
	@Transactional
	public ResponseDeadline recordFirstResponse(UUID ticketId, ResponseDeadline deadline, Instant respondedAt) {
		return tracker.recordFirstResponse(ticketId, deadline, Clock.fixed(respondedAt, ZoneOffset.UTC));
	}

	@Transactional(readOnly = true)
	public List<Breach> getBreachesFor(UUID ticketId) {
		return tracker.getBreachesFor(ticketId);
	}
}
