package com.ithelpdesk.repository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketPriority;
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

	/** Include legacy rows: toDomain reconstructs the initial deadline when the cycle is null. */
	public List<Ticket> escalationCandidates() {
		return entities.createQuery("""
				select t from TicketEntity t
				where t.priority in :priorities and (t.responseRecorded = false or t.responseRecorded is null)
				order by t.id
				""", TicketEntity.class)
				.setParameter("priorities", List.of(TicketPriority.P1, TicketPriority.P2))
				.getResultList().stream().map(TicketEntity::toDomain).toList();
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
}
