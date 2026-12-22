package com.ithelpdesk.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Response SLA for one ticket cycle. */
public final class ResponseDeadline {
	private final Instant cycleStartedAt;
	private final TicketPriority priority;
	private final Instant deadlineAt;
	private final boolean responded;

	private ResponseDeadline(Instant cycleStartedAt, TicketPriority priority, Instant deadlineAt,
			boolean responded) {
		this.cycleStartedAt = cycleStartedAt;
		this.priority = Objects.requireNonNull(priority);
		this.deadlineAt = deadlineAt;
		this.responded = responded;
	}

	public static ResponseDeadline start(Instant cycleStartedAt, TicketPriority priority) {
		long responseHours = switch (priority) {
			case P1 -> 1;
			case P2 -> 6;
			case P3 -> 24;
			case P4 -> 72;
		};
		Instant deadlineAt = cycleStartedAt.plus(Duration.ofHours(responseHours));
		return new ResponseDeadline(cycleStartedAt, priority, deadlineAt, false);
	}

	public static ResponseDeadline restore(Instant cycleStartedAt, TicketPriority priority, Instant deadlineAt,
			boolean responded) {
		return new ResponseDeadline(cycleStartedAt, priority, deadlineAt, responded);
	}

	public boolean isOverdue(Clock clock) {
		return !responded && clock.instant().isAfter(deadlineAt);
	}

	public boolean isEscalated(Clock clock) {
		return (priority == TicketPriority.P1 || priority == TicketPriority.P2) && isOverdue(clock);
	}

	public Instant cycleStartedAt() {
		return cycleStartedAt;
	}

	public boolean responded() {
		return responded;
	}

	public Instant deadlineAt() {
		return deadlineAt;
	}

	/** Call after the ticket has successfully entered IN_PROGRESS. */
	public ResponseDeadline recordFirstResponse() {
		return new ResponseDeadline(cycleStartedAt, priority, deadlineAt, true);
	}

	public ResponseDeadline changePriority(TicketPriority newPriority) {
		if (responded) {
			return new ResponseDeadline(cycleStartedAt, newPriority, deadlineAt, true);
		}
		return start(cycleStartedAt, newPriority);
	}

	/** Start a fresh cycle after a successful reopen. */
	public ResponseDeadline restartOnReopen(Instant reopenedAt) {
		return start(reopenedAt, priority);
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof ResponseDeadline deadline
				&& cycleStartedAt.equals(deadline.cycleStartedAt)
				&& priority == deadline.priority
				&& deadlineAt.equals(deadline.deadlineAt)
				&& responded == deadline.responded;
	}

	@Override
	public int hashCode() {
		return Objects.hash(cycleStartedAt, priority, deadlineAt, responded);
	}
}
