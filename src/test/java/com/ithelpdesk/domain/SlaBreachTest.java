package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class SlaBreachTest {
	@Test
	void recordsExactlyOneBreachWhenTheSameOverdueCycleIsCheckedTwice() {
		var ticketId = UUID.fromString("00000000-0000-0000-0000-000000000035");
		var deadline = ResponseDeadline.start(Instant.parse("2026-12-08T10:00:00Z"), TicketPriority.P2);
		var tracker = new SlaTracker(new InMemoryBreachStore());

		tracker.evaluate(ticketId, deadline, clockAt("2026-12-08T16:00:00Z"));
		assertThat(tracker.getBreachesFor(ticketId)).as("At the deadline (16:00:00)").isEmpty();

		tracker.evaluate(ticketId, deadline, clockAt("2026-12-08T16:00:01Z"));
		assertThat(tracker.getBreachesFor(ticketId)).as("One second after the deadline (16:00:01)").hasSize(1);

		tracker.evaluate(ticketId, deadline, clockAt("2026-12-08T18:00:00Z"));
		assertThat(tracker.getBreachesFor(ticketId)).as("Same cycle checked again (18:00:00)").hasSize(1);
	}

	@Test
	void keepsABreachWhenTheFirstCheckIsAfterALateResponse() {
		var ticketId = UUID.fromString("00000000-0000-0000-0000-000000000035");
		var deadline = ResponseDeadline.start(Instant.parse("2026-12-08T10:00:00Z"), TicketPriority.P2);
		var tracker = new SlaTracker(new InMemoryBreachStore());

		var afterResponse = tracker.recordFirstResponse(ticketId, deadline, clockAt("2026-12-08T16:30:00Z"));
		var checkedAt = clockAt("2026-12-08T17:00:00Z");
		tracker.evaluate(ticketId, afterResponse, checkedAt);

		assertThat(afterResponse.isOverdue(checkedAt)).isFalse();
		assertThat(tracker.getBreachesFor(ticketId)).as("Breach after a late first response").hasSize(1);
	}

	@Test
	void keepsTheEarlierBreachAndRecordsOneForTheReopenedCycle() {
		var ticketId = UUID.fromString("00000000-0000-0000-0000-000000000035");
		var createdAt = Instant.parse("2026-12-08T10:00:00Z");
		var reopenedAt = Instant.parse("2026-12-09T10:00:00Z");
		var deadline = ResponseDeadline.start(createdAt, TicketPriority.P2);
		var tracker = new SlaTracker(new InMemoryBreachStore());

		var answered = tracker.recordFirstResponse(ticketId, deadline, clockAt("2026-12-08T16:30:00Z"));
		var reopened = answered.restartOnReopen(reopenedAt);
		tracker.evaluate(ticketId, reopened, clockAt("2026-12-09T16:00:00Z"));
		assertThat(tracker.getBreachesFor(ticketId)).containsExactly(
				new SlaTracker.Breach(createdAt, deadline.deadlineAt()));

		tracker.evaluate(ticketId, reopened, clockAt("2026-12-09T16:00:01Z"));
		tracker.recordFirstResponse(ticketId, reopened, clockAt("2026-12-09T16:30:00Z"));
		assertThat(tracker.getBreachesFor(ticketId)).containsExactly(
				new SlaTracker.Breach(createdAt, deadline.deadlineAt()),
				new SlaTracker.Breach(reopenedAt, reopened.deadlineAt()));
	}

	private static Clock clockAt(String instant) {
		return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
	}

	private static class InMemoryBreachStore implements SlaTracker.BreachStore {
		private final Map<UUID, Map<Instant, SlaTracker.Breach>> records = new HashMap<>();

		@Override
		public void recordIfAbsent(UUID ticketId, SlaTracker.Breach breach) {
			records.computeIfAbsent(ticketId, id -> new LinkedHashMap<>())
					.putIfAbsent(breach.cycleStartedAt(), breach);
		}

		@Override
		public List<SlaTracker.Breach> findByTicket(UUID ticketId) {
			return List.copyOf(records.getOrDefault(ticketId, Map.of()).values());
		}
	}
}
