# Week 2 metrics (2026-12-05 16:30 to 2026-12-10 18:05)

Exported by İsmail Esat Uluöz on 2026-12-10 at about 18:05 (UTC+3) from the Jira history of every HD card (status changes only). The window starts where week 1 ended. Moves after 18:05 count for week 3. Real data, not edited afterwards. Definitions: Kanban policies v0.5, sections 8 and 9.

Prepared with AI assistance (Claude): reading the Jira history, the calculations and the wording of this summary. Recorded in `docs/ai-assistance-log.md`.

| Metric | Value | File |
|---|---|---|
| WIP at the end of the week | Backlog 13, Ready 0, In Progress 2, Review 1, Done 26 | `2026-W2-wip.csv` |
| Throughput | 11 cards reached Done (HD-6, 7, 9, 19, 23, 25, 26, 32, 35, 40, 44) | `2026-W2-cycle-time.csv` |
| Cycle time (first In Progress to Done) | average 18.74 h (0.78 days), median 3.35 h (0.14 days), 85th percentile 49.3 h (2.05 days, nearest rank) | `2026-W2-cycle-time.csv` |
| Work item age (open cards) | HD-38 2.13 days (In Progress), HD-42 2.09 days (Review), HD-43 0.00 days (In Progress) | `2026-W2-work-item-age.csv` |
| Cumulative flow | 2026-12-05 16:30, end of day 2026-12-06 to 2026-12-09, and the export time | `2026-W2-cfd.csv` |
| WIP limit breaches | 0 (week 1: 2) | `wip-breaches.csv` (no new rows) |
| Review column full (2/2) | 7 times, 11.3 h in total; longest 6.0 h (HD-6 and HD-40, 2026-12-08 03:32 to 09:33) | `2026-W2-review-full.csv` |

## Observations

- The average is pulled up by HD-7 (74.3 h), HD-25 (49.3 h) and HD-9 (42.4 h). HD-9 and HD-25 started in week 1. Most of HD-7's time was In Progress (four TDD cycles); it spent 1.1 h in Review.
- Time in Review: HD-42 has waited 49.3 h (still in Review at the export time), HD-6 18.2 h, HD-40 10.5 h; all other cards less than 3 h. See the `review_hours` column.
- The Review column was full 7 times. While it was full, the policy says nobody starts new work. On 2026-12-10 HD-7 and HD-42 were both waiting; HD-43 could start only after PR #27 was merged at 17:17.
- No WIP limit was exceeded this week.

## Policy deviations visible in the data

- HD-44 went Backlog → In Progress without Ready on 2026-12-09 21:01; the work had been done before the card was moved.
- HD-23 entered Ready on 2026-12-05 (Saturday) outside a replenishment and passed Ready in the same minute.
- Cards accepted at the replenishment on 2026-12-07 were moved to Ready in Jira on 2026-12-08.
- HD-43 was moved to In Progress at 18:03, after the first commits on its branch (17:29).
- HD-41 went Ready → In Progress → Backlog in the same minute (2026-12-08 16:41).
- HD-6 is Done, but its history and same-technician criteria were moved to HD-45.

## Limits of this data

- Times come from Jira with minute precision. Cycle time is measured from the first move to In Progress, as section 8 says; blocked time is not subtracted.
- Moves in the same minute are ordered by the Jira changelog.
- `review_hours` adds up every period a card spent in Review.
