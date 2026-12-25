package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Acceptance tests for the three scenarios in docs/requirements/scenarios.md (HD-79).
 *
 * <p>Every step and every check goes through the API. Only the technicians are inserted with SQL,
 * because the API has no endpoint for them.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:usagescenarios;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsageScenarioTests {
	private static final Instant START = Instant.parse("2026-12-07T09:00:00Z");
	private static final Actor MANAGER = new Actor("manager", "IT_MANAGER");

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper json;
	@Autowired JdbcTemplate database;
	@MockitoBean Clock clock;

	/** Scenario 1: UR-01 to UR-05. */
	@Test
	void aRequestIsCreatedSolvedAndClosed() throws Exception {
		Actor requester = new Actor("s1-lecturer", "REQUESTER");
		Actor technicianA = technician("s1-tech-a", "NETWORK");
		Actor technicianB = technician("s1-tech-b", "NETWORK");
		at(START);
		Map<String, String> request = request("NETWORK", "SINGLE_USER", "HIGH", null);

		Map<String, String> withoutTitle = new HashMap<>(request);
		withoutTitle.remove("title");
		create(requester, withoutTitle).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.title").isNotEmpty());
		assertThat(visibleTo(requester)).isEmpty();

		String ticket = idOf(create(requester, request).andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("OPEN"))
				.andExpect(jsonPath("$.priority").value("P3"))
				.andExpect(jsonPath("$.responseDeadlineAt").value("2026-12-08T09:00:00Z")));

		at(START.plus(Duration.ofMinutes(30)));
		assertThat(visibleTo(MANAGER)).contains(ticket);
		assign(MANAGER, ticket, technicianA).andExpect(status().isOk());

		at(START.plus(Duration.ofMinutes(90)));
		assertThat(visibleTo(technicianA)).containsExactly(ticket);
		assertThat(visibleTo(new Actor("s1-other", "REQUESTER"))).isEmpty();
		assertForbiddenWithoutChanges(ticket, () -> changeStatus(technicianB, ticket, "IN_PROGRESS"));
		changeStatus(technicianA, ticket, "IN_PROGRESS").andExpect(status().isOk());

		at(START.plus(Duration.ofHours(3)));
		changeStatus(technicianA, ticket, "RESOLVED").andExpect(status().isOk());
		assertForbiddenWithoutChanges(ticket, () -> changeStatus(technicianA, ticket, "CLOSED"));

		at(START.plus(Duration.ofHours(4)));
		assertThat(details(requester, ticket).path("status").asText()).isEqualTo("RESOLVED");
		changeStatus(requester, ticket, "CLOSED").andExpect(status().isOk());

		assertThat(details(requester, ticket).path("status").asText()).isEqualTo("CLOSED");
		assertThat(visibleTo(technicianA)).containsExactly(ticket);
		assertThat(activeTicketsOf(technicianA)).isZero();
		assertThat(dashboard().path("breachedTickets").findValuesAsText("id")).doesNotContain(ticket);
		assertThat(history(requester, ticket)).containsExactly(
				"CREATION by s1-lecturer at 2026-12-07T09:00:00Z",
				"STATUS OPEN -> ASSIGNED by manager at 2026-12-07T09:30:00Z",
				"ASSIGNMENT none -> s1-tech-a by manager at 2026-12-07T09:30:00Z",
				"STATUS ASSIGNED -> IN_PROGRESS by s1-tech-a at 2026-12-07T10:30:00Z",
				"STATUS IN_PROGRESS -> RESOLVED by s1-tech-a at 2026-12-07T12:00:00Z",
				"STATUS RESOLVED -> CLOSED by s1-lecturer at 2026-12-07T13:00:00Z");
	}

	/** Scenario 2: UR-03 and UR-04. */
	@Test
	void aTicketIsAssignedAndReassigned() throws Exception {
		Actor requester = new Actor("s2-department", "REQUESTER");
		Actor technicianA = technician("s2-tech-a", "SOFTWARE");
		Actor technicianB = technician("s2-tech-b", "SOFTWARE");
		Actor technicianC = technician("s2-tech-c", "SOFTWARE");
		Actor technicianD = technician("s2-tech-d", "NETWORK");
		at(START);
		giveActiveTickets(technicianA, 4);
		giveActiveTickets(technicianB, 3);
		giveActiveTickets(technicianC, 1);
		String ticket = idOf(create(requester, request("SOFTWARE", "GROUP", "HIGH", null))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.priority").value("P2"))
				.andExpect(jsonPath("$.responseDeadlineAt").value("2026-12-07T15:00:00Z")));

		at(START.plus(Duration.ofHours(1)));
		assertRejectedWithoutChanges(ticket, "CAPACITY_REACHED", () -> assign(MANAGER, ticket, technicianA));
		assertRejectedWithoutChanges(ticket, "NOT_QUALIFIED", () -> assign(MANAGER, ticket, technicianD));
		assertForbiddenWithoutChanges(ticket, () -> assign(technicianC, ticket, technicianC));
		assertThat(details(MANAGER, ticket).path("status").asText()).isEqualTo("OPEN");
		assign(MANAGER, ticket, technicianB).andExpect(status().isOk());
		assertThat(activeTicketsOf(technicianB)).isEqualTo(4);

		at(START.plus(Duration.ofHours(2)));
		changeStatus(technicianB, ticket, "IN_PROGRESS").andExpect(status().isOk());

		at(START.plus(Duration.ofHours(3)));
		assertRejectedWithoutChanges(ticket, "SAME_TECHNICIAN", () -> assign(MANAGER, ticket, technicianB));
		assign(MANAGER, ticket, technicianC).andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ASSIGNED"))
				.andExpect(jsonPath("$.assigneeId").value("s2-tech-c"));
		assertThat(details(MANAGER, ticket).path("responseDeadlineAt").asText()).isEqualTo("2026-12-07T15:00:00Z");
		assertThat(visibleTo(technicianB)).doesNotContain(ticket);

		at(START.plus(Duration.ofHours(4)));
		assertThat(visibleTo(technicianC)).contains(ticket);
		changeStatus(technicianC, ticket, "IN_PROGRESS").andExpect(status().isOk());
		at(START.plus(Duration.ofHours(5)));
		changeStatus(technicianC, ticket, "RESOLVED").andExpect(status().isOk());
		assertRejectedWithoutChanges(ticket, "INVALID_STATUS_TRANSITION", () -> assign(MANAGER, ticket, technicianB));

		assertThat(details(technicianC, ticket).path("status").asText()).isEqualTo("RESOLVED");
		assertThat(activeTicketsOf(technicianA)).isEqualTo(4);
		assertThat(activeTicketsOf(technicianB)).isEqualTo(3);
		assertThat(activeTicketsOf(technicianC)).isEqualTo(1);
		assertThat(history(requester, ticket)).containsExactly(
				"CREATION by s2-department at 2026-12-07T09:00:00Z",
				"STATUS OPEN -> ASSIGNED by manager at 2026-12-07T10:00:00Z",
				"ASSIGNMENT none -> s2-tech-b by manager at 2026-12-07T10:00:00Z",
				"STATUS ASSIGNED -> IN_PROGRESS by s2-tech-b at 2026-12-07T11:00:00Z",
				"STATUS IN_PROGRESS -> ASSIGNED by manager at 2026-12-07T12:00:00Z",
				"ASSIGNMENT s2-tech-b -> s2-tech-c by manager at 2026-12-07T12:00:00Z",
				"STATUS ASSIGNED -> IN_PROGRESS by s2-tech-c at 2026-12-07T13:00:00Z",
				"STATUS IN_PROGRESS -> RESOLVED by s2-tech-c at 2026-12-07T14:00:00Z");
	}

	/** Scenario 3: UR-02 and UR-05, with the comments of SR-14. */
	@Test
	void aClosedTicketIsReopened() throws Exception {
		Actor requester = new Actor("s3-staff", "REQUESTER");
		Actor technicianA = technician("s3-tech-a", "HARDWARE");
		at(START);
		String ticket = idOf(create(requester, request("HARDWARE", "SINGLE_USER", "HIGH", "Room B-12"))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.priority").value("P3")));
		assign(MANAGER, ticket, technicianA).andExpect(status().isOk());
		changeStatus(technicianA, ticket, "IN_PROGRESS").andExpect(status().isOk());

		at(START.plus(Duration.ofHours(1)));
		JsonNode beforeComment = details(MANAGER, ticket);
		comment(requester, ticket, "It happens only after a restart.").andExpect(status().isCreated());
		assertThat(details(MANAGER, ticket)).isEqualTo(beforeComment);

		at(START.plus(Duration.ofHours(2)));
		assertThat(comments(technicianA, ticket)).containsExactly("s3-staff: It happens only after a restart.");
		comment(technicianA, ticket, "Cable replaced.").andExpect(status().isCreated());
		changeStatus(technicianA, ticket, "RESOLVED").andExpect(status().isOk());

		Instant closedAt = START.plus(Duration.ofHours(3));
		at(closedAt);
		changeStatus(requester, ticket, "CLOSED").andExpect(status().isOk());
		assertRejectedWithoutChanges(ticket, "TICKET_CLOSED", () -> comment(requester, ticket, "One more thing."));

		at(closedAt.plus(Duration.ofHours(72)));
		assertForbiddenWithoutChanges(ticket, () -> reopen(technicianA, ticket));
		assertForbiddenWithoutChanges(ticket, () -> reopen(MANAGER, ticket));
		reopen(requester, ticket).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REOPENED"));
		assertThat(details(requester, ticket).path("responseDeadlineAt").asText()).isEqualTo("2026-12-11T12:00:00Z");
		assertThat(visibleTo(technicianA)).isEmpty();
		readComments(technicianA, ticket).andExpect(status().isForbidden());
		comment(requester, ticket, "The problem is back.").andExpect(status().isCreated());

		at(closedAt.plus(Duration.ofHours(73)));
		List<String> allComments = List.of("s3-staff: It happens only after a restart.",
				"s3-tech-a: Cable replaced.", "s3-staff: The problem is back.");
		assertThat(comments(MANAGER, ticket)).isEqualTo(allComments);
		assign(MANAGER, ticket, technicianA).andExpect(status().isOk());

		at(closedAt.plus(Duration.ofHours(74)));
		changeStatus(technicianA, ticket, "IN_PROGRESS").andExpect(status().isOk());
		at(closedAt.plus(Duration.ofHours(75)));
		changeStatus(technicianA, ticket, "RESOLVED").andExpect(status().isOk());
		Instant closedAgainAt = closedAt.plus(Duration.ofHours(76));
		at(closedAgainAt);
		changeStatus(requester, ticket, "CLOSED").andExpect(status().isOk());

		at(closedAgainAt.plus(Duration.ofHours(240)).plusSeconds(1));
		assertRejectedWithoutChanges(ticket, "WINDOW_EXPIRED", () -> reopen(requester, ticket));

		assertThat(details(requester, ticket).path("status").asText()).isEqualTo("CLOSED");
		assertThat(visibleTo(technicianA)).containsExactly(ticket);
		assertThat(comments(requester, ticket)).isEqualTo(allComments);
		assertThat(history(requester, ticket)).containsExactly(
				"CREATION by s3-staff at 2026-12-07T09:00:00Z",
				"STATUS OPEN -> ASSIGNED by manager at 2026-12-07T09:00:00Z",
				"ASSIGNMENT none -> s3-tech-a by manager at 2026-12-07T09:00:00Z",
				"STATUS ASSIGNED -> IN_PROGRESS by s3-tech-a at 2026-12-07T09:00:00Z",
				"STATUS IN_PROGRESS -> RESOLVED by s3-tech-a at 2026-12-07T11:00:00Z",
				"STATUS RESOLVED -> CLOSED by s3-staff at 2026-12-07T12:00:00Z",
				"STATUS CLOSED -> REOPENED by s3-staff at 2026-12-10T12:00:00Z",
				"ASSIGNMENT s3-tech-a -> none by s3-staff at 2026-12-10T12:00:00Z",
				"STATUS REOPENED -> ASSIGNED by manager at 2026-12-10T13:00:00Z",
				"ASSIGNMENT none -> s3-tech-a by manager at 2026-12-10T13:00:00Z",
				"STATUS ASSIGNED -> IN_PROGRESS by s3-tech-a at 2026-12-10T14:00:00Z",
				"STATUS IN_PROGRESS -> RESOLVED by s3-tech-a at 2026-12-10T15:00:00Z",
				"STATUS RESOLVED -> CLOSED by s3-staff at 2026-12-10T16:00:00Z");

		// The window counts from the second closing: exactly 240 hours after it a reopen is still accepted.
		at(closedAgainAt.plus(Duration.ofHours(240)));
		reopen(requester, ticket).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REOPENED"));
	}

	private void at(Instant now) {
		when(clock.instant()).thenReturn(now);
	}

	private Actor technician(String id, String category) {
		database.update("insert into technicians (id) values (?)", id);
		database.update("insert into technician_categories (technician_id, category) values (?, ?)", id, category);
		return new Actor(id, "TECHNICIAN");
	}

	private void giveActiveTickets(Actor technician, int count) throws Exception {
		for (int number = 0; number < count; number++) {
			String ticket = idOf(create(new Actor("s2-other", "REQUESTER"),
					request("SOFTWARE", "SINGLE_USER", "LOW", null)).andExpect(status().isCreated()));
			assign(MANAGER, ticket, technician).andExpect(status().isOk());
		}
	}

	private static Map<String, String> request(String category, String impact, String urgency, String location) {
		Map<String, String> body = new HashMap<>(Map.of("title", "Synthetic request", "description",
				"Example for a usage scenario", "category", category, "impact", impact, "urgency", urgency));
		if (location != null) {
			body.put("location", location);
		}
		return body;
	}

	private ResultActions create(Actor actor, Map<String, String> body) throws Exception {
		return send(actor, "/api/tickets", body);
	}

	private ResultActions assign(Actor actor, String ticket, Actor technician) throws Exception {
		return send(actor, "/api/tickets/" + ticket + "/assignment", Map.of("technicianId", technician.id()));
	}

	private ResultActions changeStatus(Actor actor, String ticket, String status) throws Exception {
		return send(actor, "/api/tickets/" + ticket + "/status", Map.of("status", status));
	}

	private ResultActions reopen(Actor actor, String ticket) throws Exception {
		return send(actor, "/api/tickets/" + ticket + "/reopen", Map.of());
	}

	private ResultActions comment(Actor actor, String ticket, String text) throws Exception {
		return send(actor, "/api/tickets/" + ticket + "/comments", Map.of("text", text));
	}

	private ResultActions send(Actor actor, String path, Map<String, String> body) throws Exception {
		return mvc.perform(post(path).header("X-Actor-Id", actor.id()).header("X-Actor-Role", actor.role())
				.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
	}

	private ResultActions read(Actor actor, String path) throws Exception {
		return mvc.perform(get(path).header("X-Actor-Id", actor.id()).header("X-Actor-Role", actor.role()));
	}

	private ResultActions readComments(Actor actor, String ticket) throws Exception {
		return read(actor, "/api/tickets/" + ticket + "/comments");
	}

	private JsonNode details(Actor actor, String ticket) throws Exception {
		return bodyOf(read(actor, "/api/tickets/" + ticket).andExpect(status().isOk()));
	}

	private List<String> visibleTo(Actor actor) throws Exception {
		return bodyOf(read(actor, "/api/tickets").andExpect(status().isOk())).findValuesAsText("id");
	}

	private JsonNode dashboard() throws Exception {
		return bodyOf(read(MANAGER, "/api/dashboard").andExpect(status().isOk()));
	}

	private int activeTicketsOf(Actor technician) throws Exception {
		return dashboard().path("activeTicketsByTechnician").path(technician.id()).asInt(-1);
	}

	private List<String> comments(Actor actor, String ticket) throws Exception {
		List<String> lines = new ArrayList<>();
		for (JsonNode comment : bodyOf(readComments(actor, ticket).andExpect(status().isOk()))) {
			lines.add(comment.path("author").path("id").asText() + ": " + comment.path("text").asText());
		}
		return lines;
	}

	private List<String> history(Actor actor, String ticket) throws Exception {
		List<String> lines = new ArrayList<>();
		for (JsonNode entry : details(actor, ticket).path("history")) {
			String type = entry.path("changeType").asText();
			String change = "CREATION".equals(type) ? ""
					: " " + entry.path("oldValue").asText("none") + " -> " + entry.path("newValue").asText("none");
			lines.add(type + change + " by " + entry.path("changedBy").path("id").asText() + " at "
					+ entry.path("changedAt").asText());
		}
		return lines;
	}

	private void assertForbiddenWithoutChanges(String ticket, Step step) throws Exception {
		JsonNode before = details(MANAGER, ticket);
		step.run().andExpect(status().isForbidden());
		assertThat(details(MANAGER, ticket)).isEqualTo(before);
	}

	/** The ticket, its history and its comments stay the same. */
	private void assertRejectedWithoutChanges(String ticket, String reason, Step step) throws Exception {
		JsonNode before = details(MANAGER, ticket);
		List<String> commentsBefore = comments(MANAGER, ticket);
		step.run().andExpect(status().isConflict()).andExpect(jsonPath("$.reason").value(reason));
		assertThat(details(MANAGER, ticket)).isEqualTo(before);
		assertThat(comments(MANAGER, ticket)).isEqualTo(commentsBefore);
	}

	private String idOf(ResultActions created) throws Exception {
		return bodyOf(created).path("id").asText();
	}

	private JsonNode bodyOf(ResultActions result) throws Exception {
		return json.readTree(result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
	}

	private record Actor(String id, String role) {
	}

	@FunctionalInterface
	private interface Step {
		ResultActions run() throws Exception;
	}
}
