package com.ithelpdesk.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TicketHistoryRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TicketReadService {
	private final TicketRepository tickets;
	private final TicketHistoryRepository history;
	private final EscalationService escalations;

	public TicketReadService(TicketRepository tickets, TicketHistoryRepository history, EscalationService escalations) {
		this.tickets = tickets;
		this.history = history;
		this.escalations = escalations;
	}

	public List<Summary> list(User actor, TicketStatus status, Pageable page) {
		var visible = tickets.findVisibleTo(actor, null, status, page);
		var marked = escalations.evaluateAll(visible).stream().map(Ticket::id).collect(Collectors.toSet());
		return visible.stream().map(ticket -> new Summary(ticket, marked.contains(ticket.id()))).toList();
	}

	public Details get(User actor, UUID id) {
		var visible = tickets.findVisibleTo(actor, id, null, Pageable.unpaged());
		if (visible.isEmpty()) {
			if (tickets.exists(id)) {
				throw new SecurityException("Ticket access denied");
			}
			throw new NoSuchElementException("Ticket not found");
		}
		var ticket = visible.getFirst();
		boolean marked = !escalations.evaluateAll(visible).isEmpty();
		var creator = tickets.creatorOf(id);
		var creation = new StatusHistory(ChangeType.CREATION, null, null, creator, ticket.createdAt(), null);
		var entries = new ArrayList<StatusHistory>();
		entries.add(creation);
		entries.addAll(history.findByTicket(id));
		return new Details(new Summary(ticket, marked), ticket.requesterId(), creator, ticket.description(), entries); 
	}

	public record Summary(UUID id, String title, TicketStatus status, TicketPriority priority,
			Instant createdAt, Instant responseDeadlineAt, boolean escalated) {
		Summary(Ticket ticket, boolean escalated) {
			this(ticket.id(), ticket.title(), ticket.status(), ticket.priority(), ticket.createdAt(),
					ticket.responseDeadline().deadlineAt(), escalated);
		}
	}

		public record Details(Summary summary, String requesterId, User creator, String description,
			List<StatusHistory> history) {
	}
}
