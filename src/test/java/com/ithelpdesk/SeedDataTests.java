package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.domain.TicketImpact;
import com.ithelpdesk.domain.TicketUrgency;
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

	@Test
	void loadsTwelveSyntheticTickets() {
		assertThat(jdbc.queryForObject("select count(*) from tickets", Integer.class)).isEqualTo(12);
		assertThat(jdbc.queryForList("select requester_id from tickets", String.class))
				.allMatch(id -> id.startsWith("demo-requester-"));
	}

	@Test
	void everySeedTicketFollowsTheDomainRules() {
		// Read columns through the JDBC ResultSet instead of queryForList maps: the map keys are
		// lower-cased with the default locale, so on a Turkish JVM "IMPACT" becomes a dotless "impact".
		var rows = jdbc.query("select * from tickets", (rs, rowNum) -> new SeedRow(rs.getString("title"),
				rs.getString("status"), rs.getString("priority"),
				Ticket.create(UUID.randomUUID(), rs.getString("requester_id"), rs.getString("title"),
						rs.getString("description"), TicketCategory.valueOf(rs.getString("category")),
						TicketImpact.valueOf(rs.getString("impact")), TicketUrgency.valueOf(rs.getString("urgency")),
						rs.getString("location"), rs.getString("phone"), Instant.now())));
		assertThat(rows).hasSize(12);
		for (SeedRow row : rows) {
			assertThat(row.status()).as("status of %s", row.title()).isEqualTo(row.rebuilt().status().name());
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

	private record SeedRow(String title, String status, String priority, Ticket rebuilt) {
	}
}