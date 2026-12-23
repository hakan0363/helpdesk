package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.repository.TicketRepository;
import com.ithelpdesk.service.TicketCreationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** HD-62 (SR-10, SR-09): the IT manager assigns and reassigns tickets through the API. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TicketAssignmentTests {
	private static final Instant CREATED_AT = Instant.parse("2026-12-22T09:00:00Z");
	private static final Instant ASSIGNED_AT = Instant.parse("2026-12-22T10:30:00Z");
	private static final String MANAGER = "example-manager";
	private static final String REQUESTER = "example-requester";

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper json;
	@Autowired TicketCreationService creation;
	@Autowired TicketRepository tickets;
	@Autowired JdbcTemplate database;
	@Autowired PlatformTransactionManager transactions;
	@MockitoBean Clock clock;

	@BeforeEach
	void createTicketsBeforeTheAssignmentTime() {
		when(clock.instant()).thenReturn(CREATED_AT);
	}

	@Test
	void assignsAnOpenTicketToAQualifiedTechnicianWithThreeActiveTickets() throws Exception {
		String technician = networkTechnician();
		for (int count = 0; count < 3; count++) {
			ticketAssignedTo(technician);
		}
		UUID ticketId = openTicket();

		assignAsManager(ticketId, technician)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(ticketId.toString()))
				.andExpect(jsonPath("$.status").value("ASSIGNED"))
				.andExpect(jsonPath("$.assigneeId").value(technician));

		assertStoredAsAssignedTo(ticketId, technician);
		assertThat(historyOf(ticketId)).containsExactlyInAnyOrder(
				managerEntry("STATUS", "OPEN", "ASSIGNED"),
				managerEntry("ASSIGNMENT", null, technician));
	}

	@Test
	void reassignsATicketInProgressAndMovesItBackToAssigned() throws Exception {
		String previous = networkTechnician();
		String next = networkTechnician();
		UUID ticketId = ticketAssignedTo(previous, TicketStatus.IN_PROGRESS);

		assignAsManager(ticketId, next)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ASSIGNED"))
				.andExpect(jsonPath("$.assigneeId").value(next));

		assertStoredAsAssignedTo(ticketId, next);
		assertThat(historyOf(ticketId)).containsExactlyInAnyOrder(
				managerEntry("STATUS", "IN_PROGRESS", "ASSIGNED"),
				managerEntry("ASSIGNMENT", previous, next));
	}

	@Test
	void recordsNoStatusChangeWhenAnAssignedTicketIsReassigned() throws Exception {
		String previous = networkTechnician();
		String next = networkTechnician();
		UUID ticketId = ticketAssignedTo(previous);

		assignAsManager(ticketId, next).andExpect(status().isOk());

		assertStoredAsAssignedTo(ticketId, next);
		assertThat(historyOf(ticketId)).containsExactly(managerEntry("ASSIGNMENT", previous, next));
	}

	@Test
	void rejectsATechnicianWithFourActiveTickets() throws Exception {
		String technician = networkTechnician();
		for (int count = 0; count < 3; count++) {
			ticketAssignedTo(technician);
		}
		ticketAssignedTo(technician, TicketStatus.IN_PROGRESS);

		assertRejectedWithoutChanges(openTicket(), technician, "CAPACITY_REACHED");
	}

	@Test
	void rejectsATechnicianWhoIsNotQualifiedForTheCategory() throws Exception {
		String printerTechnician = technicianQualifiedFor(TicketCategory.PRINTER);

		assertRejectedWithoutChanges(openTicket(), printerTechnician, "NOT_QUALIFIED");
	}

	@Test
	void rejectsReassignmentToTheSameTechnician() throws Exception {
		String technician = networkTechnician();

		assertRejectedWithoutChanges(ticketAssignedTo(technician), technician, "SAME_TECHNICIAN");
	}

	/** The current technician is used again on purpose: the status is checked before the assignment rule. */
	@ParameterizedTest
	@EnumSource(value = TicketStatus.class, names = {"RESOLVED", "CLOSED"})
	void rejectsAnAssignmentOfAFinishedTicket(TicketStatus finished) throws Exception {
		String technician = networkTechnician();
		UUID ticketId = finished == TicketStatus.CLOSED
				? ticketAssignedTo(technician, TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CLOSED)
				: ticketAssignedTo(technician, TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED);

		assertRejectedWithoutChanges(ticketId, technician, "INVALID_STATUS_TRANSITION");
	}

	@Test
	void forbidsTheRequesterToAssignTheirOwnTicket() throws Exception {
		assertForbiddenWithoutChanges(REQUESTER, Role.REQUESTER, networkTechnician());
	}

	@Test
	void forbidsATechnicianToAssignATicketToAnotherTechnician() throws Exception {
		assertForbiddenWithoutChanges(networkTechnician(), Role.TECHNICIAN, networkTechnician());
	}

	@Test
	void forbidsATechnicianToTakeATicketThemselves() throws Exception {
		String technician = networkTechnician();

		assertForbiddenWithoutChanges(technician, Role.TECHNICIAN, technician);
	}

	/** A forbidden actor learns nothing about which technicians exist: the role is checked first. */
	@Test
	void checksTheRoleBeforeTheTechnician() throws Exception {
		assertForbiddenWithoutChanges(REQUESTER, Role.REQUESTER, "unknown-technician");
	}

	@Test
	void reportsAnUnknownTechnicianAsNotFound() throws Exception {
		UUID ticketId = openTicket();
		Map<String, Object> before = storedTicket(ticketId);

		assignAsManager(ticketId, "unknown-technician").andExpect(status().isNotFound());

		assertUnchanged(ticketId, before);
	}

	@Test
	void reportsAnUnknownTicketAsNotFound() throws Exception {
		assignAsManager(UUID.randomUUID(), networkTechnician()).andExpect(status().isNotFound());
	}

	private void assertForbiddenWithoutChanges(String actorId, Role role, String technicianId) throws Exception {
		UUID ticketId = openTicket();
		Map<String, Object> before = storedTicket(ticketId);

		assignAs(actorId, role, ticketId, technicianId).andExpect(status().isForbidden());

		assertUnchanged(ticketId, before);
	}

	private void assertRejectedWithoutChanges(UUID ticketId, String technicianId, String reason) throws Exception {
		Map<String, Object> before = storedTicket(ticketId);

		assignAsManager(ticketId, technicianId)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value(reason));

		assertUnchanged(ticketId, before);
	}

	private void assertUnchanged(UUID ticketId, Map<String, Object> before) {
		assertThat(storedTicket(ticketId)).isEqualTo(before);
		assertThat(historyOf(ticketId)).isEmpty();
	}

	private Map<String, Object> storedTicket(UUID ticketId) {
		return database.queryForMap("select * from tickets where id = ?", ticketId);
	}

	private ResultActions assignAsManager(UUID ticketId, String technicianId) throws Exception {
		return assignAs(MANAGER, Role.IT_MANAGER, ticketId, technicianId);
	}

	private ResultActions assignAs(String actorId, Role role, UUID ticketId, String technicianId) throws Exception {
		when(clock.instant()).thenReturn(ASSIGNED_AT);
		return mvc.perform(post("/api/tickets/{id}/assignment", ticketId)
				.header("X-Actor-Id", actorId)
				.header("X-Actor-Role", role.name())
				.contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(Map.of("technicianId", technicianId))));
	}

	/** The test classes share one database, so every technician gets its own id. */
	private String technicianQualifiedFor(TicketCategory category) {
		String id = "technician-" + UUID.randomUUID();
		database.update("insert into technicians (id) values (?)", id);
		database.update("insert into technician_categories (technician_id, category) values (?, ?)", id,
				category.name());
		return id;
	}

	private String networkTechnician() {
		return technicianQualifiedFor(TicketCategory.NETWORK);
	}

	private UUID openTicket() {
		return creation.create(REQUESTER, "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.GROUP, TicketUrgency.HIGH, null, null).id();
	}

	/** Prepares the ticket through the repository, so its history is still empty. */
	private UUID ticketAssignedTo(String technicianId, TicketStatus... nextStatuses) {
		UUID ticketId = openTicket();
		new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
			Ticket ticket = tickets.findForUpdate(ticketId).assignTo(technicianId);
			for (TicketStatus next : nextStatuses) {
				ticket = ticket.changeStatus(next, TransitionReason.STANDARD);
			}
			tickets.updateLifecycle(ticket);
		});
		return ticketId;
	}

	private void assertStoredAsAssignedTo(UUID ticketId, String technicianId) {
		String stored = database.queryForObject("select status, assignee_id from tickets where id = ?",
				(row, index) -> row.getString("status") + " " + row.getString("assignee_id"), ticketId);
		assertThat(stored).isEqualTo("ASSIGNED " + technicianId);
	}

	private List<HistoryEntry> historyOf(UUID ticketId) {
		return database.query("""
				select change_type, old_value, new_value, actor_id, actor_role, changed_at
				from ticket_history where ticket_id = ? order by id
				""", (row, index) -> new HistoryEntry(row.getString("change_type"), row.getString("old_value"),
				row.getString("new_value"), row.getString("actor_id"), row.getString("actor_role"),
				row.getTimestamp("changed_at").toInstant()), ticketId);
	}

	private static HistoryEntry managerEntry(String changeType, String oldValue, String newValue) {
		return new HistoryEntry(changeType, oldValue, newValue, MANAGER, "IT_MANAGER", ASSIGNED_AT);
	}

	private record HistoryEntry(String changeType, String oldValue, String newValue, String actorId,
			String actorRole, Instant changedAt) {
	}
}
