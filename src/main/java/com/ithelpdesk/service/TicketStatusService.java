package com.ithelpdesk.service;

import java.time.Clock;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketStatusService {
	private final TicketRepository tickets;
	private final SlaBreachService sla;
	private final Clock clock;

	public TicketStatusService(TicketRepository tickets, SlaBreachService sla, Clock clock) {
		this.tickets = tickets;
		this.sla = sla;
		this.clock = clock;
	}

	@Transactional
	public Ticket changeStatus(UUID ticketId, TicketStatus status, TransitionReason reason, User actor) {
		return changeStatus(ticketId, status, reason);
	}

	/**
	 * Applies an authorized transition. Callers that check mutable ticket state must do so
	 * on the locked ticket in the same transaction.
	 */
	@Transactional
	public Ticket changeStatus(UUID ticketId, TicketStatus status, TransitionReason reason) {
		var ticket = tickets.findForUpdate(ticketId).changeStatus(status, reason);
		var deadline = ticket.responseDeadline();
		var updated = switch (ticket.status()) {
			case IN_PROGRESS -> ticket.withResponseDeadline(sla.recordFirstResponse(ticketId, deadline, clock.instant()));
			case REOPENED -> ticket.withResponseDeadline(deadline.restartOnReopen(clock.instant()));
			default -> ticket;
		};
		tickets.updateLifecycle(updated);
		return updated;
	}
}
