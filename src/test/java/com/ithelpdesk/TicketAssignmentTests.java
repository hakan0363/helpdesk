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

	private ResultActions assignAsManager(UUID ticketId, String technicianId) throws Exception {
		when(clock.instant()).thenReturn(ASSIGNED_AT);
		return mvc.perform(post("/api/tickets/{id}/assignment", ticketId)
				.header("X-Actor-Id", MANAGER)
				.header("X-Actor-Role", "IT_MANAGER")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(Map.of("technicianId", technicianId))));
	}

	/** The test classes share one database, so every technician gets its own id. */
	private String networkTechnician() {
		String id = "technician-" + UUID.randomUUID();
		database.update("insert into technicians (id) values (?)", id);
		database.update("insert into technician_categories (technician_id, category) values (?, 'NETWORK')", id);
		return id;
	}

	private UUID openTicket() {
		return creation.create("example-requester", "Network issue", "Synthetic ticket",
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
