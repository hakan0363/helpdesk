# Meeting Record: Flow Review 1

| | |
|---|---|
| Meeting type | Flow review (every 2 weeks) |
| Date | 2026-12-11 (end of week 2) |
| Time / duration | Planned for 20:10 (Kanban policies section 10); held earlier the same day in writing in the team chat because of a class |
| Format | Written (team chat), six numbered agenda points from the Flow Lead |
| Led by / record written by | İsmail Esat Uluöz, on 2026-12-11, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (led the review) |
| Mehmet Balcı | Service Request Manager | yes (written) |
| Tufan Sengel | Architecture & Design | yes (written) |
| İbrahim As | Test & Quality | yes (written) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written) |

## 1. Metrics (weeks 1 and 2)

Files in `docs/metrics/`. Week 2 runs from 2026-12-05 16:30 to 2026-12-11 18:45.

| Metric | Week 1 | Week 2 |
|---|---|---|
| Throughput | 15 cards | 13 cards |
| Cycle time, median | 1.05 h | 19.58 h |
| Cycle time, 85th percentile | 3.35 h | 68.62 h |
| WIP limit breaches | 2 (In Progress) | 1 (Review 3/2, 2026-12-10 21:20 to 21:34) |
| Review column full | – | 8 times, 12.4 h in total |
| Longest time in Review | – | HD-42, 52.8 h |

Week 1 cards were small setup and documentation cards; week 2 had the first TDD cards, so longer cycle times are expected.

Question from İbrahim As: does the week 2 "0 WIP breaches" include the Review breach of 2026-12-10 21:20? Answer: the first week 2 export stopped at 2026-12-10 18:05. The export was extended to the end of week 2, so the breach is now counted (1 breach).

## 2. Bottleneck

Observation (Flow Lead): the work waits in Review. Each PR has one reviewer in the chain; when that person is busy the PR waits, and when Review is full nobody may start new work. Example: HD-42 waited 52.8 h in Review; on 2026-12-10 Review was 3/2.

| Member | Agrees | Additional observation |
|---|---|---|
| Tufan Sengel | yes | HD-42 waited about 50 h for his review ("this is my share"). When changes were requested on HD-38, the card stayed in Review instead of going back to In Progress, so the Review time looks longer than the real waiting time. |
| İbrahim As | yes | Asked whether week 2 counted the 2026-12-10 breach (see section 1). |
| Ahmet Hakan Yıldırım | yes | Moving HD-44 back to Review was his mistake: he moved the card to Done before the DEF-01 criterion was met. Each member has a single reviewer in the chain; if that person is busy, the PR waits (HD-42). |
| Mehmet Balcı | yes | There is also a dependency bottleneck: until HD-7 was Done, five cards waited for it (HD-8, HD-10, HD-33, HD-34, HD-41). Chained cards should be taken early at replenishment. |

## 3. Decisions (Kanban policies v0.6)

Rules change only at the flow review. The decisions below go into Kanban policies v0.6.

| # | Decision | Votes |
|---|---|---|
| D1 | **Backup reviewer.** If a PR has no review from the reviewer in the chain within 24 hours, the backup reviewer may review it. The backup is the next person in the chain after the reviewer (example from Mehmet Balcı: for his PRs, İbrahim As if Tufan Sengel is not available); the author is never the backup. The backup is named in the PR when it is opened. When the backup takes over, who, when and why is written in the PR and in the next meeting record. | Yes: İsmail Esat Uluöz, Mehmet Balcı, Tufan Sengel, İbrahim As, Ahmet Hakan Yıldırım |
| D2 | **Narrow Ready rule** (agreed at the 2026-12-07 replenishment, D9). When Ready is empty, or a member has no card to pull, the Service Request Manager may approve a card into Ready in writing in the team chat. The approval is recorded at the next board walk and the WIP limits stay the same. For the Service Request Manager's own cards a second member also approves. Otherwise cards enter Ready only at the replenishment. | Yes: İsmail Esat Uluöz, Mehmet Balcı, Tufan Sengel, İbrahim As, Ahmet Hakan Yıldırım |
| D3 | **Done rule.** A card moves to Done only when all PRs named in its acceptance criteria are merged; a card with more than one PR stays in Review until the last one is merged. A Done card is not moved back. Work that was forgotten, or a new defect or new scope found later, gets a new card linked to the old one. The HD-44 move back to Review (2026-12-10 21:20) is recorded as a one-time exception. | Yes: İsmail Esat Uluöz, Mehmet Balcı, Tufan Sengel, Ahmet Hakan Yıldırım. İbrahim As preferred to allow a card to go back to Review, with a reason, when an existing acceptance criterion was not met; he agreed that a new defect or new scope gets its own card. |

## 4. Improvement and how its effect is measured

Improvement: the backup reviewer (D1), together with the Done rule (D3).

Measurement: per-card time in Review and the number of periods in which Review was full (2/2 or more), in weeks 3 and 4, compared with week 2 at flow review 2 on 2026-12-25. Week 2 baseline: longest time in Review 52.8 h (HD-42), Review full 8 times (12.4 h), 1 Review breach. Ahmet Hakan Yıldırım offered to take the review times from GitHub (PR opened → first review → merge) for flow review 2. All members agreed to the measurement.

## Action items

| # | Action | Owner | Due |
|---|---|---|---|
| A1 | Update `docs/kanban-policies.md` to v0.6 with D1, D2 and D3. | İsmail Esat Uluöz | – |
| A2 | Approve HD-8, HD-10, HD-41 and HD-46 into Ready under D2 (a second member approves HD-8). | Mehmet Balcı | – |
| A3 | Take the review times of weeks 3 and 4 from GitHub. | Ahmet Hakan Yıldırım | 2026-12-25 |
| A4 | Export the week 3 and week 4 metrics. | İsmail Esat Uluöz | end of each week |
| A5 | Decide the HD-45 owner. | Mehmet Balcı | replenishment 2026-12-14 |

## Open points

- Tufan Sengel's observation: when changes are requested, should the card go back to In Progress? Not decided; to be raised at the next board walk.
- Mehmet Balcı's proposal to take chained cards early: for the replenishment on 2026-12-14.
