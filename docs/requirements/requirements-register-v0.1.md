# Requirements Register

> **Superseded by `requirements-register.md` (baseline v0.2, HD-32).** Kept only as the v0.1 baseline record. Story keys in this file (HD-1 to HD-6) were placeholders, not the real Jira cards. Mapping: HD-1 → HD-5, HD-2 → HD-6, HD-3 → HD-7, HD-4 → HD-8, HD-5 → HD-9, HD-6 → HD-10.

Owner: Mehmet Balcı · Baseline: v0.1 (candidates) · Next: v0.2 after Interview 01

All items below are **Candidate, v0.1** until the interview. Values marked **(A)** are our assumptions. After the interview, fill the *Interview 01* column with **Kept**, **Changed** (write the new value) or **Dropped** (write why), then raise the version to 0.2 and record each change in `change-log.md`.

Classification: **UR/SR** = user/system level; **F/NF** = functional/non-functional. Priority uses MoSCoW.

## User requirements

| ID | Statement | Class | Source | Rationale | Pri | Depends on | Verification | Interview 01 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| UR-01 | A requester shall be able to submit a service request and receive a ticket number. | UR, F | Doc analysis (UIUC) | Requests are lost today because there is no single record | Must | – | Acceptance test HD-1 | |
| UR-02 | A requester shall be able to see the status and history of their own tickets. | UR, F | Doc analysis (UIUC) | Requesters call IT to ask "what happened to my request?" | Must | UR-01 | Acceptance test | |
| UR-03 | The IT manager shall be able to set the priority of a ticket and assign it to a technician. | UR, F | Doc analysis (Duke) | One person owns each request | Must | UR-01 | Acceptance test HD-2 | |
| UR-04 | A technician shall be able to work on assigned tickets and mark them resolved. | UR, F | Doc analysis (Duke) | Technician's main daily task | Must | UR-03 | Acceptance test HD-3 | |
| UR-05 | A requester shall be able to confirm a resolution or reopen the ticket if the problem persists. | UR, F | Domain | The person who had the problem decides whether it is fixed | Must | UR-04 | Acceptance test HD-6 | |
| UR-06 | The IT manager shall be able to see open, overdue and per-technician ticket counts at a glance. | UR, F | Doc analysis (UIUC reporting) | Nobody can currently tell how long requests wait | Should | UR-03 | Demo + acceptance test | |

## System requirements

| ID | Statement | Class | Source | Rationale | Pri | Depends on | Verification | Owner (TDD) | Interview 01 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| SR-01 | The system shall create a ticket only when title, description, category, impact and urgency are provided; otherwise it shall reject the request with a field-level error and create no record. | SR, F | UIUC required fields | Technicians cannot start without this information | Must | UR-01 | Unit + API test | – | |
| SR-02 | On creation the system shall assign a unique ticket ID, set status OPEN and record the requester and creation time. | SR, F | UIUC | Creation time is the start of the response deadline (SR-07) | Must | SR-01 | Unit test | – | |
| SR-03 | The system shall derive priority P1–P4 from impact and urgency using the priority decision table below. | SR, F | Duke, Alaska | Removes "everything is urgent" from requesters | Must | SR-01 | Decision-table test (all 9 cells) | – | |
| SR-04 | Only the IT manager shall override a derived priority, and the override shall require a non-empty reason stored in the ticket history. | SR, F | Duke | Keeps overrides visible and justified | Should | SR-03, SR-09 | Unit test | – | |
| SR-05 | The system shall allow only these transitions: OPEN→ASSIGNED, ASSIGNED→IN_PROGRESS, IN_PROGRESS→RESOLVED, RESOLVED→CLOSED, RESOLVED→REOPENED, CLOSED→REOPENED, REOPENED→ASSIGNED. Any other transition shall be rejected and the status shall stay unchanged. | SR, F | Domain | No ticket skips handling | Must | SR-02 | Unit test per transition | İsmail | |
| SR-06 | Only the assigned technician shall move a ticket to IN_PROGRESS or RESOLVED; only the requester shall move a RESOLVED ticket to CLOSED or REOPENED; only the IT manager shall move a REOPENED ticket to ASSIGNED. An unauthorized attempt shall be rejected with no state change. | SR, F | Domain | A ticket must not be closed without the requester's agreement | Must | SR-05, SR-10 | Unit test + NFR-03 | Mehmet | |
| SR-07 | The system shall set a response deadline from creation time by priority: P1 1 h, P2 4 h, P3 24 h, P4 72 h (A). A ticket not moved to IN_PROGRESS by its deadline shall be marked overdue. | SR, F | Alaska (values A) | The manager must see which requests wait too long | Must | SR-02, SR-03 | Unit test with controlled clock (boundary ±1 s) | İbrahim | |
| SR-08 | A RESOLVED ticket with no requester action for 7 days (A) shall be closed automatically. | SR, F | Duke (10-day practice) | Prevents tickets staying RESOLVED forever | Could | SR-05 | Unit test with controlled clock | – | |
| SR-09 | Every status, priority and assignment change shall be stored in the ticket history with old value, new value, actor and timestamp. | SR, F | UIUC | Disputes and reporting need a record | Must | SR-05 | Integration test | – | |
| SR-10 | Only the IT manager shall assign tickets; a ticket shall be assigned only to a technician qualified for its category who holds fewer than 5 (A) active tickets. | SR, F | Duke, Domain | Fair workload; right skills | Must | SR-01 | Unit test (4, 5 active) | Tufan | |
| SR-11 | Requesters shall see only their own tickets; technicians and the IT manager shall see all tickets. | SR, F | Domain | Privacy of other requesters | Must | UR-02 | API test | – | |
| SR-12 | The dashboard shall show ticket counts by status, the list of overdue tickets and active tickets per technician. | SR, F | UIUC reporting | Supports UR-06 | Should | SR-07, SR-10 | Acceptance test | – | |
| SR-13 | A ticket shall be reopened at most 2 times (A), and a CLOSED ticket only within 7 days (A) of closing. | SR, F | Domain | Old problems should become new tickets | Must | SR-05, SR-06 | Unit test with controlled clock | Ahmet Hakan | |

### Priority decision table (SR-03)

| Impact \ Urgency | High | Medium | Low |
| --- | --- | --- | --- |
| Many users (department, lab) | P1 | P2 | P3 |
| Group (several users) | P2 | P3 | P3 |
| Single user | P3 | P4 | P4 |

All cells are (A) until confirmed in the interview.

## Non-functional requirements

| ID | Statement (measure, threshold, conditions) | Class | Source | Pri | Verification | Interview 01 |
| --- | --- | --- | --- | --- | --- | --- |
| NFR-01 | With 10,000 tickets in the database, `GET /tickets?status=OPEN` (page of 50) shall respond in ≤ 500 ms at the 95th percentile over 100 sequential requests on the team's Docker Compose test environment. | SR, NF (performance) | Course | Should | Automated timing test | n/a |
| NFR-02 | 3 first-time users from outside the team shall each create a valid ticket in ≤ 2 minutes without help (3/3 success). | SR, NF (usability) | Course | Should | Observed usability check | n/a |
| NFR-03 | 100% of ticket-changing API endpoints shall return HTTP 403 for roles not permitted by SR-06 and SR-10. | SR, NF (security) | Domain | Must | Automated authorization test suite | n/a |
| NFR-04 | After `docker compose up` on a clean machine, the health endpoint shall report UP within 60 s. | SR, NF (operation) | Course | Must | CI smoke test | n/a |

## Organizational development requirement

**ODR-01** Every change to `main` shall pass CI and be reviewed by another team member before merge. (Not user-visible; verified through branch protection and PR history.)

## Open questions and assumptions

| # | Question | Assumption until answered | Affects | Interview question | Answer |
| --- | --- | --- | --- | --- | --- |
| Q1 | Response deadline per priority? | P1 1 h, P2 4 h, P3 24 h, P4 72 h | SR-07, HD-5 | 14 | |
| Q2 | Does "response" mean IN_PROGRESS or the first comment? | IN_PROGRESS | SR-07 | 14 | |
| Q3 | Maximum active tickets per technician? | 5 | SR-10, HD-2 | 9 | |
| Q4 | Reopen limit and time window? | 2 times, 7 days after closing | SR-13, HD-6 | 12 | |
| Q5 | Close resolved tickets automatically? After how long? | Yes, 7 days | SR-08 | 13 | |
| Q6 | Can the requester set priority, or only impact and urgency? | Only impact and urgency | SR-03 | 5, 6 | |
| Q7 | Can the IT manager close a ticket the requester never confirms? | Only through auto-close | SR-06, SR-08 | 11 | |
| Q8 | Do department requests get higher priority? | No; impact already covers it | SR-03 | 18 | |
| Q9 | Which statuses count as "active" for the workload limit? | ASSIGNED, IN_PROGRESS, REOPENED | SR-10 | 9 | |
| Q10 | Do working hours or calendar hours count, and does the deadline restart after a reopen? | Calendar hours; no restart | SR-07 | 14 | |

## Review notes (internal, before the interview)

- SR-06 did not say who moves REOPENED→ASSIGNED; added "only the IT manager" to match SR-10.
- SR-10 used "active tickets" without defining it; added Q9.
- SR-07 did not say what happens to the deadline after a reopen; added Q10.
- NFR-01 uses 10,000 tickets but the team plan gives İbrahim 1,000 as an example. Agree one value with İbrahim before he writes the timing test.
- Escalation (instructor's change challenge) is not in this baseline on purpose; it will enter as CR-01 in week 3.
