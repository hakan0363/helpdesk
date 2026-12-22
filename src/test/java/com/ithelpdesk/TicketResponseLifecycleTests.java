package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.InvalidStatusTransitionException;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TicketHistoryRepository;
import com.ithelpdesk.repository.TicketRepository;
import com.ithelpdesk.service.EscalationService;
import com.ithelpdesk.service.SlaBreachService;
import com.ithelpdesk.service.TicketCreationService;
import com.ithelpdesk.service.TicketStatusService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Status changes, SLA outcomes and history share a transaction (SR-07, SR-09). */
@SpringBootTest
@ActiveProfiles("test")
class TicketResponseLifecycleTests {
	private static final Instant CREATED = Instant.parse("2026-12-14T10:00:00Z");
	private static final Instant DEADLINE = CREATED.plusSeconds(6 * 3600);

	private static final User MANAGER = new User("manager-1", Role.IT_MANAGER);
	private static final User TECHNICIAN = new User("tech-1", Role.TECHNICIAN);
	private static final User REQUESTER = new User("example-requester", Role.REQUESTER);

	@MockitoSpyBean TicketRepository tickets;
	@Autowired TicketHistoryRepository history;
	@MockitoBean Clock clock;
	@Autowired TicketCreationService creation;
	@Autowired TicketStatusService statuses;
	@Autowired EscalationService escalations;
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
		assertThat(escalationStarts(ticketId)).containsExactly(CREATED);
		assertThat(escalations.isEscalated(ticketId)).isFalse();
		assertThat(sla.getBreachesFor(ticketId)).hasSize(1);

		transition(ticketId, TicketStatus.RESOLVED);
		var reopenedAt = late.plusSeconds(3600);
		when(clock.instant()).thenReturn(reopenedAt);
		var reopened = transition(ticketId, TicketStatus.REOPENED);
		assertThat(reopened.responseDeadline().responded()).isFalse();
		assertThat(reopened.responseDeadline().deadlineAt()).isEqualTo(reopenedAt.plusSeconds(6 * 3600));
		transition(ticketId, TicketStatus.ASSIGNED);
		when(clock.instant()).thenReturn(reopened.responseDeadline().deadlineAt().plusSeconds(1));
		assertThat(escalations.isEscalated(ticketId)).isTrue();
		transition(ticketId, TicketStatus.IN_PROGRESS);
		assertThat(escalations.isEscalated(ticketId)).isFalse();
		assertThat(escalationStarts(ticketId)).containsExactly(CREATED, reopenedAt);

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
		assertThatThrownBy(() -> transition(ticketId, TicketStatus.REOPENED))
				.isInstanceOf(InvalidStatusTransitionException.class);
		assertThat(statusChanges(ticketId)).isEmpty();
		assertThat(sla.getBreachesFor(ticketId)).isEmpty();
		transition(ticketId, TicketStatus.ASSIGNED);

		new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
			transition(ticketId, TicketStatus.IN_PROGRESS);
			assertThat(sla.getBreachesFor(ticketId)).hasSize(1);
			assertThat(statusChanges(ticketId)).containsExactly("ASSIGNED", "IN_PROGRESS");
			assertThat(escalationStarts(ticketId)).containsExactly(CREATED);
			transaction.setRollbackOnly();
		});
		assertThat(escalationStarts(ticketId)).isEmpty();
		assertThat(statusChanges(ticketId)).containsExactly("ASSIGNED");

		assertThat(database.queryForObject("select status from tickets where id = ?", String.class, ticketId))
				.isEqualTo("ASSIGNED");
		assertThat(database.queryForObject("select response_recorded from tickets where id = ?",
				Boolean.class, ticketId)).isFalse();
		assertThat(sla.getBreachesFor(ticketId)).isEmpty();
	}

	@Test
	void recordsTheStatusChangeAndItsActorAtTheSharedClockTime() {
		var id = createTicket();
		when(clock.instant()).thenReturn(DEADLINE);
		statuses.changeStatus(id, TicketStatus.ASSIGNED, TransitionReason.STANDARD, MANAGER);

		var entries = database.query("""
				select * from ticket_history where ticket_id = ?
				""", (row, index) -> {
			assertThat(row.getString("change_type")).isEqualTo("STATUS");
			assertThat(row.getString("old_value")).isEqualTo("OPEN");
			assertThat(row.getString("new_value")).isEqualTo("ASSIGNED");
			assertThat(row.getString("actor_id")).isEqualTo(MANAGER.id());
			assertThat(row.getString("actor_role")).isEqualTo("IT_MANAGER");
			return row.getTimestamp("changed_at").toInstant();
		}, id);
		assertThat(entries).containsExactly(DEADLINE);
	}

	@Test
	void recordsOnlyTheAssignedTechniciansResolution() {
		var id = createTicket();
		transition(id, TicketStatus.ASSIGNED);
		transition(id, TicketStatus.ASSIGNED);
		transition(id, TicketStatus.IN_PROGRESS);
		var other = new User("other", Role.TECHNICIAN);
		assertThatThrownBy(() -> statuses.changeStatus(id, TicketStatus.RESOLVED, TransitionReason.STANDARD, other))
				.isInstanceOf(SecurityException.class);
		assertThat(statusChanges(id)).containsExactly("ASSIGNED", "IN_PROGRESS");

		when(clock.instant()).thenReturn(DEADLINE);
		transition(id, TicketStatus.RESOLVED);
		assertThat(statusChanges(id)).containsExactly("ASSIGNED", "IN_PROGRESS", "RESOLVED");
		assertThat(database.queryForObject("""
				select count(*) from ticket_history where ticket_id = ? and change_type = 'STATUS'
				and old_value = 'IN_PROGRESS' and new_value = 'RESOLVED'
				and actor_id = ? and actor_role = 'TECHNICIAN' and changed_at = ?
				""", Integer.class, id, TECHNICIAN.id(), java.sql.Timestamp.from(DEADLINE))).isOne();
	}

	@ParameterizedTest
	@EnumSource(value = TicketStatus.class, names = {"ASSIGNED", "IN_PROGRESS"})
	void recordsReturnToOpenAfterCategoryChange(TicketStatus from) {
		var id = createTicket();
		transition(id, TicketStatus.ASSIGNED);
		if (from == TicketStatus.IN_PROGRESS) {
			transition(id, from);
		}
		statuses.changeStatus(id, TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE, MANAGER);
		assertThat(database.queryForObject("""
				select old_value from ticket_history where ticket_id = ? and new_value = 'OPEN'
				""", String.class, id)).isEqualTo(from.name());
	}

	@Test
	void supportsSystemChangesOptionalAssigneesAndReasonsInTheSameHistory() {
		var id = createTicket();
		new TransactionTemplate(transactions).executeWithoutResult(tx -> {
			history.append(id, new StatusHistory(ChangeType.ASSIGNMENT, null, "tech-1", MANAGER, CREATED, null));
			history.append(id, new StatusHistory(ChangeType.ASSIGNMENT, "tech-1", null, REQUESTER, CREATED, null));
			history.append(id, new StatusHistory(ChangeType.PRIORITY, "P2", "P1", MANAGER, CREATED, "Outage"));
			history.append(id, new StatusHistory(ChangeType.CATEGORY, "NETWORK", "HARDWARE", MANAGER, CREATED, "Cable"));
			history.append(id, new StatusHistory(ChangeType.STATUS, "RESOLVED", "CLOSED", null, DEADLINE, null));
		});
		assertThat(database.queryForList("select reason from ticket_history where ticket_id = ? order by id",
				String.class, id)).containsExactly(null, null, "Outage", "Cable", null);
		assertThat(database.queryForObject("""
				select new_value from ticket_history where ticket_id = ? and actor_id is null and actor_role is null
				""", String.class, id)).isEqualTo("CLOSED");
	}

	@ParameterizedTest
	@EnumSource(value = ChangeType.class, names = {"PRIORITY", "CATEGORY"})
	void requiresAReason(ChangeType type) {
		assertThatThrownBy(() -> new StatusHistory(type, "old", "new", MANAGER, CREATED, "  "))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void capturesAnUnobservedP1EscalationFiveMinutesAfterTheDeadline() {
		var id = createTicket();
		escalations.overridePriority(id, TicketPriority.P1, MANAGER, "Network outage");
		transition(id, TicketStatus.ASSIGNED);
		when(clock.instant()).thenReturn(CREATED.plusSeconds(3900));
		transition(id, TicketStatus.IN_PROGRESS);
		assertThat(escalationStarts(id)).containsExactly(CREATED);
		assertThat(escalations.isEscalated(id)).isFalse();
	}

	private java.util.List<Instant> escalationStarts(UUID id) {
		return database.query("""
				select cycle_started_at from ticket_escalations where ticket_id = ? order by cycle_started_at
				""", (row, index) -> row.getTimestamp(1).toInstant(), id);
	}

	private java.util.List<String> statusChanges(UUID id) {
		return database.queryForList("""
				select new_value from ticket_history where ticket_id = ? and change_type = 'STATUS' order by id
				""", String.class, id);
	}

	private UUID createTicket() {
		when(clock.instant()).thenReturn(CREATED);
		var id = creation.create(REQUESTER.id(), "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.MANY_USERS, TicketUrgency.MEDIUM, null, null).id();
		// Until HD-61 persists the assignee, supply only that field after the real locking read.
		doAnswer(call -> {
			Ticket t = (Ticket) call.callRealMethod();
			if (t.status() != TicketStatus.ASSIGNED && t.status() != TicketStatus.IN_PROGRESS) {
				return t;
			}
			return new Ticket(t.id(), t.requesterId(), t.title(), t.description(), t.category(), t.impact(),
					t.urgency(), t.location(), t.phone(), t.status(), t.priority(), t.createdAt(),
					t.responseDeadline(), TECHNICIAN.id());
		}).when(tickets).findForUpdate(id);
		return id;
	}

	private Ticket transition(UUID ticketId, TicketStatus status) {
		User actor = switch (status) {
			case IN_PROGRESS, RESOLVED -> TECHNICIAN;
			case CLOSED, REOPENED -> REQUESTER;
			case ASSIGNED, OPEN -> MANAGER;
		};
		return statuses.changeStatus(ticketId, status, TransitionReason.STANDARD, actor);
	}
}
