package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** HD-7 (SR-05, SR-15): a ticket changes status only as the decision table allows. */
class TicketStatusChangeTest {

	private static Ticket ticketIn(TicketStatus status) {
		return new Ticket(UUID.randomUUID(), "student-1", "Network unavailable", "No connection in the lab",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null,
				status, TicketPriority.P3, Instant.EPOCH, null);
	}

	@Test
	void resolvesATicketInProgressAndKeepsEverythingElse() {
		Ticket ticket = ticketIn(TicketStatus.IN_PROGRESS);

		Ticket resolved = ticket.changeStatus(TicketStatus.RESOLVED, TransitionReason.STANDARD);

		assertThat(resolved.status()).isEqualTo(TicketStatus.RESOLVED);
		assertThat(resolved).usingRecursiveComparison().ignoringFields("status").isEqualTo(ticket);
	}

	@Test
	void rejectsClosingAnOpenTicketAndKeepsItOpen() {
		Ticket ticket = ticketIn(TicketStatus.OPEN);

		assertThatThrownBy(() -> ticket.changeStatus(TicketStatus.CLOSED, TransitionReason.STANDARD))
				.isInstanceOf(InvalidStatusTransitionException.class);
		assertThat(ticket.status()).isEqualTo(TicketStatus.OPEN);
	}

	@Test
	void keepsAnAssignedTicketAssignedOnReassignment() {
		Ticket ticket = ticketIn(TicketStatus.ASSIGNED);

		assertThat(ticket.changeStatus(TicketStatus.ASSIGNED, TransitionReason.STANDARD).status())
				.isEqualTo(TicketStatus.ASSIGNED);
	}

	@Test
	void reassigningATicketInProgressMakesItAssigned() {
		Ticket ticket = ticketIn(TicketStatus.IN_PROGRESS);

		assertThat(ticket.changeStatus(TicketStatus.ASSIGNED, TransitionReason.STANDARD).status())
				.isEqualTo(TicketStatus.ASSIGNED);
	}

	@Test
	void returnsToOpenOnCategoryChange() {
		Ticket ticket = ticketIn(TicketStatus.ASSIGNED);

		assertThat(ticket.changeStatus(TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE).status())
				.isEqualTo(TicketStatus.OPEN);
	}

	@Test
	void rejectsReturningToOpenWithoutCategoryChangeAndKeepsTheStatus() {
		Ticket ticket = ticketIn(TicketStatus.IN_PROGRESS);

		assertThatThrownBy(() -> ticket.changeStatus(TicketStatus.OPEN, TransitionReason.STANDARD))
				.isInstanceOf(InvalidStatusTransitionException.class);
		assertThat(ticket.status()).isEqualTo(TicketStatus.IN_PROGRESS);
	}
}