# Architecture Overview

| | |
|---|---|
| Card | HD-56, HD-88 (state of v1.0) |
| Owner | Tufan Sengel (Architecture & Design Lead) |
| Status | Accepted in review (PR #38, merged 2026-12-21) |
| Date | 2026-12-17, updated 2026-12-28 |
| Code checked | `main` at `70ae3ec` |

This page describes how the code is organised and which rules keep it that way. The tools are chosen in [technology-stack.md](technology-stack.md) (HD-17); the reasons behind the main structural choices are in [architecture-decisions.md](architecture-decisions.md); the HTTP interface is listed in [api-endpoints.md](api-endpoints.md).

## Layers

The application is one Spring Boot service with five packages under `com.ithelpdesk`. It also serves the ticket page: static HTML, CSS and JavaScript in `src/main/resources/static`, which calls the REST API (HD-71, HD-80, HD-93, HD-94). The page uses the role, the requester and the status of a ticket only to choose what it shows; the API checks every rule.

| Package | Responsibility | Examples on `main` |
|---|---|---|
| `controller` | HTTP endpoints, request and response records, reading the actor from the headers, turning errors into HTTP status codes. No business rules, with one exception (see "Rules outside the domain"). | `TicketController`, `ActorHeaders` |
| `service` | Use cases and transactions: load data through repositories, call the domain rules, store the result. | `TicketCreationService`, `TicketReadService`, `TicketAssignmentService`, `TicketStatusService`, `CommentService`, `DashboardService`, `EscalationService`, `SlaBreachService` |
| `domain` | Tickets, users and the business rules, in plain Java 21. | `Ticket`, `Comment`, `StatusTransitionRule`, `StatusChangePermission`, `CommentPermission`, `AssignmentPolicy`, `ReopenPolicy`, `ResponseDeadline`, `SlaTracker` |
| `repository` | Persistence: a JPA entity for tickets, SQL through `JdbcTemplate` for other tables such as the comments, and hand-written mapping to and from domain objects. | `TicketRepository`, `TicketEntity`, `TicketHistoryRepository`, `CommentRepository`, `TechnicianRepository`, `SlaBreachRepository`, `EscalationRepository` |
| `config` | Spring configuration shared by all layers. | `ClockConfig` (the single shared `Clock`) |

```
controller ──► service ──► domain ◄── repository
                  │                       ▲
                  └───────────────────────┘
config: provides beans (the Clock) to service and domain callers
```

## Allowed dependencies

| From \ To | controller | service | domain | repository | config |
|---|---|---|---|---|---|
| controller | – | ✓ | ✓ | ✗ | ✗ |
| service | ✗ | – | ✓ | ✓ | ✗ |
| domain | ✗ | ✗ | – | ✗ | ✗ |
| repository | ✗ | ✗ | ✓ | – | ✗ |
| config | ✗ | ✗ | ✗ | ✗ | – |

- Every dependency points towards `domain`; `domain` depends on nothing outside the JDK.
- When a domain rule needs data from outside, the domain defines a small interface and `repository` implements it. Example: `SlaTracker.BreachStore` is declared in `domain` and implemented by `SlaBreachRepository`.
- Mapping between JPA entities and domain objects is plain Java in `TicketEntity` (the constructor from a `Ticket` and its creator, `toDomain()` and `updateLifecycle(Ticket)`). No mapping library is used (see [technology-stack.md](technology-stack.md), "Not used, and why").

## How the rules are checked

`src/test/java/com/ithelpdesk/architecture/DomainPurityTest.java` runs with every build in CI (ArchUnit). It has two rules:

| Rule | What fails the build |
|---|---|
| `domainDoesNotUseFrameworks` | A class in `domain` depends on `org.springframework..`, `jakarta..`, `javax.persistence..`, `org.hibernate..`, `lombok..` or `com.fasterxml.jackson..` |
| `domainDoesNotUseOuterLayers` | A class in `domain` depends on `controller`, `service`, `repository` or `config` |

Not checked by ArchUnit, and kept by review instead:

- the other rows of the dependency table above (for example `controller` → `repository`);
- the rule that the domain never reads the system time directly (it receives the shared `Clock`, see [architecture-decisions.md](architecture-decisions.md), AD-3).

## Business rules and where they live

| Rule | Requirement | Domain class |
|---|---|---|
| Allowed status transitions | SR-05 | `StatusTransitionRule` (from the [decision table](status-transition-decision-table.md), HD-7) |
| Who may change status | SR-06, SR-13 | `StatusChangePermission` (HD-8); the requester is recognised by the user ID, not by the role (HD-74) |
| Who may add and read comments; text of a comment | SR-14 | `CommentPermission`, `Comment` (HD-33); a CLOSED ticket accepts none (`Ticket`) |
| Priority from impact and urgency | SR-03 | `TicketPriority` |
| Assignment and reassignment, never to the requester of the ticket | SR-10 | `AssignmentPolicy`, `AssignmentDecision`, `AssignmentRejection` |
| Response deadline and SLA breach | SR-07 | `ResponseDeadline`, `SlaTracker` |
| Escalation of overdue P1 and P2 tickets | SR-16 | `ResponseDeadline` (`isEscalated`, HD-67) |
| Reopen limit and window | SR-13 | `ReopenPolicy` |

### Rules outside the domain

| Rule | Requirement | Where |
|---|---|---|
| Only the IT manager may create a ticket for another user | SR-17 | `TicketController` (`create`) |
| Only the IT manager may read the dashboard | SR-12, NFR-03 | `DashboardService` |
| Only the IT manager may override a priority (no endpoint in v1.0) | SR-04 | `EscalationService` |
| Which tickets a user may see | SR-11 | `TicketRepository` (`findVisibleTo`), as part of the query, so that only visible tickets are loaded |

These rules are covered by tests with Spring, not by plain domain tests.

The UML views of the same structure are in `docs/uml/` (use case and class diagrams, state diagram, sequence diagrams). The differences between the class diagram and the code are listed in [class-diagram.md](../uml/class-diagram.md), "Alignment with code".
