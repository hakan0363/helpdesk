# Software Requirements Specification – IT Help Desk

| | |
| --- | --- |
| Card | HD-26 (part 1), HD-27 (section 5), HD-58 (CR-01), HD-48 (cards and tests in section 5), HD-72 (CR-02), HD-28 (section 6), HD-82 (sections 4, 7, 8 and 9), HD-81 (cards and tests in section 5), HD-91 (NFR-04 and check after the code freeze), HD-83 (customer acceptance) |
| Owner | Mehmet Balcı (Service Request Manager) |
| Version | 0.8 |
| Status | Final for v1.0 |
| Basis | Requirements baseline v0.4 ([`requirements-register.md`](requirements-register.md); v0.2 approved in HD-32, CR-00; SR-16 added by CR-01, HD-58; SR-17 added by CR-02, HD-72) |
| Date | 2026-12-30 |

The structure follows the requirements document structure of Sommerville, *Software Engineering*, chapter 4. Requirement IDs and values come from `requirements-register.md`; if this document and the register differ, the register is correct and this document must be fixed.

## 1. Introduction

### 1.1 Purpose

This document specifies the requirements of the IT Help Desk system for the IT Support Unit of a university engineering faculty (simulated client). It is based on requirements baseline v0.4. Readers: the IT Manager (role-player), the project team and the course instructor.

### 1.2 Scope

**MVP capabilities**

1. Create a ticket
2. Classification and priority
3. Assignment
4. Status changes with history
5. Basic service dashboard
6. Comments on a ticket (SR-14)

Category change (SR-15) is a Should requirement. Escalation of overdue P1 and P2 tickets (SR-16) and tickets created for another user (SR-17) are also Should requirements.

| | |
| --- | --- |
| **Deferred** | E-mail notifications, automatic diagnosis, integration with external systems (LDAP/SSO, asset inventory) |
| **Out of scope** | Mobile app, real university accounts or data |
| **Added by CR-01** | Escalation of overdue P1 and P2 tickets (SR-16), agreed with the role-player on 2026-12-19 (change log CR-01). |
| **Added by CR-02** | Tickets created by the IT Manager for another user, with the creator stored separately (SR-17), agreed with the role-player on 2026-12-24 (change log CR-02). |

### 1.3 System context

Requesters, technicians and the IT Manager use the system through a web UI and a REST API. Data is stored in PostgreSQL. E-mail and identity are simulated, and only synthetic seed data is used. A SYSTEM actor stands for time-based actions (overdue marking, escalation, auto-close; auto-close is not in this release, see 8.3). The system runs with Docker Compose (see `../architecture/technology-stack.md`).

### 1.4 Stakeholders and user classes

The full stakeholder table (goals, conflicts, decision authority, contact) is in `client-and-stakeholders.md` v0.3 and is not copied here, so that the two documents cannot drift apart. Summary:

| Stakeholder | Uses the system? | User class |
| --- | --- | --- |
| Requester (student, academic or administrative staff) | Yes | Requester |
| Technician | Yes | Technician |
| IT Manager | Yes | IT Manager |
| Department Head | No | – |
| – (time-based behaviour) | – | SYSTEM |

### 1.5 References

- [Client and stakeholders](client-and-stakeholders.md) (v0.3)
- [Requirements register](requirements-register.md) (v0.4), [ready stories](ready-stories.md), [change log](change-log.md)
- [Use case diagram](../uml/use-case-diagram.md), [class diagram](../uml/class-diagram.md), [state diagram](../uml/state-diagram.md)
- [Technology stack](../architecture/technology-stack.md), [status transition decision table](../architecture/status-transition-decision-table.md)
- [Usage scenarios](scenarios.md) (HD-30), form-based specifications [Create ticket](specs/create-ticket.md) and [Escalate ticket](specs/escalate-ticket.md)
- [Architecture overview](../architecture/architecture-overview.md), [architecture decisions](../architecture/architecture-decisions.md), [API endpoints](../architecture/api-endpoints.md)
- [Customer review 1](../meetings/2026-12-07-customer-review-1.md), [customer review 2](../meetings/2026-12-24-customer-review-2.md)

## 2. Glossary

| Term | Meaning | Source |
| --- | --- | --- |
| Ticket | A recorded service request with a unique ID | SR-02 |
| Requester | The user the ticket belongs to; only this user may close or reopen it manually | SR-02, SR-06, SR-17 |
| Creator | The user who created the ticket: the requester, or the IT Manager for another user | SR-02, SR-17 |
| Technician | A user who works on tickets assigned to them; qualified for one or more categories | SR-06, SR-10 |
| IT Manager | The user who assigns and reassigns tickets, overrides priority, changes the category, sees all tickets and may create a ticket for another user | SR-04, SR-10, SR-11, SR-15, SR-17 |
| SYSTEM | Actor recorded for time-based actions: automatic close after 120 h (SR-08); overdue marking is modelled as SYSTEM behaviour in the use case diagram | SR-06, SR-08, UC15 |
| Category | Network, Account, Hardware, Software, Printer, Other | Class diagram (`TicketCategory`); Interview 01, answer 4 |
| Impact / Urgency | Values given at creation; impact: many users, group, single user; urgency: high, medium, low | SR-03 |
| Priority (P1–P4) | Derived from impact and urgency by the decision table of SR-03; only the IT Manager may override it, with a reason | SR-03, SR-04 |
| OPEN | Status after creation; also after a category change that removes the assignment | SR-02, SR-15 |
| ASSIGNED | The IT Manager has assigned the ticket to a technician | SR-05, SR-10 |
| IN_PROGRESS | The assigned technician has started work | SR-05, SR-06 |
| RESOLVED | The assigned technician has marked the ticket as solved | SR-05, SR-06 |
| CLOSED | The requester confirmed the resolution, or SYSTEM closed it after 120 h in RESOLVED | SR-06, SR-08 |
| REOPENED | The requester reopened a RESOLVED or CLOSED ticket; the assignee is cleared | SR-13 |
| Active ticket | A ticket in ASSIGNED or IN_PROGRESS held by a technician; unassigned REOPENED tickets do not count. A technician may hold fewer than four. | SR-10 |
| Response | The ticket entering IN_PROGRESS (not a first comment) | Q2 |
| Response cycle | Starts at creation, or at the latest reopen | SR-07 |
| Response deadline (SLA target) | Start of the response cycle plus P1 1 h, P2 6 h, P3 24 h, P4 72 h, in calendar hours | SR-07 |
| Overdue | The ticket has not entered IN_PROGRESS in the current cycle and the current time is strictly after the response deadline | SR-07 |
| SLA breach record | Stored once for a response cycle whose deadline was missed; kept after a reopen | SR-07 |
| Waiting ticket | An OPEN, ASSIGNED or REOPENED ticket; waiting time counts from creation or the latest reopen and is not reset by assignment, priority change or category change | SR-12 |

## 3. User requirements definition

Copied from `requirements-register.md` v0.4. All are Approved, v0.2; the text of UR-02 was extended in v0.4 (CR-02).

| ID | Statement | Rationale | Priority | Verification |
| --- | --- | --- | --- | --- |
| UR-01 | A requester shall be able to submit a service request and receive a ticket number. | Requests are lost today because there is no single record | Must | Acceptance test HD-5 |
| UR-02 | A requester shall be able to see the status and history of their own tickets. The history starts with when and by whom the ticket was created. | Requesters call IT to ask "what happened to my request?" | Must | Acceptance test |
| UR-03 | The IT manager shall be able to set the priority of a ticket and assign it to a technician. | One person owns each request | Must | Acceptance test HD-6 |
| UR-04 | A technician shall be able to work on assigned tickets and mark them resolved. | Technician's main daily task | Must | Acceptance test HD-7 |
| UR-05 | A requester shall be able to confirm a resolution or reopen the ticket if the problem persists. | The person who had the problem decides whether it is fixed | Must | Acceptance test HD-10 |
| UR-06 | The IT manager shall be able to see open, overdue and per-technician ticket counts and the oldest waiting tickets. | Nobody can currently tell how long requests wait | Should | Demo + acceptance test |

## 4. System architecture

This section gives only the overview that is needed to read the requirements. The full description is in the [architecture overview](../architecture/architecture-overview.md); the reasons are in the [architecture decisions](../architecture/architecture-decisions.md) and the [technology stack](../architecture/technology-stack.md).

The system is one Spring Boot application with one PostgreSQL database. It serves the REST API and a static web page that uses this API.

| Part | Responsibility | Requirements it supports |
| --- | --- | --- |
| Web page (`static/`) | Lets a user choose an ID and a role, and work with tickets and comments; shows the SLA breaches to the IT manager. It contains no business rule; the API checks every rule | UR-01 to UR-06 |
| `controller` | HTTP endpoints, reading the actor from the headers, turning rejections into status codes | NFR-03, AD-1 |
| `service` | One transaction per action: load the data, ask the domain rules, store the result and the history | SR-09 |
| `domain` | The business rules in plain Java, without a framework (AD-2) | SR-01, SR-03, SR-05 to SR-07, SR-10, SR-13, SR-14, SR-16 |
| `repository` | Storage and queries, including which tickets a user may see | SR-02, SR-09, SR-11, SR-12 |
| `config` | The one shared clock for all time rules (AD-3) | SR-07, SR-13, SR-16 |
| PostgreSQL | Tickets, history, comments, technicians, SLA breach and escalation records; the schema is changed with Flyway | All |

Three decisions affect the requirements directly:

- **AD-1, simulated identity:** the API gets the user ID and the role from request headers; there is no login (6.7).
- **AD-2, rules in the domain:** each rule can be tested without a database or a web server.
- **AD-3, one shared clock:** every time limit (SR-07, SR-13, SR-16) uses the same clock, so tests can check the exact boundary.

## 5. Functional system requirements

### 5.1 How to read this section

This section lists the system requirements SR-01 to SR-17 of [requirements register v0.4](requirements-register.md) (v0.2 approved in HD-32, CR-00; SR-16 added by CR-01, HD-58; SR-17 added by CR-02, HD-72). Statement, priority, dependencies, verification method and source are copied from the register without change; if this section and the register differ, the register is correct and this section must be fixed.

**Cards** and **Tests** show the state of `main` at the code freeze of 2026-12-28 (`70ae3ec`). A card that is not Done shows its status. "Missing" names the part of a statement that a user cannot reach in this release (see 8.3). The full trace with design and CI evidence is in the [traceability matrix](traceability-matrix.md).

### 5.2 SR-01 Create a ticket with the required fields

| | |
| --- | --- |
| Statement | The system shall create a ticket only when title, description, category, impact and urgency are provided, and also location when the category is Hardware or Printer. Phone is optional. Invalid input shall produce a field-level error and create no record. |
| Priority | Must |
| Depends on | UR-01 |
| Verification | Unit + API test |
| Source | UIUC required fields; Interview 01 (answer 3, F2) |
| Cards | HD-5 |
| Tests | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java): required fields, optional phone, Hardware/Printer location, and field-level errors with no insert. [`TicketTest`](../../src/test/java/com/ithelpdesk/domain/TicketTest.java): blank description |

### 5.3 SR-02 Ticket ID, status and creation data

| | |
| --- | --- |
| Statement | On creation the system shall assign a unique ticket ID, set status OPEN and record the requester, the creator (SR-17) and the creation time. |
| Priority | Must |
| Depends on | SR-01 |
| Verification | Unit test |
| Source | UIUC; CR-02 |
| Cards | HD-5, HD-69 (requester from the header), HD-73 (creator) |
| Tests | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java): distinct ticket IDs, OPEN status, stored requester, creator and creation time. [`TicketCreatorMigrationTests`](../../src/test/java/com/ithelpdesk/TicketCreatorMigrationTests.java): tickets from before the change get their requester as creator |

### 5.4 SR-03 Derive the priority

| | |
| --- | --- |
| Statement | The system shall derive priority P1–P4 from impact and urgency using the priority decision table below. |
| Priority | Must |
| Depends on | SR-01 |
| Verification | Decision-table test (all 9 cells) |
| Source | Duke, Alaska; Interview 01 (F6) |
| Cards | HD-5 |
| Tests | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java): `derivesPriorityFromTheDecisionTable` (all 9 combinations) |

Priority decision table:

| Impact \ Urgency | High | Medium | Low |
| --- | --- | --- | --- |
| Many users (department, lab) | P1 | P2 | P3 |
| Group (several users) | P2 | P3 | P3 |
| Single user | P3 | P4 | P4 |

All 9 cells confirmed by the role-player (Interview 01, F6).

### 5.5 SR-04 Override the priority

| | |
| --- | --- |
| Statement | Only the IT manager shall override a derived priority, and the override shall require a non-empty reason stored in the ticket history. |
| Priority | Should |
| Depends on | SR-03, SR-09 |
| Verification | Unit test |
| Source | Duke; Interview 01 (answer 7) |
| Cards | HD-67 (override in the service), HD-50 (Backlog, out of scope for this release) |
| Tests | [`EscalationPersistenceTests`](../../src/test/java/com/ithelpdesk/EscalationPersistenceTests.java): a manager changes the priority and the reason is stored; a requester is rejected without changes. [`TicketResponseLifecycleTests`](../../src/test/java/com/ithelpdesk/TicketResponseLifecycleTests.java): a blank reason is rejected. Missing: the endpoint (HD-50) |

### 5.6 SR-05 Allowed status transitions

| | |
| --- | --- |
| Statement | The system shall allow only these transitions: OPEN→ASSIGNED, ASSIGNED→ASSIGNED (reassignment), ASSIGNED→IN_PROGRESS, IN_PROGRESS→ASSIGNED (reassignment), IN_PROGRESS→RESOLVED, RESOLVED→CLOSED, RESOLVED→REOPENED, CLOSED→REOPENED, REOPENED→ASSIGNED, ASSIGNED→OPEN and IN_PROGRESS→OPEN. ASSIGNED→OPEN and IN_PROGRESS→OPEN are allowed only as the result of a category change under SR-15. Any other transition shall be rejected and the status shall stay unchanged. |
| Priority | Must |
| Depends on | SR-02, SR-15 |
| Verification | Unit test per transition |
| Source | Domain; Interview 01 (F1); Customer review 1 (follow-up round 1, item 1) |
| Cards | HD-7, HD-46, HD-57, HD-62, HD-64, HD-93 (web page), HD-34 (Backlog, out of scope for this release) |
| Tests | [`StatusTransitionRuleTest`](../../src/test/java/com/ithelpdesk/domain/StatusTransitionRuleTest.java): all 36 status pairs. [`TicketStatusEndpointTests`](../../src/test/java/com/ithelpdesk/TicketStatusEndpointTests.java), [`TicketAssignmentTests`](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java) and [`TicketReopenEndpointTests`](../../src/test/java/com/ithelpdesk/TicketReopenEndpointTests.java): the transitions through the API; a transition that is not allowed gives 409 and changes nothing. [`UsageScenarioTests`](../../src/test/java/com/ithelpdesk/UsageScenarioTests.java): REOPENED → ASSIGNED. Missing: the two returns to OPEN work only in the rule, because the category change (HD-34) does not exist |

Allowed transitions (11; every other combination is rejected and the status stays unchanged):

| # | From | To | Condition | Who may do it (SR-06) |
| --- | --- | --- | --- | --- |
| 1 | OPEN | ASSIGNED | – | IT manager |
| 2 | ASSIGNED | ASSIGNED | Reassignment | IT manager |
| 3 | ASSIGNED | IN_PROGRESS | – | Assigned technician |
| 4 | IN_PROGRESS | ASSIGNED | Reassignment | IT manager |
| 5 | IN_PROGRESS | RESOLVED | – | Assigned technician |
| 6 | RESOLVED | CLOSED | – | Original requester; SYSTEM auto-close (SR-08) |
| 7 | RESOLVED | REOPENED | – | Original requester |
| 8 | CLOSED | REOPENED | – | Original requester |
| 9 | REOPENED | ASSIGNED | – | IT manager |
| 10 | ASSIGNED | OPEN | Only as the result of a category change (SR-15) | IT manager |
| 11 | IN_PROGRESS | OPEN | Only as the result of a category change (SR-15) | IT manager |

The full 6 × 6 matrix is in the [status transition decision table](../architecture/status-transition-decision-table.md); the [state diagram](../uml/state-diagram.md) shows the same transitions.

### 5.7 SR-06 Who may change the status

| | |
| --- | --- |
| Statement | Only the assigned technician shall move a ticket to IN_PROGRESS or RESOLVED. Only the original requester shall manually close a RESOLVED ticket or reopen a RESOLVED or CLOSED ticket. The original requester is the user stored as requester, also when the IT manager created the ticket (SR-17). Only the IT manager shall assign or reassign tickets, and only the IT manager shall move a ticket back to OPEN, through a category change under SR-15. SYSTEM may auto-close under SR-08. Unauthorized attempts shall leave state unchanged. |
| Priority | Must |
| Depends on | SR-05, SR-10, SR-15 |
| Verification | Unit test + NFR-03 |
| Source | Domain; Interview 01 (answers 8, 11, F1); Customer review 1 (follow-up round 1, item 1); CR-02 |
| Cards | HD-8, HD-57, HD-62, HD-64, HD-74 |
| Tests | [`StatusChangePermissionTest`](../../src/test/java/com/ithelpdesk/domain/StatusChangePermissionTest.java): allowed and rejected actor for every target status; the requester is recognised by the user ID with any role. [`TicketStatusEndpointTests`](../../src/test/java/com/ithelpdesk/TicketStatusEndpointTests.java), [`TicketAssignmentTests`](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java) and [`TicketReopenEndpointTests`](../../src/test/java/com/ithelpdesk/TicketReopenEndpointTests.java): 403 and no change for everyone else. Missing: the return to OPEN through a category change (HD-34) is tested only in the rule |

### 5.8 SR-07 Response deadline, overdue and SLA breach records

| | |
| --- | --- |
| Statement | The system shall set the response deadline from creation time, or from the latest reopen time, by priority: P1 1 h, P2 6 h, P3 24 h, P4 72 h (calendar hours). If the ticket has not entered IN_PROGRESS in the current response cycle and the current time is strictly after the deadline, it shall be marked overdue. When the priority is overridden before the first response of the cycle, the deadline shall be recalculated with the new priority's target from the same start time; after a response, an override shall not restart the deadline. A category change shall not restart the deadline. When a ticket enters IN_PROGRESS it shall no longer be overdue. If the deadline of a response cycle was missed, the system shall store one SLA breach record for that cycle (at most one per cycle); a reopen starts a new cycle that can get its own breach record, and earlier breach records shall be kept. |
| Priority | Must |
| Depends on | SR-02, SR-03, SR-04 |
| Verification | Unit test with controlled clock (boundary ±1 s) |
| Source | Alaska; Interview 01 (answer 14, F4); Customer review 1 (answers 3, 13, 24, follow-up round 1, item 3) |
| Cards | HD-9, HD-35, HD-41, HD-57 (first response), HD-37 (list of breaches) |
| Tests | [`ResponseDeadlineTest`](../../src/test/java/com/ithelpdesk/domain/ResponseDeadlineTest.java): targets per priority, overdue boundary, priority changes and reopen. [`SlaBreachTest`](../../src/test/java/com/ithelpdesk/domain/SlaBreachTest.java) and [`SlaBreachPersistenceTests`](../../src/test/java/com/ithelpdesk/SlaBreachPersistenceTests.java): one breach record per cycle, kept after a reopen. [`DashboardTests`](../../src/test/java/com/ithelpdesk/DashboardTests.java): a ticket is overdue only after the deadline and before work starts. [`EscalationPersistenceTests`](../../src/test/java/com/ithelpdesk/EscalationPersistenceTests.java): a late override keeps the breach. Missing: the new deadline after a priority override can only be reached in the service (HD-50) |

### 5.9 SR-08 Automatic close after 120 hours

| | |
| --- | --- |
| Statement | A RESOLVED ticket with no requester action for 120 hours, counted from the time it entered RESOLVED, shall be closed automatically when 120 hours have passed, with SYSTEM recorded as actor. A comment alone shall not reset or stop the 120 hours; if the resolution is not sufficient, the requester reopens the ticket (SR-13). |
| Priority | Could |
| Depends on | SR-05 |
| Verification | Unit test with controlled clock (119:59:59, 120:00:00) |
| Source | Duke (10-day practice); Interview 01 (answer 13, F3); Customer review 1 (answer 20); clarification C-01 (2026-12-19) |
| Cards | HD-51 (Backlog, out of scope for this release) |
| Tests | none; the function is not implemented |

### 5.10 SR-09 Ticket history

| | |
| --- | --- |
| Statement | Every status, priority, category and assignment change shall be stored in the ticket history with old value, new value, actor and timestamp, and with the reason for a priority override or category change. The first history entry of every ticket shall show its creation, with the creator and the time. |
| Priority | Must |
| Depends on | SR-05 |
| Verification | Integration test |
| Source | UIUC; Customer review 1 (answer 17); CR-02 |
| Cards | HD-45, HD-62 (assignment entries), HD-64, HD-67 (priority entries), HD-73 (creation entry), HD-34 (Backlog, out of scope for this release) |
| Tests | [`TicketResponseLifecycleTests`](../../src/test/java/com/ithelpdesk/TicketResponseLifecycleTests.java): status changes with old value, new value, actor and time; nothing stored for a rejected change. [`TicketAssignmentTests`](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java) and [`TicketReopenEndpointTests`](../../src/test/java/com/ithelpdesk/TicketReopenEndpointTests.java): assignment entries. [`TicketReadTests`](../../src/test/java/com/ithelpdesk/TicketReadTests.java): the first entry is the creation. [`UsageScenarioTests`](../../src/test/java/com/ithelpdesk/UsageScenarioTests.java): the whole history of each scenario. Missing: category entries (HD-34); priority entries are written only by the service (HD-50) |

### 5.11 SR-10 Assignment and reassignment

| | |
| --- | --- |
| Statement | Only the IT manager shall assign or reassign tickets, and only to a technician qualified for the ticket's category who holds fewer than four active tickets (ASSIGNED or IN_PROGRESS). Unassigned REOPENED tickets do not count. A technician may be qualified for more than one category. Technicians shall not assign tickets to themselves (role check, see SR-06 and HD-8). A reassignment to the technician who already holds the ticket shall be rejected with no change to status, assignee or assignment history; it is not counted as a capacity breach. A ticket shall never be assigned or reassigned to its own requester; such an attempt shall be rejected with no change. |
| Priority | Must |
| Depends on | SR-01, SR-05 |
| Verification | Unit test (3, 4 active) |
| Source | Duke, Domain; Interview 01 (answers 8–10, F1, F7); CR-02 |
| Cards | HD-6, HD-46, HD-8 (role check), HD-61, HD-62, HD-74 (own ticket) |
| Tests | [`AssignmentPolicyTest`](../../src/test/java/com/ithelpdesk/domain/AssignmentPolicyTest.java): category, 3 and 4 active tickets, same technician. [`TicketAssignmentTests`](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java): the same rules through the API, `OWN_TICKET` before the other assignment reasons, no self-assignment. [`TicketAssignmentConcurrencyTests`](../../src/test/java/com/ithelpdesk/TicketAssignmentConcurrencyTests.java): two assignments at the same time do not exceed the limit. [`ActiveTicketCountTests`](../../src/test/java/com/ithelpdesk/ActiveTicketCountTests.java): ASSIGNED and IN_PROGRESS count, RESOLVED does not |

### 5.12 SR-11 Who sees which tickets

| | |
| --- | --- |
| Statement | Requesters shall see only their own tickets; technicians shall see only tickets currently assigned to them and tickets of which they are the requester; the IT manager shall see all tickets. A reopened, unassigned ticket shall be visible only to its requester and the IT manager. |
| Priority | Must |
| Depends on | UR-02 |
| Verification | API test |
| Source | Domain; Interview 01 (answer 17, F5); CR-02 |
| Cards | HD-49, HD-74 (own tickets of a technician) |
| Tests | [`TicketReadTests`](../../src/test/java/com/ithelpdesk/TicketReadTests.java): list and detail for the requester, the current technician and the IT manager; a technician also sees the tickets of which they are the requester; an unassigned reopened ticket only for its requester and the IT manager; access ends after a reassignment; 403 outside the scope |

### 5.13 SR-12 Dashboard

| | |
| --- | --- |
| Statement | The dashboard shall show counts by status, tickets that are overdue now, active tickets per technician and waiting tickets with the longest waiting time first. A waiting ticket is any OPEN, ASSIGNED or REOPENED ticket, also one that was IN_PROGRESS before and returned through reassignment or a category change; its waiting time counts from creation, or from the latest reopen, and is not reset by an assignment, a priority change or a category change. This does not change the SLA rules of SR-07. As a separate SLA breach indicator it shall show the total number of SLA breach records and the list of tickets that have at least one breach record. |
| Priority | Should |
| Depends on | SR-07, SR-10 |
| Verification | Acceptance test |
| Source | UIUC reporting; Customer review 1 (answer 24, follow-up round 1, item 3; follow-up rounds 2 and 3) |
| Cards | HD-36, HD-37 (breach total and list), HD-94 (breach list on the web page) |
| Tests | [`DashboardTests`](../../src/test/java/com/ithelpdesk/DashboardTests.java): counts by status, overdue list, active tickets per technician, waiting time from creation or the latest reopen, total of breaches and each affected ticket once. Available through the API; the web page shows the breach total and list, checked by hand ([record](../demo-rehearsal.md#repeat-on-the-frozen-version-hd-95)) |

### 5.14 SR-13 Reopen a ticket

| | |
| --- | --- |
| Statement | Only the original requester shall reopen a RESOLVED or CLOSED ticket, at most twice in total (reopens from RESOLVED and from CLOSED share the same limit); a CLOSED ticket may be reopened until 240 hours after closing, inclusive. On a successful reopen the system shall clear the assignee and increment the reopen count; otherwise the state shall stay unchanged. |
| Priority | Must |
| Depends on | SR-05, SR-06 |
| Verification | Unit test with controlled clock (240:00:00, 240:00:01) |
| Source | Domain; Interview 01 (answer 12, F3); Customer review 1 (answer 5) |
| Cards | HD-10, HD-55, HD-64, HD-74, HD-93 (web page) |
| Tests | [`ReopenPolicyTest`](../../src/test/java/com/ithelpdesk/domain/ReopenPolicyTest.java): limit of 2, 240 h boundary, assignee cleared. [`TicketReopenEndpointTests`](../../src/test/java/com/ithelpdesk/TicketReopenEndpointTests.java): the same limits through the API, only for the original requester. [`UsageScenarioTests`](../../src/test/java/com/ithelpdesk/UsageScenarioTests.java): scenario 3, the window counts from the latest closing |

### 5.15 SR-14 Comments

| | |
| --- | --- |
| Statement | The requester, the currently assigned technician and the IT manager shall be able to add a comment to a ticket, and only these users shall see its comments; technicians who were assigned earlier shall not. Each comment shall store its author and creation time. A comment that is empty or contains only whitespace, or that is longer than 1000 characters, shall be rejected with an error message and not stored (1000 accepted, 1001 rejected). Adding a comment to a CLOSED ticket shall be rejected; after a reopen, comments are allowed again. Adding a comment shall not change the ticket's status or SLA deadline. Editing, deleting, private notes and attachments are out of MVP scope. |
| Priority | Must |
| Depends on | SR-05, SR-06, SR-07, SR-11, SR-13 |
| Verification | Unit + API test |
| Source | Follow-up 3 (F8, 2026-12-04); Customer review 1 (answers 21, 23, follow-up round 1, item 2) |
| Cards | HD-33, HD-80 (web page); requirement added in HD-20 |
| Tests | [`TicketCommentTests`](../../src/test/java/com/ithelpdesk/TicketCommentTests.java): who may add and read comments, 403 for another requester and for an earlier technician, empty text and the limit of 1000 characters, CLOSED ticket and reopen, ticket unchanged. [`CommentTest`](../../src/test/java/com/ithelpdesk/domain/CommentTest.java) and [`CommentPermissionTest`](../../src/test/java/com/ithelpdesk/domain/CommentPermissionTest.java): the domain rules. [`CommentServiceTest`](../../src/test/java/com/ithelpdesk/service/CommentServiceTest.java): the time of a comment is read after the ticket lock |

### 5.16 SR-15 Change the category

| | |
| --- | --- |
| Statement | Only the IT manager shall change the category of an OPEN, ASSIGNED, IN_PROGRESS or REOPENED ticket, and the change shall require a reason stored in the ticket history (SR-09). The category of a RESOLVED or CLOSED ticket shall not be changed. If the new category is Hardware or Printer and the ticket has no location, the change shall be rejected and the ticket shall stay unchanged. If the assigned technician is not qualified for the new category, the system shall remove the assignment and set the ticket to OPEN (SR-05). A category change shall not restart the response deadline (SR-07). |
| Priority | Should |
| Depends on | SR-01, SR-05, SR-06, SR-09, SR-10 |
| Verification | Unit test |
| Source | Customer review 1 (answer 17, follow-up round 1, item 1) |
| Cards | HD-34 (Backlog, out of scope for this release); parts in HD-7, HD-8, HD-45 |
| Tests | [`StatusTransitionRuleTest`](../../src/test/java/com/ithelpdesk/domain/StatusTransitionRuleTest.java): ASSIGNED and IN_PROGRESS return to OPEN only with `CATEGORY_CHANGE`. [`StatusChangePermissionTest`](../../src/test/java/com/ithelpdesk/domain/StatusChangePermissionTest.java): only the IT manager. Missing: the category change itself with reason, location and qualification check, and its endpoint (HD-34) |

### 5.17 SR-16 Escalate overdue P1 and P2 tickets

| | |
| --- | --- |
| Statement | A P1 or P2 ticket shall be marked as escalated while the current time is strictly after its current response deadline (SR-07) and the ticket has not entered IN_PROGRESS in the current response cycle. The system shall set and remove the mark without manager approval and shall re-evaluate it after a priority override. Escalation shall not change the priority, status, assignee, the start time of the response cycle or the response deadline. The mark shall end when the ticket enters IN_PROGRESS or no longer meets these conditions, for example after an override to P3 or P4; the escalation record shall be kept. At most one escalation record shall be stored per response cycle. If the deadline passed while the ticket was P1 or P2 and had not entered IN_PROGRESS, the record shall be stored even if the system did not evaluate the ticket before it entered IN_PROGRESS or its priority was changed. A reopen starts a new cycle in which the rule applies again. The IT manager shall see escalated tickets in a separate dashboard list, P1 before P2, then the longest time past the deadline first; the assigned technician shall see the mark on their own ticket. P3 and P4 tickets stay in the overdue list of SR-12. |
| Priority | Should |
| Depends on | SR-03, SR-04, SR-07, SR-12 |
| Verification | Unit test with controlled clock (exactly at the deadline: not escalated; +1 s: escalated) + acceptance test (dashboard list) |
| Source | CR-01: role-player written answers, three rounds, 2026-12-19 ([round 1](../meetings/cr-01-answers-round-1-tr.txt), [round 2](../meetings/cr-01-answers-round-2-tr.txt), [round 3](../meetings/cr-01-answers-round-3-tr.txt)); instructor's change challenge |
| Cards | HD-67, HD-49 (technician view), HD-36 (dashboard list); requirement added in HD-58; acceptance criteria in [ready-stories.md](ready-stories.md) |
| Tests | [`EscalationTest`](../../src/test/java/com/ithelpdesk/domain/EscalationTest.java): P1 and P2 escalate strictly after the deadline until the first response; P3 and P4 do not. [`EscalationPersistenceTests`](../../src/test/java/com/ithelpdesk/EscalationPersistenceTests.java): one record per cycle, order, override. [`DashboardTests`](../../src/test/java/com/ithelpdesk/DashboardTests.java): the separate list, P1 before P2. [`TicketReadTests`](../../src/test/java/com/ithelpdesk/TicketReadTests.java): the assigned technician sees the mark. Missing: the new check after a priority override can only be reached in the service (HD-50) |

### 5.18 SR-17 Create a ticket for another user

| | |
| --- | --- |
| Statement | Every user shall be able to create a ticket for themselves and is then its requester. Only the IT manager shall create a ticket for another user; that user is stored as the requester. Requesters and technicians who try to create a ticket for another user shall be rejected and no ticket shall be created. The system shall store the requester and the creator separately and show both to the requester, the assigned technician and the IT manager. The rights of the requester, including closing and reopening (SR-06, SR-13), belong to the stored requester, not to the creator. The mandatory fields (SR-01) and the SLA rules (SR-07) are the same for every ticket. |
| Priority | Should |
| Depends on | SR-01, SR-02, SR-06, SR-09, SR-10, SR-11 |
| Verification | Unit + API test |
| Source | CR-02: role-player message of 2026-12-23 ([request](../meetings/cr-02-request-2026-12-23-tr.txt)); [customer review 2](../meetings/2026-12-24-customer-review-2.md) (F15 to F19, read-back), 2026-12-24 |
| Cards | HD-73, HD-74, HD-80 (web page); requirement added in HD-72; acceptance criteria in [ready-stories.md](ready-stories.md) |
| Tests | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java): the IT manager creates for another user; requester and creator are stored separately; 403 for a requester or a technician. [`TicketReadTests`](../../src/test/java/com/ithelpdesk/TicketReadTests.java): both are shown. [`TicketStatusEndpointTests`](../../src/test/java/com/ithelpdesk/TicketStatusEndpointTests.java): closing belongs to the requester, not to the creator |

### 5.19 Open questions

Questions Q1 to Q17 of the register are answered; their answers are part of the statements above. The two points that were open in version 0.2 are closed:

| # | Question | Affects | Status |
| --- | --- | --- | --- |
| OQ-1 | SR-08 closes a RESOLVED ticket after 120 hours with "no requester action". Which requester actions count (for example a comment, or only close and reopen) was not defined in the register. | SR-08, HD-51 | Closed: a comment does not count; the requester reopens (C-01, 2026-12-19). SR-08 updated. |
| OQ-2 | Escalation (the instructor's change challenge) was not in baseline v0.2 on purpose. | New requirement, CR-01 | Closed: escalation agreed as SR-16 through CR-01 (2026-12-19). |

## 6. Non-functional requirements and constraints

### 6.1 How to read this section

Statement, priority, dependencies, verification method and source of NFR-01 to NFR-04 and ODR-01 are copied from [requirements register v0.4](requirements-register.md) without change; if this section and the register differ, the register is correct and this section must be fixed. **Check** and **Limits** show the state of `main` at the code freeze of 2026-12-28 (`70ae3ec`).

| ID | Quality | Checked in this release? | Result |
| --- | --- | --- | --- |
| NFR-01 | Performance | Yes, timing test in CI | Met: 95th percentile 22.957 ms, limit 500 ms |
| NFR-02 | Usability | Yes, observed check | Met: 3 of 3 users, 63 s, 57 s and 48 s, limit 120 s |
| NFR-03 | Security | Yes, automated tests in CI | Met for the five ticket-changing endpoints of this release (6.4) |
| NFR-04 | Operation | Yes, smoke test in CI | Met for the start itself: health UP 18 s after the start, limit 60 s. The first start with downloads and build took 112 s (6.5) |

### 6.2 NFR-01 Response time of the ticket queue

| | |
| --- | --- |
| Statement | With 10,000 tickets in the database, `GET /tickets?status=OPEN` (page of 50) shall respond in ≤ 500 ms at the 95th percentile over 100 sequential requests on the team's Docker Compose test environment. |
| Priority | Should |
| Depends on | SR-11, SR-12 |
| Verification | Automated timing test |
| Source | Course |
| Cards | HD-52 |
| Check | Timing step in the [CI workflow](../../.github/workflows/ci.yml): 100 sequential requests to `GET /api/tickets?status=OPEN` as IT manager, against Docker Compose with 10,000 tickets. The 95th percentile was 22.957 ms on 2026-12-24 (data, method and CI run: [nfr-01-queue.md](../nfr-01-queue.md)) and 23.218 ms in [CI #396](https://github.com/hakan0363/helpdesk/actions/runs/51762268447) on 2026-12-25 |
| Limits | One client and the first page only; concurrent users and later pages are not measured. 9,985 of the 10,000 tickets are generated with the same priority and category (P3, Network). The environment is a CI runner. A value above 500 ms gives a warning and does not fail the build |

The register writes the path as `/tickets`; in the API it is `/api/tickets`.

### 6.3 NFR-02 Ticket creation by first-time users

| | |
| --- | --- |
| Statement | 3 first-time users from outside the team shall each create a valid ticket in ≤ 120 seconds (inclusive) without help (3/3 success). |
| Priority | Should |
| Depends on | SR-01, SR-02 |
| Verification | Observed usability check |
| Source | Course; Customer review 1 (answer 19) |
| Cards | HD-53 |
| Check | On 2026-12-25 three first-time users from outside the team each created a valid ticket on the web page (HD-71) without help, in 63, 57 and 48 seconds. Task, conditions and results: [nfr-02-usability.md](../nfr-02-usability.md). The check was left out on 2026-12-21 ([replenishment](../meetings/2026-12-21-replenishment.md), decision D4) and taken back into the scope on 2026-12-25 |
| Limits | The times and conditions are based on the observer's record; there is no recording. Three users and one task, so the result says nothing about other pages or roles. The observer had already selected the requester identity. Three other attempts on the same day are not counted; the reason is in the record |

### 6.4 NFR-03 Rejection of actions that are not permitted

| | |
| --- | --- |
| Statement | 100% of ticket-changing API endpoints shall return HTTP 403 for roles not permitted by SR-06, SR-10, SR-13, SR-14, SR-15 and SR-17, and shall create or change nothing. |
| Priority | Must |
| Depends on | SR-06, SR-10, SR-13, SR-14, SR-15, SR-17 |
| Verification | Automated authorization test suite |
| Source | Domain; Customer review 1 (answer 22); CR-02 |
| Cards | HD-8 (rule), HD-33, HD-57, HD-62, HD-64, HD-73, HD-74 |
| Check | API tests in every CI run send requests with roles and users that are not permitted. They expect 403 and check that the stored ticket is unchanged or, for a new ticket or comment, that nothing is stored. The table below shows the state of each endpoint |
| Limits | SR-15 has no endpoint in this release, so its 403 cannot be tested. For closing and reopening, the user ID decides and not the role (HD-74): a user who is not the requester gets 403 with every role. The identity behind the check is simulated (6.7) |

| Ticket-changing endpoint | Rule | 403 test on `main` |
| --- | --- | --- |
| `POST /api/tickets/{id}/status` (start, resolve, close) | SR-06 | Yes: [`TicketStatusEndpointTests`](../../src/test/java/com/ithelpdesk/TicketStatusEndpointTests.java) |
| `POST /api/tickets/{id}/assignment` | SR-06, SR-10 | Yes: [`TicketAssignmentTests`](../../src/test/java/com/ithelpdesk/TicketAssignmentTests.java) |
| `POST /api/tickets` (for another user) | SR-17 | Yes: [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java). Every role may create a ticket for itself |
| `POST /api/tickets/{id}/reopen` | SR-06, SR-13 | Yes: [`TicketReopenEndpointTests`](../../src/test/java/com/ithelpdesk/TicketReopenEndpointTests.java) |
| `POST /api/tickets/{id}/comments` | SR-14 | Yes: [`TicketCommentTests`](../../src/test/java/com/ithelpdesk/TicketCommentTests.java) |
| Change the category | SR-15 | No endpoint in this release: HD-34 is out of scope |

### 6.5 NFR-04 Startup time

| | |
| --- | --- |
| Statement | After `docker compose up` on a clean machine, the health endpoint shall report UP within 60 s. |
| Priority | Must |
| Depends on | Deployment environment |
| Verification | CI smoke test |
| Source | Course |
| Cards | HD-40, HD-54, HD-85 (setup trial) |
| Check | The [CI workflow](../../.github/workflows/ci.yml) starts the system on a fresh runner with `docker compose up` and fails if it is not healthy within 60 s; then it calls the health endpoint. The pull of the PostgreSQL image is timed in a separate step. In [CI #396](https://github.com/hakan0363/helpdesk/actions/runs/51762268447) (2026-12-25) the image pull took 3 s and the startup 18 s, together 21 s. In the [setup trial](../setup-trial.md) on a clean Windows computer (HD-85, 2026-12-26) the first start with the downloads and the build took 112 s, and a start with the built image and an empty database 18.2 s |
| Limits | The requirement does not define whether downloads and the build count. The team reads the 60 s as the time of the start itself, without downloads and build (agreed by all five members in the team chat on 2026-12-26). With this reading the limit is met, in CI and in the setup trial. The first start on a clean computer, with the downloads and the build, took 112 s. In CI the application image is built before the measurement |

### 6.6 ODR-01 CI and review before merge

| | |
| --- | --- |
| Statement | Every change to `main` shall pass CI and be reviewed by another team member before merge. |
| Type | Organizational development requirement; not visible to the user |
| Verification | Branch protection and PR history |
| Check | `main` is protected: a pull request can be merged only when the jobs `build-and-test` and `docker-image` pass and a team member has approved it. The review chain is in the [Kanban policies](../kanban-policies.md) |

### 6.7 Constraints

| Constraint | Meaning for the system | Source |
| --- | --- | --- |
| Java 21 and Spring Boot 3.5.x | Language and framework of the application | [Technology stack](../architecture/technology-stack.md) (HD-17) |
| PostgreSQL | The application stores its data in PostgreSQL; the schema is changed through Flyway migrations | [Technology stack](../architecture/technology-stack.md) (HD-17) |
| Docker Compose | The application and the database start together with one command (NFR-04) | [Technology stack](../architecture/technology-stack.md) (HD-17) |
| Synthetic data only | No real university accounts or data are used | [Client and stakeholders](client-and-stakeholders.md) |
| Simulated identity (AD-1) | There is no login. The client sends the user ID and the role in the headers `X-Actor-Id` and `X-Actor-Role` | [Architecture decisions](../architecture/architecture-decisions.md) (HD-56) |

**Known limitation: no authentication.** The system checks what a role may do, but not who sends the request: any client can send any user ID and role. The 403 checks of NFR-03 therefore show that the rules work, not that the system is protected against a false identity. The system must not be used with real data in this form. A real login would replace the source of the identity in the controller; the domain rules would stay the same (AD-1).

## 7. System models

The models are kept in `docs/uml/` as PlantUML sources with rendered images. Each document explains its diagram and names the requirements.

| Model | What it shows | Requirements |
| --- | --- | --- |
| [Use case diagram](../uml/use-case-diagram.md) | Who uses the system (requester, technician, IT manager, SYSTEM) and for what, also creating a ticket for another user | UR-01 to UR-06, SR-01 to SR-17 |
| [Class diagram](../uml/class-diagram.md) | The domain classes, their attributes and relations, and the rule classes; requester and creator of a ticket are separate | SR-01 to SR-03, SR-05 to SR-07, SR-09, SR-10, SR-13, SR-14, SR-16, SR-17 |
| [State diagram](../uml/state-diagram.md) | The statuses of a ticket and the 11 allowed transitions with their actors | SR-05, SR-06, SR-08, SR-13, SR-15 |
| [Sequence diagram 1](../uml/sequence-diagrams.md#1-create-assign-and-read-a-ticket) | Creating a ticket for oneself or for another user, assigning it and reading it with its history | SR-01 to SR-03, SR-05, SR-09, SR-10, SR-17 |
| [Sequence diagram 2](../uml/sequence-diagrams.md#2-reject-a-change) | Two rejected changes: an invalid transition and a technician at the limit; the ticket stays unchanged | SR-05, SR-10 |

The diagrams also show functions that are not in this release; they are listed in 8.3.

The behaviour is also described in words: three [usage scenarios](scenarios.md) and two form-based specifications, [Create ticket](specs/create-ticket.md) and [Escalate ticket](specs/escalate-ticket.md).

## 8. System evolution

### 8.1 Assumptions

| Assumption | If it changes |
| --- | --- |
| Requesters and IT managers are known only by an ID and a role in the request; only technicians are stored, with their categories. There is no login (AD-1). | A real login replaces the source of the identity in the controller; the domain rules stay the same (6.7). |
| The system does not check whether a requester exists, for example when the IT manager creates a ticket for another user (SR-17). An assignment to an unknown technician is rejected (HTTP 404). | Stored users or a directory are needed for this check. |
| Response times are calendar hours, without working hours or holidays (Q10). The P1 target of 1 hour is kept for the simulation and does not mean staffing around the clock (customer review 1). | SR-07 needs a working-time calendar. |
| Only synthetic data is stored. | Real data needs a login and data protection rules first. |
| Overdue and escalated tickets are determined when they are read or changed; there is no background job. | Automatic closing (SR-08) and notifications need a scheduled job. |

### 8.2 Expected changes

These changes are likely, because the scope names them as deferred or the client may adjust them. None of them is agreed or planned.

- **Login and directory (LDAP/SSO):** replaces the simulated identity.
- **E-mail notifications:** for example for an assignment or an escalation. Today the users have to open the system.
- **Asset inventory and automatic diagnosis:** deferred in 1.2.
- **Other limits:** the limit of active tickets (SR-10) is a configuration value. The response targets (SR-07), the reopen limits (SR-13) and the priority table (SR-03) are in the code and change with a code change and its tests.

### 8.3 Requirements that are not complete in v1.0

The team reduced the scope on 2026-12-21 for the code freeze on 2026-12-29 ([replenishment](../meetings/2026-12-21-replenishment.md), decision D4). The requirements stay in the register.

| Requirement | Priority | What is missing | What exists | Card |
| --- | --- | --- | --- | --- |
| SR-04 Override the priority | Should | An endpoint, so nobody can use it | The rule in the service: IT manager only, reason stored, deadline and escalation evaluated again | HD-50 |
| SR-08 Automatic close after 120 hours | Could | The whole function | The transition RESOLVED → CLOSED | HD-51 |
| SR-15 Change the category | Should | The change with its checks and its endpoint | The rule for the return to OPEN | HD-34 |

UR-03, SR-05, SR-06, SR-07, SR-09 and SR-16 are "Partly covered" in the [traceability matrix](traceability-matrix.md): their main function works, but a part of each is missing because of HD-34, HD-50 or both. At the [customer acceptance](../meetings/2026-12-30-customer-acceptance.md) the role-player named SR-04 as the first point for the next version.

Other known limits: there is no authentication (6.7), and the web page shows only the SLA breaches of the dashboard (SR-12); the other numbers and lists are available through the API only.

## 9. Appendices

### 9.1 History of this document

| Version | Date | Card | Change |
| --- | --- | --- | --- |
| 0.1 | 2026-12-08 | HD-26 | Introduction, scope, glossary and user requirements |
| 0.2 | 2026-12-16 to 2026-12-17 | HD-27 | Functional requirements SR-01 to SR-15 |
| 0.3 | 2026-12-21 to 2026-12-23 | HD-58, HD-48 | SR-16 and the clarification of SR-08 (CR-01); cards and tests in section 5 |
| 0.4 | 2026-12-24 to 2026-12-26 | HD-72, HD-28 | SR-17 and the changed texts (CR-02); non-functional requirements and constraints |
| 0.5 | 2026-12-26 | HD-82 | Architecture, system models, system evolution and appendices |
| 0.6 | 2026-12-26 | HD-81 | Cards and tests in section 5 for v1.0 |
| 0.7 | 2026-12-29 | HD-91 | NFR-04 with the results of the setup trial; check after the code freeze |
| 0.8 | 2026-12-30 | HD-83 | Customer acceptance in 8.3 and 9.2 |

Changes of the requirements themselves are in the [change log](change-log.md).

### 9.2 Elicitation and validation records

The answers of the role-player are stored in Turkish, as received.

| Record | Content |
| --- | --- |
| [Document analysis](elicitation/document-analysis.md) | Public help desk documents used as the first source |
| [Role-player brief](elicitation/role-player-brief.md) | What the role-player was told about the client |
| [Interview 01 notes](elicitation/interview-01-notes.md) | Findings F1 to F8; answers: [interview](elicitation/interview-01-answers-tr.txt), [follow-up](elicitation/interview-01-followup-tr.txt), [follow-up 2](elicitation/followup-02-tr.txt), [follow-up 3](elicitation/followup-03-tr.txt) |
| [Customer review 1](../meetings/2026-12-07-customer-review-1.md) | Validation of the requirements, 2026-12-07 |
| CR-01 answers | Escalation: [round 1](../meetings/cr-01-answers-round-1-tr.txt), [round 2](../meetings/cr-01-answers-round-2-tr.txt), [round 3](../meetings/cr-01-answers-round-3-tr.txt) |
| [Customer review 2](../meetings/2026-12-24-customer-review-2.md) | Working functions and CR-02, 2026-12-24 |
| [Customer acceptance](../meetings/2026-12-30-customer-acceptance.md) | Check before the code freeze, 2026-12-26, and acceptance of v1.0, 2026-12-30 |

## 10. Index and traceability

[Traceability matrix](traceability-matrix.md) (v3.1, HD-91). Section 5 lists the current cards and tests of each SR.
