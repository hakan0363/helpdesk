# Week 5 metrics (2026-12-25 00:00 to 2026-12-30 12:55)

Exported on 2026-12-30 by İsmail Esat Uluöz from the Jira history of every HD card (status changes only). The window starts where week 4 ended. This is the last export of the project. Real data, not edited afterwards. Definitions: Kanban policies v0.7, sections 8 and 9.

Not included, because they finish after this export: HD-78 (release), HD-87 (final report) and HD-90 (this card).

| Metric | Value | File |
|---|---|---|
| WIP at the time of the export | Backlog 3, Ready 0, In Progress 3, Review 0, Done 86 | `2026-W5-wip.csv` |
| Throughput | 30 cards reached Done (HD-28, 30, 33, 37, 39, 53, 64, 65, 71, 72, 73, 74, 75, 76, 77, 79, 80, 81, 82, 83, 84, 85, 86, 88, 89, 91, 92, 93, 94, 95) | `2026-W5-cycle-time.csv` |
| Throughput per day | 25 Dec 9, 26 Dec 17, 27 Dec 0, 28 Dec 0, 29 Dec 3, 30 Dec 1 (until 12:55) | `2026-W5-cfd.csv` |
| Cycle time (first In Progress to Done) | average 10.38 h (0.43 days), median 5.01 h (0.21 days), 85th percentile 12.68 h (0.53 days, nearest rank) | `2026-W5-cycle-time.csv` |
| Work item age (open cards) | HD-87 3.95 days, HD-90 1.05 days, HD-78 1.03 days (all In Progress) | `2026-W5-work-item-age.csv` |
| Cumulative flow | 2026-12-25 00:00, end of day 2026-12-25 to 2026-12-29, 2026-12-30 12:55 | `2026-W5-cfd.csv` |
| WIP limit breaches | 1 (Review 3/2 on 2026-12-25 from 22:30 to 22:33: HD-28, HD-53, HD-77) | `wip-breaches.csv` |
| Review column full (2/2 or more) | 18 times, 18.2 h in total (the first one had started on 2026-12-24); longest from 2026-12-25 02:17 to 12:23 (10.1 h, HD-64 and HD-72) | `2026-W5-review-full.csv` |

The 3 cards in Backlog (HD-34, HD-50, HD-51) are out of scope for this release.

## Observations

- Throughput rose from 22 cards in week 4 to 30. Median cycle time fell from 17.0 h to 5.0 h, the 85th percentile from 47.6 h to 12.7 h. Many cards of this week were small document cards.
- Review was full for 18.2 h (week 4: 38.9 h). No card stayed in Review longer than 24 hours, so the backup reviewer rule was not needed. The longest single period was HD-64 (12.1 h).
- The longest cycle time is HD-83 (91.9 h). The card waited in In Progress for the customer acceptance of 2026-12-30.
- Five cards went back from Review to In Progress: HD-53, HD-72, HD-75 (twice), HD-82 and HD-89.
- No card was moved back from Done.
- Ready held at most 5 cards and In Progress at most 4, so neither limit was exceeded.

## Policy deviations visible in the data

- HD-71 (2026-12-25 00:10), HD-77 (2026-12-25 13:15), HD-84 (2026-12-26 12:51) and HD-86 (2026-12-26 13:41) went Backlog → Ready → In Progress in the same minute.
- HD-65 went In Progress → Review → Done in the same minute on 2026-12-25 00:11.
- HD-95 was moved to In Progress on 2026-12-28 11:38 and back to Backlog at 11:39, before the replenishment. It entered Ready at 22:27 and In Progress at 23:05. Its cycle time (12.52 h) counts from the first move, as section 8 says.

## Limits of this data

- Times come from Jira with minute precision. Cycle time is measured from the first move to In Progress, as section 8 says; blocked time is not subtracted.
- Moves in the same minute are ordered by the Jira changelog.
- `review_hours` adds up every period a card spent in Review.
- For every card that reached Done in the window the full history was read.
- The window is 5.5 days; week 4 had 6 days and week 3 had 7.
