package com.ithelpdesk.repository;

import java.sql.Timestamp;
import java.util.UUID;

import com.ithelpdesk.domain.StatusHistory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class TicketHistoryRepository {
	private final JdbcTemplate database;

	public TicketHistoryRepository(JdbcTemplate database) {
		this.database = database;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void append(UUID ticketId, StatusHistory entry) {
		var actor = entry.changedBy();
		database.update("""
				insert into ticket_history
					(ticket_id, change_type, old_value, new_value, actor_id, actor_role, changed_at, reason)
				values (?, ?, ?, ?, ?, ?, ?, ?)
				""", ticketId, entry.changeType().name(), entry.oldValue(), entry.newValue(),
				actor == null ? null : actor.id(), actor == null ? null : actor.role().name(),
				Timestamp.from(entry.changedAt()), entry.reason());
	}
}
