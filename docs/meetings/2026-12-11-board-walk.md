# Meeting Record: Board Walk (Friday)

| | |
|---|---|
| Meeting type | Board walk |
| Date | 2026-12-11 |
| Time / duration | Planned for 20:00 (Kanban policies section 10); held earlier the same day in writing in the team chat because of a class |
| Format | Written (team chat), numbered questions from the Flow Lead |
| Record written by | İsmail Esat Uluöz, on 2026-12-11, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (written, questions) |
| Mehmet Balcı | Service Request Manager | yes (written) |
| Tufan Sengel | Architecture & Design | yes (written) |
| İbrahim As | Test & Quality | yes (written) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written) |

## Board at the time of the answers

- Review (0/2): empty. HD-38 (PR #29) was merged on 2026-12-11 11:39 and HD-44 (PR #28) on 2026-12-10 22:24.
- In Progress (1/4): HD-43 (metrics and flow review 1, İsmail Esat Uluöz)
- Ready (0/6): empty

## Card by card

| Card / topic | Answer |
|---|---|
| HD-38 (PR #29) | İbrahim As: reviewed and approved PR #29; the two changes he asked for were made and the last CI run is green. Tufan Sengel: merged, Done, no blocker. |
| HD-44 (PR #28) | Ahmet Hakan Yıldırım: reviewed PR #28 on 2026-12-10; first requested changes (AI log rows and template), İbrahim As fixed them, approved at 21:52, İbrahim As merged at 22:24. HD-44 is Done. |
| HD-43 | İsmail Esat Uluöz: the metrics and meeting records are on the branch; the flow review 1 record is added after the meeting and the PR is opened. Mehmet Balcı: reviews it the next morning. |
| Ready is empty | Now that HD-7 is Done, the cards that waited for it can start. Ahmet Hakan Yıldırım: HD-10 (reopen) is his and he is ready to start; he does not start while Review is 2/2. İbrahim As: can pull HD-41, no technical blocker. Tufan Sengel: can pull HD-46 (HD-6 cycle 2); HD-39 (sequence diagrams) is also his. All three pull their card with Mehmet Balcı's written approval if the narrow Ready rule is approved at flow review 1, otherwise they wait for the replenishment on Monday. Mehmet Balcı: take HD-8, HD-10 and HD-41 into Ready with the narrow rule without waiting for Monday; HD-8 is his own card, so one more member approves it. |
| HD-45 owner | Mehmet Balcı: decided at the replenishment on Monday; Tufan Sengel (StatusHistory design) or İsmail Esat Uluöz (HD-34 waits for it; he wrote `changeStatus`). Tufan Sengel: the StatusHistory design is his; the code owner is decided on Monday. |
| New cards | Tufan Sengel opens a documentation card for the SR-15 diagram update (HD-47, "Add the category change (SR-15) to the use case and class diagrams"). HD-46 was opened for the second HD-6 cycle. |
| Blockers | None (Mehmet Balcı, Tufan Sengel, İbrahim As, Ahmet Hakan Yıldırım). |

## Notes

- HD-38 was moved Review → Backlog → Done on 2026-12-11 11:40; the Backlog move was a mistake and lasted about 22 seconds (Tufan Sengel's note).
- PR #28 was merged with a normal merge commit (`ef73c4b`, not squashed), but its title does not follow the format `HD-xx: Merge PR #N - description` (Tufan Sengel's note).

## Decisions and open items

- The narrow Ready rule and the pulls of HD-8, HD-10, HD-41 and HD-46 depend on flow review 1 (see `2026-12-11-flow-review-1.md`).
- HD-45 owner: replenishment on 2026-12-14.
