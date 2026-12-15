package com.ithelpdesk.controller;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TicketValidationException;
import com.ithelpdesk.service.TicketCreationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketController {
	private final TicketCreationService ticketCreation;

	public TicketController(TicketCreationService ticketCreation) {
		this.ticketCreation = ticketCreation;
	}

	@PostMapping("/api/tickets")
	@ResponseStatus(HttpStatus.CREATED)
	TicketCreated create(@RequestBody CreateTicketRequest request) {
		var ticket = ticketCreation.create(request.requesterId(), request.title(), request.description(),
				parseChoice("category", request.category(), TicketCategory.class),
				parseChoice("impact", request.impact(), TicketImpact.class),
				parseChoice("urgency", request.urgency(), TicketUrgency.class),
				request.location(), request.phone());
		return new TicketCreated(ticket.id(), ticket.status(), ticket.priority(), ticket.createdAt(),
				ticket.responseDeadline().deadlineAt());
	}

	@ExceptionHandler(TicketValidationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	FieldErrors invalidTicket(TicketValidationException error) {
		return new FieldErrors(Map.of(error.field(), error.getMessage()));
	}

	private static <E extends Enum<E>> E parseChoice(String field, String value, Class<E> type) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return Enum.valueOf(type, value.strip().toUpperCase(Locale.ROOT).replace(' ', '_'));
		} catch (IllegalArgumentException error) {
			throw new TicketValidationException(field, "Unsupported value.");
		}
	}

	record CreateTicketRequest(String requesterId, String title, String description, String category,
			String impact, String urgency, String location, String phone) {
	}

	record TicketCreated(UUID id, TicketStatus status, TicketPriority priority, Instant createdAt,
			Instant responseDeadlineAt) {
	}

	record FieldErrors(Map<String, String> errors) {
	}
}
