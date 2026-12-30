# Week 4 metrics (2026-12-19 00:00 to 2026-12-24 23:59)

Exported by İsmail Esat Uluöz from the Jira history of every HD card (status changes only). The window starts where week 3 ended. Real data, not edited afterwards. Definitions: Kanban policies v0.6, sections 8 and 9.

| Metric | Value | File |
|---|---|---|
| WIP at the end of the week | Backlog 8, Ready 5, In Progress 1, Review 2, Done 56 | `2026-W4-wip.csv` |
| Throughput | 22 cards reached Done (HD-27, 29, 36, 45, 48, 49, 52, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 66, 67, 68, 69, 70) | `2026-W4-cycle-time.csv` |
| Throughput per day | 19 Dec 1, 20 Dec 0, 21 Dec 4, 22 Dec 6, 23 Dec 6, 24 Dec 5 | `2026-W4-cfd.csv` |
| Cycle time (first In Progress to Done) | average 27.19 h (1.13 days), median 17.02 h (0.71 days), 85th percentile 47.60 h (1.98 days, nearest rank) | `2026-W4-cycle-time.csv` |
| Work item age (open cards) | HD-65 1.97 days (In Progress), HD-72 0.36 days (Review), HD-37 0.33 days (Review) | `2026-W4-work-item-age.csv` |
| Cumulative flow | 2026-12-19 00:00, end of day 2026-12-19 to 2026-12-24 | `2026-W4-cfd.csv` |
| WIP limit breaches | 1 (Review 3/2 on 2026-12-24 from 14:11 to 14:18: HD-36, HD-68, HD-70) | `wip-breaches.csv` |
| Review column full (2/2 or more) | 19 times, 38.9 h in total; longest from 2026-12-23 00:37 to 13:04 (12.5 h, HD-48 and HD-66); still full at the end of the week since 19:02 (HD-37, HD-72) | `2026-W4-review-full.csv` |

## Observations

- Throughput rose from 6 cards in week 3 to 22 in week 4. Cycle time fell: median 17.0 h (week 3: 36.7 h), 85th percentile 47.6 h (week 3: 166.1 h).
- The longest cycle times are the three cards that started in week 3: HD-55 117.4 h (117.2 h of it in Review), HD-27 82.6 h (48.3 h in Review) and HD-56 76.1 h. Of the cards started in week 4, HD-66 (47.6 h) and HD-48 (39.2 h) took longest.
- Backup reviewer rule (flow review 1, D1: backup after 24 hours): two cards were in Review longer than 24 hours, HD-55 and HD-27. Both had entered Review in week 3. No card that entered Review in week 4 stayed there longer than 24 hours; the longest were HD-48 (17.0 h over two periods), HD-66 (16.8 h) and HD-68 (15.2 h).
- Four cards went back from Review to In Progress after review comments: HD-48, HD-59, HD-60 and HD-67.
- Ready held between 1 and 6 cards during the week and In Progress at most 4: both reached their limits but did not go over them.

## Policy deviations visible in the data

- HD-49 went Backlog → Ready → In Progress in the same minute on 2026-12-22 23:11.
- HD-37 went Backlog → Ready → In Progress in the same minute on 2026-12-24 16:02.
- HD-67 went Ready → In Progress → Review in the same minute on 2026-12-22 14:05.

## Limits of this data

- Times come from Jira with minute precision. Cycle time is measured from the first move to In Progress, as section 8 says; blocked time is not subtracted.
- Moves in the same minute are ordered by the Jira changelog.
- `review_hours` adds up every period a card spent in Review.
- The Jira search returns only the newest status changes of a card. For every card that reached Done in the window the full history was read separately, so the cycle times use the complete history.
- Corrected on 2026-12-30 (HD-90): HD-38 was counted in Backlog instead of Done, because two moves in the same minute (2026-12-11 11:40) were read in the wrong order. Backlog is one lower and Done one higher in `2026-W4-wip.csv` and `2026-W4-cfd.csv`. Throughput, cycle time and breaches did not change.
