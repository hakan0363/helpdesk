package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.service.TicketCreationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** POST and GET /api/tickets/{id}/comments (HD-33; SR-14, NFR-03, CR-02). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:ticketcomments;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TicketCommentTests {
	private static final Instant CREATED_AT = Instant.parse("2026-12-01T09:00:00Z");
	private static final Instant CLOSED_AT = Instant.parse("2026-12-02T09:00:00Z");
	private static final Instant COMMENTED_AT = Instant.parse("2026-12-02T10:00:00Z");
	private static final String TEXT = "  Still broken.\nRoom B-12 ";

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper json;
	@Autowired TicketCreationService creation;
	@Autowired JdbcTemplate database;
	@Autowired EntityManager entities;
	@MockitoBean Clock clock;

	private UUID ticketId;

	/** A ticket of requester alice; given(...) puts it in a status with technician tech-1. */
	@BeforeEach
	void createTicket() {
		when(clock.instant()).thenReturn(CREATED_AT);
		ticketId = creation.create("alice", "Network", "Synthetic issue", TicketCategory.NETWORK,
				TicketImpact.MANY_USERS, TicketUrgency.HIGH, null, null).id();
		entities.flush();
		database.update("insert into technicians (id) values ('tech-1'), ('tech-2')");
		when(clock.instant()).thenReturn(COMMENTED_AT);
	}

	/** The last row is the requester of the ticket with another role: the user ID decides (CR-02). */
	@ParameterizedTest
	@CsvSource({"alice, REQUESTER", "tech-1, TECHNICIAN", "manager, IT_MANAGER", "alice, TECHNICIAN"})
	void permittedUserAddsACommentAndTheTicketStaysTheSame(String actor, String role) throws Exception {
		given("ASSIGNED");
		Map<String, Object> before = ticketRow();

		comment(actor, role, TEXT).andExpect(status().isCreated())
				.andExpect(jsonPath("$.author.id").value(actor))
				.andExpect(jsonPath("$.author.role").value(role))
				.andExpect(jsonPath("$.text").value(TEXT))
				.andExpect(jsonPath("$.createdAt").value("2026-12-02T10:00:00Z"));

		assertThat(comments()).containsExactly(new StoredComment(actor, role, TEXT, COMMENTED_AT));
		assertTicketUnchanged(before);
	}

	@Test
	void acceptsATextOfExactly1000Characters() throws Exception {
		given("ASSIGNED");
		String text = "a".repeat(1000);

		comment("alice", "REQUESTER", text).andExpect(status().isCreated());

		assertThat(comments()).containsExactly(new StoredComment("alice", "REQUESTER", text, COMMENTED_AT));
	}

	@ParameterizedTest
	@MethodSource("invalidBodies")
	void invalidTextIsABadRequestAndNothingIsStored(String body) throws Exception {
		given("ASSIGNED");
		Map<String, Object> before = ticketRow();

		mvc.perform(request(ticketId, body).header("X-Actor-Id", "alice").header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.text").isNotEmpty());

		assertNothingStored(before);
	}

	private static Stream<String> invalidBodies() {
		return Stream.of("{}", "{\"text\": \"\"}", "{\"text\": \"  \\n \"}",
				"{\"text\": \"" + "a".repeat(1001) + "\"}");
	}

	@Test
	void missingOrUnknownActorHeaderIsABadRequest() throws Exception {
		given("ASSIGNED");
		Map<String, Object> before = ticketRow();

		mvc.perform(request(ticketId, bodyOf(TEXT)).header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(request(ticketId, bodyOf(TEXT)).header("X-Actor-Id", "alice"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		comment("alice", "ADMIN", TEXT)
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());

		assertNothingStored(before);
	}

	@Test
	void textIsCheckedBeforeTheTicket() throws Exception {
		mvc.perform(request(UUID.randomUUID(), "{}").header("X-Actor-Id", "alice").header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest());
	}

	/** The first request shows that the endpoint exists, so the 404 comes from the unknown ticket id. */
	@Test
	void unknownTicketIsNotFound() throws Exception {
		given("ASSIGNED");
		comment("alice", "REQUESTER", TEXT).andExpect(status().isCreated());

		mvc.perform(request(UUID.randomUUID(), bodyOf(TEXT)).header("X-Actor-Id", "alice")
				.header("X-Actor-Role", "REQUESTER")).andExpect(status().isNotFound());
	}

	@Test
	void anotherRequesterGetsForbiddenAndNothingIsStored() throws Exception {
		given("ASSIGNED");
		Map<String, Object> before = ticketRow();

		comment("bob", "REQUESTER", TEXT).andExpect(status().isForbidden());

		assertNothingStored(before);
	}

	@Test
	void earlierTechnicianGetsForbiddenAfterAReassignment() throws Exception {
		given("ASSIGNED");
		reassignTo("tech-2");
		Map<String, Object> before = ticketRow();

		comment("tech-1", "TECHNICIAN", TEXT).andExpect(status().isForbidden());

		assertNothingStored(before);
		comment("tech-2", "TECHNICIAN", TEXT).andExpect(status().isCreated());
	}

	@ParameterizedTest
	@CsvSource({"alice, REQUESTER", "tech-1, TECHNICIAN", "manager, IT_MANAGER"})
	void closedTicketGetsConflictAndNothingIsStored(String actor, String role) throws Exception {
		given("CLOSED");
		Map<String, Object> before = ticketRow();

		comment(actor, role, TEXT).andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value("TICKET_CLOSED"));

		assertNothingStored(before);
	}

	@Test
	void permissionIsCheckedBeforeTheClosedStatus() throws Exception {
		given("CLOSED");

		comment("bob", "REQUESTER", TEXT).andExpect(status().isForbidden());
	}

	@Test
	void closedTicketAcceptsACommentAfterItIsReopened() throws Exception {
		given("CLOSED");
		comment("alice", "REQUESTER", TEXT).andExpect(status().isConflict());
		mvc.perform(post("/api/tickets/{id}/reopen", ticketId).header("X-Actor-Id", "alice")
				.header("X-Actor-Role", "REQUESTER")).andExpect(status().isOk());

		comment("alice", "REQUESTER", TEXT).andExpect(status().isCreated());

		assertThat(comments()).containsExactly(new StoredComment("alice", "REQUESTER", TEXT, COMMENTED_AT));
	}

	/** The last row is the requester of the ticket with another role: the user ID decides (CR-02). */
	@ParameterizedTest
	@CsvSource({"alice, REQUESTER", "tech-1, TECHNICIAN", "manager, IT_MANAGER", "alice, TECHNICIAN"})
	void permittedUserReadsEveryCommentOldestFirst(String actor, String role) throws Exception {
		given("ASSIGNED");
		comment("alice", "REQUESTER", TEXT).andExpect(status().isCreated());
		when(clock.instant()).thenReturn(COMMENTED_AT.plusSeconds(60));
		comment("tech-1", "TECHNICIAN", "I am on my way.").andExpect(status().isCreated());

		read(actor, role).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].author.id").value("alice"))
				.andExpect(jsonPath("$[0].author.role").value("REQUESTER"))
				.andExpect(jsonPath("$[0].text").value(TEXT))
				.andExpect(jsonPath("$[0].createdAt").value("2026-12-02T10:00:00Z"))
				.andExpect(jsonPath("$[1].author.id").value("tech-1"))
				.andExpect(jsonPath("$[1].author.role").value("TECHNICIAN"))
				.andExpect(jsonPath("$[1].text").value("I am on my way."))
				.andExpect(jsonPath("$[1].createdAt").value("2026-12-02T10:01:00Z"));
	}

	@Test
	void ticketWithoutCommentsGivesAnEmptyList() throws Exception {
		given("ASSIGNED");

		read("alice", "REQUESTER").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void commentsOfAnotherTicketAreNotShown() throws Exception {
		given("ASSIGNED");
		comment("alice", "REQUESTER", TEXT).andExpect(status().isCreated());
		UUID otherTicket = creation.create("alice", "Printer", "Synthetic issue", TicketCategory.NETWORK,
				TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null).id();
		entities.flush();

		mvc.perform(readRequest(otherTicket).header("X-Actor-Id", "alice").header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

	@ParameterizedTest
	@CsvSource({"alice, REQUESTER", "tech-1, TECHNICIAN", "manager, IT_MANAGER"})
	void commentsOfAClosedTicketStayReadable(String actor, String role) throws Exception {
		given("ASSIGNED");
		comment("alice", "REQUESTER", TEXT).andExpect(status().isCreated());
		given("CLOSED");

		read(actor, role).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].text").value(TEXT));
	}

	@Test
	void anotherRequesterMayNotReadTheComments() throws Exception {
		given("ASSIGNED");

		read("bob", "REQUESTER").andExpect(status().isForbidden());
	}

	/** The new technician also sees what was written before the reassignment. */
	@Test
	void onlyTheCurrentTechnicianReadsTheCommentsAfterAReassignment() throws Exception {
		given("ASSIGNED");
		comment("tech-1", "TECHNICIAN", TEXT).andExpect(status().isCreated());
		reassignTo("tech-2");

		read("tech-1", "TECHNICIAN").andExpect(status().isForbidden());
		read("tech-2", "TECHNICIAN").andExpect(status().isOk()).andExpect(jsonPath("$[0].text").value(TEXT));
	}

	@Test
	void readingWithAMissingOrUnknownActorHeaderIsABadRequest() throws Exception {
		given("ASSIGNED");

		mvc.perform(readRequest(ticketId).header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(readRequest(ticketId).header("X-Actor-Id", "alice"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		read("alice", "ADMIN")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
	}

	@Test
	void readingAnUnknownTicketIsNotFound() throws Exception {
		mvc.perform(readRequest(UUID.randomUUID()).header("X-Actor-Id", "alice").header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isNotFound());
	}

	private void given(String status) {
		entities.flush();
		database.update("update tickets set status = ?, assignee_id = 'tech-1', closed_at = ? where id = ?", status,
				"CLOSED".equals(status) ? CLOSED_AT.atOffset(ZoneOffset.UTC) : null, ticketId);
		entities.clear();
	}

	private void reassignTo(String technicianId) {
		database.update("update tickets set assignee_id = ? where id = ?", technicianId, ticketId);
		entities.clear();
	}

	private ResultActions comment(String actor, String role, String text) throws Exception {
		return mvc.perform(request(ticketId, bodyOf(text)).header("X-Actor-Id", actor).header("X-Actor-Role", role));
	}

	private static MockHttpServletRequestBuilder request(UUID id, String body) {
		return post("/api/tickets/{id}/comments", id).contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private ResultActions read(String actor, String role) throws Exception {
		return mvc.perform(readRequest(ticketId).header("X-Actor-Id", actor).header("X-Actor-Role", role));
	}

	private static MockHttpServletRequestBuilder readRequest(UUID id) {
		return get("/api/tickets/{id}/comments", id);
	}

	private String bodyOf(String text) throws Exception {
		return json.writeValueAsString(Map.of("text", text));
	}

	private void assertNothingStored(Map<String, Object> ticketBefore) {
		assertThat(comments()).isEmpty();
		assertTicketUnchanged(ticketBefore);
	}

	/** Status, deadline and every other column stay the same, and the history gets no entry. */
	private void assertTicketUnchanged(Map<String, Object> before) {
		assertThat(ticketRow()).isEqualTo(before);
		assertThat(database.queryForObject("select count(*) from ticket_history where ticket_id = ?", Integer.class,
				ticketId)).isZero();
	}

	private Map<String, Object> ticketRow() {
		entities.flush();
		return database.queryForMap("select * from tickets where id = ?", ticketId);
	}

	private List<StoredComment> comments() {
		entities.flush();
		return database.query("""
				select author_id, author_role, text, created_at
				from ticket_comments where ticket_id = ? order by created_at
				""", (row, index) -> new StoredComment(row.getString(1), row.getString(2), row.getString(3),
				row.getTimestamp(4).toInstant()), ticketId);
	}

	private record StoredComment(String authorId, String authorRole, String text, Instant createdAt) {
	}
}
