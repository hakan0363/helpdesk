package com.ithelpdesk.service;

import java.util.List;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.User;
import org.springframework.stereotype.Service;

@Service
public class EscalationService {
	public boolean isEscalated(UUID ticketId) {
		return false;
	}

	public List<Ticket> escalatedTickets() {
		return List.of();
	}

	public void overridePriority(UUID ticketId, TicketPriority priority, User actor, String reason) {
	}
}
