package com.ithelpdesk.domain;

import java.util.Set;

/** A technician and the categories they are qualified for; several categories are allowed. */
public record Technician(String id, Set<TicketCategory> categories) {

	/** Keeps its own copy, so a later change to the caller's set cannot change the qualifications. */
	public Technician {
		categories = Set.copyOf(categories);
	}

	/** Used by assignment (SR-10) and later by category change (SR-15). */
	public boolean isQualifiedFor(TicketCategory category) {
		return categories.contains(category);
	}
}
