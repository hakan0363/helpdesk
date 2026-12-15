package com.ithelpdesk.domain;

/** A ticket after an accepted reopen, with its new reopen state (SR-13, HD-10). */
public record ReopenResult(Ticket ticket, ReopenHistory history) {
}
