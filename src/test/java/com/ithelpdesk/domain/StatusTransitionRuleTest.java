package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** HD-7 (SR-05): only the transitions in docs/architecture/status-transition-decision-table.md are allowed. */
class StatusTransitionRuleTest {

	/** Rows 1-9 of the decision table: allowed without a category change. */
	private static final Set<String> ALLOWED_WITHOUT_CATEGORY_CHANGE = Set.of(
			"OPEN->ASSIGNED",
			"ASSIGNED->ASSIGNED",
			"ASSIGNED->IN_PROGRESS",
			"IN_PROGRESS->ASSIGNED",
			"IN_PROGRESS->RESOLVED",
			"RESOLVED->CLOSED",
			"RESOLVED->REOPENED",
			"CLOSED->REOPENED",
			"REOPENED->ASSIGNED");

	private final StatusTransitionRule rule = new StatusTransitionRule();

	static Stream<Arguments> everyStatusPair() {
		return Arrays.stream(TicketStatus.values())
				.flatMap(from -> Arrays.stream(TicketStatus.values()).map(to -> Arguments.of(from, to)));
	}

	@Test
	void decisionTableCoversAllThirtySixPairs() {
		assertThat(everyStatusPair()).hasSize(36);
	}

	@ParameterizedTest(name = "{0} -> {1}")
	@MethodSource("everyStatusPair")
	void followsTheDecisionTableWithoutCategoryChange(TicketStatus from, TicketStatus to) {
		boolean expected = ALLOWED_WITHOUT_CATEGORY_CHANGE.contains(from + "->" + to);
		assertThat(rule.allows(from, to, TransitionReason.STANDARD)).as("%s -> %s", from, to).isEqualTo(expected);
	}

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