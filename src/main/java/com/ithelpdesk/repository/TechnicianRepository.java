package com.ithelpdesk.repository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import com.ithelpdesk.domain.Technician;
import com.ithelpdesk.domain.TicketCategory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TechnicianRepository {
	private final JdbcTemplate database;

	public TechnicianRepository(JdbcTemplate database) {
		this.database = database;
	}

	/** Empty when the id is unknown; a known technician without categories loads with an empty set. */
	public Optional<Technician> findById(String id) {
		List<String> ids = database.queryForList("select id from technicians where id = ?", String.class, id);
		return ids.stream().findFirst().map(found -> new Technician(found, new HashSet<>(categoriesOf(found))));
	}

	private List<TicketCategory> categoriesOf(String technicianId) {
		return database.query("select category from technician_categories where technician_id = ?",
				(row, index) -> TicketCategory.valueOf(row.getString("category")), technicianId);
	}
}
