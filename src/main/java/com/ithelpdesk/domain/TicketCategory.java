package com.ithelpdesk.domain;

public enum TicketCategory {
	NETWORK, ACCOUNT, HARDWARE, SOFTWARE, PRINTER, OTHER;

	boolean requiresLocation() {
		return this == HARDWARE || this == PRINTER;
	}
}
