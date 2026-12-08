# Requirements Change Log

Started from baseline v0.1. Every change after a requirement has been agreed gets a row. Value updates that come directly from Interview 01 and customer review 1 are recorded here too, so the move from v0.1 to v0.2 is traceable.

| Request ID | Date | Requester | Reason | Affected requirements | Impact (code, tests, diagrams) | Decision | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| CR-00 | 2026-12-08 | Mehmet Balcı | Move from baseline v0.1 to v0.2: values confirmed or changed by the role-player in Interview 01, follow-ups 2 and 3, and customer review 1 (D-05 to D-26 below) | UR-06, SR-01, SR-05 to SR-15, NFR-02, NFR-03 | Requirements register, ready stories and Jira acceptance criteria (HD-6 to HD-10); use case and class diagrams (HD-18, HD-19); later cards HD-33 to HD-37. Implementation is tracked in the traceability matrix (HD-42) | Approved by the team in the HD-32 PR (#23): İsmail Esat Uluöz, Ahmet Hakan Yıldırım, İbrahim As, Tufan Sengel | Approved |

## CR-00 details: baseline differences v0.1 → v0.2

The numbers are kept from the original difference list (`change-log-proposed.md`, removed in HD-32).

| ID | Requester | Reason | Requirements | Impact | Decision/status |
|---|---|---|---|---|---|
| D-05 | Role-player (Interview 01) | Manager can reassign ASSIGNED and IN_PROGRESS tickets; ticket returns to ASSIGNED | SR-05, SR-06, SR-10 | Requirements, acceptance tests and state diagram | Approved in CR-00 |
| D-06 | Role-player (Interview 01) | include oldest waiting tickets | UR-06 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-07 | Role-player (Interview 01) | Location required for Hardware and Printer categories; phone optional | SR-01 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-12 | Role-player (Interview 01) | The original requester alone may manually close a RESOLVED ticket or reopen a RESOLVED or CLOSED ticket; SYSTEM auto-close (SR-08) still applies | SR-06 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-13 | Role-player (Interview 01) | P2 6 h; restart clock on reopen; recalculate on priority override from the same start time | SR-07 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-14 | Role-player (Interview 01) | Auto-close after 120 h; SYSTEM actor | SR-08 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-16 | Role-player (Interview 01) | 4 active tickets; ASSIGNED and IN_PROGRESS only; no self-assignment | SR-10 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-17 | Role-player (Interview 01) | technicians see currently assigned tickets only | SR-11 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-18 | Role-player (Interview 01) | oldest waiting tickets first | SR-12 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-19 | Role-player (Interview 01) | 2 reopens, within 240 h inclusive; clear assignee on reopen | SR-13 | Requirements, acceptance tests and relevant models | Approved in CR-00 |
| D-20 | Role-player (Follow-up 2, 2026-12-04) | Reassignment to the same technician is rejected with no change; not a capacity breach | SR-10 | Requirements and acceptance tests (HD-6) | Approved in CR-00 |
| D-21 | Role-player (Follow-up 3, 2026-12-04) | Comments are in the MVP: requester, assigned technician and IT manager write and see them; author and time stored; none on CLOSED tickets; no effect on status or SLA | SR-14, NFR-03 | Requirements, acceptance tests, use case and class diagrams (HD-18, HD-19) | Approved in CR-00 |
| D-22 | Role-player (Customer review 1, answer 17 and follow-up round 1, item 1, 2026-12-07) | The IT manager may change the category of an OPEN, ASSIGNED, IN_PROGRESS or REOPENED ticket with a mandatory reason (priority Should); location check for Hardware and Printer; an unqualified assignee is removed and the ticket returns to OPEN (new transitions ASSIGNED→OPEN, IN_PROGRESS→OPEN); no SLA restart | SR-15 (new), SR-05, SR-06, SR-09, NFR-03 | Requirements, HD-7 acceptance criteria, use case diagram (HD-18), class diagram (HD-19) and state diagram (HD-38) | Approved in CR-00 |
| D-23 | Role-player (Customer review 1, answers 21–23 and follow-up round 1, item 2, 2026-12-07) | Comments: currently assigned technician only; HTTP 403 with no change for unauthorized users; empty or whitespace-only rejected; maximum 1000 characters inclusive | SR-14, NFR-03 | Requirements and acceptance tests | Approved in CR-00 |
| D-24 | Role-player (Customer review 1, answer 24 and follow-up round 1, item 3, 2026-12-07) | A ticket leaves the overdue list when it enters IN_PROGRESS; one SLA breach record per missed response cycle, kept after reopen; dashboard shows total breaches and the list of tickets with a breach | SR-07, SR-12 | Requirements, acceptance tests, HD-9 domain code (breach record not implemented yet), dashboard | Approved in CR-00 |
| D-25 | Role-player (Customer review 1, answers 5, 19, 20, 2026-12-07) | Clarifications, no new values: the reopen limit of 2 is shared by RESOLVED and CLOSED reopens; auto-close 120 h counts from entering RESOLVED; usability limit is 120 s inclusive | SR-13, SR-08, NFR-02 | Requirements text only | Approved in CR-00 |
| D-26 | Role-player (Customer review 1, follow-up rounds 2 and 3, 2026-12-07) | "Waiting ticket" for the dashboard: every OPEN, ASSIGNED or REOPENED ticket, also after a return from IN_PROGRESS by reassignment or category change; waiting time from creation or the latest reopen, not reset by assignment or priority change; longest waiting first; SLA rules unchanged | SR-12 | Requirements and acceptance tests (dashboard) | Approved in CR-00 |

CR-00 is a baseline refinement, not one of the two later meaningful changes to implemented behaviour required by the course. CR-01 (escalation) is planned for week 3.
