# Week 2 metrics (2026-12-05 16:30 to 2026-12-11 18:45)

Exported by İsmail Esat Uluöz on 2026-12-11 at about 18:45 (UTC+3) from the Jira history of every HD card (status changes only). The window starts where week 1 ended and covers all of week 2 (Plan v3.1: 5 to 11 Dec). A first export on 2026-12-10 at 18:05 was extended to this time after flow review 1, so that the Review breach of 2026-12-10 21:20 is part of week 2. Real data, not edited afterwards. Definitions: Kanban policies v0.5, sections 8 and 9.

Prepared with AI assistance (Claude): reading the Jira history, the calculations and the wording of this summary. Recorded in `docs/ai-assistance-log.md`.

| Metric | Value | File |
|---|---|---|
| WIP at the end of the week | Backlog 16, Ready 0, In Progress 1, Review 0, Done 28 | `2026-W2-wip.csv` |
| Throughput | 13 cards reached Done (HD-6, 7, 9, 19, 23, 25, 26, 32, 35, 38, 40, 42, 44) | `2026-W2-cycle-time.csv` |
| Cycle time (first In Progress to Done) | average 27.12 h (1.13 days), median 19.58 h (0.82 days), 85th percentile 68.62 h (2.86 days, nearest rank) | `2026-W2-cycle-time.csv` |
| Work item age (open cards) | HD-43 1.03 days (In Progress) | `2026-W2-work-item-age.csv` |
| Cumulative flow | 2026-12-05 16:30, end of day 2026-12-06 to 2026-12-10, and the export time | `2026-W2-cfd.csv` |
| WIP limit breaches | 1 (Review 3/2 on 2026-12-10 from 21:20 to 21:34; week 1: 2) | `wip-breaches.csv` |
| Review column full (2/2 or more) | 8 times, 12.4 h in total; longest 6.0 h (HD-6 and HD-40, 2026-12-08 03:32 to 09:33) | `2026-W2-review-full.csv` |

## Observations

- The average is pulled up by HD-7 (74.3 h), HD-38 (68.6 h) and HD-42 (53.6 h). Most of HD-7's time was In Progress (four TDD cycles); it spent 1.1 h in Review.
- Time in Review: HD-42 52.8 h, HD-6 18.2 h, HD-38 14.4 h, HD-40 10.5 h; all other cards less than 3 h. See the `review_hours` column.
- The Review column was full 8 times. While it is full, the policy says nobody starts new work.
- The only WIP breach happened when HD-44 was moved back from Done to Review for its second PR (#28) while HD-42 and HD-38 were in Review.

## Policy deviations visible in the data

- HD-44 went Backlog → In Progress without Ready on 2026-12-09 21:01; the exception was approved in writing by Mehmet Balcı and İbrahim As (2026-12-09 board walk record). It was moved back from Done to Review on 2026-12-10 21:20 for PR #28 and was Done again at 22:26.
- HD-38 went Review → Backlog → Done in the same minute on 2026-12-11 11:40; the Backlog move was a mistake.
- HD-23 entered Ready on 2026-12-05 (Saturday) outside a replenishment and passed Ready in the same minute.
- Cards accepted at the replenishment on 2026-12-07 were moved to Ready in Jira on 2026-12-08.
- HD-43 was moved to In Progress at 2026-12-10 18:03, after the first commits on its branch (17:29).
- HD-41 went Ready → In Progress → Backlog in the same minute (2026-12-08 16:41).
- HD-6 is Done, but its history and same-technician criteria were moved to HD-45 and HD-46.

## Limits of this data

- Times come from Jira with minute precision. Cycle time is measured from the first move to In Progress, as section 8 says; blocked time is not subtracted.
- Moves in the same minute are ordered by the Jira changelog.
- `review_hours` adds up every period a card spent in Review. When changes were requested, some cards stayed in Review instead of going back to In Progress (for example HD-38), so their Review time also contains rework.
- A card that was Done twice (HD-44) is counted once, with its last Done time.
