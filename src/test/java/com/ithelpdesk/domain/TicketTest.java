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

	// HD-46 review fix (PR #32): an assignment needs a real technician id, checked before the status changes.

	@Test
	void rejectsAssigningToANullTechnicianIdAndKeepsTheTicketOpen() {
		Ticket ticket = ticketIn(TicketStatus.OPEN);

		assertThatThrownBy(() -> ticket.assignTo(null))
				.isInstanceOfSatisfying(TicketValidationException.class,
						error -> assertThat(error.field()).isEqualTo("technicianId"));
		assertThat(ticket.status()).isEqualTo(TicketStatus.OPEN);
		assertThat(ticket.assigneeId()).isNull();
	}

	@Test
	void rejectsAssigningToABlankTechnicianIdAndKeepsTheTicketOpen() {
		Ticket ticket = ticketIn(TicketStatus.OPEN);

		assertThatThrownBy(() -> ticket.assignTo("   "))
				.isInstanceOfSatisfying(TicketValidationException.class,
						error -> assertThat(error.field()).isEqualTo("technicianId"));
		assertThat(ticket.status()).isEqualTo(TicketStatus.OPEN);
		assertThat(ticket.assigneeId()).isNull();
	}

	@Test
	void checksTheTechnicianIdBeforeTheStatusTransition() {
		Ticket ticket = ticketIn(TicketStatus.RESOLVED);

		assertThatThrownBy(() -> ticket.assignTo("   "))
				.isInstanceOfSatisfying(TicketValidationException.class,
						error -> assertThat(error.field()).isEqualTo("technicianId"));
	}

	private static Ticket ticketIn(TicketStatus status) {
		return new Ticket(UUID.randomUUID(), "student-1", "Network unavailable", "No connection in the lab",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null,
				status, TicketPriority.P3, Instant.EPOCH);
	}
}
