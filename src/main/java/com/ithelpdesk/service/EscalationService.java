package com.ithelpdesk.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.EscalationRepository;
import com.ithelpdesk.repository.TicketHistoryRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EscalationService {
	private final TicketRepository tickets;
	private final EscalationRepository records;
	private final TicketHistoryRepository history;
	private final SlaBreachService sla;
	private final Clock clock;

	public EscalationService(TicketRepository tickets, EscalationRepository records,
			TicketHistoryRepository history, SlaBreachService sla, Clock clock) {
		this.tickets = tickets;
		this.records = records;
		this.history = history;
		this.sla = sla;
		this.clock = clock;
	}

	public boolean isEscalated(UUID ticketId) {
		var ticket = tickets.findForUpdate(ticketId);
		return evaluate(ticket, clock.instant());
	}

	public List<Ticket> escalatedTickets() {
		return escalatedTickets(tickets.escalationCandidates(), clock.instant());
	}

	/** Use the same ticket snapshot and instant as the dashboard's overdue list. */
	List<Ticket> escalatedTickets(List<Ticket> candidates, Instant at) {
		return evaluateAll(candidates, at).stream()
				.sorted(Comparator.comparing(Ticket::priority)
						.thenComparing(ticket -> ticket.responseDeadline().deadlineAt())
						.thenComparing(Ticket::id))
				.toList();
	}

	List<Ticket> evaluateAll(List<Ticket> candidates) {
		return evaluateAll(candidates, clock.instant());
	}

	private List<Ticket> evaluateAll(List<Ticket> candidates, Instant at) {
		var snapshot = Clock.fixed(at, ZoneOffset.UTC);
		var marked = candidates.stream()
				.filter(ticket -> ticket.responseDeadline().isEscalated(snapshot))
				.toList();
		records.recordIfAbsent(marked);
		return marked;
	}

	/** Capture the previous deadline before either a response or a priority change can hide it. */
	boolean evaluate(Ticket ticket, Instant at) {
		if (!ticket.responseDeadline().isEscalated(Clock.fixed(at, ZoneOffset.UTC))) {
			return false;
		}
		records.recordIfAbsent(List.of(ticket));
		return true;
	}

	public void overridePriority(UUID ticketId, TicketPriority priority, User actor, String reason) {
		if (actor == null || actor.role() != Role.IT_MANAGER) {
			throw new SecurityException("Only an IT manager can override ticket priority");
		}
		Objects.requireNonNull(priority);
		var current = tickets.findForUpdate(ticketId);
		var now = clock.instant();
		var entry = new StatusHistory(ChangeType.PRIORITY, current.priority().name(), priority.name(),
				actor, now, reason);
		// An override can move a missed deadline into the future, even for P3 and P4.
		sla.evaluate(ticketId, current.responseDeadline(), now);
		evaluate(current, now);
		if (current.priority() == priority) {
			return;
		}
		var updated = current.withPriority(priority);
		tickets.updateLifecycle(updated);
		history.append(ticketId, entry);
		evaluate(updated, now);
	}
}
