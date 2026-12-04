package com.ithelpdesk.repository;

import com.ithelpdesk.domain.Ticket;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {
	private final EntityManager entities;

	public TicketRepository(EntityManager entities) {
		this.entities = entities;
	}

	public void insert(Ticket ticket) {
		entities.persist(new TicketEntity(ticket));
	}
}
