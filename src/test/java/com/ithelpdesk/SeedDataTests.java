package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Map;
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
		for (Map<String, Object> row : jdbc.queryForList("select * from tickets")) {
			Ticket rebuilt = Ticket.create(UUID.randomUUID(), (String) row.get("requester_id"),
					(String) row.get("title"), (String) row.get("description"),
					TicketCategory.valueOf((String) row.get("category")),
					TicketImpact.valueOf((String) row.get("impact")),
					TicketUrgency.valueOf((String) row.get("urgency")),
					(String) row.get("location"), (String) row.get("phone"), Instant.now());
			assertThat(row.get("status")).as("status of %s", row.get("title")).isEqualTo(rebuilt.status().name());
			assertThat(row.get("priority")).as("priority of %s", row.get("title"))
					.isEqualTo(rebuilt.priority().name());
		}
	}

	@Test
	void coversEveryCategoryAndPriority() {
		assertThat(jdbc.queryForList("select distinct category from tickets", String.class))
				.containsExactlyInAnyOrder("NETWORK", "ACCOUNT", "HARDWARE", "SOFTWARE", "PRINTER", "OTHER");
		assertThat(jdbc.queryForList("select distinct priority from tickets", String.class))
				.containsExactlyInAnyOrder("P1", "P2", "P3", "P4");
	}
}