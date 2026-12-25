package com.ithelpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * HD-10 (UR-05, SR-13): the requester may reopen a RESOLVED or CLOSED ticket at most two times in
 * total; a CLOSED ticket only up to 240 hours after closure. A successful reopen clears the assignee
 * on the ticket (HD-55); a rejected reopen changes nothing.
 */
class ReopenPolicyTest {
	private static final Instant NOW = Instant.parse("2026-12-20T12:00:00Z");
	private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
	private static final Instant CREATED_AT = Instant.parse("2026-12-01T09:00:00Z");
	private static final String TECHNICIAN = "tech-1";

	private final ReopenPolicy policy = new ReopenPolicy();

	private static Ticket ticketIn(TicketStatus status) {
		return new Ticket(UUID.randomUUID(), "requester-1", "VPN unavailable", "Cannot connect to the VPN",
				TicketCategory.NETWORK, TicketImpact.SINGLE_USER, TicketUrgency.HIGH, null, null,
				status, TicketPriority.P3, CREATED_AT, ResponseDeadline.start(CREATED_AT, TicketPriority.P3),
				TECHNICIAN);
	}

	@Test
	void reopensAResolvedTicketThatWasNeverReopenedAndClearsTheAssignee() {
		Ticket ticket = ticketIn(TicketStatus.RESOLVED);

		ReopenResult result = policy.reopen(ticket, new ReopenHistory(0, null), CLOCK);

		assertThat(result.ticket().status()).isEqualTo(TicketStatus.REOPENED);
		assertThat(result.history().reopenCount()).isEqualTo(1);
		assertThat(result.ticket().assigneeId()).isNull();
	}

	@Test
	void reopensATicketClosedSixDaysAgoThatWasReopenedOnceBefore() {
		Ticket ticket = ticketIn(TicketStatus.CLOSED);
		Instant closedAt = NOW.minus(Duration.ofDays(6));

		ReopenResult result = policy.reopen(ticket, new ReopenHistory(1, closedAt), CLOCK);

		assertThat(result.ticket().status()).isEqualTo(TicketStatus.REOPENED);
		assertThat(result.history().reopenCount()).isEqualTo(2);
		assertThat(result.history().closedAt()).isNull();
		assertThat(result.ticket().assigneeId()).isNull();
	}

	@Test
	void keepsEveryOtherFieldOfTheTicketOnReopen() {
		Ticket ticket = ticketIn(TicketStatus.RESOLVED);

		ReopenResult result = policy.reopen(ticket, new ReopenHistory(0, null), CLOCK);

		assertThat(result.ticket()).usingRecursiveComparison().ignoringFields("status", "assigneeId")
				.isEqualTo(ticket);
	}

	@Test
	void rejectsAThirdReopenAndKeepsTheTicketUnchanged() {
		Ticket ticket = ticketIn(TicketStatus.RESOLVED);

		assertThatThrownBy(() -> policy.reopen(ticket, new ReopenHistory(2, null), CLOCK))
				.isInstanceOfSatisfying(ReopenRejectedException.class,
						rejected -> assertThat(rejected.reason()).isEqualTo(ReopenRejection.LIMIT_REACHED));
		assertThat(ticket.status()).isEqualTo(TicketStatus.RESOLVED);
		assertThat(ticket.assigneeId()).isEqualTo(TECHNICIAN);
	}

	@Test
	void reopensAClosedTicketExactly240HoursAfterClosure() {
		Ticket ticket = ticketIn(TicketStatus.CLOSED);
		Instant closedAt = NOW.minus(Duration.ofHours(240));

		ReopenResult result = policy.reopen(ticket, new ReopenHistory(0, closedAt), CLOCK);

		assertThat(result.ticket().status()).isEqualTo(TicketStatus.REOPENED);
		assertThat(result.history().reopenCount()).isEqualTo(1);
		assertThat(result.ticket().assigneeId()).isNull();
	}

	@Test
	void rejectsAClosedTicketOneSecondAfterThe240HourWindow() {
		Ticket ticket = ticketIn(TicketStatus.CLOSED);
		Instant closedAt = NOW.minus(Duration.ofHours(240)).minusSeconds(1);

		assertThatThrownBy(() -> policy.reopen(ticket, new ReopenHistory(0, closedAt), CLOCK))
				.isInstanceOfSatisfying(ReopenRejectedException.class,
						rejected -> assertThat(rejected.reason()).isEqualTo(ReopenRejection.WINDOW_EXPIRED));
		assertThat(ticket.status()).isEqualTo(TicketStatus.CLOSED);
		assertThat(ticket.assigneeId()).isEqualTo(TECHNICIAN);
	}

	@Test
	void sharesTheLimitOfTwoBetweenReopensFromResolvedAndFromClosed() {
		ReopenResult fromResolved = policy.reopen(ticketIn(TicketStatus.RESOLVED), new ReopenHistory(0, null), CLOCK);
		ReopenResult fromClosed = policy.reopen(ticketIn(TicketStatus.CLOSED),
				new ReopenHistory(fromResolved.history().reopenCount(), NOW.minus(Duration.ofDays(1))), CLOCK);
		Ticket resolvedAgain = ticketIn(TicketStatus.RESOLVED);
		ReopenHistory afterTwoReopens = new ReopenHistory(fromClosed.history().reopenCount(), null);

		assertThatThrownBy(() -> policy.reopen(resolvedAgain, afterTwoReopens, CLOCK))
				.isInstanceOfSatisfying(ReopenRejectedException.class,
						rejected -> assertThat(rejected.reason()).isEqualTo(ReopenRejection.LIMIT_REACHED));
		assertThat(resolvedAgain.status()).isEqualTo(TicketStatus.RESOLVED);
	}

	@ParameterizedTest
	@EnumSource(value = TicketStatus.class, names = { "OPEN", "ASSIGNED", "IN_PROGRESS", "REOPENED" })
	void rejectsAReopenFromAStatusOtherThanResolvedOrClosed(TicketStatus status) {
		Ticket ticket = ticketIn(status);

		assertThatThrownBy(() -> policy.reopen(ticket, new ReopenHistory(0, null), CLOCK))
				.isInstanceOf(InvalidStatusTransitionException.class);
		assertThat(ticket.status()).isEqualTo(status);
		assertThat(ticket.assigneeId()).isEqualTo(TECHNICIAN);
	}

	@Test
	void requiresTheClosingTimeOfAClosedTicket() {
		Ticket ticket = ticketIn(TicketStatus.CLOSED);

		assertThatThrownBy(() -> policy.reopen(ticket, new ReopenHistory(0, null), CLOCK))
				.isInstanceOf(NullPointerException.class)
				.hasMessage("closedAt is required for a CLOSED ticket");
	}
}
