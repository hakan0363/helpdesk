# First Stories for the Ready Column

> **Superseded by `ready-stories-v0.2-proposed.md`.** Kept only as the v0.1 record. The keys HD-1 to HD-6 below were placeholders written before the Jira cards existed; they are **not** the real Jira cards. Mapping: HD-1 → HD-5 (Create), HD-2 → HD-6 (Assign), HD-3 → HD-7 (Transitions), HD-4 → HD-8 (Who may change status), HD-5 → HD-9 (Overdue), HD-6 → HD-10 (Reopen). Use the v0.2 file and the real keys for tracing.

For the first replenishment with İsmail. Ready WIP limit is 6, so these six fill it. Jira keys are placeholders until the cards exist. If Interview 01 changes a value (5 tickets, 4 h, 2 reopens, 7 days), update the criteria **before** the card moves to Ready.

Suggested pull order: HD-1 → HD-3 → HD-2 → HD-4 → HD-5 → HD-6 (creation and the lifecycle come first; the other rules build on them).

---

### HD-1 Create a ticket
**Requirements:** UR-01, SR-01, SR-02, SR-03
As a requester, I want to submit a service request so that IT knows about my problem.

- Given all required fields with impact "Single user" and urgency "High", when the requester submits, then a ticket is created with a new ID, status OPEN and priority P3.
- Given the category is missing, when the requester submits, then the request is rejected with an error on `category` and no ticket is stored.

### HD-2 Assign a ticket · TDD: Tufan
**Requirements:** UR-03, SR-10
As the IT manager, I want to assign a ticket to a qualified technician so that someone owns it.

- Given an OPEN network ticket and a technician qualified for network with 4 active tickets, when the manager assigns it, then the status becomes ASSIGNED and the technician is recorded.
- Given the technician already holds 5 active tickets, when the manager assigns another, then the assignment is rejected and the ticket stays OPEN and unassigned.
- Given the technician is not qualified for the category, when the manager assigns it, then it is rejected with no change.

### HD-3 Enforce valid status transitions · TDD: İsmail
**Requirements:** SR-05, SR-09
As the IT manager, I want tickets to follow a fixed lifecycle so that no ticket skips handling.

- Given an OPEN ticket, when anyone tries to set it to CLOSED, then the change is rejected and the status stays OPEN.
- Given an IN_PROGRESS ticket, when the assigned technician sets RESOLVED, then the status becomes RESOLVED and a history entry is stored.

### HD-4 Enforce who may change status · TDD: Mehmet
**Requirements:** SR-06, NFR-03
As a requester, I want only the right people to resolve or close my ticket so that it is not closed without my agreement.

- Given a ticket assigned to technician A, when technician B tries to set IN_PROGRESS, then the change is rejected and the status is unchanged.
- Given a RESOLVED ticket, when the technician tries to set CLOSED, then it is rejected; when the requester sets CLOSED, then it becomes CLOSED.
- Given a REOPENED ticket, when a technician tries to set ASSIGNED, then it is rejected; when the IT manager assigns it, then it becomes ASSIGNED.

### HD-5 Mark overdue tickets · TDD: İbrahim
**Requirements:** SR-07
As the IT manager, I want tickets that missed their response deadline to be flagged so that I can act on them.

- Given a P2 ticket created at 10:00 and still ASSIGNED, when the clock reads 14:00:00, then it is not overdue; at 14:00:01 it is overdue.
- Given a P2 ticket created at 10:00 that moved to IN_PROGRESS at 13:59, when the clock reads 15:00, then it is not overdue.

### HD-6 Reopen a ticket · TDD: Ahmet Hakan
**Requirements:** UR-05, SR-13
As a requester, I want to reopen a ticket if the problem comes back so that I do not need a new request.

- Given a ticket closed 6 days ago and reopened once before, when the requester reopens it, then the status becomes REOPENED and the reopen count is 2.
- Given a ticket already reopened 2 times, when the requester tries again, then it is rejected and the status is unchanged.
- Given a ticket closed 8 days ago, when the requester tries to reopen it, then it is rejected.
