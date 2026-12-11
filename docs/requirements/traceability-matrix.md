# Traceability Matrix v1

| | |
| --- | --- |
| Card | HD-42 |
| Owner | Mehmet Balcı (Service Request Manager); test and CI columns: İbrahim As (Test & Quality Lead) |
| Version | 1 (draft) |
| Basis | Requirements baseline v0.2 (`requirements-register.md`), Jira board on 2026-12-08; rows for HD-7, HD-44 and HD-45 updated on 2026-12-10 |
| Next update | Week 4 (traceability v2), after the requirement changes |

## How to read this matrix

- One row per requirement of register v0.2: 6 UR, 15 SR, 4 NFR (25 rows). ODR-01 is not part of this matrix.
- **Source:** the Source column of the register, with the Interview 01 answer or finding (F#) and the customer review 1 answer where the value comes from.
- **Jira card(s):** cards that name the requirement in their "Requirements" line. Implementation cards come first; documentation cards follow after "docs:". A card that is not Done shows its status. HD-25 and HD-32 validated every requirement and are not repeated in each row.
- **Design:** use case (UC#, `../uml/use-case-diagram.md`), class (`../uml/class-diagram.md`), state diagram (HD-38) and sequence diagrams (HD-39). Diagrams that are not in `main` yet say "not yet".
- **Test / CI evidence:** filled by İbrahim from merged PRs only.
- **Status:** Covered / Partly covered / Not covered yet. Filled after the test and CI columns. Nothing is marked Covered without a merged PR or a test that exists in `main`.
- A cell without evidence says "not yet".

## User requirements

| ID | Source | Jira card(s) | Design | Test | CI evidence | Status |
| --- | --- | --- | --- | --- | --- | --- |
| UR-01 | Doc analysis (UIUC); Interview 01: kept | HD-5 · docs: HD-26, HD-30 (Backlog) | UC01 Submit service request; class `Ticket` | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java) · submits a request and receives a ticket ID | [PR #9](https://github.com/hakan0363/helpdesk/pull/9) · [CI #15](https://github.com/hakan0363/helpdesk/actions/runs/47435657712) | Covered |
| UR-02 | Doc analysis (UIUC); Interview 01: kept | **no implementation card** · docs: HD-26, HD-30 (Backlog) | UC13 View tickets and history; class `Ticket`, `StatusHistory` | not yet | not yet | Not covered yet |
| UR-03 | Doc analysis (Duke); Interview 01: kept | HD-6 · docs: HD-26, HD-30 (Backlog) | UC03 Override priority, UC04 Assign ticket; class `AssignmentPolicy`, `User` | [`AssignmentPolicyTest`](../../src/test/java/com/ithelpdesk/domain/AssignmentPolicyTest.java) · technician eligibility and capacity only. Manager priority override and the assignment flow are untested | [PR #20](https://github.com/hakan0363/helpdesk/pull/20) · [CI #113](https://github.com/hakan0363/helpdesk/actions/runs/48007045432) | Partly covered |
| UR-04 | Doc analysis (Duke); Interview 01: kept | HD-7 (Done; named in the register's Verification column, not in the card's Requirements line), HD-8 (Backlog) · docs: HD-26, HD-30 (Backlog) | UC07 Start work, UC08 Resolve ticket; class `TicketStateMachine` | [`StatusTransitionRuleTest`](../../src/test/java/com/ithelpdesk/domain/StatusTransitionRuleTest.java) · ASSIGNED → IN_PROGRESS → RESOLVED allowed. Who may do it (technician only) is HD-8 and is not tested | [PR #27](https://github.com/hakan0363/helpdesk/pull/27) · [CI #168](https://github.com/hakan0363/helpdesk/actions/runs/48565984563) | Partly covered |
| UR-05 | Domain; Interview 01: kept | HD-10 (Backlog) · docs: HD-26, HD-30 (Backlog) | UC09 Close resolved ticket, UC10 Reopen ticket; class `Ticket` | not yet | not yet | Not covered yet |
| UR-06 | Doc analysis (UIUC reporting); Interview 01: changed (oldest waiting tickets) | HD-36 (Backlog) · docs: HD-26 | UC14 View service dashboard; class: not in the diagram (dashboard read models are in the service layer) | not yet | not yet | Not covered yet |

## System requirements

| ID | Source | Jira card(s) | Design | Test | CI evidence | Status |
| --- | --- | --- | --- | --- | --- | --- |
| SR-01 | UIUC required fields; Interview 01 answer 3, F2 | HD-5 · docs: HD-27, HD-29 (Backlog) | UC01; class `Ticket`, `TicketCategory`; sequence: not yet (HD-39) | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java) · required fields, optional phone, Hardware/Printer location, and field-level errors with no insert. [`TicketTest`](../../src/test/java/com/ithelpdesk/domain/TicketTest.java) · blank description | [PR #9](https://github.com/hakan0363/helpdesk/pull/9) · [CI #15](https://github.com/hakan0363/helpdesk/actions/runs/47435657712) | Covered |
| SR-02 | UIUC | HD-5 · docs: HD-27, HD-29 (Backlog) | UC01; class `Ticket`, `TicketStatus` | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java) · distinct ticket IDs, OPEN status, stored requester and creation timestamp | [PR #9](https://github.com/hakan0363/helpdesk/pull/9) · [CI #15](https://github.com/hakan0363/helpdesk/actions/runs/47435657712) | Covered |
| SR-03 | Duke, Alaska; Interview 01 F6 (all 9 cells) | HD-5 · docs: HD-27, HD-29 (Backlog) | UC02 Derive priority; class `TicketPriority`, `TicketImpact`, `TicketUrgency`; sequence: not yet (HD-39) | [`TicketCreationTests`](../../src/test/java/com/ithelpdesk/TicketCreationTests.java) · `derivesPriorityFromTheDecisionTable` (all 9 combinations) | [PR #9](https://github.com/hakan0363/helpdesk/pull/9) · [CI #15](https://github.com/hakan0363/helpdesk/actions/runs/47435657712) | Covered |
| SR-04 | Duke; Interview 01 answer 7 | **no card of its own** · docs: HD-27 (Backlog) | UC03 Override priority; class `StatusHistory` (reason) | not yet | not yet | Not covered yet |
| SR-05 | Domain; Interview 01 F1; Customer review 1 follow-up round 1, item 1 | HD-7 (Done), HD-34 (Backlog) · docs: HD-27, HD-30 (Backlog) | UC05 Reassign, UC07, UC12 Validate transition; class `TicketStateMachine`, `TicketStatus`; decision table `../architecture/status-transition-decision-table.md`; state: not yet (HD-38); sequence: not yet (HD-39) | [`StatusTransitionRuleTest`](../../src/test/java/com/ithelpdesk/domain/StatusTransitionRuleTest.java) · all 36 status pairs, the two OPEN returns only on a category change. [`TicketStatusChangeTest`](../../src/test/java/com/ithelpdesk/domain/TicketStatusChangeTest.java) · a rejected change throws and the status stays unchanged | [PR #27](https://github.com/hakan0363/helpdesk/pull/27) · [CI #168](https://github.com/hakan0363/helpdesk/actions/runs/48565984563) | Covered |
| SR-06 | Domain; Interview 01 answers 8, 11, F1; Customer review 1 follow-up round 1, item 1 | HD-8 (Backlog) · docs: HD-27, HD-30 (Backlog) | UC07–UC10 (role shown by the connected actor); class `User`, `Role`; state: not yet (HD-38) | not yet | not yet | Not covered yet |
| SR-07 | Alaska; Interview 01 answer 14, F4; Customer review 1 answers 3, 13, 24, follow-up round 1, item 3 | HD-9, HD-35, HD-37 (Backlog), HD-41 (Backlog; wires HD-9, no Requirements line) · docs: HD-27, HD-30 (Backlog) | UC15 Mark overdue tickets; class `Ticket`, `TicketPriority`; SLA breach record: not in the class diagram | [`ResponseDeadlineTest`](../../src/test/java/com/ithelpdesk/domain/ResponseDeadlineTest.java) · priority targets, overdue boundary, priority changes and reopen reset. [`SlaBreachTest`](../../src/test/java/com/ithelpdesk/domain/SlaBreachTest.java) and [`SlaBreachPersistenceTests`](../../src/test/java/com/ithelpdesk/SlaBreachPersistenceTests.java) · late response, deduplication and reopen history. Ticket/API wiring is tracked in HD-41 | [PR #17](https://github.com/hakan0363/helpdesk/pull/17) · [CI #78](https://github.com/hakan0363/helpdesk/actions/runs/47527404654) · [PR #22](https://github.com/hakan0363/helpdesk/pull/22) · [CI #130](https://github.com/hakan0363/helpdesk/actions/runs/48050969069) | Partly covered |
| SR-08 | Duke; Interview 01 answer 13, F3; Customer review 1 answer 20 | **no card of its own** (HD-8 only names the SYSTEM actor) · docs: HD-27, HD-30 (Backlog) | UC11 Auto-close after 120 h; state: not yet (HD-38) | not yet | not yet | Not covered yet |
| SR-09 | UIUC; Customer review 1 answer 17 | HD-45 (Backlog; history split out of HD-7 on 2026-12-10), HD-34 (Backlog) · docs: HD-27, HD-30 (Backlog) | UC12; class `StatusHistory`, `ChangeType` (no CATEGORY value yet) | not yet | not yet | Not covered yet |
| SR-10 | Duke, Domain; Interview 01 answers 8–10, F1, F7 | HD-6, HD-8 (Backlog) · docs: HD-27, HD-30 (Backlog) | UC04, UC05, UC06 Check eligibility; class `AssignmentPolicy`, `User`; sequence: not yet (HD-39) | [`AssignmentPolicyTest`](../../src/test/java/com/ithelpdesk/domain/AssignmentPolicyTest.java) · category qualifications and the 3/4 active-ticket boundary. Role checks, active-status counting and same-technician reassignment are untested | [PR #20](https://github.com/hakan0363/helpdesk/pull/20) · [CI #113](https://github.com/hakan0363/helpdesk/actions/runs/48007045432) | Partly covered |
| SR-11 | Domain; Interview 01 answer 17, F5 | **no card of its own** · docs: HD-27, HD-30 (Backlog) | UC13 View tickets and history; class `User` | not yet | not yet | Not covered yet |
| SR-12 | UIUC reporting; Customer review 1 answer 24, follow-up round 1, item 3, follow-up rounds 2 and 3 | HD-36, HD-37 (Backlog) · docs: HD-27, HD-30 (Backlog) | UC14; class: not in the diagram (dashboard read models) | not yet | not yet | Not covered yet |
| SR-13 | Domain; Interview 01 answer 12, F3; Customer review 1 answer 5 | HD-10 (Backlog) · docs: HD-27, HD-30 (Backlog) | UC10 Reopen ticket; class `Ticket` | not yet | not yet | Not covered yet |
| SR-14 | Follow-up 3 (F8); Customer review 1 answers 21, 23, follow-up round 1, item 2 | HD-33 (Backlog); requirement added in HD-20 · docs: HD-27, HD-30 (Backlog) | UC16 Add comment; class `Comment` | not yet | not yet | Not covered yet |
| SR-15 | Customer review 1 answer 17, follow-up round 1, item 1 | HD-7 (Done), HD-8, HD-34, HD-45 (Backlog) · docs: HD-27 (Backlog) | not yet in the use case or class diagram; state: not yet (HD-38) | [`StatusTransitionRuleTest`](../../src/test/java/com/ithelpdesk/domain/StatusTransitionRuleTest.java) · ASSIGNED/IN_PROGRESS → OPEN allowed only with `CATEGORY_CHANGE`. Manager-only change, reason, location check and qualification check are HD-34 and are not tested | [PR #27](https://github.com/hakan0363/helpdesk/pull/27) · [CI #168](https://github.com/hakan0363/helpdesk/actions/runs/48565984563) | Partly covered |

## Non-functional requirements

| ID | Source | Jira card(s) | Design | Test | CI evidence | Status |
| --- | --- | --- | --- | --- | --- | --- |
| NFR-01 | Course; threshold decided in the written team meeting on 2026-12-07 | **no card of its own** (HD-17 names it as a reason for the stack) · docs: HD-28 (Backlog) | `../architecture/technology-stack.md` (PostgreSQL, Docker Compose test environment) | not yet | not yet | Not covered yet |
| NFR-02 | Course; Customer review 1 answer 19 | **no card of its own** · docs: HD-28 (Backlog) | not yet | not yet | not yet | Not covered yet |
| NFR-03 | Domain; Customer review 1 answer 22 | HD-8 (Backlog), HD-33 (Backlog); named in HD-20 · docs: HD-28 (Backlog) | Use case design choice 1 (role checks through connected actors); not yet in the sequence diagrams (HD-39) | not yet | not yet | Not covered yet |
| NFR-04 | Course | HD-40; HD-17 (decision); HD-44 (Review; seed test fix merged in [PR #26](https://github.com/hakan0363/helpdesk/pull/26), defect record DEF-01 in [PR #28](https://github.com/hakan0363/helpdesk/pull/28)) · docs: HD-28 (Backlog) | `../architecture/technology-stack.md` (Docker Compose) | [`HealthEndpointTests`](../../src/test/java/com/ithelpdesk/HealthEndpointTests.java) · health endpoint reports UP. [Docker Compose smoke test](../../.github/workflows/ci.yml) · 60 s startup bound on a fresh CI runner | [PR #21](https://github.com/hakan0363/helpdesk/pull/21) · [CI #120](https://github.com/hakan0363/helpdesk/actions/runs/48044838928) | Covered |

## Gap list (for replenishment)

Requirements with no implementation card:

- **UR-02** (requester sees status and history of own tickets)
- **SR-04** (priority override with reason in the history)
- **SR-08** (120 h auto-close; HD-8 only names the SYSTEM actor)
- **SR-11** (scoped read access)
- **NFR-01** (performance timing test)
- **NFR-02** (usability check; planned for week 4 with İbrahim, no card yet)

Other gaps:

- **SR-09** (history) has no code or table in `main`; HD-45 was created on 2026-12-10 for it, and HD-34 waits for it.
- **SR-15** and the SLA breach record (SR-07) are not in the use case or class diagram yet; `ChangeType` has no CATEGORY value although SR-09 stores category changes.
- State diagram (HD-38) and sequence diagrams (HD-39) are not in `main` yet.

Status summary: Covered 6 (UR-01, SR-01, SR-02, SR-03, SR-05, NFR-04), Partly covered 5 (UR-03, UR-04, SR-07, SR-10, SR-15), Not covered yet 14.

Requirements with no test in `main`:

- UR-02, UR-05, UR-06
- SR-04, SR-06, SR-08, SR-09, SR-11, SR-12, SR-13, SR-14
- NFR-01, NFR-02, NFR-03

Partly covered, missing parts:

- **UR-03:** the IT Manager's priority override and the assignment flow are not tested.
- **SR-07:** the domain rule and breach records are tested; the Ticket/API wiring is open in HD-41.
- **SR-10:** role checks, active-status counting and same-technician reassignment are not tested; same-technician reassignment has no card yet; the history entry of a reassignment is SR-09 (HD-45).
- **UR-04:** only the status rule is tested; the technician-only check is HD-8.
- **SR-15:** only the status rule is tested; the category change itself (manager only, reason, location, qualification) is HD-34 and its history entry is HD-45.
