package com.ithelpdesk.service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TicketHistoryRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Assigns and reassigns tickets; the ticket and its history change in one transaction (SR-10, SR-09). */
@Service
public class TicketAssignmentService {
	private final TicketRepository tickets;
	private final TicketHistoryRepository history;
	private final Clock clock;

	public TicketAssignmentService(TicketRepository tickets, TicketHistoryRepository history, Clock clock) {
		this.tickets = tickets;
		this.history = history;
		this.clock = clock;
	}

	@Transactional
	public Ticket assign(UUID ticketId, String technicianId, User actor) {
		Ticket current = tickets.findForUpdate(ticketId);
		Ticket assigned = current.assignTo(technicianId);
		Instant now = clock.instant();

		tickets.updateLifecycle(assigned);
		if (current.status() != assigned.status()) {
			history.append(ticketId, new StatusHistory(ChangeType.STATUS, current.status().name(),
					assigned.status().name(), actor, now, null));
		}
		history.append(ticketId, new StatusHistory(ChangeType.ASSIGNMENT, current.assigneeId(),
				assigned.assigneeId(), actor, now, null));
		return assigned;
	}
}
