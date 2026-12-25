# Ticket sequence diagrams

[HD-39](https://ithelpdesk-proje.atlassian.net/browse/HD-39) · [Requirements register](../requirements/requirements-register.md) · [Endpoint contract](../architecture/api-endpoints.md)

These diagrams follow [main at 08b5a01](https://github.com/hakan0363/helpdesk/tree/08b5a01/src/main/java/com/ithelpdesk). Each request supplies `X-Actor-Id` and `X-Actor-Role` (AD-1). Message arguments are abbreviated. Solid arrows show calls and dashed arrows show results or exceptions.

## 1. Create and assign a ticket

[PlantUML](sequence-create-assign.puml) · [Full-size SVG](sequence-create-assign.svg) · [PNG](sequence-create-assign.png)

![A requester creates an OPEN network ticket. An IT manager assigns it to a qualified technician with three active tickets.](sequence-create-assign.svg)

- **SR-01 and SR-03.** [TicketController.create](../../src/main/java/com/ithelpdesk/controller/TicketController.java) takes the requester ID from the actor header. The request body supplies a title, description, category, impact and urgency. [Ticket.create](../../src/main/java/com/ithelpdesk/domain/Ticket.java) validates the fields and calls `TicketPriority.from`. A single user with high urgency gives P3 and a 24-hour response deadline. The requester receives HTTP 201.
- **SR-05 and SR-10.** [TicketAssignmentService.assign](../../src/main/java/com/ithelpdesk/service/TicketAssignmentService.java) locks the ticket, checks permission, then locks the technician before counting active work. `Ticket.assignTo` builds a proposed copy. [AssignmentPolicy.decide](../../src/main/java/com/ithelpdesk/domain/AssignmentPolicy.java) checks the original ticket, the technician and the active count. With the [default configuration](../../src/main/resources/application.properties), three active tickets leave one slot. The first assignment changes the status and assignee, so both history entries commit with the ticket before HTTP 200.

## 2. Reject a change

[PlantUML](sequence-rejected-changes.puml) · [Full-size SVG](sequence-rejected-changes.svg) · [PNG](sequence-rejected-changes.png)

![Independent alternatives show the two HTTP 409 responses and the unchanged stored tickets.](sequence-rejected-changes.svg)

| Independent request | Failed check | HTTP 409 reason | Stored state |
|---|---|---|---|
| Assigned technician tries to resolve before starting work | [StatusTransitionRule.allows](../../src/main/java/com/ithelpdesk/domain/StatusTransitionRule.java) rejects ASSIGNED → RESOLVED (SR-05) | `INVALID_STATUS_TRANSITION` | ASSIGNED, same technician |
| IT manager selects a qualified technician with three ASSIGNED tickets and one IN_PROGRESS ticket | Active count reaches the configured limit of four (SR-10) | `CAPACITY_REACHED` | OPEN, no assignee |

Both actors pass the permission check. Neither rejected request reaches `updateLifecycle` or appends history.

## Verification

The examples correspond to [TicketCreationTests](../../src/test/java/com/ithelpdesk/TicketCreationTests.java), [TicketAssignmentTests](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java) and [TicketStatusEndpointTests](../../src/test/java/com/ithelpdesk/TicketStatusEndpointTests.java).

From the repository root, use PlantUML 1.2026.10 to regenerate both formats.

```sh
java -jar plantuml.jar -charset UTF-8 -failfast2 -tsvg "docs/uml/sequence-*.puml"
java -jar plantuml.jar -charset UTF-8 -failfast2 -tpng "docs/uml/sequence-*.puml"
```

## Change log

- 2026-12-25 (HD-39) Added the successful create/assign interaction and the two rejected changes.
