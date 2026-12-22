package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class EscalationTest {
	private static final Instant START = Instant.parse("2026-12-22T09:00:00Z");

	@ParameterizedTest
	@CsvSource({"P1, 2026-12-22T10:00:00Z", "P2, 2026-12-22T15:00:00Z"})
	void escalatesOnlyAfterTheDeadlineAndUntilFirstResponse(TicketPriority priority, Instant due) {
		var cycle = ResponseDeadline.start(START, priority);
		var late = Clock.fixed(due.plusSeconds(1), ZoneOffset.UTC);
		assertThat(cycle.isEscalated(Clock.fixed(due, ZoneOffset.UTC))).isFalse();
		assertThat(cycle.isEscalated(late)).isTrue();
		assertThat(cycle.recordFirstResponse().isEscalated(late)).isFalse();
	}

	@ParameterizedTest
	@EnumSource(value = TicketPriority.class, names = {"P3", "P4"})
	void lowerPrioritiesRemainOverdueWithoutEscalating(TicketPriority priority) {
		var cycle = ResponseDeadline.start(START, priority);
		var late = Clock.fixed(cycle.deadlineAt().plusSeconds(1), ZoneOffset.UTC);
		assertThat(cycle.isOverdue(late)).isTrue();
		assertThat(cycle.isEscalated(late)).isFalse();
	}
}
