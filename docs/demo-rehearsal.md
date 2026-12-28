# Demo rehearsal on PostgreSQL (HD-92, HD-95)

The first part records the rehearsal of 26 December 2026 (HD-92). The changed steps were repeated on the frozen version: [Repeat on the frozen version](#repeat-on-the-frozen-version-hd-95).

On 26 December 2026 the steps of the customer demo were done by hand on the web page, with Docker Compose and PostgreSQL. Every step gave the expected result. No defect was found, so no defect card was opened.

| Item | Value |
| --- | --- |
| Member | İbrahim As |
| Who did what | İbrahim As started the system, did every step on the page himself and took the screenshots. Claude prepared the list of steps with the expected results from the code and the demo data before the rehearsal, compared the screenshots with it and drafted this record |
| Revision | [4be5f46](https://github.com/hakan0363/helpdesk/commit/4be5f46) (`main`) |
| Environment | GitHub Codespaces, `docker compose up -d --build --wait`, PostgreSQL 17 (`postgres:17-alpine`), new database with the 15 demo tickets ([system start](demo-rehearsal/01-system-start.png), [ticket list](demo-rehearsal/02-ticket-list.png)) |
| Time | about 16:13 to 16:40 (UTC+3) |

## Steps on the page

| # | Step | Expected result | Real result | Screenshot |
| --- | --- | --- | --- | --- |
| 1 | `demo-requester-01` creates a Network ticket, Single user, High | Open, P3, response deadline after 24 hours | As expected | [Created](demo-rehearsal/03-ticket-created.png) |
| 2 | The IT manager assigns it to `demo-technician-01`; the technician starts work and resolves it; the requester closes it | Closed; the history shows every change with its user | As expected | [Closed](demo-rehearsal/04-ticket-closed.png) |
| 3 | The IT manager assigns an Account ticket to `demo-technician-01`, who covers only Network | Rejected: "This technician does not cover the ticket category." The ticket stays Open | As expected | [Wrong category](demo-rehearsal/05-wrong-category.png) |
| 4 | The IT manager assigns three more tickets to `demo-technician-03`, who already has one | All three are Assigned; the technician has 4 active tickets | As expected | [Assigned tickets](demo-rehearsal/15-page-assigned.png) |
| 5 | The IT manager assigns a fifth ticket to `demo-technician-03` | Rejected: "This technician is at capacity. Choose another technician." The ticket stays Open | As expected | [Capacity](demo-rehearsal/06-capacity-reached.png) |
| 6 | The requester reopens the closed ticket from step 2 and adds a comment | Reopened, no assignee, new response deadline; the comment is shown | As expected | [First reopening](demo-rehearsal/07-first-reopen-and-comment.png) |
| 7 | The ticket is assigned, started and resolved again; the requester reopens it a second time | Reopened, no assignee, new response deadline | As expected | [Second reopening](demo-rehearsal/08-second-reopen.png) |
| 8 | The ticket is assigned, started and resolved again; the requester tries a third reopening | Rejected: "This ticket cannot be reopened again. Create a new ticket." The ticket stays Resolved | As expected | [Third reopening](demo-rehearsal/09-third-reopen-rejected.png) |
| 9 | The IT manager creates a ticket for `demo-requester-02` | The requester is `demo-requester-02`; the history names `demo-manager` as the creator | As expected | [For another user](demo-rehearsal/10-ticket-for-another-user.png) |
| 10 | `demo-technician-01` creates a Network ticket; the IT manager assigns it to the same technician | Rejected: "This technician is the one who made this request. Select a different technician." The ticket stays Open | As expected | [Own ticket](demo-rehearsal/11-own-ticket-rejected.png) |

After step 8 the requester closed the ticket.

## Dashboard compared with the page

The dashboard was read as the IT manager with `GET /api/dashboard` at 16:34:53 ([output](demo-rehearsal/12-dashboard-api.png), shortened with `jq`). The page was compared directly afterwards.

| Value | Dashboard | Page |
| --- | --- | --- |
| All tickets | 18 (sum of the status counts) | 18 |
| Open | 11 | 11 |
| Assigned | 5 | 5 ([list](demo-rehearsal/15-page-assigned.png)) |
| In progress | 1 | 1 |
| Closed | 1 | 1 |
| Resolved, Reopened | 0, 0 | 0, 0 |
| Active tickets of `demo-technician-03` | 4 | 4: one from the demo data and the three from step 4 |
| Escalated | "Email client crashes after update" | The same ticket ([P2](demo-rehearsal/14-page-p2-escalated.png)); no label on the P1 ticket, its deadline was 16:43 ([P1](demo-rehearsal/13-page-p1.png)) |

The dashboard also showed 16 waiting tickets, 3 overdue tickets and 3 SLA breaches: "Email client crashes after update", "Printer prints blank pages" and "Question about software licence", one breach each ([list](demo-rehearsal/16-dashboard-sla-breaches.png)). The page does not show these values, so they were not compared with it.

## Limits

- One person and one run. The expected results were known before the steps, so this is not a usability check.
- The end of the reopening time (240 hours) was not tried. It is covered by automated tests.
- Two demo tickets have only placeholder text as description. The repeat below has new screenshots with a real description.

## Repeat on the frozen version (HD-95)

HD-93 and HD-94 changed the page after the rehearsal above. The changed steps were repeated by hand on the frozen version: the close and reopen buttons in every status and the SLA breach list. Every step gave the expected result. No defect was found, so no defect card was opened.

| Item | Value |
| --- | --- |
| Member | İbrahim As |
| Who did what | İbrahim As started the system, did every step on the page himself and took the screenshots. Claude prepared the steps with the expected results from the code and the demo data, compared the screenshots with them and drafted this record |
| Revision | [70ae3ec](https://github.com/hakan0363/helpdesk/commit/70ae3ec) (`main`). The team brought the code freeze forward from 29 December to the evening of 28 December 2026 and chose this commit for the check |
| Environment | GitHub Codespaces, `docker compose up -d --build --wait`, PostgreSQL 17 (`postgres:17-alpine`), new database with the 15 demo tickets ([system start](demo-rehearsal/17-frozen-system-start.png)) |
| Time | 28 December 2026, about 23:16, to 29 December 2026, about 00:02 (UTC+3) |

### Close and reopen buttons (HD-93)

`demo-requester-01` created the Network ticket "No network connection in room 112" (Single user, High: P3). Each row shows the page of this requester.

| Status | Close ticket | Reopen ticket | Result | Screenshot |
| --- | --- | --- | --- | --- |
| Open | Not shown | Not shown | As expected | [Open, the created ticket](demo-rehearsal/18-buttons-open.png) |
| Assigned | Not shown | Not shown | As expected | [Assigned](demo-rehearsal/19-buttons-assigned.png) |
| In progress | Not shown | Not shown | As expected | [In progress](demo-rehearsal/20-buttons-in-progress.png) |
| Resolved | Shown | Shown | As expected | [Resolved](demo-rehearsal/21-buttons-resolved.png) |
| Closed | Not shown | Shown | As expected | [Closed](demo-rehearsal/22-buttons-closed.png) |
| Reopened | Not shown | Not shown | As expected | [Reopened](demo-rehearsal/23-buttons-reopened.png) |

The ticket was closed and reopened with these buttons. The reopening removed the technician and set a new response deadline. The screenshots of Assigned, In progress and Resolved were taken in the second cycle, after the reopening, because the first ones showed the page of the IT manager or the technician.

### SLA breach list (HD-94)

| Check | Expected result | Real result | Screenshot |
| --- | --- | --- | --- |
| The IT manager opens the page before 23:46 | Total 3: "Email client crashes after update" (P2), "Printer prints blank pages" (P3) and "Question about software licence" (P4), one breach each | As expected | [Three breaches](demo-rehearsal/24-sla-list-three.png) |
| The page is loaded again after 23:46, the response deadline of the P1 ticket "Office network down on floor 2" | Total 4: this ticket is added | As expected | [Four breaches](demo-rehearsal/25-sla-list-four.png) |
| The list with four breaches is compared with `GET /api/dashboard` | The same total, titles, statuses, priorities and numbers of breaches | As expected | [API output](demo-rehearsal/26-sla-api-four.png), shortened with `jq` |
| `demo-technician-01` opens the page | No list | As expected | [Technician](demo-rehearsal/27-technician-no-sla-list.png) |
| `demo-requester-01` opens the page | No list | As expected | [Requester](demo-rehearsal/28-requester-no-sla-list.png) |

### Limits of the repeat

- One person and one run, with the expected results known before the steps.
- Only the changed steps were repeated. The other steps of the rehearsal were not done again on `70ae3ec`; HD-93 and HD-94 did not change the server.
- The messages for an empty list and for a failed request were not tried in this run.
