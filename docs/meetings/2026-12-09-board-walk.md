# Meeting Record: Board Walk (Wednesday)

| | |
|---|---|
| Meeting type | Board walk |
| Date | 2026-12-09 |
| Time / duration | Held in writing in the team chat; questions and first answers on 2026-12-09, later answers on 2026-12-10; time not recorded |
| Format | Written (team chat), eight numbered questions from the Flow Lead |
| Record written by | İsmail Esat Uluöz, on 2026-12-10, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (written, questions) |
| Mehmet Balcı | Service Request Manager | yes (written answers to 5, 7, 8) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written answers to 5, 8) |
| Tufan Sengel | Architecture & Design | yes (written answers to 1, 2, 8 on 2026-12-10) |
| İbrahim As | Test & Quality | yes (written answers to 5, 6, 8 on 2026-12-10) |

## Board at the time of the questions

- Review (1/2): HD-42 (traceability matrix v1, Mehmet Balcı), in Review since 2026-12-08 16:45
- In Progress (2/4): HD-38 (state diagram, Tufan Sengel), HD-7 (status transitions, İsmail Esat Uluöz)
- Ready (1/6): HD-43 (metrics and flow review 1, İsmail Esat Uluöz)
- Outside the board: the HD-44 fix was ready on a branch, the card was in Backlog and there was no PR

## Card by card

| # | Card / topic | Question | Answer |
|---|---|---|---|
| 1 | HD-42 | Tufan Sengel: when can you review HD-42 (in Review since 2026-12-08 16:45)? | Tufan Sengel (2026-12-10): reviewed HD-42; Mehmet Balcı fixed 4 points; approved on 2026-12-10, merge by Mehmet Balcı. Mehmet Balcı (8): PR #25 was waiting for Tufan Sengel. |
| 2 | HD-38 | Tufan Sengel: status of HD-38, any blocker? The decision table is ready on the HD-7 branch. | Tufan Sengel (2026-12-10): HD-38 is finished; PR #29 is open, CI green, the card is in Review. The diagram uses the decision table from main and the same numbers for the 11 transitions. Review by İbrahim As is pending; he asks İsmail Esat Uluöz for an additional one-to-one check. |
| 3 | HD-7 | Flow Lead's own update: the decision table commit is ready; the first Red commit is pushed this evening. HD-7 holds up HD-8, HD-10, HD-33, HD-34, HD-36 and HD-41 and is the biggest bottleneck. Goal: first cycle finished by Friday. | – |
| 4 | HD-43 | Flow Lead's own update: starts tomorrow; flow review on Friday 20:10. | – |
| 5 | HD-44 | Ahmet Hakan Yıldırım: move the card and open a PR; İsmail Esat Uluöz reviews. | Ahmet Hakan Yıldırım: yes; moves the card to In Progress and opens the PR this evening, reviewer İsmail Esat Uluöz. The fix passes 52/52 tests on tr-TR and en-US. İbrahim As records DEF-01 in the defect log. When HD-44 enters Review, Review will be 2/2. Mehmet Balcı: approves the exception for skipping Ready (written the day before); İbrahim As approved it too. İbrahim As (2026-12-10): the DEF-01 record is in PR #28 (CI green, reviewer Ahmet Hakan Yıldırım); because the record is in the HD-44 acceptance criteria, it stays under HD-44. Mehmet Balcı agreed. |
| 6 | HD-41 | İbrahim As: HD-41 waits for HD-7; anything else in progress? Ready has room. | İbrahim As (2026-12-10): finished the DEF-01 record and sent it for review. HD-7 is merged now; HD-41 is still in Backlog and he can start when the team takes it into Ready. |
| 7 | HD-7 criterion | Mehmet Balcı: please add the decision table criterion to HD-7. | Mehmet Balcı: added; he compares the decision table with SR-05 and SR-15 after it is pushed. Correction: HD-34 was assigned by İsmail Esat Uluöz himself; Mehmet Balcı assigned HD-27 and HD-33. |
| 8 | Blockers | Everyone: any blocker or help needed? | Mehmet Balcı: no blocker; HD-42 (PR #25) is waiting for Tufan Sengel. Ahmet Hakan Yıldırım: no blocker; HD-10 (reopen) waits for HD-7. İbrahim As (2026-12-10): no request for help; the next step for HD-41 is Ready. Tufan Sengel (2026-12-10): no blocker. |

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | HD-44 may skip Ready (Kanban policies section 4: work that has not passed Ready needs team agreement at a board walk). Approved in writing by Mehmet Balcı and İbrahim As on 2026-12-08. | Mehmet Balcı, İbrahim As |
| D2 | The DEF-01 defect log record (PR #28) stays under HD-44, because it is in the HD-44 acceptance criteria. | İbrahim As, Mehmet Balcı |

## Proposals for the next replenishment (Monday 2026-12-14)

- Mehmet Balcı: the traceability matrix shows requirements without their own card: UR-02, SR-04, SR-08, SR-11, NFR-01, NFR-02.
- Ahmet Hakan Yıldırım: CI runs the tests only with the English locale, so it did not catch the HD-44 defect. Proposal: a CI step that also runs the tests with the tr-TR locale (separate card).
- Tufan Sengel: there is no card for the second HD-6 cycle (reassignment to the same technician).

## What happened after the meeting (from Jira and GitHub)

- 2026-12-09 20:41: Mehmet Balcı added the decision table criterion to HD-7.
- 2026-12-09 20:55: first HD-7 Red commit (`dd37976`).
- 2026-12-09 21:01: HD-44 moved from Backlog to In Progress (D1). 21:48: HD-44 to Review, Review 2/2 (HD-42, HD-44).
- 2026-12-09 22:14: PR #26 (HD-44) merged after review by İsmail Esat Uluöz; HD-44 Done at 22:15.
- 2026-12-10 17:17: PR #27 (HD-7) merged; HD-7 Done.
- 2026-12-10 21:18: HD-38 to Review (PR #29). 21:20: HD-44 moved back from Done to Review for PR #28. 21:32: PR #25 (HD-42) merged; HD-42 Done at 21:34.

## WIP limit breach (2026-12-10)

- Review was 3/2 from 21:20 to 21:34 (HD-42, HD-38, HD-44). HD-44 was moved back from Done to Review for the DEF-01 documentation PR #28 while HD-42 and HD-38 were in Review. It ended when PR #25 was merged and HD-42 moved to Done. Raised by Mehmet Balcı and Tufan Sengel in messages to the Flow Lead; recorded in `docs/metrics/wip-breaches.csv` and to be discussed at flow review 1 (2026-12-11).

## Open items for the next board walk (Friday 2026-12-11)

- HD-38 (PR #29): review by İbrahim As; additional check by İsmail Esat Uluöz against the decision table.
- HD-44 (PR #28): review by Ahmet Hakan Yıldırım.
- HD-41: waits for Ready (next replenishment, or the narrow Ready rule if it is approved at flow review 1).
