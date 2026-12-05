package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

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
}
