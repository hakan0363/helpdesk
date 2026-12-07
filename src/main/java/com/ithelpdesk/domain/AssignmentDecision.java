package com.ithelpdesk.domain;

/** HD-6 skeleton: result of an assignment check; rejection is null when accepted. */
public record AssignmentDecision(boolean accepted, AssignmentRejection rejection) {
}
