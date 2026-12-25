package com.ithelpdesk.repository;

import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.ReopenHistory;
import com.ithelpdesk.domain.ResponseDeadline;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.User;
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

	private Instant responseCycleStartedAt;
	private Instant responseDeadlineAt;
	private Boolean responseRecorded;
	private String assigneeId;
	private Instant closedAt;
	
	@Column(columnDefinition = "text")
	private String creatorId;

	@Enumerated(EnumType.STRING)
	@Column(length = 32)
	private Role creatorRole;

	@Column(nullable = false)
	private int reopenCount;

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
		createdAt = ticket.createdAt();
		updateLifecycle(ticket);
	}
	
	TicketEntity(Ticket ticket, User creator) {
		this(ticket);
		creatorId = creator.id();
		creatorRole = creator.role();
	}

	/** Rows without a creator (tests that insert with SQL) count the requester as creator. */
	User creator() {
		if (creatorId == null) {
			return new User(requesterId, Role.REQUESTER);
		}
		return new User(creatorId, creatorRole);
	}

	Ticket toDomain() {
		// Rows created before V3, including demo seeds, have their initial cycle at creation.
		var deadline = responseCycleStartedAt == null
				? ResponseDeadline.start(createdAt, priority)
				: ResponseDeadline.restore(responseCycleStartedAt, priority, responseDeadlineAt, responseRecorded);
		return new Ticket(id, requesterId, title, description, category, impact, urgency, location, phone,
				status, priority, createdAt, deadline, assigneeId);
	}

	void updateLifecycle(Ticket ticket) {
		var deadline = ticket.responseDeadline();
		priority = ticket.priority();
		status = ticket.status();
		assigneeId = ticket.assigneeId();
		responseCycleStartedAt = deadline.cycleStartedAt();
		responseDeadlineAt = deadline.deadlineAt();
		responseRecorded = deadline.responded();
	}

	void closeAt(Instant at) {
		closedAt = at;
	}

	ReopenHistory reopenHistory() {
		return new ReopenHistory(reopenCount, closedAt);
	}

	void updateReopenHistory(ReopenHistory history) {
		reopenCount = history.reopenCount();
		closedAt = history.closedAt();
	}
}
