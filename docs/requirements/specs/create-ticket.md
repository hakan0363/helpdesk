# Form-based specification: Create ticket

| | |
| --- | --- |
| Card | HD-29, HD-72 (CR-02) |
| Requirement | SR-01, SR-02, SR-03, SR-07 (Must); SR-17 (Should) |
| Source | Requirements register v0.4: document analysis (UIUC, Duke, Alaska); Interview 01 (answer 3, F2, F6); customer review 2 (F15 to F19, CR-02) |
| Version | 1.1, 2026-12-24 (SR-17 added) |
| State | Implemented on `main`, including SR-17 (creating for another user, the stored creator, the creation entry in the history, HD-73). The creation entry is built from the stored creator and creation time when the ticket is read, not stored as a history row (agreed with Tufan Sengel on 2026-12-24) |

| Field | Specification |
| --- | --- |
| **Function** | Create ticket |
| **Description** | Records a service request as a new ticket, for the acting user or, by the IT manager, for another user, derives its priority and starts its response deadline, so that no request is lost and the requester gets a ticket number. |
| **Inputs** | Acting user (ID and role). Another user as requester: only the IT manager may give one; without it, the acting user is the requester (SR-17). Required: title, description, category (Network, Account, Hardware, Software, Printer, Other), impact (Many users, Group, Single user), urgency (High, Medium, Low). Location: required when the category is Hardware or Printer, otherwise optional. Phone: optional. Creation time (shared clock, AD-3). |
| **Source** | The acting user, through `POST /api/tickets` with the actor headers (AD-1); the shared clock. The acting user gives impact and urgency, not the priority. |
| **Outputs** | Success: ticket ID, status OPEN, priority, creation time and response deadline. Invalid input: an error that names the field. Ticket for another user by a requester or a technician: rejected as not permitted (HTTP 403). |
| **Destination** | The new ticket in the database; its creation entry in the ticket history; the response to the acting user. |
| **Action** | 1. Determine the requester (SR-17): the acting user, or the other user given by the IT manager. If a requester or a technician gives another user, reject the request and stop; nothing is stored. 2. Check the input (SR-01): every required field is present and not blank, and category, impact and urgency are supported values. 3. If the category is Hardware or Printer, check that the location is present and not blank. 4. If a check fails, return the error for the field and stop; nothing is stored. 5. Derive the priority from impact and urgency with the table below (SR-03). 6. Assign a unique ticket ID, set the status to OPEN and record the requester, the creator (the acting user) and the creation time (SR-02, SR-17). 7. Set the response deadline to the creation time plus the target of the priority: P1 1 h, P2 6 h, P3 24 h, P4 72 h, calendar hours (SR-07). 8. Store the ticket with its creation entry in the history (SR-09) and return the outputs. |
| **Requirements** | SR-01 (required fields); SR-02 (values set on creation); SR-03 (priority); SR-07 (response deadline); SR-09 (creation entry in the history); SR-17 (ticket for oneself or for another user); NFR-03 (403 when not permitted); UR-01 (submit a request and receive a ticket number). |
| **Pre-condition** | None for the ticket: it does not exist before this function. The acting user is known by an ID and a role; there is no login (AD-1). |
| **Post-condition** | Success: exactly one new ticket exists, with a unique ID, status OPEN, the requester, the creator, the creation time, the derived priority and a response deadline, and without an assignee. Its first history entry shows the creator and the time. Invalid or not permitted input: no ticket is created. |
| **Side effects** | The first response cycle of the ticket starts at the creation time (SR-07). From then on the ticket can become overdue and, if it is P1 or P2, escalated ([Escalate ticket](escalate-ticket.md)). The rights to close and to reopen belong to the requester, not to the creator (SR-06, SR-13), and the ticket can never be assigned to its own requester (SR-10). |

## Priority table (SR-03)

| Impact \ Urgency | High | Medium | Low |
| --- | --- | --- | --- |
| Many users (department, lab) | P1 | P2 | P3 |
| Group (several users) | P2 | P3 | P3 |
| Single user | P3 | P4 | P4 |

## Boundary and examples

| Case | Result |
| --- | --- |
| Network, Many users, Medium, created at 10:00, no location and no phone | created: OPEN, P2, response deadline 16:00 |
| Hardware with location "Lab A" | created |
| Printer without a location | rejected with an error for location; no ticket |
| Hardware with a location of spaces only | rejected with an error for location; no ticket |
| No title | rejected with an error for title; no ticket |
| Category that is not in the list | rejected with an error for category; no ticket |
| Technician A creates a ticket for themselves | created; A is the requester and the creator |
| IT manager creates a ticket for user X | created; X is the requester, the IT manager is the creator |
| IT manager creates a Printer ticket for user X without a location | rejected with an error for location; no ticket |
| Requester or technician creates a ticket for user X | rejected with HTTP 403; no ticket |
