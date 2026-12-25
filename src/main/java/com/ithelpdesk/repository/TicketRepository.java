package com.ithelpdesk.repository;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import com.ithelpdesk.domain.ReopenHistory;
import com.ithelpdesk.domain.Role;
import com.ithelpdesk.domain.Ticket;
import com.ithelpdesk.domain.TicketPriority;
import com.ithelpdesk.domain.TicketStatus;
import com.ithelpdesk.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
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

		public void insert(Ticket ticket, User creator) {
		entities.persist(new TicketEntity(ticket, creator));
	}

	/** The creator is not part of Ticket (SR-17), like the reopen count. */
	public User creatorOf(UUID id) {
		return entities.find(TicketEntity.class, id).creator();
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

	/** Apply the same SR-11 scope to collection and single-ticket reads. */
	public List<Ticket> findVisibleTo(User actor, UUID ticketId, TicketStatus status, Pageable page) {
		String scope = switch (actor.role()) {
			case REQUESTER -> "t.requesterId = :actorId";
			case TECHNICIAN -> "(t.assigneeId = :actorId or t.requesterId = :actorId)";
			case IT_MANAGER -> "1 = 1";
		};
		String filter = status == null ? "" : " and t.status = :status";
		filter += ticketId == null ? " order by t.createdAt desc, t.id" : " and t.id = :ticketId";
		var query = entities.createQuery("select t from TicketEntity t where " + scope + filter, TicketEntity.class);
		if (actor.role() != Role.IT_MANAGER) {
			query.setParameter("actorId", actor.id());
		}
		if (status != null) {
			query.setParameter("status", status);
		}
		if (page.isPaged()) {
			query.setFirstResult(Math.toIntExact(page.getOffset())).setMaxResults(page.getPageSize());
		}
		if (ticketId != null) {
			// Keep the assignment stable until the matching history has been read.
			query.setParameter("ticketId", ticketId).setLockMode(LockModeType.PESSIMISTIC_READ);
		}
		return query.getResultList().stream().map(TicketEntity::toDomain).toList();
	}

	public boolean exists(UUID id) {
		return entities.find(TicketEntity.class, id) != null;
	}

	public Ticket findForUpdate(UUID id) {
		return find(id, LockModeType.PESSIMISTIC_WRITE);
	}

	/** Keep the assignment stable until the data that depends on it has been read. */
	public Ticket findForRead(UUID id) {
		return find(id, LockModeType.PESSIMISTIC_READ);
	}

	private Ticket find(UUID id, LockModeType lock) {
		TicketEntity entity = entities.find(TicketEntity.class, id, lock);
		if (entity == null) {
			throw new NoSuchElementException("Ticket not found: " + id);
		}
		return entity.toDomain();
	}

	/** Update the managed entity loaded by findForUpdate in the same transaction. */
	public void updateLifecycle(Ticket ticket) {
		entities.find(TicketEntity.class, ticket.id()).updateLifecycle(ticket);
	}

	/** Store when the ticket was closed (SR-13 counts the reopen window from this time). */
	public void recordClosing(UUID id, Instant closedAt) {
		entities.find(TicketEntity.class, id).closeAt(closedAt);
	}

	/** The reopen count and the closing time, which {@link Ticket} does not hold (SR-13). */
	public ReopenHistory reopenHistory(UUID id) {
		return entities.find(TicketEntity.class, id).reopenHistory();
	}

	public void updateReopenHistory(UUID id, ReopenHistory history) {
		entities.find(TicketEntity.class, id).updateReopenHistory(history);
	}

	/** Apply the same configured status set to tickets already loaded for the dashboard. */
	public boolean isActive(TicketStatus status) {
		return activeStatuses.contains(status);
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
