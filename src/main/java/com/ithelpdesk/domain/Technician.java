package com.ithelpdesk.domain;

import java.util.Set;

/** HD-6 skeleton: a technician and the categories they are qualified for (several allowed). */
public record Technician(String id, Set<TicketCategory> categories) {
}
