# Meeting Record: Flow Review 2

| | |
|---|---|
| Meeting type | Flow review (every 2 weeks) |
| Date | 2026-12-25 (after week 4) |
| Format | Written (team chat): eleven numbered questions from the Flow Lead in four parts (A to D), answered in the chat |
| Led by / record written by | İsmail Esat Uluöz, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (led the review) |
| Mehmet Balcı | Service Request Manager | yes (written) |
| Tufan Sengel | Architecture & Design | yes (written) |
| İbrahim As | Test & Quality | yes (written) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written) |

## Metrics: before and after the flow review 1 decisions

Files in `docs/metrics/`. Week 2 is the baseline named at flow review 1 (2026-12-11), before the decisions; weeks 3 and 4 are after them. Week 4 runs from 2026-12-19 00:00 to 2026-12-24 23:59.

| Metric | Week 2 (before) | Week 3 | Week 4 |
|---|---|---|---|
| Throughput | 13 cards | 6 cards | 22 cards |
| Cycle time, median | 19.58 h | 36.70 h | 17.02 h |
| Cycle time, 85th percentile | 68.62 h | 166.05 h | 47.60 h |
| WIP limit breaches | 1 (Review 3/2, 2026-12-10 21:20 to 21:34) | 1 (Review 3/2, 2026-12-17 22:59 to 23:00) | 1 (Review 3/2, 2026-12-24 14:11 to 14:18) |
| Review column full | 8 times, 12.4 h in total | 6 times, 60.4 h in total | 19 times, 38.9 h in total |
| Longest time in Review (cards Done in the week) | 52.8 h (HD-42) | 72.1 h (HD-43) | 117.2 h (HD-55, entered Review in week 3) |
| Cards in Review longer than 24 h | HD-42 | HD-43, HD-8, HD-55 | HD-55, HD-27 (both entered Review in week 3) |

No card that entered Review in week 4 stayed there longer than 24 hours.

## A. Did the flow review 1 decisions work?

| # | Question | Answer |
|---|---|---|
| 1 | Backup reviewer (24-hour rule). Ahmet Hakan Yıldırım's data for PRs #30 to #53: median time to the first review about 1.5 h; only PR #37 waited longer than 24 hours. Was a backup needed; does the rule stay? | All five: the rule stays. Review times given by Tufan Sengel for his reviews: PR #43 about 3 h, PR #52 11 min, PR #53 7 min. |
| 2 | Narrow Ready rule (D2) and the trial since 2026-12-21 (a card is pulled into Ready when Ready drops to 2): could members pull a card without waiting for Monday; should it be permanent? | All five: the rule stays. Mehmet Balcı: until the end of the project. |
| 3 | Done rule (no move back from Done, missing work gets a new card): was it needed this week, were there problems? | All five: the rule works, no change. Example from Mehmet Balcı: a missing line of HD-29 was fixed in HD-72, without moving HD-29 back. |

## B. Open decisions

| # | Question | Answer |
|---|---|---|
| 4 | Changes requested: (a) İsmail Esat Uluöz's proposal: only adding a missing description or document keeps the card in Review; (b) İbrahim As's proposal: if code, tests or document content change, the card goes back to In Progress. | All five: (b). Mehmet Balcı: only a missing PR description keeps the card in Review. Tufan Sengel, İbrahim As and Ahmet Hakan Yıldırım: the PR description or the checklist. İsmail Esat Uluöz agreed with (b). |
| 5 | Backup reviewer hand-over: when 24 hours have passed, the PR author calls the backup in the group chat and writes it in the PR. Accepted? | All five: accepted. |
| 6 | HD-33 (comments, customer request): who takes it, or does the final report say "not done"? | Tufan Sengel takes it. If it is not done by 2026-12-28, the final report says it was not done. |
| 7 | Who produces the coverage report, with which tool (JaCoCo CI artifact)? | İbrahim As, from the JaCoCo report; target 80% for the domain package. |

## C. Plan for the last week

Code freeze 2026-12-29, documents until 2026-12-31 12:00, v1.0 after that.

| # | Question | Answer |
|---|---|---|
| 8 | Which cards must each member have merged by the evening of 2026-12-28; will they make it? | İsmail Esat Uluöz: in this order, HD-73 (merged by the evening of 2026-12-28), HD-75, then HD-39 (documentation, 2026-12-29 to 30). Tufan Sengel: HD-33. İbrahim As: HD-37, then HD-71. Mehmet Balcı: no code card; HD-70, HD-72, HD-28 and HD-30. Ahmet Hakan Yıldırım: opens the HD-64 PR the next day. |
| 9 | HD-73 was split in two (CR-02). If the second part (HD-74) is not ready by 2026-12-28, is it recorded as "not done"? | Yes. Tufan Sengel: the report states the gap clearly. |
| 10 | Final report and demo: who writes which part, who prepares the demo flow? | Requirements: Mehmet Balcı. Architecture: Tufan Sengel. Test: İbrahim As. CI and deployment: Ahmet Hakan Yıldırım. Process, metrics and risks: İsmail Esat Uluöz. |

## D. Retrospective

| # | Question | Answer |
|---|---|---|
| 11 | One thing that went well this week and one thing to change. | Went well: Mehmet Balcı: showing working screens to the customer told us the real needs. İbrahim As: the Red/Green steps have settled in, and the performance target. Tufan Sengel: reviews were fast, and in PR #52 İbrahim As found a missing test. Ahmet Hakan Yıldırım: the first reviews are fast. To change: a merged card is moved to Done straight away (proposed by Tufan Sengel and Ahmet Hakan Yıldırım; İsmail Esat Uluöz agreed: the person who merges moves it). Tufan Sengel's example: HD-68 was merged in the morning, but its card stayed in Review until the afternoon. Ahmet Hakan Yıldırım: otherwise Review stays full for no reason. İbrahim As: shorter review times. A faster second review after changes are requested. |

## Decisions (Kanban policies v0.7)

Rules change only at the flow review. The decisions below go into Kanban policies v0.7.

| # | Decision | Votes |
|---|---|---|
| D1 | Backup reviewer after 24 hours stays (question 1). | Yes: all five |
| D2 | The Ready trial stays as a rule until the end of the project: a card is pulled into Ready when Ready drops to 2 (question 2). | Yes: all five |
| D3 | Done rule unchanged (question 3). | Yes: all five |
| D4 | Changes requested: if code, tests or document content change, the card goes back to In Progress. Only a missing PR description or checklist keeps it in Review (question 4). | Yes: all five |
| D5 | Backup hand-over: after 24 hours the PR author calls the backup in the group chat and writes it in the PR (question 5). | Yes: all five |
| D6 | The person who merges a PR moves its card to Done straight away (question 11). | Yes: Tufan Sengel and Ahmet Hakan Yıldırım (proposed it), İsmail Esat Uluöz. Agreed in writing after the review: Mehmet Balcı (PR #72 review, 2026-12-26) and İbrahim As (2026-12-26). |

## Actions

| # | Action | Owner |
|---|---|---|
| A1 | Update Kanban policies to v0.7 with D1 to D6 | İsmail Esat Uluöz (new card) |
| A2 | HD-33 by 2026-12-28 | Tufan Sengel |
| A3 | Coverage report with the domain target | İbrahim As |
| A4 | Open the HD-64 PR | Ahmet Hakan Yıldırım |
