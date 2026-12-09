package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** HD-7 (SR-05): only the transitions in docs/architecture/status-transition-decision-table.md are allowed. */
class StatusTransitionRuleTest {

	private final StatusTransitionRule rule = new StatusTransitionRule();

	@Test
	void rejectsClosingAnOpenTicket() {
		assertThat(rule.allows(TicketStatus.OPEN, TicketStatus.CLOSED, TransitionReason.STANDARD)).isFalse();
	}

	@Test
	void allowsResolvingATicketInProgress() {
		assertThat(rule.allows(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TransitionReason.STANDARD)).isTrue();
	}

	@Test
	void allowsReassigningAnAssignedTicket() {
		assertThat(rule.allows(TicketStatus.ASSIGNED, TicketStatus.ASSIGNED, TransitionReason.STANDARD)).isTrue();
	}

	@Test
	void allowsReassigningATicketInProgress() {
		assertThat(rule.allows(TicketStatus.IN_PROGRESS, TicketStatus.ASSIGNED, TransitionReason.STANDARD)).isTrue();
	}

	@Test
	void allowsReturningAnAssignedTicketToOpenOnCategoryChange() {
		assertThat(rule.allows(TicketStatus.ASSIGNED, TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE)).isTrue();
	}

	@Test
	void rejectsReturningAnAssignedTicketToOpenWithoutCategoryChange() {
		assertThat(rule.allows(TicketStatus.ASSIGNED, TicketStatus.OPEN, TransitionReason.STANDARD)).isFalse();
	}

	@Test
	void allowsReturningATicketInProgressToOpenOnCategoryChange() {
		assertThat(rule.allows(TicketStatus.IN_PROGRESS, TicketStatus.OPEN, TransitionReason.CATEGORY_CHANGE)).isTrue();
	}

	@Test
	void rejectsReturningATicketInProgressToOpenWithoutCategoryChange() {
		assertThat(rule.allows(TicketStatus.IN_PROGRESS, TicketStatus.OPEN, TransitionReason.STANDARD)).isFalse();
	}
}