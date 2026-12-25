# First Stories for the Ready Column — v0.2

Values confirmed by the role-player in Interview 01 (2026-12-03) and customer review 1 (2026-12-07); validated by the team in HD-32 (baseline v0.2). The criteria below are the ones in the Jira cards.

For the first replenishment with İsmail. Ready WIP limit is 6, so these six fill it. Jira keys are the real keys (HD-5 to HD-10); the cards are in the Backlog until replenishment. Values used: 4 active tickets, P2 6 h, 2 reopens within 240 h, auto-close after 120 h. If the team validation changes a value, update the criteria **before** the card moves to Ready.

Suggested pull order: HD-5 → HD-7 → HD-6 → HD-8 → HD-9 → HD-10 (creation and the lifecycle come first; the other rules build on them).

---

### HD-5 Create a ticket
**Requirements:** UR-01, SR-01, SR-02, SR-03
As a requester, I want to submit a service request so that IT knows about my problem.

- Given all required fields with impact "Single user" and urgency "High", when the requester submits, then a ticket is created with a new ID, status OPEN and priority P3.
- Given the category is missing, when the requester submits, then the request is rejected with an error on `category` and no ticket is stored.

### HD-6 Assign a ticket · TDD: Tufan
**Requirements:** UR-03, SR-10
As the IT manager, I want to assign a ticket to a qualified technician so that someone owns it.

- Given an OPEN network ticket and a technician qualified for network with 3 active tickets, when the manager assigns it, then the status becomes ASSIGNED and the technician is recorded.
- Given the technician already holds 4 active tickets, when the manager assigns another, then the assignment is rejected and the ticket stays OPEN and unassigned.
- Given the technician is not qualified for the category, when the manager assigns it, then it is rejected with no change.
- Given an ASSIGNED ticket held by technician A, who has 4 active tickets, when the manager reassigns it to technician A, then it is rejected as a same-technician reassignment (not as a capacity breach) and the status, assignee and assignment history are unchanged (F7).

### HD-7 Enforce valid status transitions · TDD: İsmail
**Requirements:** SR-05, SR-09, SR-15
As the IT manager, I want tickets to follow a fixed lifecycle so that no ticket skips handling.

- Given an OPEN ticket, when anyone tries to set it to CLOSED, then the change is rejected and the status stays OPEN.
- Given an IN_PROGRESS ticket, when the assigned technician sets RESOLVED, then the status becomes RESOLVED and a history entry is stored.
- Given an ASSIGNED ticket, when it is reassigned to another technician, then the transition ASSIGNED to ASSIGNED is allowed, the status stays ASSIGNED and the change is not rejected as "no change".
- Given an IN_PROGRESS ticket, when it is reassigned, then the transition IN_PROGRESS to ASSIGNED is allowed and the status becomes ASSIGNED.

### HD-8 Enforce who may change status · TDD: Mehmet
**Requirements:** SR-06, SR-10, SR-15, NFR-03
As a requester, I want only the right people to resolve or close my ticket so that it is not closed without my agreement.

- Given a ticket assigned to technician A, when technician B tries to set IN_PROGRESS, then the change is rejected and the status is unchanged.
- Given a RESOLVED ticket, when the technician tries to set CLOSED, then it is rejected; when the requester sets CLOSED, then it becomes CLOSED.
- Given a REOPENED ticket, when a technician tries to set ASSIGNED, then it is rejected; when the IT manager assigns it, then it becomes ASSIGNED.
- Given a CLOSED ticket opened by requester X, when requester Y tries to reopen it, then it is rejected and the status is unchanged.
- Given an ASSIGNED ticket, when a technician tries to reassign it to another technician, then it is rejected and the assignee is unchanged; only the IT manager may reassign.
- Given an OPEN ticket, when a technician tries to assign it to themselves, then it is rejected and the ticket stays OPEN and unassigned (self-assignment, SR-10).

Note: SYSTEM auto-close (SR-08) is the only close action not done by the requester.

### HD-9 Mark overdue tickets · TDD: İbrahim
**Requirements:** SR-07
As the IT manager, I want tickets that missed their response deadline to be flagged so that I can act on them.

- Given a P2 ticket created at 10:00 and still ASSIGNED, when the clock reads 16:00:00, then it is not overdue; at 16:00:01 it is overdue.
- Given a P2 ticket created at 10:00 that moved to IN_PROGRESS at 15:59, when the clock reads 17:00, then it is not overdue.

### HD-10 Reopen a ticket · TDD: Ahmet Hakan
**Requirements:** UR-05, SR-13
As a requester, I want to reopen a ticket if the problem comes back so that I do not need a new request.

- Given a ticket closed 6 days ago and reopened once before, when the requester reopens it, then the status becomes REOPENED and the reopen count is 2.
- Given a ticket already reopened 2 times, when the requester tries again, then it is rejected and the status is unchanged.
- Given a ticket closed 240 h 0 min 1 s ago, when the requester tries to reopen it, then it is rejected.

## Additional acceptance criteria before Ready
- HD-5: Given a Hardware or Printer ticket without location, reject with an error on `location` and no record. Given a Network ticket without location, create it.
- HD-6: Given an unassigned REOPENED ticket, do not count it against a technician. Given an IN_PROGRESS ticket and a second qualified technician with 3 active tickets, when the manager reassigns it, then the status becomes ASSIGNED, the new technician is recorded and the change is stored in the history. Given the second technician holds 4 active tickets, the reassignment is rejected with no change.
- HD-9: Given a reopened P2 ticket, restart the six-hour clock at reopen. Given a P3 ticket created at 10:00 and not yet IN_PROGRESS, when the manager changes it to P2 at 12:00, then the deadline becomes 16:00 (from creation, not from the change). Given the ticket was already IN_PROGRESS, a priority change does not mark it overdue or restart the deadline.
- HD-10: Exactly 240 h after closure is allowed if the count is below two; one second later is rejected. Successful reopening clears the assignee.

## Added after customer review 1 (HD-25, 2026-12-07)
Copied to the Jira cards on 2026-12-07.
- HD-7: Given an ASSIGNED or IN_PROGRESS ticket, when the transition to OPEN is requested as the result of a category change (SR-15), then it is allowed, the status becomes OPEN and the change is stored in the history. Given an ASSIGNED or IN_PROGRESS ticket, when the transition to OPEN is requested for any other reason, then it is rejected and the status is unchanged.
- HD-8: Given an IN_PROGRESS ticket assigned to technician A, when technician A or the requester tries to move it back to OPEN, then it is rejected and the status and assignee are unchanged; only the IT manager may do this, through a category change (SR-15). Given a RESOLVED ticket, when the assigned technician tries to reopen it, then it is rejected and the status is unchanged; when the original requester reopens it, then it becomes REOPENED.
- HD-10: Given a RESOLVED ticket that was never reopened, when the requester reopens it, then the status becomes REOPENED, the reopen count is 1 and the assignee is cleared. Given a ticket reopened once from RESOLVED and once from CLOSED, when the requester tries to reopen it again, then it is rejected and the status is unchanged (the limit of 2 is shared, SR-13).

Later backlog cards: comments (SR-14, HD-33), category change (SR-15, HD-34), SLA breach record (SR-07, HD-35), dashboard (SR-12, HD-36 and HD-37). No card of their own yet: the 120 h auto-close (SR-08; HD-8 only names SYSTEM as the actor), scoped read access (SR-11), override history (SR-04).

## Added with CR-01 (HD-58, 2026-12-21)

### Escalate overdue P1 and P2 tickets · TDD: İbrahim
**Requirements:** SR-16 (with SR-03, SR-04, SR-07, SR-12)
As the IT manager, I want P1 and P2 tickets that miss their response deadline to be marked as escalated so that critical requests are not overlooked.

- Given a P1 ticket created at 09:00 that has not entered IN_PROGRESS, when the time is exactly 10:00:00, then it is not escalated; at 10:00:01 it is escalated.
- Given a P2 ticket that has not entered IN_PROGRESS, when 6 hours and 1 second have passed since creation, then it is escalated.
- Given a P3 or P4 ticket past its response deadline, then it is not escalated and stays in the overdue list (SR-12).
- Given a ticket is escalated, then its priority, status, assignee, response cycle start and response deadline are unchanged.
- Given an escalated ticket, when it enters IN_PROGRESS, then the mark is removed and the escalation record is kept.
- Given an escalated P2 ticket, when its priority is lowered to P3, then the mark is removed and the escalation record is kept.
- Given a P3 ticket waiting for 10 hours, when its priority is raised to P2, then it is escalated immediately and the start of the response cycle does not change.
- Given an escalated P1 ticket waiting for 2 hours, when its priority is lowered to P2, then the mark is removed; if it is still not IN_PROGRESS after 6 hours and 1 second from the cycle start, it is marked again and no second escalation record is stored.
- Given a P1 ticket whose response deadline passed at 10:00:00 and that was not evaluated since, when it enters IN_PROGRESS at 10:05, then one escalation record is stored and the ticket is not marked.
- Given an overdue P2 ticket that was not evaluated since its deadline, when its priority is lowered to P3, then one escalation record is stored and the ticket is not marked.
- Given an escalated ticket that is resolved and reopened, when the new response deadline of the new cycle passes, then it can be escalated again and a new record is stored; earlier records are kept.
- Given several escalated tickets, when the IT manager opens the escalated list, then P1 tickets come before P2 tickets, and within each priority the ticket longest past its deadline comes first.
- Given an escalated ticket, when its assigned technician views it, then the escalation mark is shown.
- Escalation is set and removed by the system, without manager approval; there is no manual escalate or cancel.
- All time checks use the shared Clock (AD-3) and are tested with a controlled clock.

Notes: Priority override has no API in this release (SR-04, HD-50 out of scope), so the override criteria are tested at domain or service level. The escalated list and the technician's view need the dashboard (HD-36) and role-scoped reads (HD-49, AD-1); if those are not merged, the service that returns the list in this order and the mark on the ticket are tested directly and the API part is recorded as a limitation.

## Added with CR-02 (HD-72, 2026-12-24)

The change is built in two cards, so that the first part can be merged before the code freeze (proposed by İsmail Esat Uluöz).

### HD-73 Create a ticket for another user and record its creator
**Requirements:** SR-17 (with UR-02, SR-02, SR-09, NFR-03)
As the IT manager, I want to create a ticket for a user who calls or comes in person so that the request is not lost.

- Given a requester, a technician or the IT manager, when they create a ticket without `forUserId` or with their own ID in it, then they are stored as the requester and as the creator.
- Given the IT manager, when they create a ticket with `forUserId` X, then X is stored as the requester and the IT manager as the creator; the status is OPEN and the priority and the response deadline follow the same rules as for every ticket.
- Given a requester or a technician, when they send another user's ID in `forUserId`, then the response is 403 and no ticket is stored, also when a mandatory field is missing (403 comes before the field errors).
- Given the IT manager creates a ticket for user X without a mandatory field, then the response is 400 with that field and no ticket is stored.
- Given a blank `forUserId`, then the response is 400 with the field name `forUserId` and no ticket is stored.
- A body with `requesterId` still returns 400 (HD-69).
- Given a new ticket, when its requester, its assigned technician or the IT manager opens it, then they see the requester and the creator, and the first history entry shows when and by whom it was created.
- Tickets that existed before this change, and the demo seed tickets, also have a creator and a creation entry with their original creation time.

Notes: There is no user table, so the system does not check whether user X exists. Agreed with Tufan on 2026-12-24: the field name is `forUserId`; the ticket stores the ID and the role of its creator; the creation entry (`CREATION`) is not written to `ticket_history` but built from the creator and the creation time of the ticket when the history is read; for tickets that existed before this change, creator = requester. The migration takes the first free number at merge time.

### HD-74 Apply the requester rules to technicians and the IT manager
**Requirements:** SR-06, SR-10, SR-11, SR-13 (CR-02 parts), SR-17, NFR-03
As a technician or the IT manager with a problem of my own, I want to be treated as the requester of my ticket so that I can follow and close it and another person works on it.

- For closing and reopening, the requester is recognised by the user ID (`X-Actor-Id` equals the stored requester), not by the role. A user with another ID gets 403 for every role and the status is unchanged.
- Given a RESOLVED ticket that the IT manager created for user X, when the IT manager tries to close or reopen it, then the response is 403 and the status is unchanged; when X closes it, then it becomes CLOSED.
- Given a RESOLVED ticket whose requester is a technician or the IT manager, when this user closes it with their own role, then it becomes CLOSED; when they reopen it, then it becomes REOPENED (within the limits of SR-13).
- Given a ticket whose requester is technician A and that is assigned to technician B, when A lists or opens their tickets, then A sees this ticket.
- Given an OPEN ticket whose requester is technician A, who is qualified and has fewer than four active tickets, when the IT manager assigns it to A, then the response is 409 with the reason `OWN_TICKET` and the ticket stays OPEN and unassigned.
- Given an ASSIGNED or IN_PROGRESS ticket of technician B whose requester is technician A, when the IT manager reassigns it to A, then the response is 409 with the reason `OWN_TICKET` and the status, the assignee and the history are unchanged.

Notes: HD-74 starts after HD-73. Today `StatusChangePermission` also asks for the role `REQUESTER` when a ticket is closed or reopened; HD-74 removes this role check, test first. If the reopen endpoint (HD-64) is not on `main` yet, the reopen criteria are tested on `StatusChangePermission`. Agreed with Tufan on 2026-12-24: every user sends their own role when closing, and the reason value is `OWN_TICKET`.
