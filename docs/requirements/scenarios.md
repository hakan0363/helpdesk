# Usage scenarios

| | |
| --- | --- |
| Card | HD-30, HD-82 (own ticket in scenario 2) |
| Owner | Mehmet Balcı (Service Request Manager) |
| Version | 1.1, 2026-12-26 |
| Basis | [Requirements register v0.4](requirements-register.md); behaviour compared with `main` at `129a3b0` |

The scenarios follow the scenario structure of Sommerville, *Software Engineering*, chapter 4: initial assumption, normal flow, what can go wrong, other activities, system state on completion. All people, tickets and times are invented examples. Every rule comes from the register; if a scenario and the register differ, the register is correct and the scenario must be fixed.

There is no login: every user is known by an ID and a role (AD-1 in [architecture-decisions.md](../architecture/architecture-decisions.md)).

| # | Scenario | User requirements |
| --- | --- | --- |
| 1 | [A request is created, solved and closed](#scenario-1-a-request-is-created-solved-and-closed) | UR-01 to UR-05 |
| 2 | [A ticket is assigned and reassigned](#scenario-2-a-ticket-is-assigned-and-reassigned) | UR-03, UR-04 |
| 3 | [A closed ticket is reopened](#scenario-3-a-closed-ticket-is-reopened) | UR-02, UR-05 |

**Not in this release:** automatic closing after 120 hours (SR-08), named in scenario 1 under other activities. The card HD-51 is out of scope.

## Scenario 1: A request is created, solved and closed

**Initial assumption.** A lecturer (the requester) cannot connect to the network in the office. The problem affects only the lecturer. Technician A is qualified for Network and has one active ticket. The request is not recorded anywhere yet.

**Normal flow**

| Step | Who | What happens | Requirements |
| --- | --- | --- | --- |
| 1 | Requester | Creates a ticket at 09:00 with title, description, category Network, impact Single user and urgency High. Location is not required for Network. | UR-01, SR-01 |
| 2 | System | Gives the ticket a unique ID, sets the status to OPEN, records the requester, the creator and the creation time, and derives the priority P3. The response deadline is 09:00 on the next day (24 hours). The creation is the first entry of the history. | SR-02, SR-03, SR-07, SR-09, SR-17 |
| 3 | IT manager | Sees the ticket in the list of all tickets and assigns it to technician A. The status becomes ASSIGNED. | UR-03, SR-05, SR-06, SR-10, SR-11 |
| 4 | Technician A | Sees the ticket in the list and starts work at 10:30. The status becomes IN_PROGRESS. This is the response, and it is before the deadline. | UR-04, SR-05, SR-06, SR-07, SR-11 |
| 5 | Technician A | Repairs the connection and marks the ticket as resolved. The status becomes RESOLVED. | UR-04, SR-05, SR-06 |
| 6 | Requester | Opens the ticket, reads the status and the history, checks the connection and closes the ticket. The status becomes CLOSED and the closing time is stored. | UR-02, UR-05, SR-05, SR-06, SR-11, SR-13 |

**What can go wrong**

| Case | Result | Requirements |
| --- | --- | --- |
| The title is missing, or the category is Printer and no location is given | An error names the field. No ticket is created. | SR-01 |
| Technician A tries to close the ticket instead of the requester | Rejected with HTTP 403. The ticket stays RESOLVED. | SR-06, NFR-03 |
| Another technician tries to start work on the ticket | Rejected with HTTP 403. The ticket stays ASSIGNED. | SR-06, NFR-03 |
| Nobody starts work before the deadline | The ticket is overdue until work starts, and one SLA breach record is stored for this cycle. A P3 ticket is not escalated; a P1 or P2 ticket would be. | SR-07, SR-12, SR-16 |
| The problem is not solved | The requester reopens the ticket instead of closing it (scenario 3). | UR-05, SR-13 |

**Other activities.** The IT manager can watch the number of open tickets, the waiting tickets and the overdue tickets on the dashboard (UR-06, SR-12). Other requesters do not see this ticket (SR-11). If the requester does nothing for 120 hours after step 5, the system closes the ticket (SR-08).

**System state on completion.** The ticket is CLOSED, technician A is still recorded as the assignee, and the closing time is stored. The history shows the creation, the assignment and every status change with the user and the time (SR-09). There is no SLA breach record. The ticket no longer counts as an active ticket of technician A (SR-10).

## Scenario 2: A ticket is assigned and reassigned

**Initial assumption.** A department reports that several users cannot open a program: category Software, impact Group, urgency High, so the priority is P2 with a response deadline of 6 hours (SR-03, SR-07). The ticket is OPEN. Technicians A, B and C are qualified for Software. Technician A already has four active tickets, B has three and C has one. Technician D is qualified only for Network.

**Normal flow**

| Step | Who | What happens | Requirements |
| --- | --- | --- | --- |
| 1 | IT manager | Tries to assign the ticket to technician A. | UR-03, SR-10 |
| 2 | System | Rejects the assignment, because A already has four active tickets (HTTP 409, `CAPACITY_REACHED`). The ticket stays OPEN and has no assignee. | SR-10 |
| 3 | IT manager | Assigns the ticket to technician B, who has three active tickets. The status becomes ASSIGNED, and B now has four. | UR-03, SR-05, SR-06, SR-10 |
| 4 | Technician B | Starts work within the 6 hours. The status becomes IN_PROGRESS. | UR-04, SR-05, SR-06, SR-07 |
| 5 | IT manager | Technician B becomes unavailable, so the IT manager reassigns the ticket to technician C. The status returns to ASSIGNED. The response deadline does not start again. | UR-03, SR-05, SR-06, SR-07, SR-10 |
| 6 | Technician C | Sees the ticket in the list, starts work and later marks it as resolved. The status becomes IN_PROGRESS and then RESOLVED. | UR-04, SR-05, SR-06, SR-11 |

**What can go wrong**

| Case | Result | Requirements |
| --- | --- | --- |
| The IT manager chooses technician D | Rejected with HTTP 409, `NOT_QUALIFIED`. Nothing changes. | SR-10 |
| The requester of the ticket is a technician, and the IT manager chooses this technician | Rejected with HTTP 409, `OWN_TICKET`. Nothing changes; another technician has to solve it. | SR-10 |
| In step 5 the IT manager chooses technician B again | Rejected with HTTP 409, `SAME_TECHNICIAN`. Status, assignee and history are unchanged. It does not count as a capacity breach. | SR-10 |
| A technician tries to assign the ticket to themselves | Rejected with HTTP 403. Nothing changes. | SR-06, SR-10, NFR-03 |
| The IT manager tries to reassign the ticket after it is RESOLVED | Rejected with HTTP 409, `INVALID_STATUS_TRANSITION`. Nothing changes. | SR-05 |
| Nobody starts work within 6 hours | The ticket is overdue and, because it is P2, also escalated. The IT manager sees it in the list of escalated tickets. | SR-07, SR-12, SR-16 |

**Other activities.** The dashboard shows the number of active tickets per technician, which helps the IT manager to choose (UR-06, SR-12). After step 5 the ticket is a waiting ticket again, and its waiting time still counts from its creation (SR-12). Technician B no longer sees the ticket (SR-11).

**System state on completion.** The ticket is RESOLVED, technician C is the assignee, and the ticket waits for the requester. The history shows both assignments and every status change (SR-09); the rejected attempts changed nothing and are not in the history. RESOLVED tickets are not active, so technician C is back to one active ticket and technician B to three (SR-10).

## Scenario 3: A closed ticket is reopened

**Initial assumption.** A staff member (the requester) has a ticket with category Hardware, a location and priority P3. Technician A works on it; the status is IN_PROGRESS. The ticket was never reopened.

**Normal flow**

| Step | Who | What happens | Requirements |
| --- | --- | --- | --- |
| 1 | Requester | Adds the comment that the problem appears only after a restart. The status and the response deadline do not change. | SR-14 |
| 2 | Technician A | Reads the comment, answers with a comment about the work done and marks the ticket as resolved. | UR-04, SR-05, SR-06, SR-14 |
| 3 | Requester | Closes the ticket. The closing time is stored. | UR-05, SR-05, SR-06 |
| 4 | Requester | Three days later the problem is back. The requester reopens the ticket; 72 hours is within the limit of 240 hours. | UR-05, SR-06, SR-13 |
| 5 | System | Sets the status to REOPENED, removes the assignee, raises the reopen count to 1 and starts a new response cycle of 24 hours (P3). | SR-05, SR-07, SR-13 |
| 6 | Requester | Adds a comment that describes what happened. Comments are possible again, because the ticket is no longer CLOSED. | SR-14 |
| 7 | IT manager | Reads the comments and assigns the ticket to technician A again. The rules for qualification and active tickets apply as for every assignment. | UR-03, SR-05, SR-10, SR-14 |
| 8 | Technician A | Starts work before the new deadline, replaces the broken part and marks the ticket as resolved. | UR-04, SR-05, SR-06, SR-07 |
| 9 | Requester | Checks the device and closes the ticket. | UR-02, UR-05, SR-05, SR-06 |

**What can go wrong**

| Case | Result | Requirements |
| --- | --- | --- |
| The requester reopens exactly 240 hours after closing | Accepted; the limit is inclusive. | SR-13 |
| The requester reopens later than 240 hours after closing | Rejected with HTTP 409, `WINDOW_EXPIRED`. The ticket stays CLOSED; the requester creates a new ticket. | SR-13, UR-01 |
| The ticket was already reopened twice | Rejected with HTTP 409, `LIMIT_REACHED`. Reopens from RESOLVED and from CLOSED count together. | SR-13 |
| Another user, for example the technician or the IT manager, tries to reopen the ticket | Rejected with HTTP 403. Nothing changes. | SR-06, SR-13, NFR-03 |
| Someone who may comment adds a comment while the ticket is CLOSED | Rejected with HTTP 409, `TICKET_CLOSED`. No comment is stored. | SR-14 |
| A comment is empty, contains only spaces or is longer than 1000 characters | Rejected with HTTP 400 and an error message. No comment is stored. | SR-14 |

**Other activities.** Between steps 5 and 7 the ticket has no assignee: only the requester and the IT manager see it, and technician A cannot read its comments (SR-11, SR-14). It is a waiting ticket, and its waiting time counts from the reopen (SR-12). If the new deadline is missed, this cycle gets its own SLA breach record; records of the first cycle are kept (SR-07).

**System state on completion.** The ticket is CLOSED with a new closing time and a reopen count of 1, so it can be reopened once more within 240 hours (SR-13). Technician A is the assignee. All comments are kept with their author and time (SR-14). The history shows both cycles: every assignment, the removal of the assignee at the reopen and every status change (SR-09).
