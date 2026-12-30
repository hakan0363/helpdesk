# Meeting Record: Board Walk and Replenishment 5

| | |
|---|---|
| Meeting type | Board walk and replenishment (the last ones of the project) |
| Date | 2026-12-28 |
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

- In Progress 2/4: HD-83, HD-87. Review 0/2. Ready 2/6: HD-88, HD-90.
- Backlog, planned for this release: HD-78, HD-91, HD-95. Backlog, out of scope: HD-34, HD-50, HD-51.
- No open code card.

## Questions to everyone

| # | Question | Answers |
|---|---|---|
| 1 | Is anything blocking you? | No (all five). |
| 2 | Do you know a defect that has to be fixed on `main` before the code freeze? | No (all five). |
| 3 | HD-78, HD-91 and HD-95 into Ready; HD-34, HD-50 and HD-51 stay out of scope? | Yes (all five). |
| 4 | Order of the work: HD-83 and HD-87 stay in In Progress until 2026-12-30, so two places are free for five cards. Proposal: HD-88 first, HD-95 and HD-91 after the freeze, then HD-78 and HD-90. | Tufan Sengel and İbrahim As agree. Ahmet Hakan Yıldırım: HD-95 and HD-78 before HD-91, because the rollback to v0.2 crosses database migrations for the first time (V10 to V6) and he wants time to fix a problem. Mehmet Balcı agrees with this order; HD-91 starts when HD-95 is in Review. |
| 5 | The Review limit is 2 and many pull requests are expected on 2026-12-30: open a pull request as soon as it is ready and review it on the same day? | Yes (all five). Ahmet Hakan Yıldırım reviews the pull requests of İbrahim As on the same day. |
| 6 | NFR-04: we read the 60 seconds as the start of the system only, without downloads and build. Any objection? | No objection (all five). The team had agreed on this in the chat on 2026-12-26. The question to the instructor is open. |

## Cards

| Card | Answer |
|---|---|
| HD-83 (customer acceptance) | Mehmet Balcı: 2026-12-30, 13:00 to 14:00. He shows with screenshots how a ticket is created, a refused assignment, reopening, a ticket for another user and the SLA breach list, says what is not done and asks for a written approval. |
| HD-91 (NFR-04 wording, matrix) | Mehmet Balcı: pull request on 2026-12-29; it also corrects the sentence about the dashboard in the matrix. |
| HD-88 (architecture documents) | Tufan Sengel: starts in the evening of 2026-12-28; pull request after the freeze. |
| HD-95 (demo steps on the frozen version) | İbrahim As: starts when the freeze is announced; ready before 2026-12-30, 12:00. |
| HD-78 (release v1.0) | Ahmet Hakan Yıldırım: trial deployment and rollback in the evening of 2026-12-29; the result for R16 and the v1.0 text of the final report by 2026-12-30, 18:00; the tag and the final deployment after 2026-12-31, 12:00. He needs the export of the Jira cards by 2026-12-31, 10:00. |
| HD-87 (final report) | İsmail Esat Uluöz: the draft is on its branch; it waits for the results of HD-78, HD-83 and HD-90. |
| HD-90 (last metrics and records) | İsmail Esat Uluöz: starts when a place in In Progress is free; pull request by the evening of 2026-12-30. |

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | HD-78, HD-91 and HD-95 go into Ready (all five). HD-34, HD-50 and HD-51 stay out of this release. | Mehmet Balcı |
| D2 | Order: HD-88 and HD-95 first, then HD-78; HD-91 starts when HD-95 is in Review. | all members |
| D3 | The code freeze is moved forward from 2026-12-29 to 2026-12-28, at commit [`70ae3ec`](https://github.com/hakan0363/helpdesk/commit/70ae3ec). After it only bug fixes change the code; document pull requests go on. Announced by Mehmet Balcı in the evening; agreed by all five members in the chat. | Mehmet Balcı |
| D4 | NFR-04 counts only the start of the system (question 6). The first start with downloads and build (112 s) is named next to it. | Mehmet Balcı (HD-91) |

## Decisions in the chat since flow review 2

| Date | Decision |
|---|---|
| 2026-12-26 | HD-89 (Kanban policies v0.7) goes from İsmail Esat Uluöz to İbrahim As. |
| 2026-12-26 | HD-82, HD-84, HD-85, HD-89, HD-92 and HD-93 entered Ready under the narrow Ready rule; HD-81, HD-86, HD-87, HD-88 and HD-90 when Ready had 2 cards or fewer. Approved by Mehmet Balcı. |
| 2026-12-26 | Second approval for the cards of Mehmet Balcı: Ahmet Hakan Yıldırım for HD-81, HD-82 and HD-91; İsmail Esat Uluöz and Tufan Sengel for HD-83. |
| 2026-12-26 | Two requests of the customer from the written check came into the release: the close and reopen buttons only when the action is possible (HD-93), and the SLA breach list for the IT manager (HD-94). Both were merged on the same day. |

## Notes

- After the meeting (Jira): HD-95, HD-88 and HD-91 reached Done in the night to 2026-12-29. İsmail Esat Uluöz moved HD-90 to In Progress on 2026-12-29.
