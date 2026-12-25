package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** POST /api/tickets/{id}/reopen (HD-64; SR-13, SR-05, SR-06, SR-07, SR-09, NFR-03). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ticketreopen;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TicketReopenEndpointTests {
	private static final Instant CREATED_AT = Instant.parse("2026-12-01T09:00:00Z");
	private static final Instant CLOSED_AT = Instant.parse("2026-12-02T09:00:00Z");
	private static final Instant WINDOW_END = CLOSED_AT.plus(Duration.ofHours(240));

	@Autowired MockMvc mvc;
	@Autowired TicketCreationService creation;
	@Autowired JdbcTemplate database;
	@Autowired EntityManager entities;
	@MockitoBean Clock clock;

	private UUID ticketId;

	/** A P1 ticket (response time one hour) of requester alice; given(...) puts it in a status with tech-1. */
	@BeforeEach
	void createTicket() {
		when(clock.instant()).thenReturn(CREATED_AT);
		ticketId = creation.create("alice", "Network", "Synthetic issue", TicketCategory.NETWORK,
				TicketImpact.MANY_USERS, TicketUrgency.HIGH, null, null).id();
		entities.flush();
		database.update("insert into technicians (id) values ('tech-1')");
		when(clock.instant()).thenReturn(CLOSED_AT.plusSeconds(3600));
	}

	@ParameterizedTest
	@ValueSource(strings = {"RESOLVED", "CLOSED"})
	void originalRequesterReopensTheTicketWithANewDeadlineAndNoAssignee(String from) throws Exception {
		given(from);

		reopen("alice", "REQUESTER").andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(ticketId.toString()))
				.andExpect(jsonPath("$.status").value("REOPENED"));

		Map<String, Object> stored = ticketRow();
		assertThat(stored.get("status")).isEqualTo("REOPENED");
		assertThat(stored.get("assignee_id")).isNull();
		assertThat(stored.get("closed_at")).isNull();
		assertThat(stored.get("reopen_count")).isEqualTo(1);
		assertThat(stored.get("response_recorded")).isEqualTo(false);
		assertThat(instant("response_cycle_started_at")).isEqualTo(CLOSED_AT.plusSeconds(3600));
		assertThat(instant("response_deadline_at")).isEqualTo(CLOSED_AT.plusSeconds(7200));
	}

	@Test
	void reopeningAddsOneStatusAndOneAssignmentEntryToTheHistory() throws Exception {
		given("RESOLVED");

		reopen("alice", "REQUESTER").andExpect(status().isOk());

		assertThat(history()).containsExactly(
				"STATUS RESOLVED -> REOPENED by alice REQUESTER",
				"ASSIGNMENT tech-1 -> null by alice REQUESTER");
	}

	/** One reopen from RESOLVED and one from CLOSED use up the shared limit of two. */
	@ParameterizedTest
	@ValueSource(strings = {"RESOLVED", "CLOSED"})
	void thirdReopenIsRejectedWhateverTheEarlierOnesStartedFrom(String third) throws Exception {
		given("RESOLVED");
		reopen("alice", "REQUESTER").andExpect(status().isOk());
		given("CLOSED");
		reopen("alice", "REQUESTER").andExpect(status().isOk());
		given(third);
		Map<String, Object> before = ticketRow();
		List<String> historyBefore = history();

		reopen("alice", "REQUESTER").andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value("LIMIT_REACHED"));

		assertThat(ticketRow()).isEqualTo(before);
		assertThat(history()).isEqualTo(historyBefore);
	}

	@Test
	void closedTicketIsReopenedExactly240HoursAfterClosing() throws Exception {
		given("CLOSED");
		when(clock.instant()).thenReturn(WINDOW_END);

		reopen("alice", "REQUESTER").andExpect(status().isOk());
	}

	@Test
	void closedTicketIsNotReopenedOneSecondAfterTheWindow() throws Exception {
		given("CLOSED");
		when(clock.instant()).thenReturn(WINDOW_END.plusSeconds(1));
		Map<String, Object> before = ticketRow();

		reopen("alice", "REQUESTER").andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value("WINDOW_EXPIRED"));

		assertUnchanged(before);
	}

	@ParameterizedTest
	@ValueSource(strings = {"OPEN", "ASSIGNED", "IN_PROGRESS", "REOPENED"})
	void ticketThatIsNotResolvedOrClosedGetsConflictAndNothingChanges(String from) throws Exception {
		given(from);
		Map<String, Object> before = ticketRow();

		reopen("alice", "REQUESTER").andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value("INVALID_STATUS_TRANSITION"));

		assertUnchanged(before);
	}

	@ParameterizedTest
	@CsvSource({"bob, REQUESTER", "tech-1, TECHNICIAN", "manager, IT_MANAGER"})
	void userWhoIsNotTheOriginalRequesterGetsForbiddenAndNothingChanges(String actor, String role) throws Exception {
		given("RESOLVED");
		Map<String, Object> before = ticketRow();

		reopen(actor, role).andExpect(status().isForbidden());

		assertUnchanged(before);
	}

	/** HD-74 (SR-17): the requester is recognised by the user ID, whatever their role is. */
	@ParameterizedTest
	@CsvSource({
			"RESOLVED, tech-2,  TECHNICIAN",
			"CLOSED,   tech-2,  TECHNICIAN",
			"RESOLVED, manager, IT_MANAGER",
			"CLOSED,   manager, IT_MANAGER"
	})
	void requesterWithAnotherRoleReopensTheirOwnTicket(String from, String requester, String role) throws Exception {
		given(from);
		database.update("update tickets set requester_id = ? where id = ?", requester, ticketId);

		reopen(requester, role).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REOPENED"));
	}

	@Test
	void missingOrUnknownActorHeaderIsABadRequest() throws Exception {
		given("RESOLVED");
		Map<String, Object> before = ticketRow();

		mvc.perform(post(path(ticketId)).header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(post(path(ticketId)).header("X-Actor-Id", "alice"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		reopen("alice", "ADMIN")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());

		assertUnchanged(before);
	}

	/** The first request shows that the endpoint exists, so the 404 comes from the unknown ticket id. */
	@Test
	void unknownTicketIsNotFound() throws Exception {
		given("RESOLVED");
		reopen("alice", "REQUESTER").andExpect(status().isOk());

		mvc.perform(post(path(UUID.randomUUID())).header("X-Actor-Id", "alice").header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isNotFound());
	}

	private void given(String status) {
		entities.flush();
		database.update("update tickets set status = ?, assignee_id = 'tech-1', closed_at = ? where id = ?", status,
				"CLOSED".equals(status) ? CLOSED_AT.atOffset(ZoneOffset.UTC) : null, ticketId);
		entities.clear();
	}

	private ResultActions reopen(String actor, String role) throws Exception {
		return mvc.perform(post(path(ticketId)).header("X-Actor-Id", actor).header("X-Actor-Role", role));
	}

	private static String path(UUID id) {
		return "/api/tickets/" + id + "/reopen";
	}

	private void assertUnchanged(Map<String, Object> before) {
		assertThat(ticketRow()).isEqualTo(before);
		assertThat(history()).isEmpty();
	}

	private Map<String, Object> ticketRow() {
		entities.flush();
		return database.queryForMap("select * from tickets where id = ?", ticketId);
	}

	private Instant instant(String column) {
		return database.queryForObject("select " + column + " from tickets where id = ?",
				(row, index) -> row.getTimestamp(1).toInstant(), ticketId);
	}

	private List<String> history() {
		return database.query("""
				select change_type, old_value, new_value, actor_id, actor_role
				from ticket_history where ticket_id = ? order by id
				""", (row, index) -> "%s %s -> %s by %s %s".formatted(row.getString(1), row.getString(2),
				row.getString(3), row.getString(4), row.getString(5)), ticketId);
	}
}
