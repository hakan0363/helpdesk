# Meeting Record: Replenishment 1

| | |
|---|---|
| Meeting type | Replenishment |
| Date | 2026-12-05 |
| Time / duration | 13:30, 20 minutes |
| Format | In person |
| Record written by | İsmail Esat Uluöz |

## Attendees

| Name | Role | Present |
|---|---|---|
| Mehmet Balcı | Service Request Manager | yes |
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes |

## Board before the meeting

- In Progress: HD-9, HD-21 (İbrahim As)
- Ready: empty
- Review: empty

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | Ready order (Ready limit 6): HD-20, HD-25, HD-7, HD-6, HD-19, HD-18. The Service Request Manager confirmed that their acceptance criteria match the current requirements register. | Mehmet Balcı |
| D2 | Dependencies are linked in Jira: HD-8 is blocked by HD-6 and HD-7; HD-10 is blocked by HD-7. | Mehmet Balcı |
| D3 | HD-18 may enter Ready because the comment use case (SR-14) was added to its acceptance criteria. | Mehmet Balcı |
| D4 | HD-21 is not moved back to Backlog (see exceptions below), so that its cycle time stays correct. The exception is recorded here. | Mehmet Balcı, İsmail Esat Uluöz |

## Exceptions to the Kanban policies (section 3, Backlog exit)

| Card | What happened | Reason / action |
|---|---|---|
| HD-16 (risk register) | Moved to Ready on 2026-12-04 outside a replenishment meeting. | Week 1 deliverable. Mehmet Balcı confirmed the acceptance criteria in the team chat before the move. |
| HD-17 (technology stack) | Moved to Ready on 2026-12-04 outside a replenishment meeting. | Week 1 deliverable, confirmed by the Service Request Manager before the move. |
| HD-24 (Kanban policies v0.5) | Moved to Ready on 2026-12-05 before this record was written. | Week 1 deliverable (meeting rhythm). Mehmet Balcı confirmed the acceptance criteria in the team chat before the move. |
| HD-21 (test strategy) | Moved from Backlog directly to In Progress on 2026-12-05 01:36, without Ready. | Not moved back (D4). Mehmet Balcı confirmed the acceptance criteria with one addition: the strategy describes how NFR-01 to NFR-04 are tested (timing, usability, auth suite, smoke) and resolves the 10,000 / 1,000 question in NFR-01. İbrahim As adds this to the card. |

From the next replenishment on (Monday 20:10), cards enter Ready only at the meeting.

## Action items

| # | Action | Owner | Due |
|---|---|---|---|
| A1 | Add the NFR criterion to HD-21 and the line "TDD owner: İbrahim As" to HD-9. | İbrahim As (reminded by İsmail Esat Uluöz) | next board walk |
| A2 | Write this record and the kickoff record and open the PR. | İsmail Esat Uluöz | 2026-12-05 |

## Open items for the next board walk

- HD-9 has scenarios that depend on HD-7 (transition to IN_PROGRESS) and HD-10 (reopen restarts the clock).
