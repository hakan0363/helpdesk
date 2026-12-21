package com.ithelpdesk.domain;

import java.time.Instant;
import java.util.Objects;

/** A missing actor denotes SYSTEM. An assignment can start or end without a technician. */
public record StatusHistory(ChangeType changeType, String oldValue, String newValue,
		User changedBy, Instant changedAt, String reason) {
	public StatusHistory {
		Objects.requireNonNull(changeType);
		Objects.requireNonNull(changedAt);
		if ((changeType == ChangeType.CATEGORY || changeType == ChangeType.PRIORITY)
				&& (reason == null || reason.isBlank())) {
			throw new IllegalArgumentException("A reason is required for " + changeType);
		}
		if (changedBy != null && (changedBy.id() == null || changedBy.id().isBlank() || changedBy.role() == null)) {
			throw new IllegalArgumentException("Actor needs both an id and a role");
		}
	}
}
