package com.ithelpdesk.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.Comment;
import com.ithelpdesk.domain.CommentPermission;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.CommentRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Adds and reads the comments of a ticket; the ticket itself and its history do not change (SR-14, HD-33). */
@Service
public class CommentService {
	private final CommentPermission permission = new CommentPermission();
	private final TicketRepository tickets;
	private final CommentRepository comments;
	private final Clock clock;

	public CommentService(TicketRepository tickets, CommentRepository comments, Clock clock) {
		this.tickets = tickets;
		this.comments = comments;
		this.clock = clock;
	}

	@Transactional
	public Comment add(UUID ticketId, String text, User actor) {
		// The text is checked first, so an invalid request is a 400 also for an unknown ticket.
		Comment.requireValidText(text);
		// The lock keeps a close or a reassignment from slipping in between the checks and the insert.
		Ticket ticket = tickets.findForUpdate(ticketId);
		requirePermission(actor, ticket);
		ticket.requireOpenForComments();
		// Read after the lock: a comment that waited for a reopen must not look older than the reopen.
		Comment comment = new Comment(text, actor, clock.instant());
		comments.append(ticketId, comment);
		return comment;
	}

	/** The comments of a CLOSED ticket stay readable. */
	@Transactional
	public List<Comment> read(UUID ticketId, User actor) {
		requirePermission(actor, tickets.findForRead(ticketId));
		return comments.findByTicket(ticketId);
	}

	private void requirePermission(User actor, Ticket ticket) {
		if (!permission.allows(actor, ticket)) {
			throw new SecurityException("Actor has no access to the comments of this ticket");
		}
	}
}
