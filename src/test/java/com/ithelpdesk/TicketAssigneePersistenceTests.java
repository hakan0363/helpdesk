package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.repository.TicketRepository;
import com.ithelpdesk.service.TicketCreationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** HD-61 (SR-10): the assignee of a ticket survives a new transaction. */
@SpringBootTest
@ActiveProfiles("test")
class TicketAssigneePersistenceTests {

	@Autowired
	TicketCreationService creation;

	@Autowired
	TicketRepository tickets;

	@Autowired
	JdbcTemplate database;

	@Autowired
	PlatformTransactionManager transactions;

	@Test
	void loadsAnAssignedTicketWithTheSameAssignee() {
		database.update("insert into technicians (id) values (?)", "assigned-technician");
		UUID ticketId = creation.create("example-requester", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.GROUP, TicketUrgency.HIGH, null, null).id();

		new TransactionTemplate(transactions).executeWithoutResult(transaction ->
				tickets.updateLifecycle(tickets.findForUpdate(ticketId).assignTo("assigned-technician")));

		assertThat(load(ticketId).assigneeId()).isEqualTo("assigned-technician");
	}

	@Test
	void loadsAnUnassignedTicketWithoutAnAssignee() {
		UUID ticketId = creation.create("example-requester", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.GROUP, TicketUrgency.HIGH, null, null).id();

		assertThat(load(ticketId).assigneeId()).isNull();
	}

	private Ticket load(UUID ticketId) {
		return new TransactionTemplate(transactions).execute(transaction -> tickets.findForUpdate(ticketId));
	}
}
