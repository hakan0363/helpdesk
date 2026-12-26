# Meeting Record: Board Walk

| | |
|---|---|
| Meeting type | Board walk |
| Date | 2026-12-23 (questions sent in the evening; answers until 2026-12-24) |
| Format | Questions from the Flow Lead and answers from each member, written in the team chat |
| Record written by | İsmail Esat Uluöz, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (asked the questions) |
| Mehmet Balcı | Service Request Manager | yes (written) |
| Tufan Sengel | Architecture & Design | yes (written) |
| İbrahim As | Test & Quality | yes (written) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written) |

## Board at the time of the questions

- In Progress 3/4: HD-62, HD-65, HD-69. Review 1/2: HD-29. Ready: HD-36, HD-64, HD-68.
- Code freeze on 2026-12-29 (2026-12-21 replenishment, D3). Flow review 2 on 2026-12-25.

## Board walk

| Card / topic | Answer |
|---|---|
| HD-62 (assignment endpoint) | Tufan Sengel: code, tests and documents are done, 233 tests green; he opens the PR and moves the card to Review when CI is green. Reviewer İbrahim As, backup Ahmet Hakan Yıldırım. No blocker. Later in the chat: HD-62 is merged. |
| HD-68 (CR-01 diagrams) | Tufan Sengel: starts after HD-62; waits for a place if Review is full. Later: PR #53 is merged; Ahmet Hakan Yıldırım asked him to move HD-68 to Done, because the card was still in Review and Review was full (2/2). |
| HD-39 (sequence diagrams) | Tufan Sengel agrees that İsmail Esat Uluöz takes it; they check the assignment flow together when it is drawn. |
| HD-29 (create ticket form) | Mehmet Balcı: PR #51, reviewer Tufan Sengel, CI green. Tufan Sengel: reviewed, sends his answer the same day. |
| HD-65 (test deployment, v0.2, rollback) | Ahmet Hakan Yıldırım: evidence is in the card; he opens the PR (reviewer İsmail Esat Uluöz, backup Mehmet Balcı). |
| HD-64 (reopen endpoint) | Ahmet Hakan Yıldırım: pulls it as soon as HD-65 is in Review and a place is free. |
| HD-36 (dashboard counts) | Ahmet Hakan Yıldırım: moves to İbrahim As if he can take it; HD-64 and v1.0 stay with him. Asked İbrahim As whether HD-36 with the user interface fits by 2026-12-28. |
| HD-57 (status endpoint) | Mehmet Balcı: owner and merged it (PR #50). İbrahim As: finished HD-49; HD-57 was done by Mehmet Balcı. |
| İbrahim As | No active card; reviews HD-62 when its PR is opened. |
| HD-28, HD-30 (SRS NFR part, scenarios) | Mehmet Balcı: after customer review 2 (HD-70), first HD-28, then HD-30; both are documents and not affected by the code freeze. He asks for a second approver to move them into Ready (his own cards). |
| HD-33 (comments) | Mehmet Balcı cannot do it in time; asks whether İbrahim As can take it if it is done. |
| HD-69 (requester from the header) | İsmail Esat Uluöz: Red tests ready, then Green. No blocker. |
| HD-66 | Merged (risk register v0.8 and the 2026-12-21 replenishment record). |
| Blockers | None (all members). |

## Scope and process

| Topic | Answers |
|---|---|
| HD-52 (NFR-01 performance) back in scope | Proposed by Mehmet Balcı; İbrahim As wants to take it (he built HD-49): 10,000 tickets, 100 sequential requests, p95 ≤ 500 ms. Mehmet Balcı: the status filter and the page of 50 are part of HD-52, as NFR-01 asks, done with TDD; if not merged by the evening of 2026-12-28 it stays "not done"; the timing test must not slow down or randomly fail the normal CI and writes the p95 to the log. All members agreed (Mehmet Balcı). Ahmet Hakan Yıldırım also approves a one-page user interface. Ready under the narrow Ready rule (D2). |
| CR-02 (IT manager creates a ticket on behalf of a user) | Mehmet Balcı: customer request for tickets that come in by phone; the person who opened the record must be visible. Details asked at customer review 2. He proposes İsmail Esat Uluöz after HD-69. Priority Should (Mehmet Balcı, 2026-12-24). |
| Merge commit titles | Mehmet Balcı and Ahmet Hakan Yıldırım: PR #46 was merged with a merge commit, not squashed; only its title does not follow the "HD-xx: Merge PR #N - description" format. The same holds for #42, #45 and #48 (checked in the Git history: each has two parents and a title ending in "(#N)"). |
| Review times (action A3 of 2026-12-20) | Ahmet Hakan Yıldırım, PRs #30 to #53 (24 PRs): median time to the first review about 1.5 h; the only PR over 24 h is #37 (47.7 h); 10 PRs had changes requested; longest time to approval #36 (101.9 h). |
| Coverage report | Mehmet Balcı: who produces it is open. |
| Agenda for flow review 2 | The two versions of the changes-requested rule, the backup reviewer hand-over, the Ready trial, HD-33, the second NFR check, CR-02, the coverage report. No other topic added (Tufan Sengel). |

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | HD-52 is back in scope, with the status filter and the page of 50 (TDD), merged by the evening of 2026-12-28 or recorded as "not done" (all members agreed). | İbrahim As |
| D2 | HD-39 goes to İsmail Esat Uluöz; the assignment flow is checked with Tufan Sengel. | İsmail Esat Uluöz |
| D3 | Merge commit titles: the deviation of #42, #45, #46 and #48 is recorded; it is a title format deviation, not a squash merge. | İsmail Esat Uluöz |

## Action items

| # | Action | Owner | Due |
|---|---|---|---|
| A1 | Move HD-68 to Done (PR #53 is merged). | Tufan Sengel | 2026-12-24 |
| A2 | Second approval for HD-28 and HD-30 into Ready. | İsmail Esat Uluöz or another member | 2026-12-24 |
| A3 | Decide the owner of HD-36 (İbrahim As or Ahmet Hakan Yıldırım). | İbrahim As, Ahmet Hakan Yıldırım | 2026-12-24 |
| A4 | Ask the customer for the details of CR-02 at customer review 2 and write the card. | Mehmet Balcı | 2026-12-24 |
| A5 | Decide who produces the coverage report. | flow review 2 | 2026-12-25 |
| A6 | Decide HD-33 (owner or "not done"). | flow review 2 | 2026-12-25 |
