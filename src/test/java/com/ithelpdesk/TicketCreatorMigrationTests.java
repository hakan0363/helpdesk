package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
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

		// Read by position: map keys are lower-cased with the default locale, which breaks "_ID" on Turkish systems.
		var row = jdbc.queryForObject("select creator_id, creator_role from tickets where id = ?",
				(result, number) -> List.of(String.valueOf(result.getString(1)), String.valueOf(result.getString(2))), id);
		assertThat(row).containsExactly("old-requester", "REQUESTER");
	}

	private static org.flywaydb.core.api.configuration.FluentConfiguration flyway(DriverManagerDataSource dataSource) {
		return Flyway.configure().dataSource(dataSource).locations("classpath:db/migration");
	}
}
