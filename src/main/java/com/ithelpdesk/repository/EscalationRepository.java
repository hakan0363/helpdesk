package com.ithelpdesk.repository;

import java.time.ZoneOffset;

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
	public void recordIfAbsent(Ticket ticket) {
		var cycle = ticket.responseDeadline();
		database.update("""
				insert into ticket_escalations (ticket_id, cycle_started_at, deadline_at, priority)
				values (?, ?, ?, ?)
				on conflict do nothing
				""", ticket.id(), cycle.cycleStartedAt().atOffset(ZoneOffset.UTC),
				cycle.deadlineAt().atOffset(ZoneOffset.UTC), ticket.priority().name());
	}
}
