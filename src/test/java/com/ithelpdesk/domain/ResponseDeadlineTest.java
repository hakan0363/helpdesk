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
		var clock = Clock.fixed(Instant.parse(now), ZoneOffset.UTC);

		assertThat(deadline.isOverdue(clock)).as("P2 overdue at %s", now).isEqualTo(overdue);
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
		var afterDeadline = Clock.fixed(Instant.parse("2026-12-05T17:00:00Z"), ZoneOffset.UTC);

		assertThat(deadline.isOverdue(afterDeadline)).isFalse();
	}

	@Test
	void recalculatesFromTheSameCycleStartWhenPriorityChangesBeforeResponse() {
		var deadline = ResponseDeadline.start(OPENED_AT, TicketPriority.P3);
		var reassignedPriority = deadline.changePriority(TicketPriority.P2);
		var afterDeadline = Clock.fixed(Instant.parse("2026-12-05T16:00:01Z"), ZoneOffset.UTC);

		assertThat(reassignedPriority.deadlineAt()).isEqualTo(Instant.parse("2026-12-05T16:00:00Z"));
		assertThat(reassignedPriority.isOverdue(afterDeadline)).isTrue();
	}

	@Test
	void keepsTheOriginalDeadlineWhenPriorityChangesAfterResponse() {
		var responded = ResponseDeadline.start(OPENED_AT, TicketPriority.P3).recordFirstResponse();
		var changed = responded.changePriority(TicketPriority.P2);
		var afterBothDeadlines = Clock.fixed(Instant.parse("2026-12-06T11:00:00Z"), ZoneOffset.UTC);

		assertThat(changed.deadlineAt()).isEqualTo(Instant.parse("2026-12-06T10:00:00Z"));
		assertThat(changed.isOverdue(afterBothDeadlines)).isFalse();
	}

	@Test
	void startsANewUnansweredCycleUsingTheCurrentPriorityOnReopen() {
		var responded = ResponseDeadline.start(OPENED_AT, TicketPriority.P3).recordFirstResponse();
		var changed = responded.changePriority(TicketPriority.P2);
		var reopened = changed.restartOnReopen(Instant.parse("2026-12-05T18:00:00Z"));
		var atDeadline = Clock.fixed(Instant.parse("2026-12-06T00:00:00Z"), ZoneOffset.UTC);
		var afterDeadline = Clock.fixed(Instant.parse("2026-12-06T00:00:01Z"), ZoneOffset.UTC);

		assertThat(reopened.deadlineAt()).isEqualTo(Instant.parse("2026-12-06T00:00:00Z"));
		assertThat(reopened.isOverdue(atDeadline)).isFalse();
		assertThat(reopened.isOverdue(afterDeadline)).isTrue();
	}
}
