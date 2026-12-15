package com.ithelpdesk.domain;

import java.time.Instant;

/**
 * Reopen state of a ticket that {@link Ticket} does not hold (SR-13, HD-10).
 *
 * @param reopenCount how many times the ticket was reopened, from RESOLVED and CLOSED together
 * @param closedAt when the ticket was closed; null if it is not CLOSED
 * @param assigneeId the technician holding the ticket; null if unassigned
 */
public record ReopenHistory(int reopenCount, Instant closedAt, String assigneeId) {
}
