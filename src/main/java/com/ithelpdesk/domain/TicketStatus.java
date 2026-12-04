package com.ithelpdesk.domain;

/**
 * Lifecycle states of a ticket (SR-05).
 *
 * <p>Which transitions are allowed between these states is decided by the
 * status transition rule, not here.
 */
public enum TicketStatus {
	OPEN,
	ASSIGNED,
	IN_PROGRESS,
	RESOLVED,
	CLOSED,
	REOPENED
}
