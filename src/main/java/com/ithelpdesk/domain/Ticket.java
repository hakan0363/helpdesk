package com.ithelpdesk.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Ticket(UUID id, String requesterId, String title, String description,
		TicketCategory category, TicketImpact impact, TicketUrgency urgency, String location, String phone,
		TicketStatus status, TicketPriority priority, Instant createdAt, ResponseDeadline responseDeadline) {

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

		return new Ticket(
				id,
				requesterId,
				title,
				description,
				category,
				impact,
				urgency,
				location,
				phone,
				to,
				priority,
				createdAt,
				responseDeadline);
	}

	public Ticket withResponseDeadline(ResponseDeadline deadline) {
		return new Ticket(id, requesterId, title, description, category, impact, urgency, location, phone, status,
				priority, createdAt, deadline);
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
