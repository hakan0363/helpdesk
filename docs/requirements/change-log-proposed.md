# Baseline differences v0.1 → v0.2 (from Interview 01; pending team validation)

| ID | Requester | Reason | Requirements | Impact | Decision/status |
|---|---|---|---|---|---|
| D-05 | Role-player (Interview 01) | Manager can reassign ASSIGNED and IN_PROGRESS tickets; ticket returns to ASSIGNED | SR-05, SR-06, SR-10 | Requirements, acceptance tests and state diagram | Pending team validation; not implemented |
| D-06 | Role-player (Interview 01) | include oldest waiting tickets | UR-06 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-07 | Role-player (Interview 01) | Location required for Hardware and Printer categories; phone optional | SR-01 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-12 | Role-player (Interview 01) | original requester alone may manually close/reopen from RESOLVED or CLOSED; SYSTEM auto-close exception | SR-06 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-13 | Role-player (Interview 01) | P2 6 h; restart clock on reopen; recalculate on priority override from the same start time | SR-07 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-14 | Role-player (Interview 01) | Auto-close after 120 h; SYSTEM actor | SR-08 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-16 | Role-player (Interview 01) | 4 active tickets; ASSIGNED and IN_PROGRESS only; no self-assignment | SR-10 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-17 | Role-player (Interview 01) | technicians see currently assigned tickets only | SR-11 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-18 | Role-player (Interview 01) | oldest waiting tickets first | SR-12 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-19 | Role-player (Interview 01) | 2 reopens, within 240 h inclusive; clear assignee on reopen | SR-13 | Requirements, acceptance tests and relevant models | Pending team validation; not implemented |
| D-20 | Role-player (Follow-up 2, 2026-12-04) | Reassignment to the same technician is rejected with no change; not a capacity breach | SR-10 | Requirements and acceptance tests (HD-6) | Pending team validation; not implemented |
| D-21 | Role-player (Follow-up 3, 2026-12-04) | Comments are in the MVP: requester, assigned technician and IT manager write and see them; author and time stored; none on CLOSED tickets; no effect on status or SLA | SR-14, NFR-03 | Requirements, acceptance tests, use case and class diagrams (HD-18, HD-19) | Pending team validation; not implemented |

CR-00 remains pending. These are candidate baseline refinements, not the two later meaningful implemented changes required by the course. CR-01 escalation remains future work.
