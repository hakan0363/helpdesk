package com.ithelpdesk.repository;

import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
class TicketEntity {
	@Id
	private UUID id;

	@Column(nullable = false, columnDefinition = "text")
	private String requesterId;

	@Column(nullable = false, columnDefinition = "text")
	private String title;

	@Column(nullable = false, columnDefinition = "text")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private TicketCategory category;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private TicketImpact impact;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private TicketUrgency urgency;

	@Column(columnDefinition = "text")
	private String location;

	@Column(columnDefinition = "text")
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private TicketStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private TicketPriority priority;

	@Column(nullable = false)
	private Instant createdAt;

	protected TicketEntity() {
	}

	TicketEntity(Ticket ticket) {
		id = ticket.id();
		requesterId = ticket.requesterId();
		title = ticket.title();
		description = ticket.description();
		category = ticket.category();
		impact = ticket.impact();
		urgency = ticket.urgency();
		location = ticket.location();
		phone = ticket.phone();
		status = ticket.status();
		priority = ticket.priority();
		createdAt = ticket.createdAt();
	}
}
