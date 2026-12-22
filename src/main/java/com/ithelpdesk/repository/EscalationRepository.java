package com.ithelpdesk.repository;

import java.time.ZoneOffset;
import java.util.List;

import com.ithelpdesk.domain.Ticket;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EscalationRepository {
	private final JdbcTemplate database;

	public EscalationRepository(JdbcTemplate database) {
		this.database = database;
	}

	/** Keep the first qualifying priority and deadline, even if a later override moves the deadline. */
	public void recordIfAbsent(List<Ticket> marked) {
		if (marked.isEmpty()) {
			return;
		}
		database.batchUpdate("""
				insert into ticket_escalations (ticket_id, cycle_started_at, deadline_at, priority)
				values (?, ?, ?, ?)
				on conflict do nothing
				""", marked, 100, (statement, ticket) -> {
			var cycle = ticket.responseDeadline();
			statement.setObject(1, ticket.id());
			statement.setObject(2, cycle.cycleStartedAt().atOffset(ZoneOffset.UTC));
			statement.setObject(3, cycle.deadlineAt().atOffset(ZoneOffset.UTC));
			statement.setString(4, ticket.priority().name());
		});
	}
}
