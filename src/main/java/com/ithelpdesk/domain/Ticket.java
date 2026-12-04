package com.ithelpdesk.domain;

import java.time.Instant;
import java.util.UUID;

public record Ticket(UUID id, String requesterId, String title, String description,
		TicketCategory category, TicketImpact impact, TicketUrgency urgency, String location, String phone,
		TicketStatus status, TicketPriority priority, Instant createdAt) {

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
