package com.ithelpdesk.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.User;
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

	public List<StatusHistory> findByTicket(UUID ticketId) {
		return database.query("""
				select change_type, old_value, new_value, actor_id, actor_role, changed_at, reason
				from ticket_history where ticket_id = ? order by changed_at, id
				""", (row, index) -> {
			String actorId = row.getString("actor_id");
			User actor = actorId == null ? null : new User(actorId, Role.valueOf(row.getString("actor_role")));
			return new StatusHistory(ChangeType.valueOf(row.getString("change_type")),
					row.getString("old_value"), row.getString("new_value"), actor,
					row.getTimestamp("changed_at").toInstant(), row.getString("reason"));
		}, ticketId);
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
