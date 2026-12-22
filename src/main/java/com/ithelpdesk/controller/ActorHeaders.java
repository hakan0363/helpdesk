package com.ithelpdesk.controller;

import java.util.List;

import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.TicketValidationException;
import com.ithelpdesk.domain.User;
import org.springframework.http.HttpHeaders;

/** Shared AD-1 identity for role-scoped endpoints. */
final class ActorHeaders {
	private static final String ID = "X-Actor-Id";
	private static final String ROLE = "X-Actor-Role";

	private ActorHeaders() {
	}

	static User read(HttpHeaders headers) {
		String id = required(headers, ID);
		String role = required(headers, ROLE);
		try {
			return new User(id, Role.valueOf(role));
		} catch (IllegalArgumentException error) {
			throw new TicketValidationException(ROLE, "Unknown role.");
		}
	}

	private static String required(HttpHeaders headers, String name) {
		List<String> values = headers.get(name);
		if (values == null || values.size() != 1 || values.getFirst().isBlank()) {
			throw new TicketValidationException(name, "Supply exactly one non-blank value.");
		}
		return values.getFirst().strip();
	}
}
