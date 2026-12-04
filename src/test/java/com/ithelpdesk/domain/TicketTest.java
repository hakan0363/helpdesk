package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class TicketTest {
	@Test
	void rejectsBlankDescription() {
		assertThatThrownBy(() -> Ticket.create(UUID.randomUUID(), "student-1", "Network unavailable", "   ",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null, Instant.EPOCH))
				.isInstanceOfSatisfying(TicketValidationException.class,
						error -> assertThat(error.field()).isEqualTo("description"));
	}
}
