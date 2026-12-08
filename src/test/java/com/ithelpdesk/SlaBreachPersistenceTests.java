package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.temporal.ChronoUnit;

import com.ithelpdesk.domain.ResponseDeadline;
import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.service.SlaBreachService;
import com.ithelpdesk.service.TicketCreationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SlaBreachPersistenceTests {

	@Autowired
	TicketCreationService tickets;

	@Autowired
	SlaBreachService sla;

	@Autowired
	JdbcTemplate database;

	@Test
	void commitsOneBreachPerMissedCycleAndKeepsTheHistoryAfterReopen() {
		var ticket = tickets.create("synthetic-requester", "SLA example", "Synthetic test ticket",
				TicketCategory.SOFTWARE, TicketImpact.MANY_USERS, TicketUrgency.MEDIUM, null, null);
		var firstStartedAt = ticket.createdAt().truncatedTo(ChronoUnit.MICROS);
		var first = ResponseDeadline.start(firstStartedAt, ticket.priority());
		var firstResponseAt = first.deadlineAt().plusSeconds(1);
		var answered = sla.recordFirstResponse(ticket.id(), first, firstResponseAt);
		sla.evaluate(ticket.id(), answered, firstResponseAt.plusSeconds(1));

		var reopenedAt = firstResponseAt.plusSeconds(86_400);
		var reopened = answered.restartOnReopen(reopenedAt);
		sla.evaluate(ticket.id(), reopened, reopened.deadlineAt());
		assertThat(sla.getBreachesFor(ticket.id())).hasSize(1);

		sla.evaluate(ticket.id(), reopened, reopened.deadlineAt().plusSeconds(1));
		sla.recordFirstResponse(ticket.id(), reopened, reopened.deadlineAt().plusSeconds(2));

		assertThat(sla.getBreachesFor(ticket.id())).containsExactly(
				new Breach(firstStartedAt, first.deadlineAt()), new Breach(reopenedAt, reopened.deadlineAt()));
		assertThat(database.queryForObject("select count(*) from sla_breaches where ticket_id = ?",
				Long.class, ticket.id())).isEqualTo(2L);
	}

	@Test
	void doesNotPersistABreachWhenTheFirstResponseIsAtTheDeadline() {
		var ticket = tickets.create("synthetic-requester", "Timely response", "Synthetic test ticket",
				TicketCategory.SOFTWARE, TicketImpact.MANY_USERS, TicketUrgency.MEDIUM, null, null);
		var first = ResponseDeadline.start(ticket.createdAt(), ticket.priority());
		var answered = sla.recordFirstResponse(ticket.id(), first, first.deadlineAt());
		sla.evaluate(ticket.id(), answered, first.deadlineAt().plusSeconds(1));

		assertThat(sla.getBreachesFor(ticket.id())).isEmpty();
	}
}
