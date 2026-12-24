package com.ithelpdesk.repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ithelpdesk.domain.SlaTracker.Breach;
import com.ithelpdesk.domain.SlaTracker.BreachStore;
import com.ithelpdesk.domain.Ticket;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SlaBreachRepository implements BreachStore {
	private static final String INSERT = """
			insert into sla_breaches (ticket_id, cycle_started_at, deadline_at)
			values (?, ?, ?)
			on conflict do nothing
			""";

	private final JdbcTemplate database;

	public SlaBreachRepository(JdbcTemplate database) {
		this.database = database;
	}

	@Override
	public void recordIfAbsent(UUID ticketId, Breach breach) {
		database.update(INSERT, ticketId, breach.cycleStartedAt().atOffset(ZoneOffset.UTC),
				breach.deadlineAt().atOffset(ZoneOffset.UTC));
	}

	/** The dashboard has already evaluated these tickets at one shared instant. */
	public void recordOverdueCycles(List<Ticket> overdue) {
		if (overdue.isEmpty()) {
			return;
		}
		database.batchUpdate(INSERT, overdue, 100, (statement, ticket) -> {
			var cycle = ticket.responseDeadline();
			statement.setObject(1, ticket.id());
			statement.setObject(2, cycle.cycleStartedAt().atOffset(ZoneOffset.UTC));
			statement.setObject(3, cycle.deadlineAt().atOffset(ZoneOffset.UTC));
		});
	}

	public Map<UUID, Long> countsByTicket() {
		Map<UUID, Long> counts = new HashMap<>();
		database.query("select ticket_id, count(*) from sla_breaches group by ticket_id", row -> {
			counts.put(row.getObject(1, UUID.class), row.getLong(2));
		});
		return counts;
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
