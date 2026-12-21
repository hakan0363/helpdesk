package com.ithelpdesk.repository;

import java.util.Optional;

import com.ithelpdesk.domain.Technician;
import org.springframework.stereotype.Repository;

@Repository
public class TechnicianRepository {

	public Optional<Technician> findById(String id) {
		return Optional.empty();
	}
}
