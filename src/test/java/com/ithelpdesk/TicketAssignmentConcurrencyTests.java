package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.repository.TicketRepository;
import com.ithelpdesk.service.TicketCreationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * HD-62 (SR-10): two managers assign to the same technician at the same time.
 *
 * <p>The lock timeout of this database is longer than the time an assignment waits in the test, so an
 * assignment that has to wait for the other one does not fail with a lock error.
 */
@SpringBootTest(properties = "spring.datasource.url="
		+ "jdbc:h2:mem:assignmentrace;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=20000")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TicketAssignmentConcurrencyTests {
	private static final String TECHNICIAN = "example-technician";

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper json;
	@Autowired TicketCreationService creation;
	@Autowired JdbcTemplate database;
	@MockitoSpyBean TicketRepository tickets;

	@Test
	void twoAssignmentsAtTheSameTimeDoNotExceedTheLimit() throws Exception {
		database.update("insert into technicians (id) values (?)", TECHNICIAN);
		database.update("insert into technician_categories (technician_id, category) values (?, 'NETWORK')",
				TECHNICIAN);
		for (int count = 0; count < 3; count++) {
			assertThat(assign(openTicket()).getStatus()).isEqualTo(200);
		}
		UUID first = openTicket();
		UUID second = openTicket();
		holdEachAssignmentAfterItsCount();

		List<MockHttpServletResponse> responses = assignAtTheSameTime(first, second);

		assertThat(responses).extracting(MockHttpServletResponse::getStatus)
				.containsExactlyInAnyOrder(200, 409);
		assertThat(responses).filteredOn(response -> response.getStatus() == 409)
				.singleElement()
				.satisfies(response -> assertThat(response.getContentAsString()).contains("CAPACITY_REACHED"));
		assertThat(assignedTickets()).isEqualTo(4);
	}

	/**
	 * Both assignments meet after they have counted the active tickets, so without a lock both see three.
	 * If the second one is still waiting for a lock, the first one continues after two seconds.
	 */
	private void holdEachAssignmentAfterItsCount() {
		CountDownLatch bothCounted = new CountDownLatch(2);
		doAnswer(invocation -> {
			Object count = invocation.callRealMethod();
			bothCounted.countDown();
			bothCounted.await(2, TimeUnit.SECONDS);
			return count;
		}).when(tickets).countActiveTickets(anyString());
	}

	private List<MockHttpServletResponse> assignAtTheSameTime(UUID first, UUID second) throws Exception {
		ExecutorService managers = Executors.newFixedThreadPool(2);
		try {
			Future<MockHttpServletResponse> one = managers.submit(() -> assign(first));
			Future<MockHttpServletResponse> two = managers.submit(() -> assign(second));
			return List.of(one.get(30, TimeUnit.SECONDS), two.get(30, TimeUnit.SECONDS));
		} finally {
			managers.shutdownNow();
		}
	}

	private MockHttpServletResponse assign(UUID ticketId) throws Exception {
		return mvc.perform(post("/api/tickets/{id}/assignment", ticketId)
				.header("X-Actor-Id", "example-manager")
				.header("X-Actor-Role", "IT_MANAGER")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json.writeValueAsString(Map.of("technicianId", TECHNICIAN))))
				.andReturn().getResponse();
	}

	private UUID openTicket() {
		return creation.create("example-requester", "Network issue", "Synthetic ticket",
				TicketCategory.NETWORK, TicketImpact.GROUP, TicketUrgency.HIGH, null, null).id();
	}

	private int assignedTickets() {
		return database.queryForObject("select count(*) from tickets where assignee_id = ?", Integer.class,
				TECHNICIAN);
	}
}
