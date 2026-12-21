package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.InvalidStatusTransitionException;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.service.SlaBreachService;
import com.ithelpdesk.service.TicketCreationService;
import com.ithelpdesk.service.TicketStatusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** HD-41 (SR-07): status changes and SLA outcomes use the same persisted response cycle. */
@SpringBootTest
@ActiveProfiles("test")
class TicketResponseLifecycleTests {
	private static final Instant CREATED = Instant.parse("2026-12-14T10:00:00Z");
	private static final Instant DEADLINE = CREATED.plusSeconds(6 * 3600);

	@MockitoBean Clock clock;
	@Autowired TicketCreationService creation;
	@Autowired TicketStatusService statuses;
	@Autowired SlaBreachService sla;
	@Autowired JdbcTemplate database;
	@Autowired PlatformTransactionManager transactions;

	@Test
	void commitsTheLateResponseAndKeepsTheFirstCycleAfterReopen() {
		var ticketId = createTicket();
		transition(ticketId, TicketStatus.ASSIGNED);
		var late = DEADLINE.plusSeconds(1);
		when(clock.instant()).thenReturn(late);
		var answered = transition(ticketId, TicketStatus.IN_PROGRESS);
		assertThat(answered.responseDeadline().responded()).isTrue();
		assertThat(sla.getBreachesFor(ticketId)).hasSize(1);

		transition(ticketId, TicketStatus.RESOLVED);
		var reopenedAt = late.plusSeconds(3600);
		when(clock.instant()).thenReturn(reopenedAt);
		var reopened = transition(ticketId, TicketStatus.REOPENED);
		assertThat(reopened.responseDeadline().responded()).isFalse();
		assertThat(reopened.responseDeadline().deadlineAt()).isEqualTo(reopenedAt.plusSeconds(6 * 3600));
		transition(ticketId, TicketStatus.ASSIGNED);
		when(clock.instant()).thenReturn(reopened.responseDeadline().deadlineAt().plusSeconds(1));
		transition(ticketId, TicketStatus.IN_PROGRESS);

		assertThat(sla.getBreachesFor(ticketId)).extracting(Breach::cycleStartedAt)
				.containsExactly(CREATED, reopenedAt);
	}

	@Test
	void keepsATimelyResponseAfterReassignmentAndSupportsRowsCreatedBeforeV3() {
		var ticketId = createTicket();
		database.update("""
				update tickets set response_cycle_started_at = null,
				response_deadline_at = null, response_recorded = null where id = ?
				""", ticketId);
		transition(ticketId, TicketStatus.ASSIGNED);
		when(clock.instant()).thenReturn(DEADLINE);
		transition(ticketId, TicketStatus.IN_PROGRESS);
		transition(ticketId, TicketStatus.ASSIGNED);
		when(clock.instant()).thenReturn(DEADLINE.plusSeconds(1));
		var reassigned = transition(ticketId, TicketStatus.IN_PROGRESS);
		assertThat(reassigned.responseDeadline().deadlineAt()).isEqualTo(DEADLINE);
		assertThat(reassigned.responseDeadline().responded()).isTrue();
		assertThat(sla.getBreachesFor(ticketId)).isEmpty();
	}

	@Test
	void rejectsAnInvalidTransitionAndRollsBackAnAcceptedTransitionAndItsBreachTogether() {
		var ticketId = createTicket();
		when(clock.instant()).thenReturn(DEADLINE.plusSeconds(1));
		assertThatThrownBy(() -> transition(ticketId, TicketStatus.IN_PROGRESS))
				.isInstanceOf(InvalidStatusTransitionException.class);
		assertThat(sla.getBreachesFor(ticketId)).isEmpty();
		transition(ticketId, TicketStatus.ASSIGNED);

		new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
			transition(ticketId, TicketStatus.IN_PROGRESS);
			assertThat(sla.getBreachesFor(ticketId)).hasSize(1);
			transaction.setRollbackOnly();
		});

		assertThat(database.queryForObject("select status from tickets where id = ?", String.class, ticketId))
				.isEqualTo("ASSIGNED");
		assertThat(database.queryForObject("select response_recorded from tickets where id = ?",
				Boolean.class, ticketId)).isFalse();
		assertThat(sla.getBreachesFor(ticketId)).isEmpty();
	}

	@Test
	void recordsTheStatusChangeAndItsActorAtTheSharedClockTime() {
		var id = createTicket();
		var manager = new User("manager-1", Role.IT_MANAGER);
		when(clock.instant()).thenReturn(DEADLINE);
		statuses.changeStatus(id, TicketStatus.ASSIGNED, TransitionReason.STANDARD, manager);

		var entries = database.query("""
				select * from ticket_history where ticket_id = ?
				""", (row, index) -> {
			assertThat(row.getString("change_type")).isEqualTo("STATUS");
			assertThat(row.getString("old_value")).isEqualTo("OPEN");
			assertThat(row.getString("new_value")).isEqualTo("ASSIGNED");
			assertThat(row.getString("actor_id")).isEqualTo(manager.id());
			assertThat(row.getString("actor_role")).isEqualTo("IT_MANAGER");
			return row.getTimestamp("changed_at").toInstant();
		}, id);
		assertThat(entries).containsExactly(DEADLINE);
	}

	private UUID createTicket() {
		when(clock.instant()).thenReturn(CREATED);
		return creation.create("example-requester", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.MANY_USERS, TicketUrgency.MEDIUM, null, null).id();
	}

	private Ticket transition(UUID ticketId, TicketStatus status) {
		return statuses.changeStatus(ticketId, status, TransitionReason.STANDARD);
	}
}
