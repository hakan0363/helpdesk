# Architecture Decisions

| | |
|---|---|
| Card | HD-56 |
| Owner | Tufan Sengel (Architecture & Design Lead) |
| Status | Proposed, to be accepted in review |
| Date | 2026-12-17 |

Each decision has the same parts: context, decision, rejected alternative, consequences. Tool and library choices are in [technology-stack.md](technology-stack.md) (HD-17) and are not repeated here. The structure these decisions produce is described in [architecture-overview.md](architecture-overview.md).

| ID | Decision | Status |
|---|---|---|
| AD-1 | Simulated identity through request headers | Agreed by the team (2026-12-17). In the code (`ActorHeaders`): ticket reads, status change and assignment |
| AD-2 | Business rules in a plain Java domain, outer layers depend on it | In the code; checked by `DomainPurityTest` |
| AD-3 | One shared `Clock` for every time-based rule | In the code (`ClockConfig`) |

---

## AD-1 — Simulated identity through request headers

**Context.** Many rules depend on who acts: SR-06 (who may change status), SR-10 (only the IT manager assigns), SR-11 (who sees which tickets), SR-13 (only the requester reopens), SR-14 (who may add and see comments), SR-15 (only the IT manager changes the category). Some of these rules also apply to reading: SR-11 limits the ticket list and SR-14 limits who sees a ticket's comments, so a read request needs the actor too. NFR-03 asks for a role check with 403 for a forbidden action. The requirements register has no login, registration or password requirement, and the course project has no identity provider. Today no endpoint receives an actor: `POST /api/tickets` takes `requesterId` from the request body.

**Decision.** Every request that changes a ticket, and every request that reads role-scoped data (the ticket list, SR-11; a ticket's comments, SR-14; the dashboard, UR-06), sends two headers:

| Header | Value |
|---|---|
| `X-Actor-Id` | The id of the acting user |
| `X-Actor-Role` | `REQUESTER`, `TECHNICIAN` or `IT_MANAGER` (the `Role` values in `domain`) |

- The controller builds the domain `User` from the two headers and passes it to the service; the domain rules (for example `StatusChangePermission`) decide.
- A missing header, or a role that is not one of the three values, gives **400** with the header name as the field, in the same `FieldErrors` body as other field errors (example: `{"errors": {"X-Actor-Role": "..."}}`).
- A valid role that is not allowed to do the action gives **403** (SR-06, NFR-03). The ticket stays unchanged.
- A valid role can also get **403** when the actor has no access to that specific ticket: for example a technician who is not the current assignee, or a requester who did not create the ticket, asking for its comments (SR-11, SR-14).
- A list request (SR-11) does not give 403 for tickets outside the actor's scope; those tickets are left out of the result.
- `SYSTEM` (the actor of auto-close, SR-08, HD-51) is not a header value; it is set only inside the application.

**Rejected alternative.** Real authentication with Spring Security (login form or tokens, stored users and passwords). There is no requirement for it, and it would add user management, password storage and security tests that the six-week scope cannot cover.

**Consequences.**
- There is **no authentication**: any client can send any id and role. This is a stated limitation of the system and is written as such in the SRS and the final report.
- The role checks themselves are real and tested in the domain; only the source of the identity is simulated. Replacing the headers with a real login later changes the controller, not the domain rules.
- Each endpoint that changes a ticket must read and validate both headers (assignment, status change, adding a comment, category change, priority override), and so must each role-scoped read (ticket list HD-49, reading comments HD-33, dashboard HD-36 and HD-37). Moving `requesterId` on `POST /api/tickets` from the body to `X-Actor-Id` is a separate small change.
- Tests and the demo must send both headers.

---

## AD-2 — Business rules in a plain Java domain, outer layers depend on it

**Context.** Most of the course grade comes from rules developed with TDD: transitions (SR-05), permissions (SR-06), assignment (SR-10), deadlines (SR-07), reopen (SR-13). These tests must be fast, run without a database and be easy to read in review. In a typical Spring application the rules end up spread over services and JPA entities.

**Decision.** All business rules live in `com.ithelpdesk.domain` as plain Java 21 classes and records. Controllers, services and repositories depend on the domain; the domain depends on none of them and on no framework. When a rule needs outside data, the domain declares a small interface and `repository` implements it (`SlaTracker.BreachStore` → `SlaBreachRepository`). Domain objects are mapped to JPA entities by hand in `repository`. The rule is enforced by the two ArchUnit rules in `DomainPurityTest`.

**Rejected alternative.** Annotate the domain classes with JPA (`@Entity`) and put the rules in services. Less mapping code, but every rule test would need Spring or a database, and persistence details (lazy loading, setters for JPA) would leak into the rules.

**Consequences.**
- Domain tests are plain JUnit tests and run in milliseconds; the coverage target on `domain` is realistic.
- We write and maintain mapping code between `Ticket` and `TicketEntity`. Every new field has to be added in both places and in a Flyway migration.
- A pull request that adds a Spring, JPA or Jackson import to `domain`, or a dependency on an outer layer, fails CI.

---

## AD-3 — One shared `Clock` for every time-based rule

**Context.** Several rules depend on time and have exact boundaries: the response deadline and overdue check (SR-07, "strictly after the deadline"), automatic close after 120 hours (SR-08) and the 240-hour reopen window, inclusive (SR-13). Tests must hit these boundaries to the second, and the same instant must be used everywhere inside one request.

**Decision.** `config.ClockConfig` provides one `java.time.Clock` bean (`Clock.systemUTC()`). Services receive it by injection and pass it, or the instant read from it, to the domain. Domain code never calls `Instant.now()` or a similar method itself; `ReopenPolicy`, `ResponseDeadline` and `SlaTracker` take a `Clock` or an `Instant`. `java.time.Clock` is part of the JDK, so this does not break AD-2.

**Rejected alternative.** Calling `Instant.now()` where the time is needed. Simpler to write, but tests could not set the time, boundary tests (exactly 120 h, 240 h, one second after the deadline) would be flaky or impossible, and two parts of one request could see different times.

**Consequences.**
- Tests use `Clock.fixed(...)` and check the exact boundaries of SR-07, SR-08 and SR-13.
- The application clock runs in UTC.
- The rule "no `now()` in the domain" is not checked by ArchUnit; it is kept by review (see [architecture-overview.md](architecture-overview.md), "How the rules are checked").
