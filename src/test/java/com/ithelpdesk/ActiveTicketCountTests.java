package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** HD-61 (SR-10): the active ticket count that the assignment limit uses. */
@SpringBootTest
@ActiveProfiles("test")
class ActiveTicketCountTests {
	private static final String TECHNICIAN = "busy-technician";

	@Autowired
	TicketCreationService creation;

	@Autowired
	TicketRepository tickets;

	@Autowired
	JdbcTemplate database;

	@Autowired
	PlatformTransactionManager transactions;

	@Test
	void countsAssignedAndInProgressTicketsButNotResolvedOnes() {
		database.update("insert into technicians (id) values (?)", TECHNICIAN);
		assignTicket();
		assignTicket(TicketStatus.IN_PROGRESS);
		assignTicket(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED);

		assertThat(tickets.countActiveTickets(TECHNICIAN)).isEqualTo(2);
	}

	/** Creates a ticket, assigns it to the technician and moves it through the given statuses. */
	private void assignTicket(TicketStatus... nextStatuses) {
		UUID ticketId = creation.create("example-requester", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.GROUP, TicketUrgency.HIGH, null, null).id();
		new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
			Ticket ticket = tickets.findForUpdate(ticketId).assignTo(TECHNICIAN);
			for (TicketStatus next : nextStatuses) {
				ticket = ticket.changeStatus(next, TransitionReason.STANDARD);
			}
			tickets.updateLifecycle(ticket);
		});
	}
}
