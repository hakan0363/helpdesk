package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/**
 * HD-73: tickets that existed before the creator was stored get their requester as creator.
 * Migrates an empty database to V7, stores a ticket the old way, then runs the remaining migrations.
 */
class TicketCreatorMigrationTests {
	private static final String URL = "jdbc:h2:mem:creatormigration;MODE=PostgreSQL;DB_CLOSE_DELAY=-1";

	@Test
	void ticketCreatedBeforeTheChangeGetsItsRequesterAsCreator() {
		var dataSource = new DriverManagerDataSource(URL, "sa", "");
		flyway(dataSource).target("7").load().migrate();
		var jdbc = new JdbcTemplate(dataSource);
		UUID id = UUID.randomUUID();
		jdbc.update("""
				insert into tickets (id, requester_id, title, description, category, impact, urgency,
				                     status, priority, created_at)
				values (?, 'old-requester', 'Old ticket', 'Created before HD-73', 'NETWORK', 'SINGLE_USER', 'HIGH',
				        'OPEN', 'P3', ?)
				""", id, Timestamp.from(Instant.parse("2026-12-10T08:00:00Z")));

		flyway(dataSource).load().migrate();

		var row = jdbc.queryForMap("select creator_id, creator_role from tickets where id = ?", id);
		assertThat(row.get("creator_id")).isEqualTo("old-requester");
		assertThat(row.get("creator_role")).isEqualTo("REQUESTER");
	}

	private static org.flywaydb.core.api.configuration.FluentConfiguration flyway(DriverManagerDataSource dataSource) {
		return Flyway.configure().dataSource(dataSource).locations("classpath:db/migration");
	}
}
