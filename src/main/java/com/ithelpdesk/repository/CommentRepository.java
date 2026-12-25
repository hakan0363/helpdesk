package com.ithelpdesk.repository;

import java.sql.Timestamp;
import java.util.UUID;

import com.ithelpdesk.domain.Comment;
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

	@Transactional(propagation = Propagation.MANDATORY)
	public void append(UUID ticketId, Comment comment) {
		database.update("""
				insert into ticket_comments (ticket_id, author_id, author_role, text, created_at)
				values (?, ?, ?, ?, ?)
				""", ticketId, comment.author().id(), comment.author().role().name(), comment.text(),
				Timestamp.from(comment.createdAt()));
	}
}
