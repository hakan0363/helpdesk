package com.ithelpdesk.domain;

import java.time.Instant;

/** A comment on a ticket with its author and creation time (SR-14, HD-33). The text is kept as typed. */
public record Comment(String text, User author, Instant createdAt) {
	private static final int MAX_TEXT_LENGTH = 1000;

	public Comment {
		requireValidText(text);
	}

	/** Lets a caller reject the text before the creation time is known. */
	public static void requireValidText(String text) {
		if (text == null) {
			throw new TicketValidationException("text", "Required field.");
		}
		if (text.isBlank()) {
			throw new TicketValidationException("text", "Must not be blank.");
		}
		if (text.length() > MAX_TEXT_LENGTH) {
			throw new TicketValidationException("text", "Must not be longer than " + MAX_TEXT_LENGTH + " characters.");
		}
	}
}
