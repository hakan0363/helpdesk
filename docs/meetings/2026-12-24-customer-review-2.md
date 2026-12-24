# Customer Review 2 – Working increment and CR-02

| Field | Value |
| --- | --- |
| Jira card | HD-70 |
| Date | 2026-12-24 (Thursday), 13:00 |
| Medium | Written: screenshots of the working functions and the questions are sent as messages; the role-player answers in writing |
| Participants | Mehmet Balcı (Service Request Manager, moderator), role-player (IT Manager; student from another project team) |
| Purpose | Show the functions that work on `main` and answer the open points of CR-02 |
| Inputs | Requirements register v0.3; the role-player's message of 2026-12-23 (`cr-02-request-2026-12-23-tr.txt`, stored as received) |
| Status | **Done. Answers and read-back received; findings in section 6, read-back in section 7.** |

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

Source: the role-player's written answers of 2026-12-24 (`customer-review-02-answers-tr.txt`). Answers 1 to 6 belong to Q18 to Q23. The numbering continues after F14 of customer review 1.

| # | Finding | Requirement ID | Decision | Action | Owner |
| --- | --- | --- | --- | --- | --- |
| F15 | Q18 (answer 1): a technician may create a ticket for a problem of their own, as its requester. This ticket cannot be assigned to the same technician; another technician works on it. | SR-06, SR-10, UR-01 | New rule, part of CR-02 | Register, SRS and change log | Mehmet |
| F16 | Q19 (answer 2): the IT manager may also create a ticket for a problem of their own, assign it to a suitable technician and confirm the solution as its requester. | SR-06, SR-10, UR-01 | Part of CR-02 | Register, SRS and change log | Mehmet |
| F17 | Q20 (answer 3): the requester, the assigned technician and the IT manager can see who created the ticket. The real requester and the creator are stored separately. | SR-02, SR-09, SR-11 | Part of CR-02 | Register, SRS and change log | Mehmet |
| F18 | Q21 (answer 4): Should. It keeps phone requests from being lost, but it is not needed for the core workflow. | CR-02 | Priority of CR-02 is Should | Register | Mehmet |
| F19 | Q22 (answer 5): the functions shown match the expectations; the rejection of unauthorized actions is named as good. The ticket history should also show when the ticket was created and by whom. | UR-02, SR-09 | Shown functions confirmed; the creation entry is part of CR-02 | Register, SRS and change log | Mehmet |
| F20 | Q23 (answer 6): the list of missed response times is needed most, because escalation covers only P1 and P2. The IT manager wants to follow all delays, P3 and P4 included, and past SLA breaches. | SR-07, SR-12 | No new value: SR-12 already asks for the overdue list and the breach list for every priority. The breach list (HD-37) was left out on 2026-12-21; to be decided by the team again | Team decision on HD-37 | Mehmet |
| F21 | Q23 (answer 6): comments are the second priority. | SR-14 | Input for the open decision on HD-33 | Flow review 2, 2026-12-25 | Mehmet |

## 7. Read-back

2026-12-24, in writing (`customer-review-02-readback-tr.txt`, stored as received). The summary below was sent back to the role-player.

| # | Point | Result |
| --- | --- | --- |
| 1 | A technician may create a ticket for a problem of their own, as its requester. It cannot be assigned to this technician, also not by a later reassignment (F15) | Confirmed |
| 2 | The IT manager may create a ticket for themselves or for a user. For their own ticket they assign a suitable technician and close it as the requester (F16) | Confirmed |
| 3 | A technician may not create a ticket for another user (message of 2026-12-23) | Confirmed |
| 4 | The requester and the creator are stored separately; the requester, the assigned technician and the IT manager see both (F17) | Confirmed |
| 5 | The first entry in the history of every ticket shows when and by whom it was created (F19) | Confirmed |
| 6 | The priority is Should (F18) | Confirmed |

The role-player added one point: when the IT manager creates a ticket for a user, the right to close and to reopen it stays with the real requester. This is the rule of SR-06 and SR-13, so it needs no new value; it is named in CR-02.

Result: read-back confirmed. Open points for the team: the breach list (HD-37, F20) and comments (HD-33, F21).
