# Customer Review 2 – Working increment and CR-02

| Field | Value |
| --- | --- |
| Jira card | HD-70 |
| Date | 2026-12-24 (Thursday), 13:00 |
| Participants | Mehmet Balcı (Service Request Manager, moderator), role-player (IT Manager; student from another project team) |
| Purpose | Show the functions that work on `main` and answer the open points of CR-02 |
| Inputs | Requirements register v0.3; the role-player's message of 2026-12-23 (`cr-02-request-2026-12-23-tr.txt`, stored as received) |
| Status | **Agenda. The answers, findings and decisions are added after the meeting.** |

## 1. Agenda

1. Show the working functions (section 2).
2. Tell the role-player what is not ready and what is left out of this release (section 3).
3. CR-02: confirm the request and ask the open points (section 4).
4. Open feedback (section 5).
5. Read-back of the answers.

## 2. Functions to show

All data is synthetic demo data. The status after each step is the expected result.

| # | Step | Expected result | Requirements |
| --- | --- | --- | --- |
| 1 | A requester creates a ticket: Network, Single user, High | OPEN, P3, response deadline 24 h after creation | SR-01, SR-02, SR-03, SR-07 |
| 2 | A Printer ticket without a location | rejected, the error names the location | SR-01 |
| 3 | The ticket list as requester, technician and IT manager | own tickets; currently assigned tickets; all tickets | SR-11 |
| 4 | An overdue P2 ticket in the IT manager's list | marked as escalated | SR-16 (CR-01) |
| 5 | The IT manager assigns the new Network ticket to a technician who is not qualified for Network | rejected (409, NOT_QUALIFIED), nothing changes | SR-10 |
| 6 | The IT manager assigns it to a technician who is qualified for Network | ASSIGNED | SR-05, SR-10 |
| 7 | Another technician tries to start it | rejected (403), nothing changes | SR-06, NFR-03 |
| 8 | The assigned technician tries to resolve it before starting | rejected (409), nothing changes | SR-05 |
| 9 | The assigned technician starts and resolves it, the requester closes it | IN_PROGRESS, RESOLVED, CLOSED | SR-05, SR-06 |
| 10 | The requester opens the ticket | the status, the assignment and every status change with user and time | UR-02, SR-09 |

## 3. Not ready and left out

| Group | Functions |
| --- | --- |
| In work for this release | Reopening (SR-13), dashboard (SR-12, SR-16 list) |
| Not decided yet | Comments (SR-14) |
| Left out of this release (team decision of 2026-12-21) | Priority override through the API (SR-04), automatic closing (SR-08), category change (SR-15), SLA breach list on the dashboard (SR-12), usability check (NFR-02) |

## 4. CR-02: creating a ticket for another user

What the role-player asked for on 2026-12-23:

- Requesters create tickets for themselves.
- For requests by phone or in person, the IT manager can create a ticket for the user.
- The real user is stored as the requester. The manager who created the ticket is kept in the history.
- Technicians may not create a ticket for another user.
- The required fields and the SLA rules stay the same.

| # | Question | Why it is open |
| --- | --- | --- |
| Q18 | What should happen when a technician has a problem of their own? | The message only covers tickets for another user |
| Q19 | What should happen when the IT manager has a problem of their own? | Not covered by the message |
| Q20 | Who should be able to see who created the ticket? | The message says it is kept in the history, not who sees it |
| Q21 | How important is this change for you: Must, Should or Could? | The priority is needed for the register |

## 5. Open feedback

| # | Question |
| --- | --- |
| Q22 | What is missing or different from what you expected in the functions you saw? |
| Q23 | What do you think about the functions that are left out or not decided yet? Which of them do you need most? |

## 6. Findings and decisions

To be added after the meeting. Each finding gets a requirement ID and an action (no change, register / change log update, or a new Jira card).

## 7. Read-back

To be added after the meeting.
