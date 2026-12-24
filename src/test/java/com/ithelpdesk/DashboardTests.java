package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.service.EscalationService;
import com.ithelpdesk.service.TicketAssignmentService;
import com.ithelpdesk.service.TicketCreationService;
import com.ithelpdesk.service.TicketStatusService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:dashboard;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DashboardTests {
	private static final String PATH = "/api/dashboard";
	private static final Instant START = Instant.parse("2026-12-01T08:00:00Z");
	private static final User MANAGER = new User("manager", Role.IT_MANAGER);
	private static final User TECH = new User("alpha", Role.TECHNICIAN);
	private static final User OWNER = new User("owner", Role.REQUESTER);

	@Autowired MockMvc mvc;
	@Autowired JdbcTemplate db;
	@Autowired TicketCreationService creation;
	@Autowired TicketAssignmentService assignments;
	@Autowired TicketStatusService statuses;
	@Autowired EscalationService escalations;
	@MockitoBean Clock clock;

	@BeforeEach
	void setup() {
		at(0);
		db.update("insert into technicians (id) values ('alpha'), ('beta')");
		db.update("insert into technician_categories (technician_id, category) values ('alpha','NETWORK'), ('beta','NETWORK')");
	}

	@Test
	void countsMissedCyclesButListsEachAffectedTicketOnlyOnce() throws Exception {
		UUID once = assigned();
		UUID twice = assigned();
		open(TicketImpact.SINGLE_USER); // P3 stays within its 24-hour deadline.
		at(7);
		change(once, TicketStatus.IN_PROGRESS, TECH);
		resolve(twice);
		change(twice, TicketStatus.REOPENED, OWNER);
		at(14);
		dashboard().andExpect(jsonPath("$.totalBreaches").value(3))
				.andExpect(jsonPath("$.breachedTickets[*].id", containsInAnyOrder(once.toString(), twice.toString())))
				.andExpect(jsonPath("$.breachedTickets[?(@.id == '" + once + "')].breachCount", containsInAnyOrder(1)))
				.andExpect(jsonPath("$.breachedTickets[?(@.id == '" + twice + "')].breachCount", containsInAnyOrder(2)));
	}

	@Test
	void persistsAnUnansweredMissOnceAndKeepsItAfterWorkStarts() throws Exception {
		UUID id = assigned();
		at(6);
		dashboard().andExpect(jsonPath("$.totalBreaches").value(0))
				.andExpect(jsonPath("$.breachedTickets").isEmpty());
		when(clock.instant()).thenReturn(START.plusSeconds(6 * 3600 + 1));
		dashboard().andExpect(jsonPath("$.totalBreaches").value(1))
				.andExpect(jsonPath("$.breachedTickets[0].id").value(id.toString()))
				.andExpect(jsonPath("$.overdueTickets[0].id").value(id.toString()));
		at(8);
		dashboard().andExpect(jsonPath("$.totalBreaches").value(1));
		assertThat(db.queryForObject("select count(*) from sla_breaches", Integer.class)).isOne();
		change(id, TicketStatus.IN_PROGRESS, TECH);
		dashboard().andExpect(jsonPath("$.overdueTickets").isEmpty())
				.andExpect(jsonPath("$.totalBreaches").value(1))
				.andExpect(jsonPath("$.breachedTickets[0].id").value(id.toString()))
				.andExpect(jsonPath("$.breachedTickets[0].status").value("IN_PROGRESS"));
	}

	@Test
	void recordsAllPrioritiesEvenWhenOnlyP1AndP2Escalate() throws Exception {
		open(TicketImpact.MANY_USERS);
		open(TicketImpact.GROUP);
		open(TicketImpact.SINGLE_USER);
		creation.create(OWNER.id(), "Network", "Synthetic outage", TicketCategory.NETWORK,
				TicketImpact.SINGLE_USER, TicketUrgency.LOW, null, null);
		at(73);
		dashboard().andExpect(jsonPath("$.totalBreaches").value(4))
				.andExpect(jsonPath("$.breachedTickets[*].priority", containsInAnyOrder("P1", "P2", "P3", "P4")))
				.andExpect(jsonPath("$.escalatedTickets.length()").value(2));
		assertThat(db.queryForObject("select count(*) from sla_breaches", Integer.class)).isEqualTo(4);
	}

	@Test
	void countsAllStatusesAndActiveWorkIncludingIdleTechnicians() throws Exception {
		UUID closed = assigned();
		resolve(closed);
		change(closed, TicketStatus.CLOSED, OWNER);
		resolve(assigned());
		change(assigned(), TicketStatus.IN_PROGRESS, TECH);
		assigned();
		assigned();
		open(TicketImpact.GROUP);
		dashboard().andExpect(jsonPath("$.statusCounts.OPEN").value(1))
				.andExpect(jsonPath("$.statusCounts.ASSIGNED").value(2))
				.andExpect(jsonPath("$.statusCounts.IN_PROGRESS").value(1))
				.andExpect(jsonPath("$.statusCounts.RESOLVED").value(1))
				.andExpect(jsonPath("$.statusCounts.CLOSED").value(1))
				.andExpect(jsonPath("$.statusCounts.REOPENED").value(0))
				.andExpect(jsonPath("$.activeTicketsByTechnician.alpha").value(3))
				.andExpect(jsonPath("$.activeTicketsByTechnician.beta").value(0))
				.andExpect(jsonPath("$.waitingTickets.length()").value(3));
	}

	@Test
	void p2IsOverdueOnlyAfterTheDeadlineAndBeforeWorkStarts() throws Exception {
		at(2); // 10:00
		UUID id = assigned();
		at(8);
		dashboard().andExpect(jsonPath("$.overdueTickets").isEmpty())
				.andExpect(jsonPath("$.escalatedTickets").isEmpty());
		when(clock.instant()).thenReturn(START.plusSeconds(8 * 3600 + 1));
		dashboard().andExpect(jsonPath("$.overdueTickets[0].id").value(id.toString()))
				.andExpect(jsonPath("$.escalatedTickets[0].id").value(id.toString()));
		change(id, TicketStatus.IN_PROGRESS, TECH);
		dashboard().andExpect(jsonPath("$.overdueTickets").isEmpty())
				.andExpect(jsonPath("$.escalatedTickets").isEmpty())
				.andExpect(jsonPath("$.waitingTickets").isEmpty());
	}

	@Test
	void sortsEscalationsByPriorityThenDeadlineAndKeepsP3OnlyInOverdue() throws Exception {
		UUID p3 = open(TicketImpact.SINGLE_USER);
		UUID p2 = open(TicketImpact.GROUP);
		at(8);
		UUID first = open(TicketImpact.MANY_USERS);
		at(9);
		UUID second = open(TicketImpact.MANY_USERS);
		at(25);
		dashboard().andExpect(jsonPath("$.overdueTickets[*].id", containsInAnyOrder(
						p3.toString(), p2.toString(), first.toString(), second.toString())))
				.andExpect(jsonPath("$.escalatedTickets.length()").value(3))
				.andExpect(jsonPath("$.escalatedTickets[0].id").value(first.toString()))
				.andExpect(jsonPath("$.escalatedTickets[1].id").value(second.toString()))
				.andExpect(jsonPath("$.escalatedTickets[2].id").value(p2.toString()));
		assertThat(db.queryForObject("select count(*) from ticket_escalations", Integer.class)).isEqualTo(3);
	}

	@Test
	void reassignmentAndOverrideKeepWaitingTimeButDoNotUndoTheResponse() throws Exception {
		UUID first = open(TicketImpact.GROUP);
		at(1);
		UUID second = open(TicketImpact.GROUP);
		at(2);
		assignments.assign(first, TECH.id(), MANAGER);
		change(first, TicketStatus.IN_PROGRESS, TECH);
		at(4);
		assignments.assign(first, "beta", MANAGER);
		escalations.overridePriority(first, TicketPriority.P1, MANAGER, "Lab outage");
		at(5);
		dashboard().andExpect(jsonPath("$.waitingTickets[0].id").value(first.toString()))
				.andExpect(jsonPath("$.waitingTickets[0].waitingSince").value(START.toString()))
				.andExpect(jsonPath("$.waitingTickets[0].waitingSeconds").value(18000))
				.andExpect(jsonPath("$.waitingTickets[1].id").value(second.toString()))
				.andExpect(jsonPath("$.overdueTickets").isEmpty());
	}

	@Test
	void waitsFromTheLatestReopenRatherThanOriginalCreation() throws Exception {
		UUID id = assigned();
		resolve(id);
		at(49);
		UUID older = open(TicketImpact.GROUP);
		at(50);
		change(id, TicketStatus.REOPENED, OWNER);
		at(51);
		dashboard().andExpect(jsonPath("$.waitingTickets[0].id").value(older.toString()))
				.andExpect(jsonPath("$.waitingTickets[1].id").value(id.toString()))
				.andExpect(jsonPath("$.waitingTickets[1].waitingSeconds").value(3600))
				.andExpect(jsonPath("$.statusCounts.REOPENED").value(1));
	}

	@ParameterizedTest
	@ValueSource(strings = {"REQUESTER", "TECHNICIAN"})
	void refusesNonManagersBeforeRecordingEscalationsOrBreaches(String role) throws Exception {
		open(TicketImpact.MANY_USERS);
		at(2);
		mvc.perform(get(PATH).header("X-Actor-Id", "other").header("X-Actor-Role", role))
				.andExpect(status().isForbidden());
		assertThat(db.queryForObject("select count(*) from ticket_escalations", Integer.class)).isZero();
		assertThat(db.queryForObject("select count(*) from sla_breaches", Integer.class)).isZero();
	}

	@Test
	void validatesActorHeaders() throws Exception {
		open(TicketImpact.MANY_USERS);
		at(2);
		mvc.perform(get(PATH).header("X-Actor-Role", "IT_MANAGER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(get(PATH).header("X-Actor-Id", "manager"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		mvc.perform(get(PATH).header("X-Actor-Id", "manager").header("X-Actor-Role", "ADMIN"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		assertThat(db.queryForObject("select count(*) from sla_breaches", Integer.class)).isZero();
	}

	private void at(int hours) {
		when(clock.instant()).thenReturn(START.plusSeconds(hours * 3600L));
	}

	private UUID open(TicketImpact impact) {
		return creation.create(OWNER.id(), "Network", "Synthetic outage", TicketCategory.NETWORK,
				impact, TicketUrgency.HIGH, null, null).id();
	}

	private UUID assigned() {
		UUID id = open(TicketImpact.GROUP);
		assignments.assign(id, TECH.id(), MANAGER);
		return id;
	}

	private void resolve(UUID id) {
		change(id, TicketStatus.IN_PROGRESS, TECH);
		change(id, TicketStatus.RESOLVED, TECH);
	}

	private void change(UUID id, TicketStatus target, User actor) {
		statuses.changeStatus(id, target, TransitionReason.STANDARD, actor);
	}

	private ResultActions dashboard() throws Exception {
		return mvc.perform(get(PATH).header("X-Actor-Id", MANAGER.id()).header("X-Actor-Role", MANAGER.role().name()))
				.andExpect(status().isOk());
	}
}
