package com.ithelpdesk.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.Comment;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Stores the comments of a ticket (SR-14, HD-33). */
@Repository
public class CommentRepository {
	private final JdbcTemplate database;

	public CommentRepository(JdbcTemplate database) {
		this.database = database;
	}

	/** Oldest first; the id decides between comments with the same time. */
	public List<Comment> findByTicket(UUID ticketId) {
		return database.query("""
				select author_id, author_role, text, created_at
				from ticket_comments where ticket_id = ? order by created_at, id
				""", (row, index) -> new Comment(row.getString("text"),
				new User(row.getString("author_id"), Role.valueOf(row.getString("author_role"))),
				row.getTimestamp("created_at").toInstant()), ticketId);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void append(UUID ticketId, Comment comment) {
		database.update("""
				insert into ticket_comments (ticket_id, author_id, author_role, text, created_at)
				values (?, ?, ?, ?, ?)
				""", ticketId, comment.author().id(), comment.author().role().name(), comment.text(),
				Timestamp.from(comment.createdAt()));
	}
}
