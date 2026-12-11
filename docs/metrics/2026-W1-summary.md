# Week 1 metrics (2026-11-28 to 2026-12-05)

Exported by İsmail Esat Uluöz on 2026-12-05 at about 16:30 (UTC+3) from the Jira history of every HD card (status changes only). Real data, not edited afterwards. Definitions: Kanban policies v0.5, sections 8 and 9.

Prepared with AI assistance (Claude): the calculations from the Jira history and the wording of this summary. Recorded in `docs/ai-assistance-log.md`.

| Metric | Value | File |
|---|---|---|
| WIP at the end of the week | Backlog 8, Ready 2, In Progress 3, Review 0, Done 15 | `2026-W1-wip.csv` |
| Throughput | 15 cards reached Done | `2026-W1-cycle-time.csv` |
| Cycle time (first In Progress to Done) | average 3.49 h, median 1.05 h, 85th percentile 3.35 h (nearest rank) | `2026-W1-cycle-time.csv` |
| Work item age (open cards) | HD-9 1.75 days, HD-25 0.08 days, HD-19 0.00 days | `2026-W1-work-item-age.csv` |
| Cumulative flow | end of day 2026-12-03, 2026-12-04, and the export time | `2026-W1-cfd.csv` |
| WIP limit breaches | 2 (In Progress 5/4 on 2026-12-04 18:15 and 2026-12-05 15:46) | `wip-breaches.csv` |

## Observations

- Cycle times are in hours, not days, because most week 1 cards were small documentation and setup cards. The average is pulled up by HD-4 (25.45 h) and HD-21 (13.95 h).
- HD-9 has been In Progress since 2026-12-03 22:30 with no merged PR yet. It is the oldest open card.
- Policy deviations visible in the data (see the notes column of `2026-W1-cycle-time.csv`): 4 cards skipped Ready (HD-4, HD-12, HD-14 were created before the first replenishment; HD-21), HD-22 passed Ready in the same minute, HD-11 went Ready → Review before In Progress, HD-15 went In Progress → Done without Review in Jira (its PR #5 was approved on GitHub), HD-16 and HD-31 were moved back to Ready once.
- The second WIP breach was not noticed at the time. It is raised at the next board walk.

## Limits of this data

- Times come from Jira with minute precision. Cycle time is measured from the first move to In Progress, as section 8 says; blocked time is not subtracted.
- The cumulative flow file has three points only. A Jira CFD screenshot can be added as evidence.