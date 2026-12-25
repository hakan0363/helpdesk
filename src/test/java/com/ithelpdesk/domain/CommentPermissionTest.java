package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/**
 * HD-33 (SR-14): only the requester, the currently assigned technician and the IT manager
 * may add and read the comments of a ticket. The requester is recognised by the user ID (CR-02).
 */
class CommentPermissionTest {
	private static final User REQUESTER_X = new User("requester-x", Role.REQUESTER);
	private static final User REQUESTER_Y = new User("requester-y", Role.REQUESTER);
	private static final User TECHNICIAN_A = new User("tech-a", Role.TECHNICIAN);
	private static final User TECHNICIAN_B = new User("tech-b", Role.TECHNICIAN);
	private static final User IT_MANAGER = new User("manager-1", Role.IT_MANAGER);

	private final CommentPermission permission = new CommentPermission();

	@Test
	void allowsTheRequesterOfTheTicket() {
		assertThat(permission.allows(REQUESTER_X, ticket("requester-x", "tech-a"))).isTrue();
	}

	@Test
	void allowsTheAssignedTechnician() {
		assertThat(permission.allows(TECHNICIAN_A, ticket("requester-x", "tech-a"))).isTrue();
	}

	@Test
	void allowsTheItManager() {
		assertThat(permission.allows(IT_MANAGER, ticket("requester-x", "tech-a"))).isTrue();
	}

	@Test
	void rejectsAnotherRequester() {
		assertThat(permission.allows(REQUESTER_Y, ticket("requester-x", "tech-a"))).isFalse();
	}

	@Test
	void rejectsTheEarlierTechnicianAfterAReassignment() {
		Ticket reassigned = ticket("requester-x", "tech-a").assignTo("tech-b");

		assertThat(permission.allows(TECHNICIAN_A, reassigned)).isFalse();
		assertThat(permission.allows(TECHNICIAN_B, reassigned)).isTrue();
	}

	@Test
	void rejectsATechnicianWhenTheTicketHasNoAssignee() {
		assertThat(permission.allows(TECHNICIAN_A, ticket("requester-x", null))).isFalse();
	}

	@Test
	void allowsATechnicianWhoIsTheRequesterOfTheTicket() {
		assertThat(permission.allows(TECHNICIAN_A, ticket("tech-a", "tech-b"))).isTrue();
	}

	@Test
	void rejectsTheIdOfTheAssigneeWithoutTheTechnicianRole() {
		User sameIdAsRequester = new User("tech-a", Role.REQUESTER);

		assertThat(permission.allows(sameIdAsRequester, ticket("requester-x", "tech-a"))).isFalse();
	}

	private static Ticket ticket(String requesterId, String assigneeId) {
		return new Ticket(UUID.randomUUID(), requesterId, "Network unavailable", "No connection in the lab",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null,
				assigneeId == null ? TicketStatus.OPEN : TicketStatus.ASSIGNED, TicketPriority.P3, Instant.EPOCH,
				ResponseDeadline.start(Instant.EPOCH, TicketPriority.P3), assigneeId);
	}
}
