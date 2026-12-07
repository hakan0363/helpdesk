# Customer Review 1 – Requirements validation with the role-player

| Field | Value |
| --- | --- |
| Jira card | HD-25 |
| Date | 2026-12-07 (Monday); written answers, three written follow-up rounds and a read-back on the same day |
| Medium | Written: this agenda and the questions are sent as a text message; the role-player answers in writing |
| Participants | Mehmet Balcı (Service Request Manager, moderator), role-player (IT Manager; student from another project team) |
| Purpose | Validate requirements register v0.2 and the acceptance criteria of HD-5 to HD-10 with the customer |
| Inputs | `docs/requirements/requirements-register-v0.2-proposed.md` (v0.2); SR-14 and Q12 from HD-20 (PR #11) |
| Status | **Done. Answers, follow-up and read-back received; findings in section 6, read-back in section 7.** |

## 1. Process

1. 13:00 – the agenda (sections 2 to 5) is sent to the role-player in writing.
2. The role-player answers each question in writing. The original answer is stored as received.
3. One written follow-up round if an answer is unclear.
4. Findings and decisions are recorded in section 6, each with a requirement ID and an action.
5. Read-back: the summary of decisions is sent back to the role-player for confirmation (section 7).

## 2. Summary of register v0.2

Values below come only from the register. Nothing here is new; the role-player is asked to confirm or correct.

| Area | Requirements | Current value |
| --- | --- | --- |
| Create a ticket | SR-01, SR-02 | Title, description, category, impact and urgency are required; location is required for Hardware and Printer; phone is optional. The new ticket gets an ID and status OPEN; requester and creation time are stored. |
| Priority | SR-03, SR-04 | P1–P4 from the 9-cell impact × urgency table. Only the IT manager may override a priority, with a reason stored in the history. |
| Lifecycle | SR-05, SR-06 | 9 allowed transitions, including reassignment from ASSIGNED and IN_PROGRESS. The assigned technician moves to IN_PROGRESS and RESOLVED; the original requester closes or reopens; the IT manager assigns and reassigns; SYSTEM auto-closes. |
| Response deadline | SR-07 | P1 1 h, P2 6 h, P3 24 h, P4 72 h, calendar hours, from creation or the latest reopen. Overdue if not IN_PROGRESS after the deadline. |
| Auto-close | SR-08 | A RESOLVED ticket with no requester action is closed after 120 h, with SYSTEM as actor. |
| History | SR-09 | Every status, priority and assignment change is stored with old value, new value, actor and time. |
| Assignment | SR-10 | Only the IT manager; only to a technician qualified for the category with fewer than 4 active tickets (ASSIGNED, IN_PROGRESS). A technician may have more than one category. Reassignment to the same technician is rejected (F7). |
| Visibility | SR-11 | Requesters see their own tickets, technicians the tickets currently assigned to them, the IT manager all tickets. |
| Dashboard | SR-12 | Counts by status, overdue tickets, active tickets per technician, oldest waiting tickets first. |
| Reopen | SR-13 | Only the original requester, at most 2 times, until 240 h after closing (inclusive). The assignee is cleared. |
| Comments | SR-14 (PR #11) | Requester, currently assigned technician and IT manager write and see comments; author and time stored; none on CLOSED tickets; no effect on status or SLA. |
| Quality | NFR-01 to NFR-04 | Queue response time, first-time usability, 403 for unauthorized changes, startup within 60 s. |
| Not in this baseline | – | Escalation (planned as CR-01). |

## 3. Acceptance criteria to confirm (HD-5 to HD-10)

| Card | Requirements | Example from the card | Question |
| --- | --- | --- | --- |
| HD-5 Create a ticket | SR-01–SR-03 | Single user + High urgency gives P3; a Hardware or Printer ticket without location is rejected, a Network ticket without location is created. | Are these the right examples? |
| HD-6 Assign a ticket | SR-10 | A technician with 3 active tickets can take one more; with 4 the assignment is rejected; reassignment to the same technician is rejected. | Correct? |
| HD-7 Status transitions | SR-05 | OPEN cannot go directly to CLOSED; reassignment keeps or returns the ticket to ASSIGNED. | Correct? |
| HD-8 Who may change status | SR-06, SR-10 | Another technician cannot start the work; a technician cannot close or self-assign; only the requester closes and reopens. | Correct? |
| HD-9 Overdue tickets | SR-07 | A P2 ticket created at 10:00 is not overdue at 16:00:00 and is overdue at 16:00:01; a priority change counts from creation. | Correct? |
| HD-10 Reopen | SR-13 | Reopen at exactly 240 h is allowed, one second later is rejected; a third reopen is rejected. | Correct? |

## 4. Validation questions

| # | Check | Question | Requirements |
| --- | --- | --- | --- |
| V1 | Validity | Do the four actors (requester, technician, IT manager, SYSTEM for auto-close) cover everyone who uses the system? | UR-01–UR-06 |
| V2 | Consistency | A RESOLVED ticket closes automatically after 120 h, and a CLOSED ticket can be reopened until 240 h after closing. Is it intended that these two rules work together this way? | SR-08, SR-13 |
| V3 | Completeness | If the requester picks the wrong category, may the IT manager change it? This is not defined in the register yet. | SR-01, SR-10 |
| V4 | Realism | P1 must get a response within 1 hour in calendar hours, so nights and weekends count too. Is this realistic for your team? | SR-07 |
| V5 | Verifiability | NFR-02 is checked with 3 first-time users who must each create a ticket in under 2 minutes. Is this enough evidence for you? | NFR-02 |
| V6 | Traceability | The 120-hour auto-close in SR-08 comes from your answer 13 and F3. Is this source correct? | SR-08 |

## 5. Open questions

| # | Question | Assumption until answered | Requirements |
| --- | --- | --- | --- |
| Q12 | In F8 you said the "assigned technician" may write and see comments. Do you mean only the technician currently assigned, or also technicians who were assigned earlier? | Currently assigned only (as in SR-11 and F5) | SR-14 |
| Q13 | If a user who is not allowed to comment tries to add a comment, should it be rejected like other unauthorized actions (NFR-03)? | Yes, rejected with no change | SR-14, NFR-03 |
| Q14 | Should an empty or blank comment be rejected? Should a comment have a maximum length, and if so, how many characters? | None: not defined yet, no team default | SR-14 |
| Q15 | If a ticket is moved to IN_PROGRESS after its response deadline has passed, should the dashboard still show it as a missed deadline, or only tickets that are overdue right now? | None: not defined yet (SR-07 and SR-12 do not say) | SR-07, SR-12, UR-06 |

## 6. Findings and decisions

Source: the role-player's written answers (`customer-review-01-answers-tr.txt`, numbered 1–24 as in the message: 1–8 = section 2, 9–14 = section 3, 15–20 = V1–V6, 21–24 = Q12–Q15) and a first written follow-up round (`customer-review-01-followup-round-1-tr.txt`, follow-up round 1, items 1–3), followed after the read-back by follow-up rounds 2 and 3 on waiting tickets (`customer-review-01-followup-round-2-tr.txt`, `customer-review-01-followup-round-3-tr.txt`). All files are stored next to this one as received.

| # | Finding | Requirement ID | Check | Decision | Action | Owner |
| --- | --- | --- | --- | --- | --- | --- |
| F1 | Answers 1, 2, 6, 7, 9–12 and 14: confirmed with no change. Answers 3, 4 and 13 add details that are already in the register. | SR-01–SR-07, SR-10, SR-11, SR-13, SR-14 | Validity | Confirmed | No change | – |
| F2 | Answer 5: the requester may also reopen a RESOLVED ticket; the limit of 2 is shared by RESOLVED and CLOSED reopens. | SR-13 | Consistency | Wording clarified | Register + change log (D-25) | Mehmet |
| F3 | Answer 8: escalation is out of the baseline; automatic escalation is not needed for now. | – (CR-01) | Validity | Confirmed | Input for CR-01 in week 3 | Mehmet |
| F4 | V1 (answer 15): the four actors are enough; no separate role for a department head. | UR-01–UR-06 | Validity | Confirmed | No change | – |
| F5 | V2 (answer 16): auto-close after 120 h and reopen until 240 h after closing work together as intended. | SR-08, SR-13 | Consistency | Confirmed | No change | – |
| F6 | V3 (answer 17, follow-up round 1, item 1): only the IT manager changes the category, with a reason in the history; location check for Hardware and Printer (rejected if missing); an unqualified assignee is removed and the ticket returns to OPEN; not allowed for RESOLVED and CLOSED; no SLA restart. | SR-15 (new), SR-05, SR-06, SR-09, NFR-03 | Completeness | New requirement; SR-05 gets ASSIGNED→OPEN and IN_PROGRESS→OPEN (category change only) | Register + change log (D-22); HD-7 acceptance criteria to follow; priority Should (Q16, read-back) | Mehmet; HD-7 owner |
| F7 | V4 (answer 18): P1 1 h is hard for a real team at night and at weekends, but is kept for the simulation; it does not mean 24/7 staffing. | SR-07 | Realism | Kept as is | Recorded as an assumption in the review notes | – |
| F8 | V5 (answer 19): NFR-02 is enough for the MVP; all three users must pass; 120 s inclusive. | NFR-02 | Verifiability | Confirmed, wording clarified | Register + change log (D-25) | Mehmet |
| F9 | V6 (answer 20): the 120 h source is correct; it counts from entering RESOLVED. | SR-08 | Traceability | Confirmed, wording clarified | Register + change log (D-25) | Mehmet |
| F10 | Q12 (answer 21): only the currently assigned technician; earlier technicians have no access and cannot comment. | SR-14 | Completeness | Assumption confirmed | Register (Q12 closed) + change log (D-23) | Mehmet |
| F11 | Q13 (answer 22): an unauthorized comment is rejected with HTTP 403; no comment is created and the ticket does not change. | SR-14, NFR-03 | Consistency | Assumption confirmed | NFR-03 text now lists SR-14 (Q13 closed) + change log (D-23) | Mehmet |
| F12 | Q14 (answer 23, follow-up round 1, item 2): empty or whitespace-only comments are rejected; maximum 1000 characters inclusive (1001 rejected) with an error message, not stored. | SR-14 | Completeness | New values | Register (Q14 closed) + change log (D-23) | Mehmet |
| F13 | Q15 (answer 24, follow-up round 1, item 3): a ticket leaves the overdue list when it enters IN_PROGRESS; one SLA breach record per missed cycle, kept after reopen; dashboard shows the total number of breaches and the list of tickets with a breach. | SR-07, SR-12 | Completeness | New requirement detail | Register (Q15 closed) + change log (D-24); breach record is not implemented in HD-9 yet | Mehmet; HD-9 / dashboard owners |
| F14 | Follow-up rounds 2 and 3, after the read-back (`customer-review-01-followup-round-2-tr.txt`, corrected in `customer-review-01-followup-round-3-tr.txt` when we asked about tickets returned from IN_PROGRESS): a waiting ticket on the dashboard is any OPEN, ASSIGNED or REOPENED ticket, also one returned from IN_PROGRESS by reassignment or category change; waiting time counts from creation or the latest reopen and is not reset by assignment or priority change; longest waiting first; SLA rules unchanged. | SR-12 | Completeness | New definition | Register (Q17) + change log (D-26) | Mehmet |

Other register updates in the same change: SR-14 now depends on SR-05 and SR-13 (review note on PR #11).

## 7. Read-back

2026-12-07, in writing (`customer-review-01-readback-tr.txt`). The summary of decisions F2 and F6–F13 was sent back to the role-player together with Q16.

| Point | Result |
| --- | --- |
| 1 Category change (F6) | Confirmed, including the mandatory reason and changes on REOPENED tickets |
| 2 Comments (F10–F12) | Confirmed with one correction to the read-back wording: the requester, the currently assigned technician and the IT manager write and see comments; earlier technicians have no access. SR-14 already says this, so no register change |
| 3 SLA breach (F13) | Confirmed |
| 4 Clarifications (F2, F8, F9) | Confirmed |
| Q16 Priority of SR-15 | Should: correcting a wrong category is important but not required for the core MVP flow |

Result: read-back confirmed.

F14 (Q17, waiting tickets) came after the read-back and is not part of it: the role-player answered it in writing in follow-up round 2 and corrected it in follow-up round 3, which is the confirmed version. Open questions from this review: none.
