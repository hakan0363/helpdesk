# Architecture Overview

| | |
|---|---|
| Card | HD-56 |
| Owner | Tufan Sengel (Architecture & Design Lead) |
| Status | Proposed, to be accepted in review |
| Date | 2026-12-17 |
| Code checked | `main` at `588ca33` |

This page describes how the code is organised and which rules keep it that way. The tools are chosen in [technology-stack.md](technology-stack.md) (HD-17); the reasons behind the main structural choices are in [architecture-decisions.md](architecture-decisions.md); the HTTP interface is listed in [api-endpoints.md](api-endpoints.md).

## Layers

The application is one Spring Boot service with five packages under `com.ithelpdesk`.

| Package | Responsibility | Examples on `main` |
|---|---|---|
| `controller` | HTTP endpoints, request and response records, turning errors into HTTP status codes. No business rules. | `TicketController` |
| `service` | Use cases and transactions: load data through repositories, call the domain rules, store the result. | `TicketCreationService`, `TicketStatusService`, `SlaBreachService` |
| `domain` | Tickets, users and all business rules, in plain Java 21. | `Ticket`, `StatusTransitionRule`, `StatusChangePermission`, `AssignmentPolicy`, `ReopenPolicy`, `ResponseDeadline`, `SlaTracker` |
| `repository` | Persistence: JPA entities, database access and hand-written mapping to and from domain objects. | `TicketRepository`, `TicketEntity`, `SlaBreachRepository` |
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
- Mapping between JPA entities and domain objects is plain Java in `TicketEntity` (the constructor from a `Ticket`, `toDomain()` and `updateLifecycle(Ticket)`). No mapping library is used (see [technology-stack.md](technology-stack.md), "Not used, and why").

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
| Who may change status | SR-06 | `StatusChangePermission` (HD-8) |
| Priority from impact and urgency | SR-03 | `TicketPriority` |
| Assignment and reassignment | SR-10 | `AssignmentPolicy`, `AssignmentDecision` |
| Response deadline and SLA breach | SR-07 | `ResponseDeadline`, `SlaTracker` |
| Reopen limit and window | SR-13 | `ReopenPolicy` |

The UML views of the same structure are in `docs/uml/` (use case and class diagrams HD-47, state diagram HD-38).
