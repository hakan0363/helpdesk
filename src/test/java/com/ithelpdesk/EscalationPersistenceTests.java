package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TicketRepository;
import com.ithelpdesk.service.EscalationService;
import com.ithelpdesk.service.SlaBreachService;
import com.ithelpdesk.service.TicketCreationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EscalationPersistenceTests {
	private static final Instant START = Instant.parse("2026-12-22T09:00:00Z");
	private static final User MANAGER = new User("manager-1", Role.IT_MANAGER);

	@MockitoBean Clock clock;
	@Autowired TicketCreationService creation;
	@Autowired TicketRepository tickets;
	@Autowired EscalationService escalations;
	@Autowired SlaBreachService sla;
	@Autowired JdbcTemplate database;
	@Autowired EntityManager entities;

	@ParameterizedTest
	@CsvSource({
			"MANY_USERS, HIGH,   1, P3",
			"MANY_USERS, MEDIUM, 6, P3",
			"MANY_USERS, LOW,   24, P4",
			"SINGLE_USER, LOW,  72, P3"
	})
	void lateOverrideKeepsExactlyOneBreachOfTheOriginalDeadline(TicketImpact impact,
			TicketUrgency urgency, int deadlineHours, TicketPriority target) {
		when(clock.instant()).thenReturn(START);
		var ticket = creation.create("requester-1", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, impact, urgency, null, null);
		entities.flush();
		var originalDeadline = START.plusSeconds(deadlineHours * 3600L);
		when(clock.instant()).thenReturn(originalDeadline.plusSeconds(3600));

		escalations.overridePriority(ticket.id(), target, MANAGER, "Reassessed impact");

		assertThat(sla.getBreachesFor(ticket.id())).containsExactly(new Breach(START, originalDeadline));
		if (deadlineHours <= 6) {
			assertThat(records(ticket)).containsExactly(ticket.priority().name());
		} else {
			assertThat(records(ticket)).isEmpty();
		}
	}

	@Test
	void ordersByPriorityThenEarliestDeadlineAndPreservesTheTicket() {
		var p2 = create(START, TicketUrgency.MEDIUM);
		var later = create(START.plusSeconds(7200), TicketUrgency.HIGH);
		var earlier = create(START.plusSeconds(3600), TicketUrgency.HIGH);
		var p3 = create(START, TicketUrgency.LOW);
		when(clock.instant()).thenReturn(START.plusSeconds(25 * 3600));
		var ids = List.of(p2.id(), later.id(), earlier.id(), p3.id());
		assertThat(escalations.escalatedTickets()).filteredOn(t -> ids.contains(t.id()))
				.containsExactly(earlier, later, p2);
		assertThat(records(earlier)).containsExactly("P1");
		assertThat(records(p3)).isEmpty();
		assertThat(p3.responseDeadline().isOverdue(clock)).isTrue();
		assertThat(escalations.isEscalated(earlier.id())).isTrue();
		assertThat(reload(earlier)).isEqualTo(earlier);
	}

	@Test
	void lateDowngradeCapturesTheOldCycleEvenWithoutAnEarlierRead() {
		var ticket = create(START, TicketUrgency.MEDIUM);
		when(clock.instant()).thenReturn(START.plusSeconds(21601));
		escalations.overridePriority(ticket.id(), TicketPriority.P3, MANAGER, "Reduced impact");
		assertThat(records(ticket)).containsExactly("P2");
		assertThat(escalations.isEscalated(ticket.id())).isFalse();
		assertThat(reload(ticket).priority()).isEqualTo(TicketPriority.P3);
		assertThat(database.queryForObject("""
				select reason from ticket_history where ticket_id = ? and change_type = 'PRIORITY'
				""", String.class, ticket.id())).isEqualTo("Reduced impact");
	}

	@Test
	void raisingP3AfterTenHoursEscalatesImmediatelyFromTheOriginalStart() {
		var ticket = create(START, TicketUrgency.LOW);
		when(clock.instant()).thenReturn(START.plusSeconds(36000));
		escalations.overridePriority(ticket.id(), TicketPriority.P2, MANAGER, "Increased impact");
		assertThat(records(ticket)).containsExactly("P2");
		assertThat(escalations.isEscalated(ticket.id())).isTrue();
		assertThat(reload(ticket).responseDeadline().cycleStartedAt()).isEqualTo(START);
	}

	@Test
	void temporaryRemovalDoesNotDuplicateOrReplaceTheFirstRecord() {
		var ticket = create(START, TicketUrgency.HIGH);
		when(clock.instant()).thenReturn(START.plusSeconds(7200));
		assertThat(escalations.isEscalated(ticket.id())).isTrue();
		escalations.overridePriority(ticket.id(), TicketPriority.P2, MANAGER, "Reduced impact");
		assertThat(escalations.isEscalated(ticket.id())).isFalse();
		when(clock.instant()).thenReturn(START.plusSeconds(21601));
		assertThat(escalations.isEscalated(ticket.id())).isTrue();
		assertThat(records(ticket)).containsExactly("P1");
		escalations.overridePriority(ticket.id(), TicketPriority.P3, MANAGER, "Reduced again");
		assertThat(escalations.isEscalated(ticket.id())).isFalse();
		assertThat(records(ticket)).containsExactly("P1");
	}

	@Test
	void unauthorizedOverrideDoesNotRecordOrChangeAnything() {
		var ticket = create(START, TicketUrgency.HIGH);
		when(clock.instant()).thenReturn(START.plusSeconds(7200));
		var requester = new User(ticket.requesterId(), Role.REQUESTER);
		assertThatThrownBy(() -> escalations.overridePriority(ticket.id(), TicketPriority.P4, requester, "Test"))
				.isInstanceOf(SecurityException.class);
		assertThat(records(ticket)).isEmpty();
		assertThat(reload(ticket)).isEqualTo(ticket);
	}

	private Ticket create(Instant at, TicketUrgency urgency) {
		when(clock.instant()).thenReturn(at);
		var ticket = creation.create("requester-1", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.MANY_USERS, urgency, null, null);
		entities.flush();
		return ticket;
	}

	private Ticket reload(Ticket ticket) {
		entities.flush();
		entities.clear();
		return tickets.findForUpdate(ticket.id());
	}

	private List<String> records(Ticket ticket) {
		return database.queryForList("select priority from ticket_escalations where ticket_id = ?",
				String.class, ticket.id());
	}
}
