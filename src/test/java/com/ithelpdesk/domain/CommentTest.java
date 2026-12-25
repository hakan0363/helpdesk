package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

/** HD-33 (SR-14): a comment has a text of 1 to 1000 characters, an author and a creation time. */
class CommentTest {
	private static final User REQUESTER_X = new User("requester-x", Role.REQUESTER);
	private static final Instant NOW = Instant.parse("2026-12-25T09:00:00Z");

	@Test
	void keepsTheTextAsTypedWithItsAuthorAndCreationTime() {
		Comment comment = new Comment("  Still broken.\nRoom B-12 ", REQUESTER_X, NOW);

		assertThat(comment.text()).isEqualTo("  Still broken.\nRoom B-12 ");
		assertThat(comment.author()).isEqualTo(REQUESTER_X);
		assertThat(comment.createdAt()).isEqualTo(NOW);
	}

	@Test
	void acceptsATextOfExactly1000Characters() {
		String text = "a".repeat(1000);

		assertThat(new Comment(text, REQUESTER_X, NOW).text()).isEqualTo(text);
	}

	@Test
	void rejectsATextOf1001Characters() {
		assertTextIsRejected("a".repeat(1001));
	}

	@Test
	void rejectsAMissingText() {
		assertTextIsRejected(null);
	}

	@Test
	void rejectsAnEmptyText() {
		assertTextIsRejected("");
	}

	@Test
	void rejectsATextOfOnlyWhitespace() {
		assertTextIsRejected(" \t\n ");
	}

	private static void assertTextIsRejected(String text) {
		assertThatThrownBy(() -> new Comment(text, REQUESTER_X, NOW))
				.isInstanceOfSatisfying(TicketValidationException.class,
						error -> assertThat(error.field()).isEqualTo("text"));
	}
}
