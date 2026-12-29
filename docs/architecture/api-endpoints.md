# API Endpoint List

| | |
|---|---|
| Card | HD-56, HD-88 (state of v1.0); each endpoint card updates its own row |
| Owner | Tufan Sengel (Architecture & Design Lead) |
| Status | Accepted in review (PR #38, merged 2026-12-21) |
| Date | 2026-12-17, updated 2026-12-28 |
| Code checked | `main` at `70ae3ec` |

The REST API of the help desk. "Implemented" means the endpoint is on `main`. "Not in v1.0" lists functions with a requirement and a card, but without an endpoint. When an endpoint is added or changed, its row is updated in the same pull request.

## Common rules

| Topic | Rule | Source |
|---|---|---|
| Base path | `/api` | – |
| Format | JSON request and response bodies | – |
| Actor | Ticket-changing requests and role-scoped reads send `X-Actor-Id` and `X-Actor-Role` (`REQUESTER`, `TECHNICIAN`, `IT_MANAGER`). `ActorHeaders.read` validates both headers (HD-49). | [AD-1](architecture-decisions.md) |
| 400 | Invalid input: `{"errors": {"<field>": "<message>"}}` (`FieldErrors`). A missing actor header or an unknown role uses the same body with the header name as the field. | SR-01, AD-1 |
| 403 | The actor's role may not do this action, or the role is valid but the actor has no access to this ticket (not its requester, not its current technician, not the IT manager); nothing changes. A list request leaves such tickets out instead. | SR-06, SR-11, SR-14, NFR-03 |
| 404 | The ticket id does not exist, or for an assignment the technician id does not exist. | – |
| 409 | The request is valid and allowed for the role, but a business rule rejects it (for example a forbidden transition or an assignment rule); nothing changes. The body names the rule: `{"reason": "<REASON>"}`. | SR-05, SR-10 |

## Implemented

| Method | Path | Purpose | Role (SR-06) | Success | Errors | Card |
|---|---|---|---|---|---|---|
| `POST` | `/api/tickets` | Create a ticket; priority and response deadline are derived | Every role creates a ticket for itself (the `X-Actor-Id` value, HD-69); only the IT manager may name another user in `forUserId` (HD-73) | `201` with `id`, `status` (`OPEN`), `priority`, `createdAt`, `responseDeadlineAt` | `400` `FieldErrors` for a missing or invalid field, including an unsupported `category`, `impact` or `urgency` value; a missing or invalid actor header; `requesterId` in the body; a blank `forUserId`. `403` when a requester or a technician names another user in `forUserId` | HD-5, HD-41, HD-73 (SR-01, SR-02, SR-03, SR-07, SR-17) |
| `GET` | `/api/tickets` | List visible tickets, newest first (optional `status`, `page`, `size`) | Requesters see their own tickets; technicians see the tickets currently assigned to them and the tickets of which they are the requester; the IT manager sees all | `200` JSON array of summaries, empty when none are visible | `400` invalid actor headers or query fields | HD-49, HD-52, HD-74 (SR-11, SR-16, NFR-01) |
| `GET` | `/api/tickets/{id}` | Read one ticket and its history | Same scope as the list | `200` summary fields plus `requesterId`, `creator` (`id`, `role`), `description` and `history` in chronological order; the first history entry is `CREATION` | `400` invalid headers or UUID, `403` outside scope, `404` unknown ticket | HD-49, HD-73, HD-74 (UR-02, SR-09, SR-11, SR-16, SR-17) |
| `POST` | `/api/tickets/{id}/status` | Start work, resolve or close a ticket; body `{"status": "IN_PROGRESS"}`, `RESOLVED` or `CLOSED` | Assigned technician starts and resolves; original requester closes (recognised by the user ID, with any role) | `200` with `id` and `status`; closing stores the closing time | `400` (missing, unknown or other `status`, actor headers); `403` (not permitted by SR-06); `404`; `409` `{"reason": "INVALID_STATUS_TRANSITION"}` (transition not allowed) | HD-57, HD-74 (SR-05, SR-06, NFR-03) |
| `POST` | `/api/tickets/{id}/assignment` | Assign or reassign a ticket to a technician; body `{"technicianId": "..."}` | IT manager | `200` with `id`, `status` and `assigneeId`; the history gets an `ASSIGNMENT` entry, and a `STATUS` entry if the status changed | `400` (missing or blank `technicianId`, actor headers); `403` (not the IT manager); `404` (ticket or technician); `409` with `reason` `INVALID_STATUS_TRANSITION` (ticket `RESOLVED` or `CLOSED`), `OWN_TICKET` (the technician is the requester of the ticket), `SAME_TECHNICIAN`, `NOT_QUALIFIED` or `CAPACITY_REACHED` (four active tickets by default) | HD-62, HD-74 (SR-10, SR-05, SR-06, SR-09, NFR-03) |
| `POST` | `/api/tickets/{id}/reopen` | Reopen a resolved or closed ticket; no body | Original requester (recognised by the user ID, with any role) | `200` with `id` and `status`; the assignee and the closing time are cleared, a new response deadline starts, and the history gets a `STATUS` entry, and an `ASSIGNMENT` entry if the ticket had a technician | `400` (actor headers); `403` (not the original requester); `404`; `409` with `reason` `LIMIT_REACHED` (already reopened twice), `WINDOW_EXPIRED` (more than 240 hours after closing) or `INVALID_STATUS_TRANSITION` (ticket not `RESOLVED` or `CLOSED`) | HD-64, HD-74 (SR-13, SR-05, SR-06, SR-07, SR-09, NFR-03) |
| `POST` | `/api/tickets/{id}/comments` | Add a comment; body `{"text": "..."}` | Requester of this ticket (recognised by the user ID, with any role), its current technician, IT manager | `201` with `author` (`id`, `role`), `text` and `createdAt`; the ticket and its history do not change | `400` (`text` missing, blank or over 1000 characters, actor headers); `403` (no access to this ticket, for example an earlier technician or another requester); `404`; `409` `{"reason": "TICKET_CLOSED"}` | HD-33 (SR-14, NFR-03) |
| `GET` | `/api/tickets/{id}/comments` | Read the comments of a ticket, also of a closed one | Same users as for adding | `200` JSON array of `author`, `text` and `createdAt`, oldest first, empty when there are none | `400` (actor headers), `403` (no access to this ticket), `404` | HD-33 (SR-14) |
| `GET` | `/api/dashboard` | Status counts, workloads, waiting, overdue and escalated tickets, SLA breach history | IT manager | `200` dashboard object | `400` invalid headers, `403` other role | HD-36, HD-37 (UR-06, SR-07, SR-12, SR-16, NFR-03) |
| `GET` | `/actuator/health` | Liveness and readiness for Docker and CI | – (not part of the business API) | `200` `{"status": "UP"}` | `503` when the application is not healthy | HD-40 (NFR-04) |

Notes:
- Ticket summaries contain `id`, `title`, `status`, `priority`, `createdAt`, `responseDeadlineAt` and the current `escalated` flag. Both reads use the same visibility rules. A reopened ticket without an assignee is visible only to its requester and the IT manager.
- Each history entry contains `changeType`, `oldValue`, `newValue`, `changedBy`, `changedAt` and `reason`. A null `changedBy` represents SYSTEM. The first entry is always `CREATION`: `changedBy` is the creator, `changedAt` the creation time, `oldValue` and `newValue` are null. It is built from the stored creator when the ticket is read and is not a row in `ticket_history` (HD-73).
- `POST /api/tickets` request body: `title`, `description`, `category`, `impact`, `urgency`, `location` (required for Hardware and Printer), `phone` (optional), `forUserId` (optional, SR-17).
- The requester comes from the `X-Actor-Id` header (AD-1, HD-69); a body with `requesterId` returns `400`.
- Ticket for another user (CR-02, HD-73): the IT manager sends the user's ID in `forUserId`; that user becomes the requester and the IT manager is stored as the creator (ID and role). Without `forUserId`, or with the actor's own ID in it, the actor is both requester and creator. A requester or a technician who sends another user's ID gets `403` with an empty body and no ticket is stored; this check comes before the field checks, so a request that also misses a field still gets `403`. A blank `forUserId` returns `400` with the field `forUserId`. The system does not check that the user exists (only technicians are stored).
- Assignment (HD-62, HD-74): the checks run in the order `400`, `404` for the ticket, `403`, `404` for the technician, `409`. For `409` the status of the ticket is checked first, then the reasons in the order of the table. A `RESOLVED` ticket is therefore rejected with `INVALID_STATUS_TRANSITION`, also when the technician is its requester.
- Comments (HD-33): the text is stored as typed, including spaces and line breaks at the start and the end. The checks run in the order `400`, `404`, `403`, `409`. A reopened ticket accepts comments again. Comments cannot be edited or deleted (SR-14).
- Tickets created before HD-73, and the demo seed tickets, have their requester as creator (migration V9).
- A request body that is not valid JSON gets Spring's default `400` body, not `FieldErrors`.

### Manager dashboard (HD-36, HD-37)

`GET /api/dashboard` uses the AD-1 headers. Only `IT_MANAGER` can read it.
The response covers the entire queue at a single UTC instant (`asOf`).

| Field | Meaning |
|---|---|
| `statusCounts` | Ticket count for every status, including zero. |
| `activeTicketsByTechnician` | Active count keyed by technician ID, including idle technicians. Uses the same configured active statuses as assignment. |
| `waitingTickets` | OPEN, ASSIGNED and REOPENED, oldest cycle first. Each row has `id`, `title`, `status`, `priority`, `waitingSince` and `waitingSeconds`. Only reopening restarts the wait. |
| `overdueTickets` | Unanswered tickets strictly past their current response deadline, earliest deadline first. Rows include `id`, `title`, `status`, `priority` and `responseDeadlineAt`. |
| `escalatedTickets` | The overdue P1 and P2 subset, P1 first and then earliest deadline within each priority. Same fields as overdue tickets. |
| `totalBreaches` | Number of missed response cycles across all tickets and priorities, including previous cycles. |
| `breachedTickets` | One row per affected ticket, newest ticket first. Each row contains `id`, `title`, current `status` and `priority`, and `breachCount` across all cycles. |

An authorized read records newly observed SLA breaches (P1–P4) and escalations (P1–P2).
The key `(ticket_id, cycle_started_at)` prevents duplicate records on refresh.
When work starts, the ticket leaves `overdueTickets` and stays in `breachedTickets` if it missed a deadline.
Reassignment can return an answered ticket to the waiting list. A reopen starts a new response cycle.
For example, one ticket with a single breach and another with two give `totalBreaches: 3` and two rows in `breachedTickets`.

### Ticket queue (HD-52)

With no query parameters, `GET /api/tickets` returns the full visible list as in HD-49.
Providing any of `status`, `page` or `size` requests a page, still a JSON array.
The database applies the actor scope and optional ticket status before paging.
Tickets are sorted by creation time descending, then by ID ascending for ties.

- `GET /api/tickets?status=OPEN` requests page 0 with up to 50 open tickets.
- `GET /api/tickets?status=OPEN&page=1&size=50` requests the next 50. An exhausted page returns `[]`.
- `page` starts at 0. `size` is 1–50 (default 50). The offset must fit a signed 32-bit integer.
  An unknown or blank status or an invalid page or size returns HTTP 400 with the field name in `errors`.

## Not in v1.0

| Function | Role | What exists in the code | Card |
|---|---|---|---|
| Change the category with a reason | IT manager | The rule for the return to `OPEN` (`StatusTransitionRule`, `StatusChangePermission`) | HD-34 (SR-15) |
| Override the derived priority with a reason | IT manager | `EscalationService.overridePriority`, with tests, but no endpoint | HD-50 (SR-04) |

Automatic closing after 120 hours (SR-08, HD-51) is not in v1.0 either. It would run inside the application and needs no endpoint.
