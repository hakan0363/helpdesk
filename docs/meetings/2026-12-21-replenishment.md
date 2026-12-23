# Meeting Record: Replenishment 4

| | |
|---|---|
| Meeting type | Replenishment |
| Date | 2026-12-21 |
| Format | Written (team chat): proposal from the Service Request Manager, answers from each member |
| Record written by | İsmail Esat Uluöz, from the team chat messages |

## Attendees

| Name | Role | Present |
|---|---|---|
| Mehmet Balcı | Service Request Manager | yes (written; made the proposal) |
| İsmail Esat Uluöz | Service Delivery Manager (Flow Lead) | yes (written) |
| Ahmet Hakan Yıldırım | DevOps & CI | yes (written) |
| İbrahim As | Test & Quality | yes (written) |
| Tufan Sengel | Architecture & Design | yes (written); no objection, approved |

## Board before the meeting

- Ready: HD-45 (İbrahim As). Mehmet Balcı first counted 4 free places; after HD-54 moved to In Progress he corrected this to 5.
- In Progress: HD-54, HD-59, HD-60.

## Proposal (Mehmet Balcı)

- Into Ready: HD-58 (Mehmet Balcı, CR-01 documents), HD-61 (Tufan Sengel, technicians and the ticket assignee in the database), HD-65 (Ahmet Hakan Yıldırım, test deployment, v0.2 tag, rollback rehearsal), HD-48 (Mehmet Balcı, traceability matrix v2), and as a fifth card HD-63 (Tufan Sengel, class diagram).
- Not taken now: HD-62, HD-57 and HD-64 wait for HD-61; HD-50 and HD-34 wait for HD-45.
- CR-01 code: İbrahim As, after HD-45. The card is opened when HD-58 is merged and enters Ready under the narrow Ready rule.
- HD-49 (ticket list): needed for the demo, can start after HD-61; owner wanted.
- Code freeze on 2026-12-29. Cards proposed to be left out and written as "not done" in the final report: HD-50, HD-51, HD-34, HD-37, HD-39, HD-29, HD-30, HD-52, HD-53. HD-33 (comments) was a customer request and is discussed separately. At least one NFR check must be done.
- When Ready drops to 2 cards, Mehmet Balcı pulls the next card into Ready from this order without waiting for Monday, and writes it in the team chat: HD-63, CR-01 code, HD-62, HD-57, HD-49, HD-64, HD-36, HD-33. Cards are pulled when their dependencies are done. Whether this stays is discussed at flow review 2 on 2026-12-25.

## Answers

| Member | Answer |
|---|---|
| Ahmet Hakan Yıldırım | No objection; HD-65 into Ready is fine. He moved HD-54 to In Progress and pulls HD-65 when HD-54 is in Review. CR-01 code with İbrahim As is fine. He cannot take HD-49 now (HD-54, HD-65 and HD-64 are his); if HD-49 still has no owner when HD-65 ends, he looks again. Agrees to both added points: code freeze on 2026-12-29 with only bug fixes on `main` afterwards; no objection to leaving out HD-37; he makes the v1.0 tag and the final deployment evidence from the frozen `main` on 2026-12-29 to 2026-12-30. NFR check: NFR-04 (health UP within 60 s) is measured by the smoke test in every CI run (`docker-image` job) and can be shown in the final report as the NFR check done. The order is fine; HD-64 waits for HD-57. The owner is told in the team chat when a card enters Ready. |
| İbrahim As | No objection to the four cards. Takes the CR-01 implementation after HD-45, following the updated requirements once HD-58 is merged. HD-49 is better taken by another member so that he can focus on HD-45 and CR-01. Agrees to the code freeze on 2026-12-29 and to reducing the scope; HD-33 is a customer request and is assessed separately; at least one NFR check should be completed. Agrees to the order when Ready drops to 2; to be reviewed at flow review 2 on 2026-12-25. |
| İsmail Esat Uluöz | No objection to the four cards. HD-61 should start first, because HD-62, HD-57, HD-64 and HD-49 wait for it. The CR-01 code was assigned to Tufan Sengel at the 2026-12-20 board walk; it moves to İbrahim As if Tufan Sengel and İbrahim As agree. HD-49 needs an owner, not Tufan Sengel, who has HD-61, HD-62 and HD-63. Agrees to the code freeze on 2026-12-29; cards left out are written as "not done" in the final report with the reason. HD-33 and which NFR check is done by whom go to flow review 2. The Ready order is recorded as a trial until 2026-12-25; Mehmet Balcı's own cards still need a second approver. |
| Tufan Sengel | No objection; approved. |

## Decisions

| # | Decision | Owner |
|---|---|---|
| D1 | Into Ready: HD-58, HD-61, HD-65, HD-48 and HD-63 (moved by Mehmet Balcı on 2026-12-21 at 14:34). HD-61 starts first. | Mehmet Balcı |
| D2 | The CR-01 code goes to İbrahim As, after HD-45 (Tufan Sengel and İbrahim As agreed). The card is opened when HD-58 is merged. | İbrahim As |
| D3 | Code freeze on 2026-12-29; after that only bug fixes go into `main`. v1.0 tag and final deployment evidence from the frozen `main` on 2026-12-29 to 2026-12-30. | Ahmet Hakan Yıldırım |
| D4 | The scope is reduced: HD-34, HD-37, HD-50, HD-51, HD-52 and HD-53 are left out and written as "not done" in the final report with the reason. HD-33 is assessed separately. | Mehmet Balcı |
| D5 | NFR-04, measured by the smoke test in every CI run, is shown in the final report as an NFR check; which other NFR check is done, and by whom, goes to flow review 2. | Ahmet Hakan Yıldırım |
| D6 | Trial until flow review 2: when Ready drops to 2 cards, Mehmet Balcı pulls the next card from the agreed order and writes it in the team chat; the owner is told when a card enters Ready. His own cards still need a second approver. | Mehmet Balcı |

## Action items

| # | Action | Owner | Due |
|---|---|---|---|
| A1 | Open the CR-01 code card when HD-58 is merged. | Mehmet Balcı | after HD-58 |
| A2 | Find an owner for HD-49. | Mehmet Balcı | when HD-61 is done |
| A3 | Put HD-33, the second NFR check and the Ready trial on the flow review 2 agenda. | İsmail Esat Uluöz | 2026-12-25 |

## Notes

- The proposal listed nine cards to be left out; six are left out (D4). HD-29, HD-30 and HD-39 stay in scope because the course asks for two form-based specifications, three usage scenarios and two sequence diagrams (Mehmet Balcı, review of PR #49).
- After the meeting (Jira): the CR-01 code card is HD-67 (İbrahim As, Done); HD-49 was taken by İbrahim As (Done).
