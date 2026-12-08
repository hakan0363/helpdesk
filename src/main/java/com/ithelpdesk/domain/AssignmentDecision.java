package com.ithelpdesk.domain;

/**
 * Result of an assignment check (SR-10).
 *
 * <p>An accepted decision never carries a reason and a rejected one always does; the
 * constructor enforces this, and {@link #accept()} / {@link #reject(AssignmentRejection)}
 * are the short ways to create one.
 */
public record AssignmentDecision(boolean accepted, AssignmentRejection rejection) {

	/** Every way of creating a decision keeps the rule: a reason exactly when rejected. */
	public AssignmentDecision {
		if (accepted && rejection != null) {
			throw new IllegalArgumentException("An accepted assignment has no rejection reason.");
		}
		if (!accepted && rejection == null) {
			throw new IllegalArgumentException("A rejected assignment needs a reason.");
		}
	}

	public static AssignmentDecision accept() {
		return new AssignmentDecision(true, null);
	}

	public static AssignmentDecision reject(AssignmentRejection reason) {
		return new AssignmentDecision(false, reason);
	}
}
