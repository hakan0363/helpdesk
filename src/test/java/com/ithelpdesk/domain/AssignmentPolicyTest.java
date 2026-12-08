package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/**
 * HD-6 (SR-10): a ticket may be assigned only to a technician qualified for its category
 * who holds fewer than the configured number of active tickets.
 */
class AssignmentPolicyTest {
	private static final int MAX_ACTIVE_TICKETS = 4;

	private final AssignmentPolicy policy = new AssignmentPolicy(MAX_ACTIVE_TICKETS);

	@Test
	void acceptsQualifiedTechnicianWithThreeActiveTickets() {
		Ticket ticket = openTicket(TicketCategory.NETWORK);
		Technician technician = new Technician("tech-1", Set.of(TicketCategory.NETWORK));

		AssignmentDecision decision = policy.decide(ticket, technician, 3);

		assertThat(decision.accepted()).isTrue();
		assertThat(decision.rejection()).isNull();
	}

	@Test
	void rejectsQualifiedTechnicianWhoAlreadyHoldsFourActiveTickets() {
		Ticket ticket = openTicket(TicketCategory.NETWORK);
		Technician technician = new Technician("tech-1", Set.of(TicketCategory.NETWORK));

		AssignmentDecision decision = policy.decide(ticket, technician, 4);

		assertThat(decision.accepted()).isFalse();
		assertThat(decision.rejection()).isEqualTo(AssignmentRejection.CAPACITY_REACHED);
	}

	@Test
	void rejectsTechnicianNotQualifiedForTheTicketCategory() {
		Ticket ticket = openTicket(TicketCategory.NETWORK);
		Technician technician = new Technician("tech-2", Set.of(TicketCategory.HARDWARE));

		AssignmentDecision decision = policy.decide(ticket, technician, 0);

		assertThat(decision.accepted()).isFalse();
		assertThat(decision.rejection()).isEqualTo(AssignmentRejection.NOT_QUALIFIED);
	}

	@Test
	void acceptsTechnicianWhenOneOfSeveralCategoriesMatches() {
		Ticket ticket = openTicket(TicketCategory.PRINTER);
		Technician technician = new Technician("tech-3",
				Set.of(TicketCategory.HARDWARE, TicketCategory.PRINTER));

		AssignmentDecision decision = policy.decide(ticket, technician, 0);

		assertThat(decision.accepted()).isTrue();
	}

	@Test
	void usesTheConfiguredLimitInsteadOfAFixedNumber() {
		AssignmentPolicy limitOfTwo = new AssignmentPolicy(2);
		Ticket ticket = openTicket(TicketCategory.NETWORK);
		Technician technician = new Technician("tech-1", Set.of(TicketCategory.NETWORK));

		AssignmentDecision decision = limitOfTwo.decide(ticket, technician, 2);

		assertThat(decision.accepted()).isFalse();
		assertThat(decision.rejection()).isEqualTo(AssignmentRejection.CAPACITY_REACHED);
	}

	@Test
	void keepsTechnicianQualificationsWhenTheOriginalSetChangesLater() {
		Set<TicketCategory> categories = EnumSet.of(TicketCategory.NETWORK);
		Technician technician = new Technician("tech-1", categories);

		categories.clear();
		categories.add(TicketCategory.HARDWARE);

		assertThat(technician.isQualifiedFor(TicketCategory.NETWORK)).isTrue();
		assertThat(technician.isQualifiedFor(TicketCategory.HARDWARE)).isFalse();
	}

	@Test
	void refusesAnAcceptedDecisionThatCarriesARejectionReason() {
		assertThatThrownBy(() -> new AssignmentDecision(true, AssignmentRejection.CAPACITY_REACHED))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void refusesARejectedDecisionWithoutAReason() {
		assertThatThrownBy(() -> new AssignmentDecision(false, null))
				.isInstanceOf(IllegalArgumentException.class);
	}

	private static Ticket openTicket(TicketCategory category) {
		return Ticket.create(UUID.randomUUID(), "requester-1", "Cannot connect", "The connection drops every minute.",
				category, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, "Room B-104", null,
				Instant.parse("2026-12-07T10:00:00Z"));
	}
}
