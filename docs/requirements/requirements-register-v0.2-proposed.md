# Requirements Register

Owner: Mehmet Balcı · Baseline v0.1 retained separately · Revision v0.2 – confirmed by the role-player, pending team validation

All items below are **Candidate, v0.2**. The *Interview 01* column shows how each item changed after the role-player's written answers and follow-up (see `elicitation/interview-01-notes.md`). The role-player confirmed the values on 2026-12-03. Customer review 1 (HD-25, 2026-12-07, `../meetings/2026-12-07-customer-review-1.md`) confirmed them again and added the changes marked "Customer review 1" below (D-22 to D-25 in `change-log-proposed.md`). v0.2 becomes the approved baseline after the team's validation review; each change is then recorded as CR-00 in `change-log.md`.

Classification: **UR/SR** = user/system level; **F/NF** = functional/non-functional. Priority uses MoSCoW.

## User requirements

| ID | Statement | Class | Source | Rationale | Pri | Depends on | Verification | Interview 01 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| UR-01 | A requester shall be able to submit a service request and receive a ticket number. | UR, F | Doc analysis (UIUC) | Requests are lost today because there is no single record | Must | – | Acceptance test HD-5 | Kept |
| UR-02 | A requester shall be able to see the status and history of their own tickets. | UR, F | Doc analysis (UIUC) | Requesters call IT to ask "what happened to my request?" | Must | UR-01 | Acceptance test | Kept |
| UR-03 | The IT manager shall be able to set the priority of a ticket and assign it to a technician. | UR, F | Doc analysis (Duke) | One person owns each request | Must | UR-01 | Acceptance test HD-6 | Kept |
| UR-04 | A technician shall be able to work on assigned tickets and mark them resolved. | UR, F | Doc analysis (Duke) | Technician's main daily task | Must | UR-03 | Acceptance test HD-7 | Kept |
| UR-05 | A requester shall be able to confirm a resolution or reopen the ticket if the problem persists. | UR, F | Domain | The person who had the problem decides whether it is fixed | Must | UR-04 | Acceptance test HD-10 | Kept |
| UR-06 | The IT manager shall be able to see open, overdue and per-technician ticket counts and the oldest waiting tickets. | UR, F | Doc analysis (UIUC reporting) | Nobody can currently tell how long requests wait | Should | UR-03 | Demo + acceptance test | Changed — include oldest waiting tickets |

## System requirements

| ID | Statement | Class | Source | Rationale | Pri | Depends on | Verification | Owner (TDD) | Interview 01 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| SR-01 | The system shall create a ticket only when title, description, category, impact and urgency are provided, and also location when the category is Hardware or Printer. Phone is optional. Invalid input shall produce a field-level error and create no record. | SR, F | UIUC required fields; Interview 01 (answer 3, F2) | Technicians cannot start without this information | Must | UR-01 | Unit + API test | – | Changed — location required for Hardware and Printer; phone optional |
| SR-02 | On creation the system shall assign a unique ticket ID, set status OPEN and record the requester and creation time. | SR, F | UIUC | Creation time is the start of the response deadline (SR-07) | Must | SR-01 | Unit test | – | Kept |
| SR-03 | The system shall derive priority P1–P4 from impact and urgency using the priority decision table below. | SR, F | Duke, Alaska; Interview 01 (F6) | Removes "everything is urgent" from requesters | Must | SR-01 | Decision-table test (all 9 cells) | – | Kept — all 9 cells confirmed |
| SR-04 | Only the IT manager shall override a derived priority, and the override shall require a non-empty reason stored in the ticket history. | SR, F | Duke; Interview 01 (answer 7) | Keeps overrides visible and justified | Should | SR-03, SR-09 | Unit test | – | Kept |
| SR-05 | The system shall allow only these transitions: OPEN→ASSIGNED, ASSIGNED→ASSIGNED (reassignment), ASSIGNED→IN_PROGRESS, IN_PROGRESS→ASSIGNED (reassignment), IN_PROGRESS→RESOLVED, RESOLVED→CLOSED, RESOLVED→REOPENED, CLOSED→REOPENED, REOPENED→ASSIGNED, ASSIGNED→OPEN and IN_PROGRESS→OPEN. ASSIGNED→OPEN and IN_PROGRESS→OPEN are allowed only as the result of a category change under SR-15. Any other transition shall be rejected and the status shall stay unchanged. | SR, F | Domain; Interview 01 (F1); Customer review 1 (follow-up 1) | No ticket skips handling; the manager can move work between technicians | Must | SR-02, SR-15 | Unit test per transition | İsmail | Changed — reassignment from ASSIGNED and IN_PROGRESS returns the ticket to ASSIGNED. Customer review 1: ASSIGNED→OPEN and IN_PROGRESS→OPEN for category change only (11 transitions) |
| SR-06 | Only the assigned technician shall move a ticket to IN_PROGRESS or RESOLVED. Only the original requester shall manually close a RESOLVED ticket or reopen a RESOLVED or CLOSED ticket. Only the IT manager shall assign or reassign tickets, and only the IT manager shall move a ticket back to OPEN, through a category change under SR-15. SYSTEM may auto-close under SR-08. Unauthorized attempts shall leave state unchanged. | SR, F | Domain; Interview 01 (answers 8, 11, F1); Customer review 1 (follow-up 1) | A ticket must not be closed without the requester's agreement | Must | SR-05, SR-10, SR-15 | Unit test + NFR-03 | Mehmet | Changed — original requester alone closes/reopens; manager assigns and reassigns; SYSTEM auto-close exception. Customer review 1: return to OPEN by the IT manager through category change only |
| SR-07 | The system shall set the response deadline from creation time, or from the latest reopen time, by priority: P1 1 h, P2 6 h, P3 24 h, P4 72 h (calendar hours). If the ticket has not entered IN_PROGRESS in the current response cycle and the current time is strictly after the deadline, it shall be marked overdue. When the priority is overridden before the first response of the cycle, the deadline shall be recalculated with the new priority's target from the same start time; after a response, an override shall not restart the deadline. A category change shall not restart the deadline. When a ticket enters IN_PROGRESS it shall no longer be overdue. If the deadline of a response cycle was missed, the system shall store one SLA breach record for that cycle (at most one per cycle); a reopen starts a new cycle that can get its own breach record, and earlier breach records shall be kept. | SR, F | Alaska; Interview 01 (answer 14, F4); Customer review 1 (answers 3, 13, 24, follow-up 3) | The manager must see which requests wait too long | Must | SR-02, SR-03, SR-04 | Unit test with controlled clock (boundary ±1 s) | İbrahim | Changed — P2 6 h; restart on reopen; recalculation on priority override. Customer review 1: one breach record per missed cycle, kept after reopen; category change does not restart the deadline |
| SR-08 | A RESOLVED ticket with no requester action for 120 hours, counted from the time it entered RESOLVED, shall be closed automatically when 120 hours have passed, with SYSTEM recorded as actor. | SR, F | Duke (10-day practice); Interview 01 (answer 13, F3); Customer review 1 (answer 20) | Prevents tickets staying RESOLVED forever | Could | SR-05 | Unit test with controlled clock (119:59:59, 120:00:00) | – | Changed — 120 h; SYSTEM actor. Customer review 1: counted from entering RESOLVED |
| SR-09 | Every status, priority, category and assignment change shall be stored in the ticket history with old value, new value, actor and timestamp, and with the reason for a priority override or category change. | SR, F | UIUC; Customer review 1 (answer 17) | Disputes and reporting need a record | Must | SR-05 | Integration test | – | Changed (Customer review 1) — category changes and their reason are stored |
| SR-10 | Only the IT manager shall assign or reassign tickets, and only to a technician qualified for the ticket's category who holds fewer than four active tickets (ASSIGNED or IN_PROGRESS). Unassigned REOPENED tickets do not count. A technician may be qualified for more than one category. Technicians shall not assign tickets to themselves (role check, see SR-06 and HD-8). A reassignment to the technician who already holds the ticket shall be rejected with no change to status, assignee or assignment history; it is not counted as a capacity breach. | SR, F | Duke, Domain; Interview 01 (answers 8–10, F1, F7) | Fair workload; right skills | Must | SR-01, SR-05 | Unit test (3, 4 active) | Tufan | Changed — 4 active tickets; ASSIGNED and IN_PROGRESS only; same rules for reassignment; a technician may have more than one category (answer 10); reassignment to the same technician rejected, not a capacity breach (F7) |
| SR-11 | Requesters shall see only their own tickets; technicians shall see only tickets currently assigned to them; the IT manager shall see all tickets. A reopened, unassigned ticket shall be visible only to its requester and the IT manager. | SR, F | Domain; Interview 01 (answer 17, F5) | Privacy of other requesters | Must | UR-02 | API test | – | Changed — technicians see currently assigned tickets only |
| SR-12 | The dashboard shall show counts by status, tickets that are overdue now, active tickets per technician and waiting tickets with the longest waiting time first. A waiting ticket is an OPEN, ASSIGNED or REOPENED ticket that has not entered IN_PROGRESS in the current response cycle; its waiting time counts from creation, or from the latest reopen, and is not reset by an assignment or a priority change. As a separate SLA breach indicator it shall show the total number of SLA breach records and the list of tickets that have at least one breach record. | SR, F | UIUC reporting; Customer review 1 (answer 24, follow-up 3, follow-up after read-back) | Supports UR-06 | Should | SR-07, SR-10 | Acceptance test | – | Changed — oldest waiting tickets first. Customer review 1: separate SLA breach indicator (total count and list); "waiting ticket" defined (Q17) |
| SR-13 | Only the original requester shall reopen a RESOLVED or CLOSED ticket, at most twice in total (reopens from RESOLVED and from CLOSED share the same limit); a CLOSED ticket may be reopened until 240 hours after closing, inclusive. On a successful reopen the system shall clear the assignee and increment the reopen count; otherwise the state shall stay unchanged. | SR, F | Domain; Interview 01 (answer 12, F3); Customer review 1 (answer 5) | Old problems should become new tickets | Must | SR-05, SR-06 | Unit test with controlled clock (240:00:00, 240:00:01) | Ahmet Hakan | Changed — 2 reopens, 240 h inclusive; assignee cleared on reopen. Customer review 1: the limit of 2 is shared by RESOLVED and CLOSED reopens |
| SR-14 | The requester, the currently assigned technician and the IT manager shall be able to add a comment to a ticket, and only these users shall see its comments; technicians who were assigned earlier shall not. Each comment shall store its author and creation time. A comment that is empty or contains only whitespace, or that is longer than 1000 characters, shall be rejected with an error message and not stored (1000 accepted, 1001 rejected). Adding a comment to a CLOSED ticket shall be rejected; after a reopen, comments are allowed again. Adding a comment shall not change the ticket's status or SLA deadline. Editing, deleting, private notes and attachments are out of MVP scope. | SR, F | Follow-up 3 (F8, 2026-12-04); Customer review 1 (answers 21, 23, follow-up 2) | Technicians record the work done and requesters add information on the ticket itself | Must | SR-05, SR-06, SR-07, SR-11, SR-13 | Unit + API test | – | New — added from F8. Customer review 1: currently assigned technician only (Q12); blank rejected, maximum 1000 characters (Q14) |
| SR-15 | Only the IT manager shall change the category of an OPEN, ASSIGNED, IN_PROGRESS or REOPENED ticket, and the change shall require a reason stored in the ticket history (SR-09). The category of a RESOLVED or CLOSED ticket shall not be changed. If the new category is Hardware or Printer and the ticket has no location, the change shall be rejected and the ticket shall stay unchanged. If the assigned technician is not qualified for the new category, the system shall remove the assignment and set the ticket to OPEN (SR-05). A category change shall not restart the response deadline (SR-07). | SR, F | Customer review 1 (answer 17, follow-up 1) | A wrong category chosen by the requester can be corrected without losing the ticket | Should | SR-01, SR-05, SR-06, SR-09, SR-10 | Unit test | – | New — added in Customer review 1 (V3); priority Should (read-back, Q16) |

### Priority decision table (SR-03)

| Impact \ Urgency | High | Medium | Low |
| --- | --- | --- | --- |
| Many users (department, lab) | P1 | P2 | P3 |
| Group (several users) | P2 | P3 | P3 |
| Single user | P3 | P4 | P4 |

All 9 cells confirmed by the role-player (Interview 01, F6).

## Non-functional requirements

| ID | Statement (measure, threshold, conditions) | Class | Source | Pri | Verification | Interview 01 |
| --- | --- | --- | --- | --- | --- | --- |
| NFR-01 | With 10,000 tickets in the database, `GET /tickets?status=OPEN` (page of 50) shall respond in ≤ 500 ms at the 95th percentile over 100 sequential requests on the team's Docker Compose test environment. | SR, NF (performance) | Course | Should | Automated timing test | n/a |
| NFR-02 | 3 first-time users from outside the team shall each create a valid ticket in ≤ 120 seconds (inclusive) without help (3/3 success). | SR, NF (usability) | Course; Customer review 1 (answer 19) | Should | Observed usability check | n/a (Customer review 1: confirmed, 120 s inclusive) |
| NFR-03 | 100% of ticket-changing API endpoints shall return HTTP 403 for roles not permitted by SR-06, SR-10, SR-13, SR-14 and SR-15, and shall create or change nothing. | SR, NF (security) | Domain; Customer review 1 (answer 22) | Must | Automated authorization test suite | n/a (Customer review 1: comments included, Q13) |
| NFR-04 | After `docker compose up` on a clean machine, the health endpoint shall report UP within 60 s. | SR, NF (operation) | Course | Must | CI smoke test | n/a |

## Organizational development requirement

**ODR-01** Every change to `main` shall pass CI and be reviewed by another team member before merge. (Not user-visible; verified through branch protection and PR history.)

## Open questions and assumptions

| # | Question | Assumption until answered | Affects | Interview question | Answer |
| --- | --- | --- | --- | --- | --- |
| Q1 | Response deadline per priority? | P1 1 h, P2 4 h, P3 24 h, P4 72 h | SR-07, HD-9 | 14 | P1 1 h, P2 6 h, P3 24 h, P4 72 h |
| Q2 | Does "response" mean IN_PROGRESS or the first comment? | IN_PROGRESS | SR-07 | 14 | IN_PROGRESS |
| Q3 | Maximum active tickets per technician? | 5 | SR-10, HD-6 | 9 | 4 |
| Q4 | Reopen limit and time window? | 2 times, 7 days after closing | SR-13, HD-10 | 12 | 2 times, until 240 h after closing (inclusive) |
| Q5 | Close resolved tickets automatically? After how long? | Yes, 7 days | SR-08 | 13 | Yes, after 120 h, SYSTEM as actor |
| Q6 | Can the requester set priority, or only impact and urgency? | Only impact and urgency | SR-03 | 5, 6 | Impact and urgency only |
| Q7 | Can the IT manager close a ticket the requester never confirms? | Only through auto-close | SR-06, SR-08 | 11 | No; only SYSTEM auto-close |
| Q8 | Do department requests get higher priority? | No; impact already covers it | SR-03 | 18 | No special queue; impact and urgency decide |
| Q9 | Which statuses count as "active" for the workload limit? | ASSIGNED, IN_PROGRESS, REOPENED | SR-10 | 9 | ASSIGNED and IN_PROGRESS |
| Q10 | Do working hours or calendar hours count, and does the deadline restart after a reopen? | Calendar hours; no restart | SR-07 | 14 | Calendar hours; restart on reopen; recalculate on override before first response |
| Q11 | Can the IT manager reassign a ticket to the technician who already holds it? If yes, is it rejected as "no change" or stored in the history, and does the ticket count once toward the 4-ticket limit? | Not defined; HD-6 and HD-7 tests leave this case out until answered | SR-05, SR-10, HD-6, HD-7 | Follow-up 2 (written) | Rejected with no change to status, assignee or history; not a capacity breach (F7, 2026-12-04) |
| Q12 | F8 says "assigned technician" may write and see comments. Does this mean only the technician currently assigned, or also technicians who were assigned earlier? | Currently assigned only, in line with SR-11 and F5 | SR-14, HD-20 | Customer review 1 (HD-25), answer 21 | Currently assigned technician only; earlier technicians have no access and cannot comment |
| Q13 | If a user who is not allowed to comment tries to add a comment, should it be rejected like other unauthorized actions (NFR-03)? | Yes, rejected with no change | SR-14, NFR-03 | Customer review 1 (HD-25), answer 22 | Yes: HTTP 403, no comment created, no change to the ticket |
| Q14 | Should an empty or blank comment be rejected? Maximum length? | Not defined | SR-14 | Customer review 1 (HD-25), answer 23 and follow-up 2 | Empty or whitespace-only rejected; maximum 1000 characters inclusive (1001 rejected) with an error message, not stored |
| Q15 | If a ticket enters IN_PROGRESS after its deadline, should the dashboard still show the missed deadline? | Not defined | SR-07, SR-12, UR-06 | Customer review 1 (HD-25), answer 24 and follow-up 3 | It leaves the overdue list; one breach record per missed cycle is kept, also after a reopen; dashboard shows total breaches and the list of tickets with a breach |
| Q17 | Which tickets count as "oldest waiting tickets" on the dashboard, and from when is the waiting time counted? | Not defined | SR-12, UR-06 | Customer review 1 (HD-25), follow-up after read-back | OPEN, ASSIGNED and REOPENED tickets not yet IN_PROGRESS in the current response cycle; from creation or the latest reopen; not reset by assignment or priority change; longest waiting first |
| Q16 | MoSCoW priority of SR-15 (category change)? | Not defined | SR-15 | Customer review 1 (HD-25), read-back | Should: correcting a wrong category is important but not required for the core MVP flow |

## Review notes (internal)

- SR-06 did not say who moves REOPENED→ASSIGNED; added "only the IT manager" to match SR-10.
- SR-10 used "active tickets" without defining it; added Q9.
- PR #4 review (Tufan Sengel): reassignment to the same technician is not defined; added Q11. Answered by the role-player in writing on 2026-12-04 (F7). SR-10 now states that a technician may have more than one category (answer 10).
- SR-07 did not say what happens to the deadline after a reopen; added Q10.
- NFR-01 uses 10,000 tickets but the team plan gives İbrahim 1,000 as an example. Agree one value with İbrahim before he writes the timing test. (Still open.)
- After Interview 01: SR-05 now includes reassignment, SR-07 covers priority override, SR-08 and SR-13 use exact hours. NFR-03 also covers reassignment through SR-10.
- Escalation (instructor's change challenge) is not in this baseline on purpose; it will enter as CR-01 in week 3.
- SR-14 added from follow-up 3 (F8, 2026-12-04). It is consistent with Q2: the response for SR-07 is the move to IN_PROGRESS, not a first comment, so a comment does not stop or restart the SLA. NFR-03 now also depends on SR-14 (unauthorized comment attempts are rejected). The reading "currently assigned technician" is open as Q12.
- Customer review 1 (HD-25, 2026-12-07): all values in sections 2 and 3 of the agenda were confirmed. Q12 to Q15 are answered. V3 produced SR-15 and two new transitions in SR-05 (11 transitions); HD-7 acceptance criteria must follow (there is no state diagram in the repository yet). V4: P1 1 h is kept for the simulation; this does not mean 24/7 staffing. Answer 8: automatic escalation is not needed for now (input for CR-01). SR-14 now also depends on SR-05 and SR-13 (Tufan's PR #11 note). NFR-03 now lists SR-15 because a category change is a ticket-changing endpoint.
- Read-back (2026-12-07): the role-player confirmed the summary. In point 2 the read-back named only the currently assigned technician; the role-player restated that the requester and the IT manager also write and see comments, which SR-14 already says. SR-15 priority set to Should (Q16).

## Missing NFR attributes
| ID | Rationale | Dependencies | Status | Version |
| --- | --- | --- | --- | --- |
| NFR-01 | Responsive queue | SR-11, SR-12 | Candidate | v0.2 |
| NFR-02 | Easy submission | SR-01, SR-02 | Candidate | v0.2 |
| NFR-03 | Prevent unauthorized mutation | SR-06, SR-10, SR-13, SR-14, SR-15 | Candidate | v0.2 |
| NFR-04 | Reproducible startup | deployment environment | Candidate | v0.2 |

All UR/SR rows inherit Candidate status and version v0.2. Changes are based on the role-player's written answers and follow-up in Interview 01 (read-back confirmed) and still need team validation.
