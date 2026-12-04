package com.ithelpdesk.service;

import java.time.Clock;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketCreationService {
	private final TicketRepository tickets;
	private final Clock clock;

	public TicketCreationService(TicketRepository tickets, Clock clock) {
		this.tickets = tickets;
		this.clock = clock;
	}

	@Transactional
	public Ticket create(String requesterId, String title, String description, TicketCategory category,
			TicketImpact impact, TicketUrgency urgency, String location, String phone) {
		var ticket = Ticket.create(UUID.randomUUID(), requesterId, title, description, category,
				impact, urgency, location, phone, clock.instant());
		tickets.insert(ticket);
		return ticket;
	}
}
