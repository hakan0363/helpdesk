package com.ithelpdesk.repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.SlaTracker.BreachStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SlaBreachRepository implements BreachStore {
	private final JdbcTemplate database;

	public SlaBreachRepository(JdbcTemplate database) {
		this.database = database;
	}

	@Override
	public void recordIfAbsent(UUID ticketId, Breach breach) {
		database.update("""
				insert into sla_breaches (ticket_id, cycle_started_at, deadline_at)
				values (?, ?, ?)
				on conflict do nothing
				""", ticketId, breach.cycleStartedAt().atOffset(ZoneOffset.UTC),
				breach.deadlineAt().atOffset(ZoneOffset.UTC));
	}

	@Override
	public List<Breach> findByTicket(UUID ticketId) {
		return database.query("""
				select cycle_started_at, deadline_at
				from sla_breaches
				where ticket_id = ?
				order by cycle_started_at
				""", (row, index) -> new Breach(row.getObject("cycle_started_at", OffsetDateTime.class).toInstant(),
				row.getObject("deadline_at", OffsetDateTime.class).toInstant()), ticketId);
	}
}
