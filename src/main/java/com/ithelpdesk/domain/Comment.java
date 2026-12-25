package com.ithelpdesk.domain;

import java.time.Instant;

/** HD-33 skeleton: a comment on a ticket with its author and creation time (SR-14). */
public record Comment(String text, User author, Instant createdAt) {
}
