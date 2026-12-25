package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TicketCreationTests {
	private static final Instant CREATED_AT = Instant.parse("2026-12-04T10:00:00Z");
	private static final String ACTOR_ID = "X-Actor-Id";
	private static final String ACTOR_ROLE = "X-Actor-Role";
	private static final String FOR_USER = "forUserId";

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper json;
	@Autowired JdbcTemplate jdbc;

	@Test
	void createsOpenP3TicketAndStoresTheActorAsRequesterAndTime() throws Exception {
		String requester = newRequester();
		var request = validRequest();
		String firstId = createNetworkTicket(request, requester);
		String secondId = createNetworkTicket(request, requester);
		assertThat(firstId).isNotEqualTo(secondId);

		Instant storedCreationTime = jdbc.queryForObject("""
				select requester_id, status, priority, category, location, phone, created_at
				from tickets where id = ?
				""", (row, index) -> {
					assertThat(row.getString("requester_id")).isEqualTo(requester);
					assertThat(row.getString("status")).isEqualTo("OPEN");
					assertThat(row.getString("priority")).isEqualTo("P3");
					assertThat(row.getString("category")).isEqualTo("NETWORK");
					assertThat(row.getString("location")).isNull();
					assertThat(row.getString("phone")).isNull();
					return row.getObject("created_at", OffsetDateTime.class).toInstant();
				}, UUID.fromString(firstId));
		assertThat(storedCreationTime).isEqualTo(CREATED_AT);
	}

	@ParameterizedTest
	@ValueSource(strings = {"REQUESTER", "TECHNICIAN", "IT_MANAGER"})
	void acceptsEveryValidRoleAndStoresTheActorAsRequester(String role) throws Exception {
		// HD-69 has no role check; the 403 and creating on behalf of another user come with CR-02.
		String requester = newRequester();
		var response = mvc.perform(asActor(requester, role, validRequest()))
				.andExpect(status().isCreated())
				.andReturn().getResponse();
		String id = json.readTree(response.getContentAsString()).path("id").asText();
		assertThat(jdbc.queryForObject("select requester_id from tickets where id = ?", String.class,
				UUID.fromString(id))).isEqualTo(requester);
	}

	@Test
	void exposesTheFirstResponseDeadlineForANewP2Ticket() throws Exception {
		var request = validRequest();
		request.put("impact", "Many users");
		request.put("urgency", "Medium");

		submit(request).andExpect(status().isCreated())
				.andExpect(jsonPath("$.priority").value("P2"))
				.andExpect(jsonPath("$.responseDeadlineAt").value("2026-12-04T16:00:00Z"));
	}

	@ParameterizedTest
	@CsvSource({
			"Many users, High, P1",
			"Many users, Medium, P2",
			"Many users, Low, P3",
			"Group, High, P2",
			"Group, Medium, P3",
			"Group, Low, P3",
			"Single user, High, P3",
			"Single user, Medium, P4",
			"Single user, Low, P4"
	})
	void derivesPriorityFromTheDecisionTable(String impact, String urgency, String priority) throws Exception {
		var request = validRequest();
		request.put("impact", impact);
		request.put("urgency", urgency);
		submit(request).andExpect(status().isCreated()).andExpect(jsonPath("$.priority").value(priority));
	}

	@ParameterizedTest
	@ValueSource(strings = {"title", "description", "category", "impact", "urgency"})
	void rejectsMissingRequiredFieldWithoutStoringTheTicket(String field) throws Exception {
		var request = validRequest();
		request.remove(field);
		assertRejected(asActor(newRequester(), "REQUESTER", request), field);
	}

	@Test
	void rejectsAMissingActorIdWithoutStoringTheTicket() throws Exception {
		var builder = jsonPost(validRequest()).header(ACTOR_ROLE, "REQUESTER");
		assertRejected(builder, ACTOR_ID);
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "   "})
	void rejectsABlankActorIdWithoutStoringTheTicket(String actorId) throws Exception {
		assertRejected(asActor(actorId, "REQUESTER", validRequest()), ACTOR_ID);
	}

	@Test
	void rejectsTwoActorIdsWithoutStoringTheTicket() throws Exception {
		var builder = jsonPost(validRequest()).header(ACTOR_ID, "alice", "bob").header(ACTOR_ROLE, "REQUESTER");
		assertRejected(builder, ACTOR_ID);
	}

	@Test
	void rejectsAMissingActorRoleWithoutStoringTheTicket() throws Exception {
		var builder = jsonPost(validRequest()).header(ACTOR_ID, newRequester());
		assertRejected(builder, ACTOR_ROLE);
	}

	@Test
	void rejectsAnUnknownActorRoleWithoutStoringTheTicket() throws Exception {
		assertRejected(asActor(newRequester(), "STUDENT", validRequest()), ACTOR_ROLE);
	}

	@Test
	void rejectsARequesterIdInTheBodyWithoutStoringTheTicket() throws Exception {
		var request = validRequest();
		request.put("requesterId", "someone-else");
		assertRejected(asActor(newRequester(), "REQUESTER", request), "requesterId");
	}

	@ParameterizedTest
	@ValueSource(strings = {"Hardware", "Printer"})
	void requiresLocationForPhysicalDevices(String category) throws Exception {
		String requester = newRequester();
		var request = validRequest();
		request.put("category", category);
		assertRejected(asActor(requester, "REQUESTER", request), "location");
		request.put("location", "   ");
		assertRejected(asActor(requester, "REQUESTER", request), "location");
		request.put("location", "Lab A");
		mvc.perform(asActor(requester, "REQUESTER", request)).andExpect(status().isCreated());
		assertThat(jdbc.queryForObject("select location from tickets where requester_id = ?",
				String.class, requester)).isEqualTo("Lab A");
	}

	@Test
	void rejectsUnsupportedCategoryWithoutStoringTheTicket() throws Exception {
		var request = validRequest();
		request.put("category", "Unsupported");
		assertRejected(asActor(newRequester(), "REQUESTER", request), "category");
	}

	// HD-73 (SR-17, CR-02): creating a ticket for another user and recording its creator.

	@ParameterizedTest
	@ValueSource(strings = {"REQUESTER", "TECHNICIAN", "IT_MANAGER"})
	void storesTheActorAsRequesterAndCreatorWithoutForUserIdOrWithTheirOwnId(String role) throws Exception {
		String actor = newRequester();
		String withoutField = createdId(asActor(actor, role, validRequest()));
		var ownId = validRequest();
		ownId.put(FOR_USER, actor);
		String withOwnId = createdId(asActor(actor, role, ownId));
		for (String id : List.of(withoutField, withOwnId)) {
			assertStored(id, actor, actor, role);
		}
	}

	@Test
	void itManagerCreatesATicketForAnotherUserWithTheUsualStatusPriorityAndDeadline() throws Exception {
		String manager = newManager();
		String user = newRequester();
		var request = validRequest();
		request.put(FOR_USER, user);
		var response = mvc.perform(asActor(manager, "IT_MANAGER", request))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("OPEN"))
				.andExpect(jsonPath("$.priority").value("P3"))
				.andExpect(jsonPath("$.responseDeadlineAt").value("2026-12-05T10:00:00Z"))
				.andReturn().getResponse();
		String id = json.readTree(response.getContentAsString()).path("id").asText();
		assertStored(id, user, manager, "IT_MANAGER");
	}

	@ParameterizedTest
	@ValueSource(strings = {"REQUESTER", "TECHNICIAN"})
	void rejectsAnotherUsersIdFromARequesterOrTechnicianBeforeTheFieldErrors(String role) throws Exception {
		var request = validRequest();
		request.put(FOR_USER, "someone-else");
		assertForbidden(asActor(newRequester(), role, request));
		request.remove("title");
		assertForbidden(asActor(newRequester(), role, request));
	}

	@Test
	void rejectsAMissingFieldWhenTheItManagerCreatesForAnotherUser() throws Exception {
		var request = validRequest();
		request.put(FOR_USER, newRequester());
		request.remove("title");
		assertRejected(asActor(newManager(), "IT_MANAGER", request), "title");
	}

	@ParameterizedTest
	@CsvSource({"'', IT_MANAGER", "'   ', IT_MANAGER", "'', REQUESTER", "'   ', TECHNICIAN"})
	void rejectsABlankForUserIdWithoutStoringTheTicket(String forUserId, String role) throws Exception {
		var request = validRequest();
		request.put(FOR_USER, forUserId);
		assertRejected(asActor(newRequester(), role, request), FOR_USER);
	}

	// Review of PR #65: forUserId is stripped like X-Actor-Id.
	@Test
	void itManagerStoresTheStrippedForUserIdSoTheUserSeesTheTicket() throws Exception {
		String manager = newManager();
		String user = newRequester();
		var request = validRequest();
		request.put(FOR_USER, "  " + user + " ");
		String id = createdId(asActor(manager, "IT_MANAGER", request));
		assertStored(id, user, manager, "IT_MANAGER");
		mvc.perform(get("/api/tickets/" + id).header(ACTOR_ID, user).header(ACTOR_ROLE, "REQUESTER"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.requesterId").value(user));
	}

	@ParameterizedTest
	@ValueSource(strings = {"REQUESTER", "TECHNICIAN"})
	void ownIdWithSpacesInForUserIdCreatesTheTicketForTheActor(String role) throws Exception {
		String actor = newRequester();
		var request = validRequest();
		request.put(FOR_USER, " " + actor + "  ");
		String id = createdId(asActor(actor, role, request));
		assertStored(id, actor, actor, role);
	}

	@Test
	void requesterAndManagerSeeTheRequesterTheCreatorAndTheCreationEntry() throws Exception {
		String manager = newManager();
		String user = newRequester();
		var request = validRequest();
		request.put(FOR_USER, user);
		String id = createdId(asActor(manager, "IT_MANAGER", request));
		for (String[] reader : List.of(new String[] {user, "REQUESTER"}, new String[] {manager, "IT_MANAGER"})) {
			mvc.perform(get("/api/tickets/" + id).header(ACTOR_ID, reader[0]).header(ACTOR_ROLE, reader[1]))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.requesterId").value(user))
					.andExpect(jsonPath("$.creator.id").value(manager))
					.andExpect(jsonPath("$.creator.role").value("IT_MANAGER"))
					.andExpect(jsonPath("$.history[0].changeType").value("CREATION"))
					.andExpect(jsonPath("$.history[0].changedBy.id").value(manager))
					.andExpect(jsonPath("$.history[0].changedBy.role").value("IT_MANAGER"))
					.andExpect(jsonPath("$.history[0].changedAt").value(CREATED_AT.toString()));
		}
	}

	private String createdId(MockHttpServletRequestBuilder builder) throws Exception {
		var response = mvc.perform(builder).andExpect(status().isCreated()).andReturn().getResponse();
		return json.readTree(response.getContentAsString()).path("id").asText();
	}

	private void assertStored(String id, String requester, String creatorId, String creatorRole) {
		// Read by position: map keys are lower-cased with the default locale, which breaks "_ID" on Turkish systems.
		var row = jdbc.queryForObject("select requester_id, creator_id, creator_role from tickets where id = ?",
				(result, number) -> List.of(String.valueOf(result.getString(1)), String.valueOf(result.getString(2)),
						String.valueOf(result.getString(3))),
				UUID.fromString(id));
		assertThat(row).containsExactly(requester, creatorId, creatorRole);
	}

	private void assertForbidden(MockHttpServletRequestBuilder builder) throws Exception {
		int before = countTickets();
		mvc.perform(builder).andExpect(status().isForbidden());
		assertThat(countTickets()).isEqualTo(before);
	}

	private static String newManager() {
		return "manager-" + UUID.randomUUID();
	}

	private String createNetworkTicket(Map<String, String> request, String requester) throws Exception {
		var response = mvc.perform(asActor(requester, "REQUESTER", request))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isString())
				.andExpect(jsonPath("$.status").value("OPEN"))
				.andExpect(jsonPath("$.priority").value("P3"))
				.andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
				.andReturn().getResponse();
		return json.readTree(response.getContentAsString()).path("id").asText();
	}

	private void assertRejected(MockHttpServletRequestBuilder builder, String field) throws Exception {
		int before = countTickets();
		mvc.perform(builder).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors." + field).isString());
		assertThat(countTickets()).isEqualTo(before);
	}

	private int countTickets() {
		return jdbc.queryForObject("select count(*) from tickets", Integer.class);
	}

	private ResultActions submit(Map<String, String> request) throws Exception {
		return mvc.perform(asActor(newRequester(), "REQUESTER", request));
	}

	private MockHttpServletRequestBuilder asActor(String actorId, String role, Map<String, String> request)
			throws Exception {
		return jsonPost(request).header(ACTOR_ID, actorId).header(ACTOR_ROLE, role);
	}

	private MockHttpServletRequestBuilder jsonPost(Map<String, String> request) throws Exception {
		return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/tickets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsBytes(request));
	}

	private static String newRequester() {
		return "student-" + UUID.randomUUID();
	}

	/** The body no longer names the requester; the X-Actor-Id header does (AD-1, HD-69). */
	private static Map<String, String> validRequest() {
		return new HashMap<>(Map.of("title", "Network unavailable",
				"description", "Cannot connect to the lab network",
				"category", "Network", "impact", "Single user", "urgency", "High"));
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class FixedClockConfig {
		@Bean
		@Primary
		Clock testClock() {
			return Clock.fixed(CREATED_AT, ZoneOffset.UTC);
		}
	}
}
