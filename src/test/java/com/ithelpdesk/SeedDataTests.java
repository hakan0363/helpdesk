package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ithelpdesk.domain.Technician;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
import com.ithelpdesk.repository.TechnicianRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Loads the synthetic seed data the same way Docker Compose does and checks it against the domain rules.
 * Uses its own in-memory database so the seed rows never reach other tests.
 */
@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:seed;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.flyway.locations=classpath:db/migration,classpath:db/seed" })
@ActiveProfiles("test")
class SeedDataTests {

	@Autowired
	JdbcTemplate jdbc;

	@Autowired
	TechnicianRepository technicians;

	@Test
	void loadsFifteenSyntheticTickets() {
		assertThat(jdbc.queryForObject("select count(*) from tickets", Integer.class)).isEqualTo(15);
		assertThat(jdbc.queryForList("select requester_id from tickets", String.class))
				.allMatch(id -> id.startsWith("demo-requester-"));
	}

	@Test
	void everySeedTicketHasItsRequesterAsCreator() {
		// HD-73: the demo tickets were created by their requesters.
		assertThat(jdbc.queryForObject(
				"select count(*) from tickets where creator_id = requester_id and creator_role = 'REQUESTER'",
				Integer.class)).isEqualTo(15);
	}

	@Test
	void everySeedTicketFollowsTheDomainRules() {
		List<SeedRow> rows = seedRows();
		assertThat(rows).hasSize(15);
		for (SeedRow row : rows) {
			if (row.assigneeId() == null) {
				assertThat(row.status()).as("status of %s", row.title()).isEqualTo(row.rebuilt().status().name());
			}
			else {
				assertThat(row.status()).as("status of %s", row.title()).isIn("ASSIGNED", "IN_PROGRESS");
			}
			assertThat(row.priority()).as("priority of %s", row.title()).isEqualTo(row.rebuilt().priority().name());
		}
	}

	@Test
	void coversEveryCategoryAndPriority() {
		assertThat(jdbc.queryForList("select distinct category from tickets", String.class))
				.containsExactlyInAnyOrder("NETWORK", "ACCOUNT", "HARDWARE", "SOFTWARE", "PRINTER", "OTHER");
		assertThat(jdbc.queryForList("select distinct priority from tickets", String.class))
				.containsExactlyInAnyOrder("P1", "P2", "P3", "P4");
	}

	@Test
	void everyCategoryHasASyntheticTechnician() {
		assertThat(jdbc.queryForList("select distinct category from technician_categories", String.class))
				.containsExactlyInAnyOrder("NETWORK", "ACCOUNT", "HARDWARE", "SOFTWARE", "PRINTER", "OTHER");
		assertThat(jdbc.queryForList("select id from technicians", String.class))
				.allMatch(id -> id.startsWith("demo-technician-"));
	}

	@Test
	void oneTechnicianIsQualifiedForTwoCategories() {
		assertThat(jdbc.queryForList(
				"select technician_id from technician_categories group by technician_id having count(*) = 2",
				String.class)).isNotEmpty();
	}

	@Test
	void everySeedAssigneeIsAKnownTechnicianQualifiedForTheCategory() {
		List<SeedRow> assigned = new ArrayList<>();
		for (SeedRow row : seedRows()) {
			if (row.assigneeId() != null) {
				assigned.add(row);
			}
		}
		assertThat(assigned).as("assigned seed tickets").isNotEmpty();
		for (SeedRow row : assigned) {
			Optional<Technician> technician = technicians.findById(row.assigneeId());
			assertThat(technician).as("technician of %s", row.title()).isPresent();
			assertThat(technician.get().isQualifiedFor(row.rebuilt().category()))
					.as("%s is qualified for %s", row.assigneeId(), row.title()).isTrue();
		}
	}

	private List<SeedRow> seedRows() {
		// Read columns through the JDBC ResultSet instead of queryForList maps: the map keys are
		// lower-cased with the default locale, so on a Turkish JVM "IMPACT" becomes a dotless "impact".
		return jdbc.query("select * from tickets", (rs, rowNum) -> new SeedRow(rs.getString("title"),
				rs.getString("status"), rs.getString("priority"), rs.getString("assignee_id"),
				Ticket.create(UUID.randomUUID(), rs.getString("requester_id"), rs.getString("title"),
						rs.getString("description"), TicketCategory.valueOf(rs.getString("category")),
						TicketImpact.valueOf(rs.getString("impact")), TicketUrgency.valueOf(rs.getString("urgency")),
						rs.getString("location"), rs.getString("phone"), Instant.now())));
	}

	private record SeedRow(String title, String status, String priority, String assigneeId, Ticket rebuilt) {
	}
}