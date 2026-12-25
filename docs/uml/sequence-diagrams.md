# Ticket sequence diagrams

[HD-77](https://ithelpdesk-proje.atlassian.net/browse/HD-77) · [HD-39](https://ithelpdesk-proje.atlassian.net/browse/HD-39) · [Requirements register](../requirements/requirements-register.md) · [Endpoint contract](../architecture/api-endpoints.md)

The first diagram follows [HD-73 on main at 2ac2b77](https://github.com/hakan0363/helpdesk/tree/2ac2b77/src/main/java/com/ithelpdesk). The rejection diagram follows [main at 08b5a01](https://github.com/hakan0363/helpdesk/tree/08b5a01/src/main/java/com/ithelpdesk). Each request supplies `X-Actor-Id` and `X-Actor-Role` (AD-1). Message arguments are abbreviated. Solid arrows show calls and dashed arrows show results or exceptions.

## 1. Create, assign and read a ticket

[PlantUML](sequence-create-assign.puml) · [Full-size SVG](sequence-create-assign.svg) · [PNG](sequence-create-assign.png)

![Creation for self or another user, forbidden delegation, assignment and the creation entry in ticket details.](sequence-create-assign.svg)

### Creation after CR-02 (HD-73)

[TicketController.create](../../src/main/java/com/ithelpdesk/controller/TicketController.java) reads the actor from the headers. The actor is the creator. A non-null `requesterId` in the body or a blank `forUserId` returns HTTP 400. A supplied `forUserId` is stripped before comparison.

| Actor and request | Result (SR-17, NFR-03) |
|---|---|
| Any role, omitted or own `forUserId` | The actor is both requester and creator. |
| IT manager, `forUserId` identifies X | X is the requester. The manager remains the creator. |
| Requester or technician, another user's ID | HTTP 403 before required ticket fields are checked. The creation service is never called. |

- **SR-01 and SR-03.** Authorized requests still need valid ticket fields. Missing required fields return HTTP 400 without an insert. [Ticket.create](../../src/main/java/com/ithelpdesk/domain/Ticket.java) calls `TicketPriority.from`. The example uses NETWORK, SINGLE_USER and HIGH, giving P3 and a 24-hour response deadline.
- **SR-02 and SR-17.** [TicketCreationService.create](../../src/main/java/com/ithelpdesk/service/TicketCreationService.java) passes the requester ID to the domain and calls `TicketRepository.insert(ticket, creator)`. [TicketEntity](../../src/main/java/com/ithelpdesk/repository/TicketEntity.java) stores `requester_id`, `creator_id` and `creator_role` in `tickets`. The caller receives HTTP 201 with an OPEN ticket. [V9](../../src/main/resources/db/migration/V9__store_ticket_creator.sql) backfills older tickets with the requester as creator and role REQUESTER.

### Assignment and history

- **SR-05 and SR-10.** [TicketAssignmentService.assign](../../src/main/java/com/ithelpdesk/service/TicketAssignmentService.java) locks the ticket, checks permission, then locks the technician before counting active work. `Ticket.assignTo` builds a proposed copy. [AssignmentPolicy.decide](../../src/main/java/com/ithelpdesk/domain/AssignmentPolicy.java) checks the original ticket, the technician and the active count. With the [default configuration](../../src/main/resources/application.properties), three active tickets leave one slot. The first assignment changes the status and assignee, so both history entries commit with the ticket before HTTP 200.
- **SR-09 and SR-17.** On an authorized detail read, [TicketReadService.get](../../src/main/java/com/ithelpdesk/service/TicketReadService.java) loads the creator with `TicketRepository.creatorOf(id)`. It builds `history[0]` as CREATION using the creator and the original `ticket.createdAt()`, then appends the entries from `TicketHistoryRepository.findByTicket(id)`. No CREATION row is written to `ticket_history`.

## 2. Reject a change

[PlantUML](sequence-rejected-changes.puml) · [Full-size SVG](sequence-rejected-changes.svg) · [PNG](sequence-rejected-changes.png)

![Independent alternatives show the two HTTP 409 responses and the unchanged stored tickets.](sequence-rejected-changes.svg)

| Independent request | Failed check | HTTP 409 reason | Stored state |
|---|---|---|---|
| Assigned technician tries to resolve before starting work | [StatusTransitionRule.allows](../../src/main/java/com/ithelpdesk/domain/StatusTransitionRule.java) rejects ASSIGNED → RESOLVED (SR-05) | `INVALID_STATUS_TRANSITION` | ASSIGNED, same technician |
| IT manager selects a qualified technician with three ASSIGNED tickets and one IN_PROGRESS ticket | Active count reaches the configured limit of four (SR-10) | `CAPACITY_REACHED` | OPEN, no assignee |

Both actors pass the permission check. Neither rejected request reaches `updateLifecycle` or appends history.

## Verification

[TicketReadTests](../../src/test/java/com/ithelpdesk/TicketReadTests.java), [TicketCreatorMigrationTests](../../src/test/java/com/ithelpdesk/TicketCreatorMigrationTests.java) and [SeedDataTests](../../src/test/java/com/ithelpdesk/SeedDataTests.java) cover creator details, existing tickets and demo data.

The examples correspond to [TicketCreationTests](../../src/test/java/com/ithelpdesk/TicketCreationTests.java), [TicketAssignmentTests](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java) and [TicketStatusEndpointTests](../../src/test/java/com/ithelpdesk/TicketStatusEndpointTests.java).

From the repository root, use PlantUML 1.2026.10 to regenerate both formats.

```sh
java -jar plantuml.jar -charset UTF-8 -failfast2 -tsvg "docs/uml/sequence-*.puml"
java -jar plantuml.jar -charset UTF-8 -failfast2 -tpng "docs/uml/sequence-*.puml"
```

## Change log

- 2026-12-25 (HD-77) Updated the first sequence for CR-02, including delegated creation, authorization and the read-time CREATION entry.
- 2026-12-25 (HD-39) Added the successful create/assign interaction and the two rejected changes.
