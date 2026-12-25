package com.ithelpdesk.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Decides whether a RESOLVED or CLOSED ticket may be reopened (SR-13, HD-10).
 *
 * <p>Reopens from RESOLVED and from CLOSED share one limit. A CLOSED ticket may be reopened up to
 * and including 240 hours after closure. A successful reopen clears the assignee; a rejected one
 * changes nothing. Who may reopen is checked by the permission rule (HD-8), not here.
 */
public final class ReopenPolicy {
	static final int MAX_REOPENS = 2;
	static final Duration CLOSED_REOPEN_WINDOW = Duration.ofHours(240);

	public ReopenResult reopen(Ticket ticket, ReopenHistory history, Clock clock) {
		Ticket reopened = ticket.changeStatus(TicketStatus.REOPENED, TransitionReason.STANDARD).unassigned();
		if (limitReached(history)) {
			throw new ReopenRejectedException(ReopenRejection.LIMIT_REACHED);
		}
		if (closedWindowExpired(ticket, history, clock)) {
			throw new ReopenRejectedException(ReopenRejection.WINDOW_EXPIRED);
		}
		return new ReopenResult(reopened, afterReopen(history));
	}

	private static boolean limitReached(ReopenHistory history) {
		return history.reopenCount() >= MAX_REOPENS;
	}

	/** Exactly 240 hours after closure is still inside the window; one second later is not. */
	private static boolean closedWindowExpired(Ticket ticket, ReopenHistory history, Clock clock) {
		if (ticket.status() != TicketStatus.CLOSED) {
			return false;
		}
		Instant closedAt = Objects.requireNonNull(history.closedAt(), "closedAt is required for a CLOSED ticket");
		return clock.instant().isAfter(closedAt.plus(CLOSED_REOPEN_WINDOW));
	}

	/** One more reopen; the ticket is no longer closed. */
	private static ReopenHistory afterReopen(ReopenHistory history) {
		return new ReopenHistory(history.reopenCount() + 1, null);
	}
}
