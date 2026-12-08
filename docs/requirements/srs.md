# Software Requirements Specification – IT Help Desk

| | |
| --- | --- |
| Card | HD-26 (part 1); HD-27 and HD-28 follow |
| Owner | Mehmet Balcı (Service Request Manager) |
| Version | 0.1 |
| Status | Draft |
| Basis | Requirements baseline v0.2 (`requirements-register.md`, approved in HD-32, CR-00) |
| Date | 2026-12-08 |

The structure follows the requirements document structure of Sommerville, *Software Engineering*, chapter 4. Requirement IDs and values come from `requirements-register.md`; if this document and the register differ, the register is correct and this document must be fixed.

## 1. Introduction

### 1.1 Purpose

This document specifies the requirements of the IT Help Desk system for the IT Support Unit of a university engineering faculty (simulated client). It is based on requirements baseline v0.2. Readers: the IT Manager (role-player), the project team and the course instructor.

### 1.2 Scope

**MVP capabilities**

1. Create a ticket
2. Classification and priority
3. Assignment
4. Status changes with history
5. Basic service dashboard
6. Comments on a ticket (SR-14)

Category change (SR-15) is a Should requirement.

| | |
| --- | --- |
| **Deferred** | E-mail notifications, automatic diagnosis, integration with external systems (LDAP/SSO, asset inventory) |
| **Out of scope** | Mobile app, real university accounts or data |
| **Not in baseline v0.2** | Escalation. It will enter as CR-01 after a new customer review. Until then the system has no escalation rule. |

### 1.3 System context

Requesters, technicians and the IT Manager use the system through a web UI and a REST API. Data is stored in PostgreSQL. E-mail and identity are simulated, and only synthetic seed data is used. A SYSTEM actor performs time-based actions (overdue marking, auto-close). The system runs with Docker Compose (see `../architecture/technology-stack.md`).

### 1.4 Stakeholders and user classes

The full stakeholder table (goals, conflicts, decision authority, contact) is in `client-and-stakeholders.md` v0.2 and is not copied here, so that the two documents cannot drift apart. Summary:

| Stakeholder | Uses the system? | User class |
| --- | --- | --- |
| Requester (student, academic or administrative staff) | Yes | Requester |
| Technician | Yes | Technician |
| IT Manager | Yes | IT Manager |
| Department Head | No | – |
| – (time-based behaviour) | – | SYSTEM |

### 1.5 References

- `client-and-stakeholders.md` (v0.2)
- `requirements-register.md` (v0.2), `ready-stories.md`, `change-log.md`
- `../uml/use-case-diagram.md`, `../uml/class-diagram.md`
- `../architecture/technology-stack.md`
- `../meetings/2026-12-07-customer-review-1.md`

## 2. Glossary

| Term | Meaning | Source |
| --- | --- | --- |
| Ticket | A recorded service request with a unique ID | SR-02 |
| Requester | The user who created the ticket | SR-02, SR-06 |
| Technician | A user who works on tickets assigned to them; qualified for one or more categories | SR-06, SR-10 |
| IT Manager | The user who assigns and reassigns tickets, overrides priority, changes the category and sees all tickets | SR-04, SR-10, SR-11, SR-15 |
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

Copied from `requirements-register.md` v0.2. All are Approved, v0.2.

| ID | Statement | Rationale | Priority | Verification |
| --- | --- | --- | --- | --- |
| UR-01 | A requester shall be able to submit a service request and receive a ticket number. | Requests are lost today because there is no single record | Must | Acceptance test HD-5 |
| UR-02 | A requester shall be able to see the status and history of their own tickets. | Requesters call IT to ask "what happened to my request?" | Must | Acceptance test |
| UR-03 | The IT manager shall be able to set the priority of a ticket and assign it to a technician. | One person owns each request | Must | Acceptance test HD-6 |
| UR-04 | A technician shall be able to work on assigned tickets and mark them resolved. | Technician's main daily task | Must | Acceptance test HD-7 |
| UR-05 | A requester shall be able to confirm a resolution or reopen the ticket if the problem persists. | The person who had the problem decides whether it is fixed | Must | Acceptance test HD-10 |
| UR-06 | The IT manager shall be able to see open, overdue and per-technician ticket counts and the oldest waiting tickets. | Nobody can currently tell how long requests wait | Should | Demo + acceptance test |

## 4. System architecture

To be completed. Current references:

- Technology stack and reasons: `../architecture/technology-stack.md` (HD-17)
- Use case diagram: `../uml/use-case-diagram.md` (HD-18)
- Domain class diagram: `../uml/class-diagram.md` (HD-19)

## 5. Functional system requirements

To be written in HD-27 (SR-01 to SR-15).

## 6. Non-functional requirements and constraints

To be written in HD-28 (NFR-01 to NFR-04, ODR-01).

## 7. System models

To be completed. Current models:

- Use case diagram: `../uml/use-case-diagram.md`
- Domain class diagram: `../uml/class-diagram.md`
- State diagram: not yet in the repository (HD-38)
- Sequence diagrams: not yet in the repository (HD-39)

## 8. System evolution

To be completed.

## 9. Appendices

To be completed.

## 10. Index and traceability

The traceability matrix will be in `traceability-matrix.md` (HD-42).
