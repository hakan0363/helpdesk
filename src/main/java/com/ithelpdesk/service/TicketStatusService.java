package com.ithelpdesk.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.ReopenPolicy;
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
	private final ReopenPolicy reopenPolicy = new ReopenPolicy();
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
		var now = clock.instant();
		if (status == TicketStatus.REOPENED) {
			return reopen(current, actor, now);
		}
		var ticket = current.changeStatus(status, reason);
		var deadline = ticket.responseDeadline();
		var updated = switch (ticket.status()) {
			case IN_PROGRESS -> {
				escalations.evaluate(current, now);
				yield ticket.withResponseDeadline(sla.recordFirstResponse(ticketId, deadline, now));
			}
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

	/** Every reopen comes through here, so the SR-13 limits cannot be passed by. */
	private Ticket reopen(Ticket current, User actor, Instant now) {
		var result = reopenPolicy.reopen(current, tickets.reopenHistory(current.id()),
				Clock.fixed(now, ZoneOffset.UTC));
		var reopened = result.ticket().withResponseDeadline(current.responseDeadline().restartOnReopen(now));
		tickets.updateLifecycle(reopened);
		tickets.updateReopenHistory(reopened.id(), result.history());
		history.append(reopened.id(), new StatusHistory(ChangeType.STATUS, current.status().name(),
				reopened.status().name(), actor, now, null));
		if (current.assigneeId() != null) {
			history.append(reopened.id(), new StatusHistory(ChangeType.ASSIGNMENT, current.assigneeId(),
					null, actor, now, null));
		}
		return reopened;
	}
}
