# Meeting Record: Replenishment 2

| | |
|---|---|
| Meeting type | Replenishment |
| Date | 2026-12-07 |
| Time / duration | Held in writing in the team chat; questions and answers on 2026-12-07 |
| Format | Written (team chat), nine numbered questions from the Service Request Manager |
| Record written by | İsmail Esat Uluöz, on 2026-12-10, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| Mehmet Balcı | Service Request Manager | yes (written) |
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (written) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written) |
| Tufan Sengel | Architecture & Design | yes (written); no objection |
| İbrahim As | Test & Quality | yes (written); no objection |

## Board before the meeting

- Ready: empty (6 free places)

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | Ready (limit 6): HD-32 and HD-26 (Mehmet Balcı), HD-38 (Tufan Sengel), HD-35 (İbrahim As), metrics and flow review 1 (İsmail Esat Uluöz, new card HD-43), Docker image and seed data (Ahmet Hakan Yıldırım, new card HD-40). HD-29 and HD-39 wait for the next replenishment. The first proposal (HD-32, HD-26, HD-29, HD-35, HD-38, HD-39) was changed because the metrics card is needed for the flow review on 2026-12-11, Ahmet Hakan Yıldırım had no card this week, and HD-39 waits for the HD-6 code. | Mehmet Balcı |
| D2 | Owners of unassigned cards: HD-33 comments → Mehmet Balcı (waits for HD-6, HD-7 and HD-10, most likely week 4); HD-34 category change → İsmail Esat Uluöz; HD-35 SLA breach record → İbrahim As; HD-36 and HD-37 dashboard → Ahmet Hakan Yıldırım (after HD-10; HD-37 after HD-35; most likely week 4); CR-01 escalation → Tufan Sengel, in week 3 after CR-01 is approved. | Mehmet Balcı |
| D3 | NFR-01 data size: 10,000 tickets, proposed by İbrahim As and Tufan Sengel, no objection (recorded in `docs/requirements/requirements-register.md`). HD-32 is not merged before this decision is written down. | İbrahim As, Tufan Sengel |
| D4 | Traceability matrix v1: Mehmet Balcı opens the card (HD-42) and pulls it when Ready has room; İbrahim As adds the test links. | Mehmet Balcı |
| D5 | The card that connects HD-9 to Ticket and the API (HD-41) is opened by Ahmet Hakan Yıldırım; the owner is İbrahim As, because each member writes the endpoint of their own rule (Plan v3); Ahmet Hakan Yıldırım reviews. | Ahmet Hakan Yıldırım |
| D6 | HD-23 is recorded as an exception (see below). The HD-22 and HD-31 exceptions are already in the 2026-12-05 replenishment record. | İsmail Esat Uluöz |
| D7 | Risk R3 happened once and is recorded in risk register v0.8 as: "R3 happened once: in HD-5 the test and the code were in the same commit (501170d). In the next TDD cards Red, Green and Refactor are in separate commits (HD-9 PR #17, HD-6 branch); the mitigation works." | İsmail Esat Uluöz |
| D8 | The HD-7 decision table lists all 36 status pairs (6 statuses × 6) as allowed or rejected (11 allowed, 25 rejected) in `docs/architecture/status-transition-decision-table.md`. The HD-38 state diagram must match it. Criterion for HD-7: "A decision table lists all 36 status pairs as allowed or rejected, matches SR-05 and SR-15, and every pair is covered by a test." | Mehmet Balcı, İsmail Esat Uluöz |
| D9 | Instead of a general written approval for Backlog → Ready, a narrow rule is agreed for Kanban policies v0.6: when Ready is empty, or a member has no card to pull, the Service Request Manager may approve a card into Ready in writing in the team chat. WIP limits stay the same and the move is recorded at the next board walk. Otherwise cards enter Ready only at the replenishment. | Mehmet Balcı, İsmail Esat Uluöz |

## Exceptions to the Kanban policies (section 3, Backlog exit)

| Card | What happened | Reason / action |
|---|---|---|
| HD-23 (defect log template) | Moved Backlog → Ready → In Progress in the same minute on 2026-12-05 16:59, outside a replenishment meeting. | Recorded as an exception (D6). |

## Action items

| # | Action | Owner | Due |
|---|---|---|---|
| A1 | Open the metrics and flow review 1 card (HD-43). | İsmail Esat Uluöz | – |
| A2 | Open the Docker image and seed data card (HD-40) and put it in Ready. | Ahmet Hakan Yıldırım | 2026-12-07 evening |
| A3 | Open the HD-9 wiring card (HD-41) with İbrahim As as owner. | Ahmet Hakan Yıldırım | – |
| A4 | Open the traceability matrix v1 card (HD-42). | Mehmet Balcı | – |
| A5 | Compare the decision table with the register after it is pushed and add the D8 criterion to HD-7. | Mehmet Balcı | after the push |
| A6 | Update the risk register to v0.8 with the D7 wording. | İsmail Esat Uluöz | – |
| A7 | Add the D9 rule to Kanban policies v0.6. | İsmail Esat Uluöz | – |

## Notes

- The cards accepted in D1 were moved to Ready in Jira on 2026-12-08, not on the day of the meeting.
- HD-29 and HD-39 go to the next replenishment (Monday 2026-12-14).
