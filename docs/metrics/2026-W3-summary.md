# Week 3 metrics (2026-12-11 18:45 to 2026-12-18 23:59)

Exported by İsmail Esat Uluöz from the Jira history of every HD card (status changes only). The window starts where week 2 ended. Real data, not edited afterwards. Definitions: Kanban policies v0.5, sections 8 and 9.

Prepared with AI assistance (Claude): reading the Jira history, the calculations and the wording of this summary. Recorded in `docs/ai-assistance-log.md`.

| Metric | Value | File |
|---|---|---|
| WIP at the end of the week | Backlog 14, Ready 2, In Progress 1, Review 2, Done 34 | `2026-W3-wip.csv` |
| Throughput | 6 cards reached Done (HD-8, 10, 41, 43, 46, 47) | `2026-W3-cycle-time.csv` |
| Cycle time (first In Progress to Done) | average 62.33 h (2.60 days), median 36.70 h (1.53 days), 85th percentile 166.05 h (6.92 days, nearest rank) | `2026-W3-cycle-time.csv` |
| Work item age (open cards) | HD-27 2.48 days (Review), HD-55 2.40 days (Review), HD-56 1.06 days (In Progress) | `2026-W3-work-item-age.csv` |
| Cumulative flow | 2026-12-11 18:45, end of day 2026-12-12 to 2026-12-18 | `2026-W3-cfd.csv` |
| WIP limit breaches | 1 (Review 3/2 on 2026-12-17 from 22:59 to 23:00) | `wip-breaches.csv` |
| Review column full (2/2 or more) | 6 times, 60.4 h in total; longest from 2026-12-17 22:52, still full at the end of the week (HD-27, HD-55) | `2026-W3-review-full.csv` |

## Observations

- The 85th percentile is HD-41 (166.1 h): its first move to In Progress was on 2026-12-08, when it was moved back to Backlog the same minute because it waited for HD-7. Without that first move, its cycle time would be about 16 h. HD-43 (101.3 h) started in week 2.
- Time in Review: HD-43 72.1 h, HD-8 24.4 h, HD-46 22.2 h; the other Done cards less than 8 h. At the end of the week HD-55 had been in Review for 57.4 h and HD-27 for 48.4 h.
- Backup reviewer rule (flow review 1, D1: backup after 24 hours): in week 3, three cards stayed in Review longer than 24 hours (HD-43, HD-8 and HD-55). This is input for flow review 2.
- Three cards went back from Review to In Progress after review comments (HD-8, HD-46, HD-47). Whether this should be the rule is an open point from flow review 1 (Tufan Sengel).

## Policy deviations visible in the data

- HD-10 went Backlog → In Progress without Ready on 2026-12-15 12:09, and In Progress → Review → In Progress in the same minute at 12:32.
- HD-41 went Backlog → Ready → In Progress in the same minute on 2026-12-14 22:16.
- HD-56 went Backlog → In Progress without Ready on 2026-12-17 22:31. Its move to Review at 22:59 made Review 3/2 for one minute; it went back to In Progress at 23:00.

## Limits of this data

- Times come from Jira with minute precision. Cycle time is measured from the first move to In Progress, as section 8 says; blocked time is not subtracted.
- Moves in the same minute are ordered by the Jira changelog.
- `review_hours` adds up every period a card spent in Review.
