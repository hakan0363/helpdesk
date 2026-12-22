package com.ithelpdesk.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Ticket(UUID id, String requesterId, String title, String description,
		TicketCategory category, TicketImpact impact, TicketUrgency urgency, String location, String phone,
		TicketStatus status, TicketPriority priority, Instant createdAt, ResponseDeadline responseDeadline,
		String assigneeId) {

	private static final StatusTransitionRule RULE = new StatusTransitionRule();

	public Ticket {
		Objects.requireNonNull(responseDeadline);
	}

	/** Initializes the first cycle. Use the constructor that accepts the deadline when restoring an existing cycle. */
	public Ticket(UUID id, String requesterId, String title, String description,
			TicketCategory category, TicketImpact impact, TicketUrgency urgency, String location, String phone,
			TicketStatus status, TicketPriority priority, Instant createdAt) {
		this(id, requesterId, title, description, category, impact, urgency, location, phone, status, priority,
				createdAt, ResponseDeadline.start(createdAt, priority));
	}

	/** Restores a ticket with its response cycle and no assignee (the assignee is not stored yet). */
	public Ticket(UUID id, String requesterId, String title, String description,
			TicketCategory category, TicketImpact impact, TicketUrgency urgency, String location, String phone,
			TicketStatus status, TicketPriority priority, Instant createdAt, ResponseDeadline responseDeadline) {
		this(id, requesterId, title, description, category, impact, urgency, location, phone, status, priority,
				createdAt, responseDeadline, null);
	}

	public static Ticket create(UUID id, String requesterId, String title, String description,
			TicketCategory category, TicketImpact impact, TicketUrgency urgency, String location, String phone,
			Instant createdAt) {
		requireText("requesterId", requesterId);
		requireText("title", title);
		requireText("description", description);
		requireField("category", category);
		requireField("impact", impact);
		requireField("urgency", urgency);
		if (category.requiresLocation()) {
			requireText("location", location);
		}
		return new Ticket(id, requesterId, title, description, category, impact, urgency, location, phone,
				TicketStatus.OPEN, TicketPriority.from(impact, urgency), createdAt);
	}

	/** Moves the ticket to another status if the decision table allows it (SR-05, SR-15, HD-7). */
	public Ticket changeStatus(TicketStatus to, TransitionReason reason) {
		if (!RULE.allows(status, to, reason)) {
			throw new InvalidStatusTransitionException(status, to);
		}

		return with(to, assigneeId);
	}

	/** Gives the ticket to a technician and moves it to ASSIGNED (SR-05, SR-10, HD-46). */
	public Ticket assignTo(String technicianId) {
		requireText("technicianId", technicianId);
		return changeStatus(TicketStatus.ASSIGNED, TransitionReason.STANDARD)
				.with(TicketStatus.ASSIGNED, technicianId);
	}

	/** Removes the assignee and keeps the status; used by a successful reopen (SR-13, HD-55). */
	Ticket unassigned() {
		return with(status, null);
	}

	public Ticket withPriority(TicketPriority newPriority) {
		return new Ticket(id, requesterId, title, description, category, impact, urgency, location, phone,
				status, newPriority, createdAt, responseDeadline.changePriority(newPriority), assigneeId);
	}

	public Ticket withResponseDeadline(ResponseDeadline deadline) {
		return new Ticket(id, requesterId, title, description, category, impact, urgency, location, phone, status,
				priority, createdAt, deadline, assigneeId);
	}

	/** Copy with a new status and assignee; the one place that lists every field of an existing ticket. */
	private Ticket with(TicketStatus newStatus, String newAssigneeId) {
		return new Ticket(id, requesterId, title, description, category, impact, urgency, location, phone,
				newStatus, priority, createdAt, responseDeadline, newAssigneeId);
	}

	private static void requireText(String field, String value) {
		requireField(field, value);
		if (value.isBlank()) {
			throw new TicketValidationException(field, "Must not be blank.");
		}
	}

	private static void requireField(String field, Object value) {
		if (value == null) {
			throw new TicketValidationException(field, "Required field.");
		}
	}
}
