package com.ithelpdesk.service;

import java.time.Clock;
import java.util.UUID;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.StatusChangePermission;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TicketHistoryRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketStatusService {
	private final StatusChangePermission permission = new StatusChangePermission();
	private final TicketHistoryRepository history;
	private final EscalationService escalations;
	private final TicketRepository tickets;
	private final SlaBreachService sla;
	private final Clock clock;

	public TicketStatusService(TicketRepository tickets, SlaBreachService sla, Clock clock,
			TicketHistoryRepository history, EscalationService escalations) {
		this.escalations = escalations;
		this.history = history;
		this.tickets = tickets;
		this.sla = sla;
		this.clock = clock;
	}

	@Transactional
	public Ticket changeStatus(UUID ticketId, TicketStatus status, TransitionReason reason, User actor) {
		var current = tickets.findForUpdate(ticketId);
		if (actor == null || actor.id() == null || actor.id().isBlank()
				|| !permission.allows(actor, current, status, reason)) {
			throw new SecurityException("Actor cannot change this ticket to " + status);
		}
		var ticket = current.changeStatus(status, reason);
		var now = clock.instant();
		var deadline = ticket.responseDeadline();
		var updated = switch (ticket.status()) {
			case IN_PROGRESS -> {
				escalations.evaluate(current, now);
				yield ticket.withResponseDeadline(sla.recordFirstResponse(ticketId, deadline, now));
			}
			case REOPENED -> ticket.withResponseDeadline(deadline.restartOnReopen(now));
			default -> ticket;
		};
		tickets.updateLifecycle(updated);
		if (updated.status() == TicketStatus.CLOSED) {
			tickets.recordClosing(ticketId, now);
		}
		if (current.status() != updated.status()) {
			history.append(ticketId, new StatusHistory(ChangeType.STATUS, current.status().name(),
					updated.status().name(), actor, now, null));
		}
		return updated;
	}
}
