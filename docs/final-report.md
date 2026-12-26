# Final Report

| | |
|---|---|
| Project | Topic 4: IT Help Desk and Service Request Workflow |
| Method | Kanban, team of five |
| Card | [HD-87](https://ithelpdesk-proje.atlassian.net/browse/HD-87) |
| State | Draft. Version 1.0 is completed with [HD-78](https://ithelpdesk-proje.atlassian.net/browse/HD-78) |

This report summarises the project. The evidence stays in the linked documents; the [evidence index](evidence-index.md) lists all of it.

| Section | Author |
|---|---|
| 1. Scope and requirements | Mehmet Balcı |
| 2. Architecture and decisions | Tufan Sengel |
| 3. Testing results | İbrahim As |
| 4. CI, deployment and release | Ahmet Hakan Yıldırım |
| 5. Process, metrics and risks | İsmail Esat Uluöz |
| 6. Open limitations | All members |
| 7. Contributions and learning | Every member writes about their own work |
| 8. Use of AI tools | All members |

## 1. Scope and requirements

TO DO (Mehmet Balcı): scope, the most important requirements, the requirement changes CR-00, CR-01 and CR-02, what was not done and why.

## 2. Architecture and decisions

TO DO (Tufan Sengel): short overview, the decisions AD-1 to AD-3 with their reasons, limits of the architecture.

## 3. Testing results

TO DO (İbrahim As): test levels and results, coverage of the domain package, results of the non-functional requirements, important defects.

## 4. CI, deployment and release

TO DO (Ahmet Hakan Yıldırım): pipeline, deployment and rollback, problems in CI and how they were solved, release v1.0.

## 5. Process, metrics and risks

### 5.1 How we worked

We used one Kanban board with the columns Backlog, Ready, In Progress, Review and Done. The limits were 6 cards in Ready, 4 in In Progress and 2 in Review, and they stayed the same for the whole project. Every piece of work had a card, a branch and a pull request, and every pull request needed green CI and an approval from the review chain. The rules are in the [Kanban policies](kanban-policies.md). They changed only when the team agreed, and each version is in the change log of that document.

Most meetings were held in writing in the team chat: the Flow Lead sent numbered questions and every member answered them. The records are in [docs/meetings](meetings/).

### 5.2 Flow metrics

The numbers come from the Jira history of the cards. The definitions are in sections 8 and 9 of the Kanban policies.

| | Week 1 | Week 2 | Week 3 | Week 4 |
|---|---|---|---|---|
| Cards that reached Done | 15 | 13 | 6 | 22 |
| Cycle time, median | 1.05 h | 19.58 h | 36.70 h | 17.02 h |
| Cycle time, 85th percentile | 3.35 h | 68.62 h | 166.05 h | 47.60 h |
| WIP limit breaches | 2 | 1 | 1 | 1 |
| Review column full | not measured | 8 times, 12.4 h | 6 times, 60.4 h | 19 times, 38.9 h |
| Summary | [week 1](metrics/2026-W1-summary.md) | [week 2](metrics/2026-W2-summary.md) | [week 3](metrics/2026-W3-summary.md) | [week 4](metrics/2026-W4-summary.md) |

TO DO (İsmail Esat Uluöz): add week 5 when it is exported with HD-90.

Week 1 is not comparable with the other weeks, because most of its cards were short set-up and document cards. The five breaches were short and are listed in [wip-breaches.csv](metrics/wip-breaches.csv).

### 5.3 The bottleneck and what we changed

The bottleneck was the Review column. In week 2, HD-42 waited 52.8 hours in Review, and the column was full eight times. The reason was that each pull request had exactly one reviewer.

| Change | Decided | What the data shows |
|---|---|---|
| Backup reviewer after 24 hours | [Flow review 1](meetings/2026-12-11-flow-review-1.md) | In week 3, three cards were in Review for more than 24 hours. No card that entered Review in week 4 waited longer than 24 hours; the longest was 17.0 hours |
| A card goes to Done only when all its pull requests are merged, and it is not moved back | Flow review 1 | HD-44 was moved back from Done in week 2 and caused a breach. This did not happen again in weeks 3 and 4 |
| A new card is pulled into Ready when Ready drops to 2 | Trial from the [replenishment of 2026-12-21](meetings/2026-12-21-replenishment.md), kept at [flow review 2](meetings/2026-12-25-flow-review-2.md) | Cards entered Ready without waiting for the Monday meeting. 22 cards were finished in week 4 |

The bottleneck became smaller but did not disappear. In week 4 the Review column was still full 19 times, for 38.9 hours in total, because many more cards went through it. We also cannot say that the new rules alone caused the better cycle times: the cards of week 4 were different from those of week 3.

### 5.4 Deviations from the plan

- **Scope.** On 2026-12-21 the team left out six cards and set a code freeze for 2026-12-29. HD-37, HD-52 and HD-53 came back later and were finished. HD-34, HD-50 and HD-51 were not done; section 1 gives the reasons.
- **Meetings.** The policies plan three board walks a week. The repository has records of fewer board walks, and these were held in writing in the team chat.
- **Moving cards.** Some cards skipped Ready or passed through several columns in the same minute. Each weekly summary lists these cases under "Policy deviations".
- **TDD.** In HD-5 the test and the code were in the same commit. After that the Red, Green and Refactor steps were committed separately.

### 5.5 Risks

The [risk register](risk-register.md) had 18 risks. Five of them happened:

| Risk | What happened | Reaction |
|---|---|---|
| R1: pull requests pile up in Review | The Review column was the bottleneck in weeks 2 to 4 | Backup reviewer, Done rule |
| R2: CI is not ready in time | The first pull requests were merged without CI | A written exception until HD-13 was merged on 2026-12-04 |
| R3: TDD evidence is missing | HD-5 had test and code in one commit | Separate commits for every step |
| R12: merge conflicts | Several branches added rows to the same document at the same time | Every row was kept; branches take `main` before the merge |
| R18: an external service is not available | Docker Hub returned errors and the image check failed three times | HD-54 added retries and a mirror |

TO DO (İsmail Esat Uluöz): update after the final status of the risks is set with HD-90.

## 6. Open limitations

TO DO (all members): one line for each open limitation, with a link.

## 7. Contributions and learning

### Mehmet Balcı (Service Request Manager)

TO DO

### Tufan Sengel (Architecture and Design Lead)

TO DO

### İbrahim As (Test and Quality Lead)

TO DO

### Ahmet Hakan Yıldırım (DevOps and CI Lead)

TO DO

### İsmail Esat Uluöz (Service Delivery Manager, Flow Lead)

**Contribution.** I was responsible for the board, the Kanban policies, the weekly metrics, the meeting records and the risk register (HD-4, HD-16, HD-24, HD-31, HD-43, HD-59, HD-60, HD-66, HD-75). I also had four code cards: the status transition rules (HD-7), taking the requester from the header (HD-69), creating a ticket for another user (HD-73) and the requester rules for technicians and the IT manager (HD-74).

**What was difficult.** The Review column was full very often, and by our own rule nobody should start new work then. Following pull requests and reviews that were waiting took a lot of attention. It was also hard to coordinate the team and work on my own code cards at the same time.

**What I would do differently.** I would set clearer review rules from the start, so that work does not pile up in the Review column. I would also split the cards into smaller and more independent parts, so that they move faster.

## 8. Use of AI tools

TO DO (all members): what each member used AI tools for, in one or two sentences. Every use is recorded in the [AI assistance log](ai-assistance-log.md).
