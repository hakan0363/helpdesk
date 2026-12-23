# Form-based specification: Create ticket

| | |
| --- | --- |
| Card | HD-29 |
| Requirement | SR-01, SR-02, SR-03 (Must) |
| Source | Requirements register v0.3: document analysis (UIUC, Duke, Alaska); Interview 01 (answer 3, F2, F6) |
| Version | 1.0, 2026-12-23 |

| Field | Specification |
| --- | --- |
| **Function** | Create ticket |
| **Description** | Records a service request of a requester as a new ticket, derives its priority and starts its response deadline, so that no request is lost and the requester gets a ticket number. |
| **Inputs** | Requester. Required: title, description, category (Network, Account, Hardware, Software, Printer, Other), impact (Many users, Group, Single user), urgency (High, Medium, Low). Location: required when the category is Hardware or Printer, otherwise optional. Phone: optional. Creation time (shared clock, AD-3). |
| **Source** | The requester, through `POST /api/tickets`; the shared clock. The requester gives impact and urgency, not the priority. |
| **Outputs** | Success: ticket ID, status OPEN, priority, creation time and response deadline. Invalid input: an error that names the field. |
| **Destination** | The new ticket in the database; the response to the requester. |
| **Action** | 1. Check the input (SR-01): the requester and every required field are present and not blank, and category, impact and urgency are supported values. 2. If the category is Hardware or Printer, check that the location is present and not blank. 3. If a check fails, return the error for the field and stop; nothing is stored. 4. Derive the priority from impact and urgency with the table below (SR-03). 5. Assign a unique ticket ID, set the status to OPEN and record the requester and the creation time (SR-02). 6. Set the response deadline to the creation time plus the target of the priority: P1 1 h, P2 6 h, P3 24 h, P4 72 h, calendar hours (SR-07). 7. Store the ticket and return the outputs. |
| **Requirements** | SR-01 (required fields); SR-02 (values set on creation); SR-03 (priority); SR-07 (response deadline); UR-01 (submit a request and receive a ticket number). |
| **Pre-condition** | None for the ticket: it does not exist before this function. The requester is known by an ID; there is no login (AD-1). |
| **Post-condition** | Success: exactly one new ticket exists, with a unique ID, status OPEN, the requester, the creation time, the derived priority and a response deadline, and without an assignee. Invalid input: no ticket is created. |
| **Side effects** | The first response cycle of the ticket starts at the creation time (SR-07). From then on the ticket can become overdue and, if it is P1 or P2, escalated ([Escalate ticket](escalate-ticket.md)). |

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
