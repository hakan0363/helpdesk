package com.ithelpdesk.service;

import java.time.Clock;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.ithelpdesk.domain.AssignmentDecision;
import com.ithelpdesk.domain.AssignmentPolicy;
import com.ithelpdesk.domain.ChangeType;
import com.ithelpdesk.domain.StatusChangePermission;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Technician;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.repository.TechnicianRepository;
import com.ithelpdesk.repository.TicketHistoryRepository;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Assigns and reassigns tickets; the ticket and its history change in one transaction (SR-10, SR-09). */
@Service
public class TicketAssignmentService {
	private final StatusChangePermission permission = new StatusChangePermission();
	private final AssignmentPolicy policy;
	private final TicketRepository tickets;
	private final TechnicianRepository technicians;
	private final TicketHistoryRepository history;
	private final Clock clock;

	public TicketAssignmentService(TicketRepository tickets, TechnicianRepository technicians,
			TicketHistoryRepository history, Clock clock,
			@Value("${helpdesk.assignment.max-active-tickets}") int maxActiveTickets) {
		this.policy = new AssignmentPolicy(maxActiveTickets);
		this.tickets = tickets;
		this.technicians = technicians;
		this.history = history;
		this.clock = clock;
	}

	@Transactional
	public Ticket assign(UUID ticketId, String technicianId, User actor) {
		Ticket current = tickets.findForUpdate(ticketId);
		if (!permission.allows(actor, current, TicketStatus.ASSIGNED, TransitionReason.STANDARD)) {
			throw new SecurityException("Actor cannot assign this ticket");
		}
		// The lock makes assignments to one technician wait for each other, so the count below stays correct.
		Technician technician = technicians.findForUpdate(technicianId)
				.orElseThrow(() -> new NoSuchElementException("Technician not found: " + technicianId));
		// The status rule comes first: a finished ticket is rejected before the technician is judged.
		Ticket assigned = current.assignTo(technician.id());
		requireAccepted(policy.decide(current, technician, tickets.countActiveTickets(technician.id())));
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

	private static void requireAccepted(AssignmentDecision decision) {
		if (!decision.accepted()) {
			throw new AssignmentRejectedException(decision.rejection());
		}
	}
}
