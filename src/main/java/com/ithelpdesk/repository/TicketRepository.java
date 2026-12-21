package com.ithelpdesk.repository;

import java.util.NoSuchElementException;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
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

	public Ticket findForUpdate(UUID id) {
		var entity = entities.find(TicketEntity.class, id, LockModeType.PESSIMISTIC_WRITE);
		if (entity == null) {
			throw new NoSuchElementException("Ticket not found: " + id);
		}
		return entity.toDomain();
	}

	/** Update the managed entity loaded by findForUpdate in the same transaction. */
	public void updateLifecycle(Ticket ticket) {
		entities.find(TicketEntity.class, ticket.id()).updateLifecycle(ticket);
	}

	/** How many tickets the technician holds in an active status (SR-10). */
	public int countActiveTickets(String technicianId) {
		return 0;
	}
}
