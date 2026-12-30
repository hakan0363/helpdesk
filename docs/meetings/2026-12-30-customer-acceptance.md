# Customer Acceptance – v1.0

| Field | Value |
| --- | --- |
| Jira card | HD-83 |
| Check before the code freeze | 2026-12-26, in writing |
| Acceptance | 2026-12-30 (morning), in writing |
| Medium | Screenshots of the running system and questions are sent as messages; the role-player answers in writing |
| Participants | Mehmet Balcı (Service Request Manager, moderator), role-player (IT Manager; student from another project team) |
| Version | Check: `main` at `4be5f46`. Acceptance: `main` at `70ae3ec`, the version of the code freeze |
| Status | **Accepted on 2026-12-30** with the limitations in section 2 |

The role-player did not use the system. The answers are based on screenshots and descriptions.

## 1. Check of 2026-12-26

The purpose was to find misunderstandings before the code freeze. The screenshots come from the [demo rehearsal](../demo-rehearsal.md) (HD-92).

Shown, six screenshots: the [ticket list](../demo-rehearsal/02-ticket-list.png), the [first reopening with a comment](../demo-rehearsal/07-first-reopen-and-comment.png), the [second reopening](../demo-rehearsal/08-second-reopen.png), the [rejected third reopening](../demo-rehearsal/09-third-reopen-rejected.png), a [ticket for another user](../demo-rehearsal/10-ticket-for-another-user.png) and the [SLA breach list from the API](../demo-rehearsal/16-dashboard-sla-breaches.png).

| # | Question |
| --- | --- |
| Q24 | Is anything wrong or different from what you expected? |
| Q25 | What is missing, and what do you need most? |
| Q26 | Which time on 2026-12-30 suits you for the last look? |

Answers as received: [customer-review-03-check-answers-tr.txt](customer-review-03-check-answers-tr.txt)

| # | Finding | Requirement ID | Decision | Card |
| --- | --- | --- | --- | --- |
| F22 | Q24: the system meets the expectations in general. Comments, the creation entry and the limit of the reopenings look right. | SR-09, SR-13, SR-14 | Confirmed | – |
| F23 | Q24: on a REOPENED ticket the buttons Close and Reopen should be hidden or inactive. | SR-05, SR-13 | The page shows each button only in the statuses where the action is possible. No rule changes. | HD-93: done on 2026-12-26 ([PR #82](https://github.com/hakan0363/helpdesk/pull/82)) |
| F24 | Q25: the SLA breach list is needed most, and directly on the web page of the manager. The API works, but the page is more useful for the daily work. | SR-12, UR-06 | The list is on the page of the IT manager. No requirement value changes. | HD-94: done on 2026-12-26 ([PR #83](https://github.com/hakan0363/helpdesk/pull/83)) |

## 2. Acceptance of 2026-12-30

### Shown functions

Six screenshots were sent, each with one sentence of explanation. Three were taken on the frozen version (HD-95); the other three come from the rehearsal at `4be5f46`. The server code did not change between the two versions.

| Function | Requirements | Screenshot |
| --- | --- | --- |
| A new ticket gets its priority and response deadline from the system | SR-01 to SR-03, SR-07 | [Created](../demo-rehearsal/18-buttons-open.png) |
| A technician with 4 active tickets gets no further ticket | SR-10 | [Capacity](../demo-rehearsal/06-capacity-reached.png) |
| A reopened ticket with its history; Close and Reopen are not shown | SR-05, SR-09, SR-13 | [Reopened](../demo-rehearsal/23-buttons-reopened.png) |
| The SLA breach list on the page of the IT manager | SR-12 | [SLA breach list](../demo-rehearsal/24-sla-list-three.png) |
| A ticket for another user; requester and creator are different | SR-17 | [For another user](../demo-rehearsal/10-ticket-for-another-user.png) |
| Overdue P1 and P2 tickets are marked as escalated | SR-16 | [Escalated](../demo-rehearsal/14-page-p2-escalated.png) |

### Usage scenarios

The [scenarios](../requirements/scenarios.md) were not sent as a text; the screenshots show steps of all three.

| Scenario | Result |
| --- | --- |
| 1: created, solved and closed | Done by hand in the [rehearsal](../demo-rehearsal.md), steps 1 and 2. Automated in `UsageScenarioTests` |
| 2: assigned and reassigned | The rejections were done by hand, steps 3 to 5. The reassignment was not part of the rehearsal; it is automated in `UsageScenarioTests` |
| 3: a closed ticket is reopened | Done by hand in the rehearsal, steps 6 to 8. The limit of 240 hours is automated only |

### Not done and known limitations

This list was sent with the screenshots:

- Not done: change of a priority through the API or the page (SR-04), change of the category (SR-15), automatic closing after 120 hours (SR-08). Reasons: [SRS 8.3](../requirements/srs.md) and the final report, section 1.4.
- There is no login; the user is selected on the page.
- The web page shows only the SLA breaches of the dashboard; the other numbers and lists are available through the API.

### Questions and answers

| # | Question |
| --- | --- |
| Q27 | Are the two points of 2026-12-26 (buttons and SLA breach list) solved for you? |
| Q28 | Do you accept the system with these limitations? |
| Q29 | What should be done first in the next version? |

Answers as received: [customer-review-03-acceptance-answers-tr.txt](customer-review-03-acceptance-answers-tr.txt)

| # | Finding | Requirement ID | Decision |
| --- | --- | --- | --- |
| F25 | Q27: both requests are met. | SR-05, SR-12, SR-13 | Confirmed; HD-93 and HD-94 stay as they are |
| F26 | Q28: the role-player knows the limitations and accepts the current version within the MVP scope. It meets the basic needs. | UR-01 to UR-06 | **Accepted** |
| F27 | Q29: first, the IT manager should be able to change the priority of a ticket with a reason, because the impact and the urgency of a problem can change over time. | SR-04, UR-03 | No new requirement: SR-04 already asks for this. Deferred, because the code is frozen; HD-50 is the first candidate for the next version |

**Result:** version 1.0 is accepted with the limitations above. No defect was reported. One point is deferred (F27).
