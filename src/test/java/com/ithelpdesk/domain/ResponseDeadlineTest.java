package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ResponseDeadlineTest {
	private static final Instant OPENED_AT = Instant.parse("2026-12-05T10:00:00Z");

	@ParameterizedTest
	@CsvSource({
			"2026-12-05T15:59:59Z, false",
			"2026-12-05T16:00:00Z, false",
			"2026-12-05T16:00:01Z, true"
	})
	void p2BecomesOverdueOnlyAfterItsSixHourDeadline(String now, boolean overdue) {
		var deadline = ResponseDeadline.start(OPENED_AT, TicketPriority.P2);

		assertThat(deadline.isOverdue(clockAt(now))).as("P2 overdue at %s", now).isEqualTo(overdue);
	}

	@ParameterizedTest
	@CsvSource({"P1, 1", "P2, 6", "P3, 24", "P4, 72"})
	void setsTheDeadlineUsingCalendarHoursForEachPriority(TicketPriority priority, long hours) {
		var deadline = ResponseDeadline.start(OPENED_AT, priority);

		assertThat(deadline.deadlineAt()).isEqualTo(OPENED_AT.plus(hours, ChronoUnit.HOURS));
	}

	@Test
	void keepsARespondedTicketFromBecomingOverdue() {
		var deadline = ResponseDeadline.start(OPENED_AT, TicketPriority.P2).recordFirstResponse();

		assertThat(deadline.isOverdue(clockAt("2026-12-05T17:00:00Z"))).isFalse();
	}

	@Test
	void recalculatesFromTheSameCycleStartWhenPriorityChangesBeforeResponse() {
		var deadline = ResponseDeadline.start(OPENED_AT, TicketPriority.P3);
		var changed = deadline.changePriority(TicketPriority.P2);

		assertThat(changed.deadlineAt()).isEqualTo(Instant.parse("2026-12-05T16:00:00Z"));
		assertThat(changed.isOverdue(clockAt("2026-12-05T16:00:01Z"))).isTrue();
	}

	@Test
	void keepsTheOriginalDeadlineWhenPriorityChangesAfterResponse() {
		var responded = ResponseDeadline.start(OPENED_AT, TicketPriority.P3).recordFirstResponse();
		var changed = responded.changePriority(TicketPriority.P2);

		assertThat(changed.deadlineAt()).isEqualTo(Instant.parse("2026-12-06T10:00:00Z"));
		assertThat(changed.isOverdue(clockAt("2026-12-06T11:00:00Z"))).isFalse();
	}

	@Test
	void startsANewUnansweredCycleUsingTheCurrentPriorityOnReopen() {
		var responded = ResponseDeadline.start(OPENED_AT, TicketPriority.P3).recordFirstResponse();
		var changed = responded.changePriority(TicketPriority.P2);
		var reopened = changed.restartOnReopen(Instant.parse("2026-12-05T18:00:00Z"));

		assertThat(reopened.deadlineAt()).isEqualTo(Instant.parse("2026-12-06T00:00:00Z"));
		assertThat(reopened.isOverdue(clockAt("2026-12-06T00:00:00Z"))).isFalse();
		assertThat(reopened.isOverdue(clockAt("2026-12-06T00:00:01Z"))).isTrue();
	}

	private static Clock clockAt(String instant) {
		return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
	}
}
