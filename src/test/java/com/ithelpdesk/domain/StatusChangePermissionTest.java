package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * HD-8 (SR-06, SR-10, SR-15): only the right person may move a ticket to another status.
 * Rows refer to the "Who may do it" column of docs/architecture/status-transition-decision-table.md.
 * Whether the transition itself is allowed stays with StatusTransitionRule (HD-7).
 */
class StatusChangePermissionTest {
	private static final User REQUESTER_X = new User("requester-x", Role.REQUESTER);
	private static final User REQUESTER_Y = new User("requester-y", Role.REQUESTER);
	private static final User TECHNICIAN_A = new User("tech-a", Role.TECHNICIAN);
	private static final User TECHNICIAN_B = new User("tech-b", Role.TECHNICIAN);
	private static final User IT_MANAGER = new User("manager-1", Role.IT_MANAGER);

	private final StatusChangePermission permission = new StatusChangePermission();

	// Criterion 1, row 3: only the assigned technician starts work.

	@Test
	void rejectsAnotherTechnicianStartingWorkOnATicketAssignedToTechnicianA() {
		Ticket ticket = ticket(TicketStatus.ASSIGNED, "tech-a");

		assertThat(permission.allows(TECHNICIAN_B, ticket, TicketStatus.IN_PROGRESS, TransitionReason.STANDARD))
				.isFalse();
	}

	@Test
	void allowsTheAssignedTechnicianToStartWork() {
		Ticket ticket = ticket(TicketStatus.ASSIGNED, "tech-a");

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.IN_PROGRESS, TransitionReason.STANDARD))
				.isTrue();
	}

	// Row 5: only the assigned technician resolves (review of PR #35).

	@Test
	void allowsTheAssignedTechnicianToResolve() {
		Ticket ticket = ticket(TicketStatus.IN_PROGRESS, "tech-a");

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.RESOLVED, TransitionReason.STANDARD))
				.isTrue();
	}

	@Test
	void rejectsAnotherTechnicianResolvingATicketAssignedToTechnicianA() {
		Ticket ticket = ticket(TicketStatus.IN_PROGRESS, "tech-a");

		assertThat(permission.allows(TECHNICIAN_B, ticket, TicketStatus.RESOLVED, TransitionReason.STANDARD))
				.isFalse();
	}

	// Criterion 2, row 6: only the original requester closes a RESOLVED ticket.

	@Test
	void rejectsTheTechnicianClosingAResolvedTicket() {
		Ticket ticket = ticket(TicketStatus.RESOLVED, "tech-a");

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.CLOSED, TransitionReason.STANDARD))
				.isFalse();
	}

	@Test
	void allowsTheOriginalRequesterToCloseAResolvedTicket() {
		Ticket ticket = ticket(TicketStatus.RESOLVED, "tech-a");

		assertThat(permission.allows(REQUESTER_X, ticket, TicketStatus.CLOSED, TransitionReason.STANDARD))
				.isTrue();
	}

	// Criterion 3, row 9: only the IT manager assigns a REOPENED ticket.

	@Test
	void rejectsATechnicianAssigningAReopenedTicket() {
		Ticket ticket = ticket(TicketStatus.REOPENED, null);

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.ASSIGNED, TransitionReason.STANDARD))
				.isFalse();
	}

	@Test
	void allowsTheItManagerToAssignAReopenedTicket() {
		Ticket ticket = ticket(TicketStatus.REOPENED, null);

		assertThat(permission.allows(IT_MANAGER, ticket, TicketStatus.ASSIGNED, TransitionReason.STANDARD))
				.isTrue();
	}

	// Criterion 4, row 8: only the original requester reopens a CLOSED ticket.

	@Test
	void rejectsAnotherRequesterReopeningAClosedTicket() {
		Ticket ticket = ticket(TicketStatus.CLOSED, "tech-a");

		assertThat(permission.allows(REQUESTER_Y, ticket, TicketStatus.REOPENED, TransitionReason.STANDARD))
				.isFalse();
	}

	@Test
	void allowsTheOriginalRequesterToReopenAClosedTicket() {
		Ticket ticket = ticket(TicketStatus.CLOSED, "tech-a");

		assertThat(permission.allows(REQUESTER_X, ticket, TicketStatus.REOPENED, TransitionReason.STANDARD))
				.isTrue();
	}

	// Criterion 5, row 2: only the IT manager reassigns.

	@Test
	void rejectsATechnicianReassigningAnAssignedTicket() {
		Ticket ticket = ticket(TicketStatus.ASSIGNED, "tech-a");

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.ASSIGNED, TransitionReason.STANDARD))
				.isFalse();
	}

	@Test
	void allowsTheItManagerToReassignAnAssignedTicket() {
		Ticket ticket = ticket(TicketStatus.ASSIGNED, "tech-a");

		assertThat(permission.allows(IT_MANAGER, ticket, TicketStatus.ASSIGNED, TransitionReason.STANDARD))
				.isTrue();
	}

	// Criterion 6, row 1: a technician may not assign an OPEN ticket to themselves (SR-10).

	@Test
	void rejectsATechnicianAssigningAnOpenTicketToThemselves() {
		Ticket ticket = ticket(TicketStatus.OPEN, null);

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.ASSIGNED, TransitionReason.STANDARD))
				.isFalse();
	}

	// Criterion 7, row 11: only the IT manager moves an IN_PROGRESS ticket back to OPEN, through a category change (SR-15).

	@Test
	void rejectsTheAssignedTechnicianMovingAnInProgressTicketBackToOpen() {
		Ticket ticket = ticket(TicketStatus.IN_PROGRESS, "tech-a");

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE))
				.isFalse();
	}

	@Test
	void rejectsTheRequesterMovingAnInProgressTicketBackToOpen() {
		Ticket ticket = ticket(TicketStatus.IN_PROGRESS, "tech-a");

		assertThat(permission.allows(REQUESTER_X, ticket, TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE))
				.isFalse();
	}

	@Test
	void allowsTheItManagerToMoveAnInProgressTicketBackToOpenThroughACategoryChange() {
		Ticket ticket = ticket(TicketStatus.IN_PROGRESS, "tech-a");

		assertThat(permission.allows(IT_MANAGER, ticket, TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE))
				.isTrue();
	}

	@Test
	void rejectsTheItManagerMovingAnInProgressTicketBackToOpenWithoutACategoryChange() {
		Ticket ticket = ticket(TicketStatus.IN_PROGRESS, "tech-a");

		assertThat(permission.allows(IT_MANAGER, ticket, TicketStatus.OPEN, TransitionReason.STANDARD))
				.isFalse();
	}

	// Criterion 8, row 7: only the original requester reopens a RESOLVED ticket.

	@Test
	void rejectsTheAssignedTechnicianReopeningAResolvedTicket() {
		Ticket ticket = ticket(TicketStatus.RESOLVED, "tech-a");

		assertThat(permission.allows(TECHNICIAN_A, ticket, TicketStatus.REOPENED, TransitionReason.STANDARD))
				.isFalse();
	}

	@Test
	void allowsTheOriginalRequesterToReopenAResolvedTicket() {
		Ticket ticket = ticket(TicketStatus.RESOLVED, "tech-a");

		assertThat(permission.allows(REQUESTER_X, ticket, TicketStatus.REOPENED, TransitionReason.STANDARD))
				.isTrue();
	}

	// HD-74 (SR-17, CR-02): the requester is recognised by the user ID, not by the role.

	@ParameterizedTest
	@CsvSource({"TECHNICIAN, CLOSED", "TECHNICIAN, REOPENED", "IT_MANAGER, CLOSED", "IT_MANAGER, REOPENED"})
	void allowsARequesterWithAnotherRoleToCloseAndReopenTheirOwnTicket(Role role, TicketStatus to) {
		Ticket ticket = ticket(TicketStatus.RESOLVED, "tech-a");

		assertThat(permission.allows(new User("requester-x", role), ticket, to, TransitionReason.STANDARD)).isTrue();
	}

	@ParameterizedTest
	@EnumSource(Role.class)
	void rejectsAnotherUserClosingOrReopeningWithAnyRole(Role role) {
		Ticket ticket = ticket(TicketStatus.RESOLVED, "tech-a");
		User other = new User("someone-else", role);

		assertThat(permission.allows(other, ticket, TicketStatus.CLOSED, TransitionReason.STANDARD)).isFalse();
		assertThat(permission.allows(other, ticket, TicketStatus.REOPENED, TransitionReason.STANDARD)).isFalse();
	}

	private static Ticket ticket(TicketStatus status, String assigneeId) {
		return new Ticket(UUID.randomUUID(), "requester-x", "Network unavailable", "No connection in the lab",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null,
				status, TicketPriority.P3, Instant.EPOCH, ResponseDeadline.start(Instant.EPOCH, TicketPriority.P3),
				assigneeId);
	}
}
