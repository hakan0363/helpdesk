package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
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
