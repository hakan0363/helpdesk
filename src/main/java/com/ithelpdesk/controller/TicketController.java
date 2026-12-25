package com.ithelpdesk.controller;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.ithelpdesk.domain.Comment;
import com.ithelpdesk.domain.InvalidStatusTransitionException;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.ReopenRejectedException;
import com.ithelpdesk.domain.StatusHistory;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketClosedException;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TicketValidationException;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.service.AssignmentRejectedException;
import com.ithelpdesk.service.CommentService;
import com.ithelpdesk.service.DashboardService;
import com.ithelpdesk.service.TicketAssignmentService;
import com.ithelpdesk.service.TicketCreationService;
import com.ithelpdesk.service.TicketReadService;
import com.ithelpdesk.service.TicketReadService.Summary;
import com.ithelpdesk.service.TicketStatusService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketController {
	/** The other statuses have their own endpoint: assigning (HD-62), reopening (HD-64), category change (HD-34). */
	private static final Set<TicketStatus> STATUS_TARGETS =
			Set.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CLOSED);

	private final TicketCreationService ticketCreation;
	private final TicketReadService ticketReads;
	private final TicketStatusService ticketStatuses;
	private final TicketAssignmentService ticketAssignment;
	private final CommentService comments;
	private final DashboardService dashboard;

	public TicketController(TicketCreationService ticketCreation, TicketReadService ticketReads,
			TicketStatusService ticketStatuses, TicketAssignmentService ticketAssignment,
			CommentService comments, DashboardService dashboard) {
		this.ticketCreation = ticketCreation;
		this.ticketReads = ticketReads;
		this.ticketStatuses = ticketStatuses;
		this.ticketAssignment = ticketAssignment;
		this.comments = comments;
		this.dashboard = dashboard;
	}

	@GetMapping("/api/dashboard")
	DashboardService.Dashboard dashboard(@RequestHeader HttpHeaders headers) {
		return dashboard.read(ActorHeaders.read(headers));
	}

	@GetMapping("/api/tickets")
	List<Summary> list(@RequestHeader HttpHeaders headers,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) String page,
			@RequestParam(required = false) String size) {
		User actor = ActorHeaders.read(headers);
		if (status == null && page == null && size == null) {
			return ticketReads.list(actor, null, Pageable.unpaged());
		}
		TicketStatus filter = parseChoice("status", status, TicketStatus.class);
		if (status != null && filter == null) {
			throw new TicketValidationException("status", "Provide a ticket status.");
		}
		int limit = size == null ? 50 : boundedNumber("size", size, 1, 50);
		int index = page == null ? 0 : boundedNumber("page", page, 0, Integer.MAX_VALUE / limit);
		return ticketReads.list(actor, filter, PageRequest.of(index, limit));
	}

	private static int boundedNumber(String field, String value, int min, int max) {
		try {
			int number = Integer.parseInt(value);
			if (number >= min && number <= max) {
				return number;
			}
		} catch (NumberFormatException ignored) {
			// Malformed numbers and out-of-range values use the same field error.
		}
		throw new TicketValidationException(field, "Expected an integer between " + min + " and " + max + ".");
	}

	@GetMapping("/api/tickets/{id}")
	TicketDetails get(@PathVariable UUID id, @RequestHeader HttpHeaders headers) {
		var details = ticketReads.get(ActorHeaders.read(headers), id);
				return new TicketDetails(details.summary(), details.requesterId(), details.creator(),
				details.description(), details.history());
	}

	@PostMapping("/api/tickets/{id}/status")
	StatusChanged changeStatus(@PathVariable UUID id, @RequestHeader HttpHeaders headers,
			@RequestBody ChangeStatusRequest request) {
		var actor = ActorHeaders.read(headers);
		var target = parseChoice("status", request.status(), TicketStatus.class);
		if (target == null || !STATUS_TARGETS.contains(target)) {
			throw new TicketValidationException("status", "Must be IN_PROGRESS, RESOLVED or CLOSED.");
		}
		var ticket = ticketStatuses.changeStatus(id, target, TransitionReason.STANDARD, actor);
		return new StatusChanged(ticket.id(), ticket.status());
	}

	@PostMapping("/api/tickets/{id}/reopen")
	StatusChanged reopen(@PathVariable UUID id, @RequestHeader HttpHeaders headers) {
		var actor = ActorHeaders.read(headers);
		var ticket = ticketStatuses.changeStatus(id, TicketStatus.REOPENED, TransitionReason.STANDARD, actor);
		return new StatusChanged(ticket.id(), ticket.status());
	}

	@ExceptionHandler(ReopenRejectedException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	Rejection rejectedReopen(ReopenRejectedException error) {
		return new Rejection(error.reason().name());
	}

	@ExceptionHandler(InvalidStatusTransitionException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	Rejection invalidTransition() {
		return new Rejection("INVALID_STATUS_TRANSITION");
	}

	@ExceptionHandler(SecurityException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	void forbidden() {
	}

	@ExceptionHandler(NoSuchElementException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	void notFound() {
	}

	@PostMapping("/api/tickets")
	@ResponseStatus(HttpStatus.CREATED)
	TicketCreated create(@RequestHeader HttpHeaders headers, @RequestBody CreateTicketRequest request) {
		var actor = ActorHeaders.read(headers);
		if (request.requesterId() != null) {
			throw new TicketValidationException("requesterId", "Requester ID must not be provided.");
		}
				String requester = actor.id();
		if (request.forUserId() != null) {
			String forUserId = request.forUserId().strip();
			if (forUserId.isBlank()) {
				throw new TicketValidationException("forUserId", "Must not be blank.");
			}
			boolean forSomeoneElse = !forUserId.equals(actor.id());
			if (forSomeoneElse && actor.role() != Role.IT_MANAGER) {
				throw new SecurityException("Only the IT manager may create a ticket for another user.");
			}
			requester = forUserId;
		}
		var ticket = ticketCreation.create(actor, requester, request.title(), request.description(),
				parseChoice("category", request.category(), TicketCategory.class),
				parseChoice("impact", request.impact(), TicketImpact.class),
				parseChoice("urgency", request.urgency(), TicketUrgency.class),
				request.location(), request.phone());
		return new TicketCreated(ticket.id(), ticket.status(), ticket.priority(), ticket.createdAt(),
				ticket.responseDeadline().deadlineAt());
	}

	@PostMapping("/api/tickets/{id}/assignment")
	TicketAssigned assign(@PathVariable UUID id, @RequestBody AssignTicketRequest request,
			@RequestHeader HttpHeaders headers) {
		User actor = ActorHeaders.read(headers);
		String technicianId = request.technicianId();
		if (technicianId == null || technicianId.isBlank()) {
			throw new TicketValidationException("technicianId", "Must not be blank.");
		}
		Ticket ticket = ticketAssignment.assign(id, technicianId, actor);
		return new TicketAssigned(ticket.id(), ticket.status(), ticket.assigneeId());
	}

	@ExceptionHandler(AssignmentRejectedException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	Rejection rejectedAssignment(AssignmentRejectedException error) {
		return new Rejection(error.reason().name());
	}

	@PostMapping("/api/tickets/{id}/comments")
	@ResponseStatus(HttpStatus.CREATED)
	Comment addComment(@PathVariable UUID id, @RequestHeader HttpHeaders headers,
			@RequestBody AddCommentRequest request) {
		User actor = ActorHeaders.read(headers);
		return comments.add(id, request.text(), actor);
	}

	@GetMapping("/api/tickets/{id}/comments")
	List<Comment> readComments(@PathVariable UUID id, @RequestHeader HttpHeaders headers) {
		return comments.read(id, ActorHeaders.read(headers));
	}

	@ExceptionHandler(TicketClosedException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	Rejection closedTicket() {
		return new Rejection("TICKET_CLOSED");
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

	record CreateTicketRequest(String requesterId, String forUserId, String title, String description, String category,
			String impact, String urgency, String location, String phone) {
	}

	record TicketCreated(UUID id, TicketStatus status, TicketPriority priority, Instant createdAt,
			Instant responseDeadlineAt) {
	}

	record AssignTicketRequest(String technicianId) {
	}

	record TicketAssigned(UUID id, TicketStatus status, String assigneeId) {
	}

		record TicketDetails(@JsonUnwrapped Summary summary, String requesterId, User creator,
			String description, List<StatusHistory> history) {
	}

	record AddCommentRequest(String text) {
	}

	record ChangeStatusRequest(String status) {
	}

	record StatusChanged(UUID id, TicketStatus status) {
	}

	/** Body of a 409: the business rule that rejected a valid request. */
	record Rejection(String reason) {
	}

	record FieldErrors(Map<String, String> errors) {
	}
}
