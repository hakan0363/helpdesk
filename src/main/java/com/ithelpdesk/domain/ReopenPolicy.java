package com.ithelpdesk.domain;

import java.time.Clock;
import java.time.Duration;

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
		Ticket reopened = ticket.changeStatus(TicketStatus.REOPENED, TransitionReason.STANDARD);
		if (history.reopenCount() >= MAX_REOPENS) {
			throw new ReopenRejectedException(ReopenRejection.LIMIT_REACHED);
		}
		if (ticket.status() == TicketStatus.CLOSED
				&& clock.instant().isAfter(history.closedAt().plus(CLOSED_REOPEN_WINDOW))) {
			throw new ReopenRejectedException(ReopenRejection.WINDOW_EXPIRED);
		}
		return new ReopenResult(reopened, new ReopenHistory(history.reopenCount() + 1, null, null));
	}
}
