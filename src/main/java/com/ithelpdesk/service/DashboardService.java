package com.ithelpdesk.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.SlaBreachRepository;
import com.ithelpdesk.repository.TechnicianRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
	private final TicketRepository tickets;
	private final TechnicianRepository technicians;
	private final EscalationService escalations;
	private final SlaBreachRepository breaches;
	private final Clock clock;

	public DashboardService(TicketRepository tickets, TechnicianRepository technicians,
			EscalationService escalations, SlaBreachRepository breaches, Clock clock) {
		this.tickets = tickets;
		this.technicians = technicians;
		this.escalations = escalations;
		this.breaches = breaches;
		this.clock = clock;
	}

	/** Reading the dashboard records newly observed breaches and escalations (SR-07, SR-16). */
	@Transactional
	public Dashboard read(User actor) {
		if (actor == null || actor.role() != Role.IT_MANAGER) {
			throw new SecurityException("Only IT managers can read the dashboard");
		}
		var counts = new EnumMap<TicketStatus, Integer>(TicketStatus.class);
		for (TicketStatus status : TicketStatus.values()) {
			counts.put(status, 0);
		}
		var workload = new LinkedHashMap<String, Integer>();
		technicians.allIds().forEach(id -> workload.put(id, 0));
		var all = tickets.findVisibleTo(actor, null, null, Pageable.unpaged());
		var snapshot = Clock.fixed(clock.instant(), java.time.ZoneOffset.UTC);
		var waiting = new ArrayList<WaitingTicket>();
		var overdue = new ArrayList<Ticket>();
		for (Ticket ticket : all) {
			counts.merge(ticket.status(), 1, Integer::sum);
			if (ticket.assigneeId() != null && tickets.isActive(ticket.status())) {
				workload.merge(ticket.assigneeId(), 1, Integer::sum);
			}
			if (ticket.responseDeadline().isOverdue(snapshot)) {
				overdue.add(ticket);
			}
			// Reassignment can put an already answered ticket back in the waiting queue.
			switch (ticket.status()) {
				case OPEN, ASSIGNED, REOPENED -> waiting.add(new WaitingTicket(ticket, snapshot.instant()));
				default -> { }
			}
		}
		waiting.sort(Comparator.comparing(WaitingTicket::waitingSince).thenComparing(WaitingTicket::id));
		breaches.recordOverdueCycles(overdue);
		var missed = breaches.countsByTicket();
		// Include earlier cycles even after a response, priority change or reopen.
		var affected = all.stream().filter(ticket -> missed.containsKey(ticket.id()))
				.map(ticket -> new BreachedTicket(ticket.id(), ticket.title(), ticket.status(),
						ticket.priority(), missed.get(ticket.id())))
				.toList();
		long total = affected.stream().mapToLong(BreachedTicket::breachCount).sum();
		var overdueTickets = overdue.stream().map(DeadlineTicket::new)
				.sorted(Comparator.comparing(DeadlineTicket::responseDeadlineAt).thenComparing(DeadlineTicket::id))
				.toList();
		var escalated = escalations.escalatedTickets(all, snapshot.instant()).stream().map(DeadlineTicket::new).toList();
		return new Dashboard(snapshot.instant(), counts, workload, waiting, overdueTickets, escalated, total, affected);
	}

	public record Dashboard(Instant asOf, Map<TicketStatus, Integer> statusCounts,
			Map<String, Integer> activeTicketsByTechnician, List<WaitingTicket> waitingTickets,
			List<DeadlineTicket> overdueTickets, List<DeadlineTicket> escalatedTickets,
			long totalBreaches, List<BreachedTicket> breachedTickets) {
	}

	public record BreachedTicket(UUID id, String title, TicketStatus status, TicketPriority priority, long breachCount) {
	}

	public record WaitingTicket(UUID id, String title, TicketStatus status, TicketPriority priority,
			Instant waitingSince, long waitingSeconds) {
		WaitingTicket(Ticket ticket, Instant now) {
			this(ticket.id(), ticket.title(), ticket.status(), ticket.priority(),
					ticket.responseDeadline().cycleStartedAt(),
					Duration.between(ticket.responseDeadline().cycleStartedAt(), now).toSeconds());
		}
	}

	public record DeadlineTicket(UUID id, String title, TicketStatus status, TicketPriority priority,
			Instant responseDeadlineAt) {
		DeadlineTicket(Ticket ticket) {
			this(ticket.id(), ticket.title(), ticket.status(), ticket.priority(), ticket.responseDeadline().deadlineAt());
		}
	}
}
