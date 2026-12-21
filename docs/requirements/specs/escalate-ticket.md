# Form-based specification: Escalate ticket

| | |
| --- | --- |
| Card | HD-58 (CR-01) |
| Requirement | SR-16 (Should) |
| Source | CR-01, role-player written answers of 2026-12-19 ([round 1](../../meetings/cr-01-answers-round-1-tr.txt), [round 2](../../meetings/cr-01-answers-round-2-tr.txt), [round 3](../../meetings/cr-01-answers-round-3-tr.txt)) |
| Version | 1.0, 2026-12-21 |

| Field | Specification |
| --- | --- |
| **Function** | Escalate ticket |
| **Description** | Marks a P1 or P2 ticket as escalated when its response deadline has passed and nobody has started work on it, so that the IT manager sees it in a separate list. The system does this on its own; nobody starts or cancels it by hand. |
| **Inputs** | Ticket ID, current priority, status, start of the current response cycle, current response deadline (SR-07), whether the ticket has entered IN_PROGRESS in the current cycle, whether an escalation record already exists for the current cycle, current time (shared clock, AD-3). |
| **Source** | The ticket and its SLA data (SR-07); the shared clock. Triggered by the passing of time, a priority override (SR-04), a move to IN_PROGRESS and a reopen (SR-13). |
| **Outputs** | The escalation mark on the ticket (set or removed). One escalation record for the response cycle when the ticket first meets the conditions in that cycle, also if this is only found when the ticket enters IN_PROGRESS or its priority is changed. |
| **Destination** | Escalated list on the IT manager's dashboard (SR-12): P1 before P2, then the longest time past the deadline first. The mark on the ticket for its assigned technician. |
| **Action** | 1. Before a move to IN_PROGRESS or a priority override is applied: if the ticket is P1 or P2, has not entered IN_PROGRESS in the current cycle, the current time is strictly after the response deadline and no escalation record exists for this cycle, store one. 2. If the priority is P3 or P4: no mark; the ticket stays in the overdue list of SR-12. 3. If the priority is P1 or P2, the ticket has not entered IN_PROGRESS in the current cycle and the current time is strictly after the response deadline: set the mark; if no escalation record exists for this cycle, store one. 4. Otherwise: remove the mark if it is set. 5. After a priority override the deadline is recalculated from the same cycle start (SR-07) and steps 2–4 run again. |
| **Requirements** | SR-16; SR-07 (response deadline and response cycle); SR-03 and SR-04 (priority and override); SR-12 (dashboard); SR-13 (reopen starts a new cycle). |
| **Pre-condition** | The ticket exists and has a response deadline for its current cycle (SR-07). |
| **Post-condition** | The mark is set if and only if the conditions of step 3 hold. Priority, status, assignee, start of the response cycle and response deadline are unchanged. At most one escalation record exists for each response cycle. |
| **Side effects** | The ticket appears in, or leaves, the escalated list. A removed mark keeps its escalation record. A reopen starts a new cycle in which the ticket can be escalated again and get a new record; earlier records are kept. |

## Boundary and examples

| Case | Result |
| --- | --- |
| P1 created at 09:00, not IN_PROGRESS, time 10:00:00 | not escalated |
| Same ticket, time 10:00:01 | escalated, one record |
| Escalated P2 lowered to P3 | mark removed, record kept |
| P3 waiting 10 h raised to P2 | escalated immediately; cycle start unchanged |
| Escalated P1 lowered to P2 after 2 h | mark removed; marked again after 6 h 0 min 1 s from the cycle start if still not IN_PROGRESS; no second record |
| Escalated ticket enters IN_PROGRESS | mark removed, record kept |
| P1 deadline passed at 10:00:00, not evaluated since, enters IN_PROGRESS at 10:05 | one record, no mark |
| Overdue P2, not evaluated since its deadline, lowered to P3 | one record, no mark |
