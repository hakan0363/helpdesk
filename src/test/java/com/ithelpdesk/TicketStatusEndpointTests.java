package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.service.TicketCreationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** POST /api/tickets/{id}/status: start work, resolve and close (HD-57; SR-05, SR-06, NFR-03). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ticketstatus;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TicketStatusEndpointTests {
	private static final Instant START = Instant.parse("2026-12-23T09:00:00Z");
	private static final Instant CHANGED_AT = START.plusSeconds(1800);

	@Autowired MockMvc mvc;
	@Autowired TicketCreationService creation;
	@Autowired JdbcTemplate database;
	@Autowired EntityManager entities;
	@MockitoBean Clock clock;

	private UUID ticketId;

	/** The ticket belongs to requester alice; given(...) puts it in a status with technician tech-1. */
	@BeforeEach
	void createTicket() {
		when(clock.instant()).thenReturn(START);
		ticketId = creation.create("alice", "Network", "Synthetic issue", TicketCategory.NETWORK,
				TicketImpact.MANY_USERS, TicketUrgency.HIGH, null, null).id();
		entities.flush();
		database.update("insert into technicians (id) values ('tech-1'), ('tech-2')");
		when(clock.instant()).thenReturn(CHANGED_AT);
	}

	@ParameterizedTest
	@CsvSource({
			"ASSIGNED,    IN_PROGRESS, tech-1, TECHNICIAN",
			"IN_PROGRESS, RESOLVED,    tech-1, TECHNICIAN",
			"RESOLVED,    CLOSED,      alice,  REQUESTER"
	})
	void permittedUserMovesTheTicketForward(String from, String to, String actor, String role) throws Exception {
		given(from);

		change(to, actor, role).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value(to));

		assertThat(storedStatus()).isEqualTo(to);
		assertThat(historyEntries()).isOne();
	}

	/** HD-74 (SR-17): the requester is recognised by the user ID, whatever their role is. */
	@ParameterizedTest
	@CsvSource({"tech-2, TECHNICIAN", "manager, IT_MANAGER"})
	void requesterWithAnotherRoleClosesTheirOwnTicket(String requester, String role) throws Exception {
		given("RESOLVED");
		database.update("update tickets set requester_id = ? where id = ?", requester, ticketId);

		change("CLOSED", requester, role).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("CLOSED"));

		assertThat(storedStatus()).isEqualTo("CLOSED");
	}

	/** HD-74 (SR-17): creating a ticket for alice does not make the IT manager its requester. */
	@Test
	void onlyTheRequesterClosesATicketThatTheItManagerCreatedForThem() throws Exception {
		given("RESOLVED");
		database.update("update tickets set creator_id = 'manager', creator_role = 'IT_MANAGER' where id = ?", ticketId);

		change("CLOSED", "manager", "IT_MANAGER").andExpect(status().isForbidden());
		assertUnchanged("RESOLVED");

		change("CLOSED", "alice", "REQUESTER").andExpect(status().isOk());
		assertThat(storedStatus()).isEqualTo("CLOSED");
	}

	@Test
	void closingStoresTheClosingTime() throws Exception {
		given("RESOLVED");

		change("CLOSED", "alice", "REQUESTER").andExpect(status().isOk());

		assertThat(closedAt()).isEqualTo(CHANGED_AT);
	}

	@Test
	void resolvingDoesNotStoreAClosingTime() throws Exception {
		given("IN_PROGRESS");

		change("RESOLVED", "tech-1", "TECHNICIAN").andExpect(status().isOk());

		assertThat(closedAt()).isNull();
	}

	@ParameterizedTest
	@CsvSource({
			"ASSIGNED,    IN_PROGRESS, tech-2,  TECHNICIAN",
			"ASSIGNED,    IN_PROGRESS, tech-1,  REQUESTER",
			"ASSIGNED,    IN_PROGRESS, manager, IT_MANAGER",
			"IN_PROGRESS, RESOLVED,    tech-2,  TECHNICIAN",
			"IN_PROGRESS, RESOLVED,    alice,   REQUESTER",
			"RESOLVED,    CLOSED,      bob,     REQUESTER",
			"RESOLVED,    CLOSED,      tech-1,  TECHNICIAN",
			"RESOLVED,    CLOSED,      manager, IT_MANAGER"
	})
	void userWithoutPermissionGetsForbiddenAndNothingChanges(String from, String to, String actor, String role)
			throws Exception {
		given(from);

		change(to, actor, role).andExpect(status().isForbidden());

		assertUnchanged(from);
	}

	@ParameterizedTest
	@CsvSource({
			"ASSIGNED,    RESOLVED,    tech-1, TECHNICIAN",
			"IN_PROGRESS, IN_PROGRESS, tech-1, TECHNICIAN",
			"RESOLVED,    IN_PROGRESS, tech-1, TECHNICIAN",
			"IN_PROGRESS, CLOSED,      alice,  REQUESTER",
			"CLOSED,      CLOSED,      alice,  REQUESTER"
	})
	void transitionThatIsNotAllowedGetsConflictAndNothingChanges(String from, String to, String actor, String role)
			throws Exception {
		given(from);

		change(to, actor, role).andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value("INVALID_STATUS_TRANSITION"));

		assertUnchanged(from);
	}

	/** Each actor here has the SR-06 permission for the target, so only the target status is wrong. */
	@ParameterizedTest
	@CsvSource({
			"RESOLVED, REOPENED, alice,   REQUESTER",
			"ASSIGNED, ASSIGNED, manager, IT_MANAGER",
			"ASSIGNED, OPEN,     manager, IT_MANAGER",
			"ASSIGNED, DONE,     tech-1,  TECHNICIAN"
	})
	void otherTargetStatusIsABadRequestAndNothingChanges(String from, String to, String actor, String role)
			throws Exception {
		given(from);

		change(to, actor, role).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.status").exists());

		assertUnchanged(from);
	}

	@ParameterizedTest
	@ValueSource(strings = {"{}", "{\"status\": null}", "{\"status\": \" \"}"})
	void missingStatusIsABadRequest(String body) throws Exception {
		given("ASSIGNED");

		mvc.perform(post(path(ticketId)).contentType(MediaType.APPLICATION_JSON).content(body)
						.header("X-Actor-Id", "tech-1").header("X-Actor-Role", "TECHNICIAN"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.status").exists());

		assertUnchanged("ASSIGNED");
	}

	@Test
	void missingOrUnknownActorHeaderIsABadRequest() throws Exception {
		given("ASSIGNED");

		mvc.perform(post(path(ticketId)).contentType(MediaType.APPLICATION_JSON).content(body("IN_PROGRESS"))
						.header("X-Actor-Role", "TECHNICIAN"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(post(path(ticketId)).contentType(MediaType.APPLICATION_JSON).content(body("IN_PROGRESS"))
						.header("X-Actor-Id", "tech-1"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		change("IN_PROGRESS", "tech-1", "ADMIN")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());

		assertUnchanged("ASSIGNED");
	}

	/** The first request shows that the endpoint exists, so the 404 comes from the unknown ticket id. */
	@Test
	void unknownTicketIsNotFound() throws Exception {
		given("ASSIGNED");
		change("IN_PROGRESS", "tech-1", "TECHNICIAN").andExpect(status().isOk());

		change(UUID.randomUUID(), "IN_PROGRESS", "tech-1", "TECHNICIAN").andExpect(status().isNotFound());
	}

	private void given(String status) {
		database.update("update tickets set status = ?, assignee_id = 'tech-1' where id = ?", status, ticketId);
		entities.clear();
	}

	private ResultActions change(String to, String actor, String role) throws Exception {
		return change(ticketId, to, actor, role);
	}

	private ResultActions change(UUID id, String to, String actor, String role) throws Exception {
		return mvc.perform(post(path(id)).contentType(MediaType.APPLICATION_JSON).content(body(to))
				.header("X-Actor-Id", actor).header("X-Actor-Role", role));
	}

	private static String path(UUID id) {
		return "/api/tickets/" + id + "/status";
	}

	private static String body(String status) {
		return "{\"status\": \"" + status + "\"}";
	}

	private void assertUnchanged(String status) {
		assertThat(storedStatus()).isEqualTo(status);
		assertThat(historyEntries()).isZero();
	}

	private String storedStatus() {
		entities.flush();
		return database.queryForObject("select status from tickets where id = ?", String.class, ticketId);
	}

	private int historyEntries() {
		entities.flush();
		return database.queryForObject("select count(*) from ticket_history where ticket_id = ?", Integer.class,
				ticketId);
	}

	private Instant closedAt() {
		entities.flush();
		var stored = database.queryForObject("select closed_at from tickets where id = ?", Timestamp.class, ticketId);
		return stored == null ? null : stored.toInstant();
	}
}
