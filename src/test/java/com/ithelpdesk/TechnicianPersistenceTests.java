package com.ithelpdesk;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.Set;

import com.ithelpdesk.domain.Technician;
import com.ithelpdesk.domain.TicketCategory;
import com.ithelpdesk.repository.TechnicianRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** HD-61 (SR-10): stored technicians give the assignment rule their real qualifications. */
@SpringBootTest
@ActiveProfiles("test")
class TechnicianPersistenceTests {

	@Autowired
	TechnicianRepository technicians;

	@Autowired
	JdbcTemplate database;

	@Test
	void loadsATechnicianWithEveryCategoryTheyAreQualifiedFor() {
		database.update("insert into technicians (id) values (?)", "example-technician");
		database.update("insert into technician_categories (technician_id, category) values (?, ?)",
				"example-technician", "NETWORK");
		database.update("insert into technician_categories (technician_id, category) values (?, ?)",
				"example-technician", "HARDWARE");

		Optional<Technician> loaded = technicians.findById("example-technician");

		assertThat(loaded).contains(new Technician("example-technician",
				Set.of(TicketCategory.NETWORK, TicketCategory.HARDWARE)));
	}

	@Test
	void findsNothingForAnUnknownTechnician() {
		assertThat(technicians.findById("unknown-technician")).isEmpty();
	}
}
