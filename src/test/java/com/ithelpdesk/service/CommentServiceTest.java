package com.ithelpdesk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.Comment;
import com.ithelpdesk.domain.ResponseDeadline;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.CommentRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.junit.jupiter.api.Test;

/** HD-33: the time of a comment when the request had to wait for the ticket lock. */
class CommentServiceTest {
	private static final Instant REQUEST_ARRIVED = Instant.parse("2026-12-02T10:00:00Z");
	private static final Instant LOCK_RECEIVED = Instant.parse("2026-12-02T10:00:05Z");

	private final TicketRepository tickets = mock(TicketRepository.class);
	private final CommentRepository comments = mock(CommentRepository.class);
	private final Clock clock = mock(Clock.class);

	/** Otherwise a comment that waited for a reopen looks as if it was written on the closed ticket. */
	@Test
	void commentGetsTheTimeAfterTheTicketLock() {
		UUID ticketId = UUID.randomUUID();
		User requester = new User("alice", Role.REQUESTER);
		when(clock.instant()).thenReturn(REQUEST_ARRIVED);
		when(tickets.findForUpdate(ticketId)).thenAnswer(waitForTheLock -> {
			when(clock.instant()).thenReturn(LOCK_RECEIVED);
			return reopenedTicket(ticketId);
		});

		Comment comment = new CommentService(tickets, comments, clock).add(ticketId, "Still broken", requester);

		assertThat(comment.createdAt()).isEqualTo(LOCK_RECEIVED);
		verify(comments).append(ticketId, comment);
	}

	private static Ticket reopenedTicket(UUID id) {
		return new Ticket(id, "alice", "Network unavailable", "No connection in the lab",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null,
				TicketStatus.REOPENED, TicketPriority.P3, Instant.EPOCH,
				ResponseDeadline.start(Instant.EPOCH, TicketPriority.P3), null);
	}
}
