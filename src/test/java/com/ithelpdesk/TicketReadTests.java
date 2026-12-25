package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.domain.TransitionReason;
import com.ithelpdesk.domain.User;
import com.ithelpdesk.service.TicketCreationService;
import com.ithelpdesk.service.TicketStatusService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.datasource.url=${TICKET_READ_TEST_URL:jdbc:h2:mem:ticketreads;MODE=PostgreSQL;DB_CLOSE_DELAY=-1}")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TicketReadTests {
	private static final Instant START = Instant.parse("2026-12-22T09:00:00Z");
	private static final String LIST = "/api/tickets";
	private static final User MANAGER = new User("manager", Role.IT_MANAGER);

	@Autowired MockMvc mvc;
	@Autowired TicketCreationService creation;
	@Autowired TicketStatusService statuses;
	@Autowired JdbcTemplate database;
	@Autowired EntityManager entities;
	@MockitoBean Clock clock;

	private Ticket assigned;
	private Ticket reopened;
	private Ticket other;

	@BeforeEach
	void setUp() {
		when(clock.instant()).thenReturn(START);
		assigned = create("alice");
		reopened = create("alice");
		other = create("bob");
		entities.flush();
		database.update("insert into technicians (id) values ('tech-1'), ('tech-2')");
		database.update("update tickets set status = 'ASSIGNED', assignee_id = 'tech-1' where id = ?", assigned.id());
		database.update("update tickets set status = 'REOPENED' where id = ?", reopened.id());
		entities.clear();
	}

	@Test
	void scopesListsByRequesterCurrentTechnicianAndManager() throws Exception {
		read(LIST, "alice", "REQUESTER").andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", containsInAnyOrder(assigned.id().toString(), reopened.id().toString())));
		read(LIST, "tech-1", "TECHNICIAN").andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(assigned.id().toString()))
				.andExpect(jsonPath("$[0].status").value("ASSIGNED"));
		read(LIST, "manager", "IT_MANAGER").andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", containsInAnyOrder(assigned.id().toString(),
						reopened.id().toString(), other.id().toString())));
		read(LIST, "tech-2", "TECHNICIAN").andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
	}

	/** HD-74 (SR-17): a technician follows their own ticket while another technician works on it. */
	@Test
	void technicianSeesTheirOwnTicketThatIsAssignedToAnotherTechnician() throws Exception {
		database.update("update tickets set requester_id = 'tech-2' where id = ?", assigned.id());

		read(LIST, "tech-2", "TECHNICIAN").andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(assigned.id().toString()));
		read(LIST + "/" + assigned.id(), "tech-2", "TECHNICIAN").andExpect(status().isOk())
				.andExpect(jsonPath("$.requesterId").value("tech-2"));
	}

	/** HD-74: the wider technician scope still respects the status filter and the ticket ID. */
	@Test
	void technicianSeesOwnAndAssignedTicketsButNoOthers() throws Exception {
		database.update("update tickets set requester_id = 'tech-1' where id = ?", reopened.id());

		read(LIST, "tech-1", "TECHNICIAN").andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", containsInAnyOrder(assigned.id().toString(), reopened.id().toString())));
		read(LIST + "?status=REOPENED", "tech-1", "TECHNICIAN").andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(reopened.id().toString()));
		read(LIST + "/" + other.id(), "tech-1", "TECHNICIAN").andExpect(status().isForbidden());
	}

	@Test
	void statusFilterRespectsTheActorScope() throws Exception {
		read(LIST + "?status=OPEN", "manager", "IT_MANAGER").andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(other.id().toString()));
		read(LIST + "?status=OPEN", "alice", "REQUESTER").andExpect(jsonPath("$").isEmpty());
		read(LIST + "?status=ASSIGNED", "tech-2", "TECHNICIAN").andExpect(jsonPath("$").isEmpty());
		read(LIST + "?status=ASSIGNED", "tech-1", "TECHNICIAN")
				.andExpect(jsonPath("$[0].id").value(assigned.id().toString()));
	}

	@Test
	void pagesMatchingTicketsNewestFirstWithoutTruncatingTheLegacyList() throws Exception {
		for (int i = 1; i <= 50; i++) {
			when(clock.instant()).thenReturn(START.plusSeconds(i));
			create("bob");
		}
		// A newer ticket outside Bob's scope must not take a slot on his page.
		when(clock.instant()).thenReturn(START.plusSeconds(51));
		create("alice");
		entities.flush();
		read(LIST, "bob", "REQUESTER").andExpect(jsonPath("$.length()").value(51));
		read(LIST + "?status=OPEN", "bob", "REQUESTER").andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(50));
		read(LIST + "?status=OPEN&page=1", "bob", "REQUESTER").andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(other.id().toString()));
		read(LIST + "?status=OPEN&page=2", "bob", "REQUESTER").andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void rejectsUnknownStatusWithTheFieldName() throws Exception {
		read(LIST + "?status=UNKNOWN", "manager", "IT_MANAGER")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.status").exists());
	}

	@Test
	void supportsSmallerPagesAndRejectsInvalidBounds() throws Exception {
		read(LIST + "?page=0&size=1", "manager", "IT_MANAGER")
				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
		read(LIST + "?page=-1", "manager", "IT_MANAGER")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.page").exists());
		read(LIST + "?size=51", "manager", "IT_MANAGER")
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.size").exists());
	}

	@Test
	void requesterReadsCurrentStatusAndOnlyThisTicketsHistory() throws Exception {
		statuses.changeStatus(other.id(), TicketStatus.ASSIGNED, TransitionReason.STANDARD, MANAGER);
		statuses.changeStatus(assigned.id(), TicketStatus.IN_PROGRESS, TransitionReason.STANDARD,
				new User("tech-1", Role.TECHNICIAN));
		statuses.changeStatus(assigned.id(), TicketStatus.RESOLVED, TransitionReason.STANDARD,
				new User("tech-1", Role.TECHNICIAN));
		read(LIST + "/" + assigned.id(), "alice", "REQUESTER").andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RESOLVED"))
				.andExpect(jsonPath("$.history.length()").value(3))
				.andExpect(jsonPath("$.history[0].changeType").value("CREATION"))
				.andExpect(jsonPath("$.history[0].changedBy.id").value("alice"))
				.andExpect(jsonPath("$.history[0].changedAt").value(START.toString()))
				.andExpect(jsonPath("$.history[1].oldValue").value("ASSIGNED"))
				.andExpect(jsonPath("$.history[1].newValue").value("IN_PROGRESS"))
				.andExpect(jsonPath("$.history[2].newValue").value("RESOLVED"))
				.andExpect(jsonPath("$.history[2].changedBy.id").value("tech-1"));
	}

	@Test
	void unassignedReopenIsVisibleOnlyToOwnerAndManager() throws Exception {
		String path = LIST + "/" + reopened.id();
		read(path, "alice", "REQUESTER").andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REOPENED"))
				.andExpect(jsonPath("$.history.length()").value(1))
				.andExpect(jsonPath("$.history[0].changeType").value("CREATION"));
		read(path, "manager", "IT_MANAGER").andExpect(status().isOk());
		read(path, "bob", "REQUESTER").andExpect(status().isForbidden());
		read(path, "tech-1", "TECHNICIAN").andExpect(status().isForbidden());
	}

	@Test
	void detailShowsTheRequesterAndTheCreatorOfATicketTheRequesterCreated() throws Exception {
		// HD-73: a ticket created by its requester has the requester as creator.
		read(LIST + "/" + assigned.id(), "tech-1", "TECHNICIAN").andExpect(status().isOk())
				.andExpect(jsonPath("$.requesterId").value("alice"))
				.andExpect(jsonPath("$.creator.id").value("alice"))
				.andExpect(jsonPath("$.creator.role").value("REQUESTER"));
	}

	@Test
	void reassignmentImmediatelyRemovesAccessAndDoesNotLeakHistory() throws Exception {
		String path = LIST + "/" + assigned.id();
		read(path, "tech-1", "TECHNICIAN").andExpect(status().isOk());
		database.update("update tickets set assignee_id = 'tech-2' where id = ?", assigned.id());
		entities.clear();
		read(path, "tech-1", "TECHNICIAN").andExpect(status().isForbidden())
				.andExpect(jsonPath("$.history").doesNotExist());
		read(LIST, "tech-1", "TECHNICIAN").andExpect(jsonPath("$").isEmpty());
		read(path, "tech-2", "TECHNICIAN").andExpect(status().isOk());
	}

	@Test
	void technicianSeesEscalationOnlyAfterTheDeadline() throws Exception {
		when(clock.instant()).thenReturn(START.plusSeconds(3600));
		read(LIST, "tech-1", "TECHNICIAN").andExpect(jsonPath("$[0].escalated").value(false));
		when(clock.instant()).thenReturn(START.plusSeconds(3601));
		read(LIST, "tech-1", "TECHNICIAN").andExpect(jsonPath("$[0].escalated").value(true));
		read(LIST + "/" + assigned.id(), "tech-1", "TECHNICIAN").andExpect(jsonPath("$.escalated").value(true));
		assertThat(database.queryForObject("select count(*) from ticket_escalations", Integer.class)).isOne();
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "/00000000-0000-0000-0000-000000000001"})
	void validatesActorBeforeLookingUpTickets(String suffix) throws Exception {
		mvc.perform(get(LIST + suffix).header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(get(LIST + suffix).header("X-Actor-Id", "alice"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
		read(LIST + suffix, " ", "IT_MANAGER").andExpect(status().isBadRequest());
		read(LIST + suffix, "alice", "ADMIN").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.X-Actor-Role").exists());
	}

	@Test
	void rejectsAmbiguousIdentityHeaders() throws Exception {
		mvc.perform(get(LIST).header("X-Actor-Id", "alice", "bob").header("X-Actor-Role", "REQUESTER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Id").exists());
		mvc.perform(get(LIST).header("X-Actor-Id", "alice").header("X-Actor-Role", "IT_MANAGER", "REQUESTER"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.X-Actor-Role").exists());
	}

	@Test
	void deniedReadCannotRecordAnEscalationOrExposeTicketData() throws Exception {
		when(clock.instant()).thenReturn(START.plusSeconds(3601));
		read(LIST + "/" + assigned.id(), "bob", "REQUESTER").andExpect(status().isForbidden())
				.andExpect(jsonPath("$.description").doesNotExist());
		assertThat(database.queryForObject("select count(*) from ticket_escalations", Integer.class)).isZero();
	}

	@Test
	void missingTicketReturnsNotFound() throws Exception {
		read(LIST + "/" + UUID.randomUUID(), "manager", "IT_MANAGER").andExpect(status().isNotFound());
	}

	private Ticket create(String requester) {
		return creation.create(requester, "Network", "Synthetic issue", TicketCategory.NETWORK,
				TicketImpact.MANY_USERS, TicketUrgency.HIGH, null, null);
	}

	private ResultActions read(String path, String id, String role) throws Exception {
		return mvc.perform(get(path).header("X-Actor-Id", id).header("X-Actor-Role", role));
	}
}
