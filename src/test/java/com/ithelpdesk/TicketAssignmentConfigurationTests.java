package com.ithelpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** HD-62 (SR-10): the limit and the active statuses come from the configuration, not from the code. */
@SpringBootTest(properties = {
		"helpdesk.assignment.max-active-tickets=1",
		"helpdesk.assignment.active-statuses=IN_PROGRESS"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TicketAssignmentConfigurationTests {
	@Autowired MockMvc mvc;
	@Autowired ObjectMapper json;
	@Autowired TicketCreationService creation;
	@Autowired TicketRepository tickets;
	@Autowired JdbcTemplate database;
	@Autowired PlatformTransactionManager transactions;

	@Test
	void usesTheConfiguredLimitAndActiveStatuses() throws Exception {
		String technician = "technician-" + UUID.randomUUID();
		database.update("insert into technicians (id) values (?)", technician);
		database.update("insert into technician_categories (technician_id, category) values (?, 'NETWORK')",
				technician);

		// ASSIGNED is not an active status here, so the second ticket is still within the limit of 1.
		UUID first = openTicket();
		assignAsManager(first, technician).andExpect(status().isOk());
		assignAsManager(openTicket(), technician).andExpect(status().isOk());

		startWorkOn(first);
		assignAsManager(openTicket(), technician)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.reason").value("CAPACITY_REACHED"));
	}

	private ResultActions assignAsManager(UUID ticketId, String technicianId) throws Exception {
		return mvc.perform(post("/api/tickets/{id}/assignment", ticketId)
				.header("X-Actor-Id", "example-manager")
				.header("X-Actor-Role", "IT_MANAGER")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(Map.of("technicianId", technicianId))));
	}

	private UUID openTicket() {
		return creation.create("example-requester", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.GROUP, TicketUrgency.HIGH, null, null).id();
	}

	private void startWorkOn(UUID ticketId) {
		new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
			Ticket ticket = tickets.findForUpdate(ticketId);
			tickets.updateLifecycle(ticket.changeStatus(TicketStatus.IN_PROGRESS, TransitionReason.STANDARD));
		});
	}
}
