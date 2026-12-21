package com.ithelpdesk.repository;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {
	private final EntityManager entities;
	private final Set<TicketStatus> activeStatuses;

	public TicketRepository(EntityManager entities,
			@Value("${helpdesk.assignment.active-statuses}") Set<TicketStatus> activeStatuses) {
		this.entities = entities;
		this.activeStatuses = activeStatuses;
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
		return entities.createQuery("""
				select count(t) from TicketEntity t
				where t.assigneeId = :technicianId and t.status in :activeStatuses
				""", Long.class)
				.setParameter("technicianId", technicianId)
				.setParameter("activeStatuses", activeStatuses)
				.getSingleResult().intValue();
	}
}
