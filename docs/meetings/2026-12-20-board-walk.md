# Meeting Record: Board Walk and Week 4 Plan

| | |
|---|---|
| Meeting type | Board walk (part 1: cards) and process review (part 2: week 4 plan) |
| Date | 2026-12-20 |
| Format | Questions from the Flow Lead and answers from each member, written in the team chat |
| Record written by | İsmail Esat Uluöz, from the members' written answers |

## Attendees

| Name | Role | Present |
|---|---|---|
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (led the meeting) |
| Mehmet Balcı | Service Request Manager | yes |
| Tufan Sengel | Architecture & Design | yes |
| İbrahim As | Test & Quality | yes |
| Ahmet Hakan Yıldırım | DevOps & CI | yes |

## Part 1: Board walk

| Card / topic | Answer |
|---|---|
| HD-55 (PR #36) | Ahmet Hakan Yıldırım: merges it, moves the card to Done and deletes the branch. |
| HD-56 (PR #38) | Tufan Sengel: İbrahim As approved; main merged into the branch, CI green, card in Review; he merges it. İbrahim As: checked the changes he asked for and approved PR #38. |
| HD-54 | Ahmet Hakan Yıldırım: starts after HD-55 is merged. |
| HD-45 (ticket history) | Owner İbrahim As (proposed by Mehmet Balcı; no objection from Tufan Sengel or Ahmet Hakan Yıldırım). Tufan Sengel owns the StatusHistory design and will agree a time with İbrahim As. İbrahim As: one history table for the four change types; HD-45 covers the infrastructure and the status entries, the assignment entries go to HD-62 (if Mehmet Balcı agrees). |
| HD-57 (status endpoint) | Reopen is split into its own card (Mehmet Balcı, Ahmet Hakan Yıldırım). HD-57 keeps start, resolve and close, and stores the closing time. The assignee is not stored in HD-57; it comes with Tufan Sengel's assignment cards. |
| Reopen endpoint | Ahmet Hakan Yıldırım opens the card (HD-64) and links it to HD-57; the `closedAt` note from PR #33 goes to that card. |
| Assignment cards | Tufan Sengel opened HD-61 (technicians and the ticket assignee stored in the database) and HD-62 (assignment endpoint). HD-57 waits for HD-61 and is started as a stacked branch when the HD-61 branch is pushed. Reading the actor headers is shared by HD-57 and HD-62; whichever comes first, the other reuses it. |
| HD-58 (CR-01) | Mehmet Balcı: the customer answered, no open question is left; he starts when the card is in Ready. Tufan Sengel reviews the PR. |
| HD-59, HD-60 | Mehmet Balcı approved both into Ready under the narrow Ready rule (flow review 1, D2) on 2026-12-20, because İsmail Esat Uluöz had no card to pull. |
| Blockers | None (Tufan Sengel, İbrahim As, Ahmet Hakan Yıldırım). İbrahim As had no open card before HD-45. |

## Part 2: Process and week 4 plan

### Week 3 metrics

The Flow Lead presented `docs/metrics/2026-W3-summary.md`: 6 cards Done, median cycle time 36.7 h, one WIP breach (Review 3/2 on 2026-12-17 for one minute), three cards longer than 24 hours in Review (HD-43, HD-8, HD-55). HD-8 got its first review after about 21 hours (PR opened 2026-12-16 12:27, first review 2026-12-17 09:42), so it was not a backup reviewer case; D1 is about the first review, not the total time in Review (Mehmet Balcı, review of PR #39).

### Answers

| Topic | Answers |
|---|---|
| Review breach of 2026-12-17 | Tufan Sengel: his move; HD-27 had entered Review and he moved HD-56 without looking at the board, then moved it back one minute later. He now checks the board right before moving a card. |
| Backup reviewer (D1) | Ahmet Hakan Yıldırım: HD-55 passed 24 hours in Review while it was waiting for his own fixes (AI section and main merge), so it was not a backup case. Proposal from Mehmet Balcı, Ahmet Hakan Yıldırım and İbrahim As: when 24 hours pass without a first review, the PR author calls the backup reviewer in the team chat and writes the hand-over in the PR. |
| Ready skipped (HD-10, HD-41, HD-56) | HD-10: Ahmet Hakan Yıldırım says Mehmet Balcı's D2 approval was written, but he forgot to move the card to Ready in Jira. HD-41: İbrahim As could not confirm a written approval; both moves were in the same minute on 2026-12-14 22:16. HD-56: Tufan Sengel moved it from Backlog to In Progress without an approval. All three will move cards through Ready from now on. Mehmet Balcı (2026-12-21, review of PR #39): for HD-10 Ahmet Hakan Yıldırım's message was Mehmet Balcı's proposal of 2026-12-15, not an approval; HD-41 had no approval. HD-10, HD-41 and HD-56 are recorded as exceptions to the Ready rule. |
| Changes requested in Review | Kanban policies v0.5 say the card returns to In Progress. Two versions: İsmail Esat Uluöz proposed that adding a missing PR description or document keeps the card in Review (Ahmet Hakan Yıldırım agreed). İbrahim As proposed the stricter version: the card returns to In Progress when code, tests or document content change; only changes to the PR description, links or checklist stay in Review. Mehmet Balcı: both versions go to flow review 2 on 2026-12-25. |
| AD-1 (actor headers) | Tufan Sengel updated PR #38 so that read requests also use the headers: the ticket list (HD-49), reading comments and the dashboard. Approved by Mehmet Balcı, Ahmet Hakan Yıldırım, İbrahim As, Tufan Sengel and İsmail Esat Uluöz; HD-49 reads both headers and filters the list by the actor's access (İbrahim As). |
| Review times for flow review 2 (A3) | Ahmet Hakan Yıldırım shares them on 2026-12-23. |
| Week 4 owners | CR-01 document, acceptance criteria and traceability v2: Mehmet Balcı. CR-01 code: Tufan Sengel; İbrahim As supports the regression tests. Diagram update after escalation (A10): Tufan Sengel. Test deployment, v0.2 tag and rollback rehearsal: Ahmet Hakan Yıldırım (HD-65). İbrahim As offers to help with the test and CI evidence of traceability v2 (HD-48). Note: at the 2026-12-21 replenishment the CR-01 code moved to İbrahim As, after HD-45 (Tufan Sengel and İbrahim As agreed in the team chat). |
| Risks | Mehmet Balcı: HD-49 (requesters see their own tickets) is needed for the demo but has no owner. Ahmet Hakan Yıldırım: the test deployment uses Docker Compose with the GHCR image, and rollback means going back to the image of the previous commit SHA; there is no separate server. To be noted in R16. |

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | HD-45 is owned by İbrahim As; Tufan Sengel supports with the StatusHistory design. | İbrahim As |
| D2 | Reopen through the API is its own card (HD-64, Ahmet Hakan Yıldırım). HD-57 keeps start, resolve and close and stores the closing time. | Mehmet Balcı |
| D3 | HD-57 starts as a stacked branch on HD-61 when that branch is pushed. | İsmail Esat Uluöz, Tufan Sengel |
| D4 | AD-1 is approved by all five members and covers read requests too; HD-49 reads the actor headers. | Tufan Sengel |

## Action items

| # | Action | Owner | Due |
|---|---|---|---|
| A1 | Confirm the written D2 approvals for HD-10 and HD-41. | Mehmet Balcı | done 2026-12-21: no approvals, recorded as exceptions |
| A2 | Agree the StatusHistory design for HD-45. | Tufan Sengel, İbrahim As | – |
| A3 | Share the review times from GitHub. | Ahmet Hakan Yıldırım | 2026-12-23 |
| A4 | Add the test deployment note to R16 in the risk register. | İsmail Esat Uluöz | – |
| A5 | Find an owner for HD-49 at the next replenishment. | Mehmet Balcı | next replenishment |
| A6 | Put the two proposals (backup reviewer hand-over, changes requested in Review) on the flow review 2 agenda. | İsmail Esat Uluöz | 2026-12-25 |
