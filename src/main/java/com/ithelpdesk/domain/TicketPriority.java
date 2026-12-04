package com.ithelpdesk.domain;

public enum TicketPriority {
	P1, P2, P3, P4;

	static TicketPriority from(TicketImpact impact, TicketUrgency urgency) {
		return switch (impact) {
			case MANY_USERS -> switch (urgency) {
				case HIGH -> P1;
				case MEDIUM -> P2;
				case LOW -> P3;
			};
			case GROUP -> urgency == TicketUrgency.HIGH ? P2 : P3;
			case SINGLE_USER -> urgency == TicketUrgency.HIGH ? P3 : P4;
		};
	}
}
