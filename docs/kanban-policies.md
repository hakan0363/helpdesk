# Kanban Policies

| | |
|---|---|
| Project | Topic 4: IT Help Desk and Service Request Workflow |
| Board | Jira, space `IT Help Desk`, key `HD` |
| Policy owner | İsmail Esat Uluöz (Service Delivery Manager / Flow Lead) |
| Status | **v0.7, decisions confirmed by the team** |
| Last updated | 2026-12-26 (decisions of flow review 2, 2026-12-25) |

These policies describe how work flows across the board. They are explicit so that everyone applies the same rules. Items marked **TBC** are proposals that the team has not confirmed yet. Changes are recorded in the change log at the end of this file.

## 1. Workflow

```
Backlog -> Ready -> In Progress -> Review -> Done
```

| Column | WIP limit |
|---|---|
| Backlog | none |
| Ready | 6 |
| In Progress | 4 |
| Review | 2 |
| Done | none |

Jira shows a column limit as a visual warning only. It does not block moving a card. The team therefore enforces the limits by agreement (see section 5).

## 2. Work item

- A work item is one Jira card. It represents one small, testable piece of work: a requirement slice, a domain rule with its tests, an endpoint, a pipeline step, a document, or a defect fix.
- Every piece of work has a card. No card, no work.
- A work item that is expected to take **more than 3 days** is split into smaller cards before it enters Ready.
- Card titles and descriptions are written in English.
- The card ID starts the branch name (`feature/HD-12-short-description`) and appears in commit messages and PR descriptions.

## 3. Column rules

### Backlog

- **Entry:** Any idea, requirement, task, or defect can be captured with a title and a short description.
- **Exit:** The Service Request Manager orders the backlog. A card leaves Backlog for Ready only at a replenishment meeting, with two exceptions:
- **Narrow Ready rule.** When Ready is empty, or a member has no card to pull, the Service Request Manager may approve a card into Ready in writing in the team chat. For the Service Request Manager's own cards, a second member also approves. The WIP limits stay the same, and the approval is recorded at the next board walk.
- **Refill rule** (until the end of the project). When Ready drops to 2 cards, the Service Request Manager pulls the next card from the agreed order into Ready without waiting for the weekly replenishment, writes it in the team chat and tells the owner. For the Service Request Manager's own cards, a second member also approves. The Ready limit stays the same.

### Ready (limit 6)

- **Entry:** The card has acceptance criteria, is small enough (3 days or less), has no unresolved dependency (or the dependency is handled with a stacked branch, section 4, and the parent card's branch is already pushed), and is linked to a requirement ID where one exists. Its acceptance criteria match the current requirements register, and the Service Request Manager confirms this at replenishment. It was selected at replenishment or entered through one of the two exceptions above.
- **Exit:** A team member pulls the card when In Progress has free capacity and assigns it to themselves.

### In Progress (limit 4)

- **Entry:** The card is assigned to one person, a branch named with the card ID exists, and In Progress is below its limit.
- Cards whose result is a document (for example an interview or a meeting) follow the same rules: the record is committed to `docs/` (for example `docs/meetings/` or `docs/requirements/elicitation/`), and that PR is the card's PR.
- **Exit:** A pull request is open, CI is green, and the PR link is written on the card. For TDD work, the test was written first and seen failing before the code was written.
- If CI is red, the card stays in In Progress until CI is green. It is not moved to Review.
- Every PR waits for CI, documentation-only PRs included. (The temporary documentation-only exception of v0.4 ended when HD-13 was merged on 2026-12-04.)

### Review (limit 2)

- **Entry:** The PR is open and linked on the card, and CI is green.
- **Exit:** A reviewer from the review chain has given feedback that is more than "LGTM" (at least one meaningful comment about behaviour, tests, or requirements), the PR is approved, and it is merged.
- **Changes requested.** If code, tests or document content must change, the card goes back to In Progress. Only a missing PR description or checklist keeps it in Review.
- If Review holds 2 cards, nobody starts new work. People review first.
- **Review chain.** Every PR is reviewed by the person assigned to its author:

| PR author | Reviewer |
|---|---|
| Mehmet Balcı | Tufan Sengel |
| Tufan Sengel | İbrahim As |
| İbrahim As | Ahmet Hakan Yıldırım |
| Ahmet Hakan Yıldırım | İsmail Esat Uluöz |
| İsmail Esat Uluöz | Mehmet Balcı |

- **Backup reviewer.** If a PR has no review from the reviewer in the chain within 24 hours, the backup reviewer may review it. The backup is the next person in the chain after the reviewer (for example, for a PR by Mehmet Balcı the reviewer is Tufan Sengel and the backup is İbrahim As). The author is never the backup. The backup is named in the PR description when the PR is opened. When the backup takes over, who, when and why is written in the PR and in the next meeting record.
- **Backup hand-over.** When 24 hours have passed without a first review, the PR author calls the backup reviewer in the team chat and writes the hand-over in the PR.
- For paired work, a third member also reviews where team size permits. An emergency exception is documented and followed by a review.

### Done

- **Entry:** The Definition of Done (section 7) is met and every PR named in the card's acceptance criteria is merged. A card with more than one PR stays in Review until the last one is merged.
- The person who merges the PR moves its card to Done straight away, also when it is the card of another member. If the card has more than one PR, this applies to the last one.
- Unfinished work is never moved to Done, not even before a checkpoint or the final presentation.
- **A Done card is not moved back.** If work was forgotten, or a defect or new scope is found later, the Done card stays in Done and keeps its cycle time. Open a new card, link it to the original card, and run it through the normal flow.

## 4. Pull rules

- Work is pulled from the right: finish what is in Review and In Progress before pulling something new.
- Move the card the moment the work changes state: In Progress when you start, Review when the PR is open and CI is green, Done when it is merged (moved by the person who merges). Cycle time data depends on this. Moving cards in bulk at the end of the week or project is not allowed.
- Urgent work does not skip Ready. A card that is not in Ready may be started only if the team agrees at a board walk, and the exception is written in the meeting record.

### Stacked branches

- A stacked branch is allowed when a card depends on another card whose branch is not merged yet.
- Each branch has its own Jira card and its own card ID in the branch name and commits.
- The dependency is linked in Jira ("is blocked by") and written in both PR descriptions, with the merge order.
- The PR of the parent card is merged first. Then the dependent branch is updated with main ("Update branch" on the PR page) and CI must be green again before it is merged.
- Both PRs need CI and an approving review from the review chain.
- Every card in In Progress or Review counts towards the WIP limits, stacked or not.
- Nobody pushes directly to main.

## 5. WIP limits and breaches

- Limits: Ready 6, In Progress 4, Review 2.
- Whoever notices a breach says so at the next board walk.
- Every breach is recorded with date, column, number of cards, reason, and action taken. The record goes into `docs/metrics/wip-breaches.csv` or into the meeting notes.
- Limits can be changed only after discussion at a flow review. The reason and the new values go into the change log.

## 6. Blocked items

- A card is blocked when work cannot continue because of something outside the owner's control (waiting for a person, a decision, a tool, or another card).
- Mark it with the Jira **flag** and write a comment: what blocks it, who can unblock it, and since when.
- A blocked card stays in its column and still counts toward the WIP limit.
- A card blocked for **more than 2 days** becomes the first item of the next board walk.
- Remove the flag and comment when the block is gone.

## 7. Definition of Done

A card is Done only when all of these are true:

- [ ] The acceptance criteria are met.
- [ ] The relevant tests were written and pass.
- [ ] The PR and its tests reference the requirement IDs they cover (for example SR-06), so the traceability matrix stays complete.
- [ ] The change was reviewed, with at least one meaningful review comment.
- [ ] CI is green on the merged code.
- [ ] Required documentation is updated (requirements, diagrams, README, or defect log, whichever applies).
- [ ] No unresolved critical defect remains.
- [ ] The PR is merged and the card was moved to Done at merge time.

## 8. Cycle time

- **Definition:** Cycle time is the number of calendar days from the moment a card **first enters In Progress** to the moment it **enters Done**.
- If a card goes back from Review to In Progress, the clock keeps running. It does not restart.
- Blocked time is not subtracted.
- If this definition changes, the reason is recorded in the change log.

## 9. Metrics

Collected every week by the Flow Lead and stored as CSV files in `docs/metrics/`.

| Metric | Note |
|---|---|
| WIP | Cards per column at the end of the week |
| Throughput | Cards that reached Done during the week |
| Cycle time | Average and 85th percentile |
| Work item age | Days since a card entered In Progress, for cards still open |
| Cumulative flow diagram | Exported at the end of each week |

Metrics are exported at the end of each week. Real data only. Data is never invented or edited afterwards.

## 10. Meetings

| Meeting | Day and time (UTC+3) | Length | Notes |
|---|---|---|---|
| Board walk | Monday, Wednesday, Friday, 20:00 | 10 minutes | Look at the board right to left, check blocked cards and WIP |
| Replenishment | Monday, 20:10 (after the board walk) | 15 minutes | With the Service Request Manager. Fills Ready up to its limit |
| Flow review | Every 2 weeks on Friday, 20:10 (after the board walk) | 20 minutes | Metrics, bottlenecks, process improvements |

Every meeting gets a record in `docs/meetings/` with date, attendees, findings, and decisions. The first flow review is on Friday 2026-12-11 (end of week 2), the second on Friday 2026-12-25.

## 11. Improvement

- At least one bottleneck analysis during the project (the Review column is the likely candidate).
- At least two process improvements, each with evidence from before and after the change.
- Improvement ideas are discussed at flow reviews and logged here.

## 12. Decisions and open items

Decided in v0.2 to v0.5 (confirmed by the team on 2026-12-05) and v0.6 (flow review 1, 2026-12-11):

1. A defect found in a card that is already Done gets a new defect card linked to the original. The original cycle time stays unchanged (section 3, Done).
2. PR review follows the review chain in section 3 (Review).
3. Urgent work does not skip Ready unless the team agrees at a board walk and records it (section 4).
4. Until the CI pipeline (HD-13) existed, documentation-only PRs could be merged without CI with a written note from the reviewer. This exception ended when HD-13 was merged on 2026-12-04; every PR now waits for CI (section 3, In Progress).
5. Meeting days and times are fixed in section 10.
6. Cards that depend on an unmerged branch use stacked branches (section 4).
7. Narrow Ready rule: the Service Request Manager may approve a card into Ready in writing when Ready is empty or a member has nothing to pull (section 3, Backlog). Flow review 1, D2.
8. Backup reviewer after 24 hours without a review from the chain (section 3, Review). Flow review 1, D1.
9. A card moves to Done only when all its PRs are merged, and a Done card is not moved back; missing work gets a new linked card (section 3, Done). Flow review 1, D3; the HD-44 move back to Review on 2026-12-10 is recorded as a one-time exception.

Decided at flow review 2 on 2026-12-25 ([record](meetings/2026-12-25-flow-review-2.md)). D1 to D5 were agreed by all five members at the review. D6 was agreed by three members at the review and by Mehmet Balcı and İbrahim As in writing on 2026-12-26.

| Decision | Rule | Applies from |
|---|---|---|
| D1 | The backup reviewer after 24 hours stays (section 3, Review). | 2026-12-11, unchanged |
| D2 | Refill rule: a card is pulled into Ready when Ready drops to 2 (section 3, Backlog). | 2026-12-25 until the end of the project; trial since 2026-12-21 |
| D3 | The Done rule stays: a Done card is not moved back (section 3, Done). | 2026-12-11, unchanged |
| D4 | Requested changes to code, tests or document content send the card back to In Progress (section 3, Review). | 2026-12-25 |
| D5 | The PR author calls the backup reviewer after 24 hours (section 3, Review). | 2026-12-25 |
| D6 | The person who merges a PR moves its card to Done straight away (section 3, Done). | 2026-12-26, when all five had agreed |

No item is open (TBC).

## Change log

| Date | Change | Reason | Agreed by |
|---|---|---|---|
| 2026-11-28 | v0.1 first draft | Week 1 setup | Mehmet Balcı, İsmail Esat Uluöz, Ahmet Hakan Yıldırım, Tufan Sengel, İbrahim As |
| 2026-11-29 | v0.2 added review chain, defect-after-Done rule, urgent-work rule | Team discussion | Tufan Sengel, Mehmet Balcı, İsmail Esat Uluöz, Ahmet Hakan Yıldırım, İbrahim As |
| 2026-12-03 | v0.3 CI/Review rule clarified (card stays in In Progress while CI is red), requirement-ID item added to Definition of Done, acceptance criteria must match the requirements register | Review comments on PR #1 (Mehmet Balcı) | İsmail Esat Uluöz |
| 2026-12-04 | v0.4 temporary exception for documentation-only PRs while no CI pipeline exists (In Progress, Review, Definition of Done, decision 4) | CI pipeline (HD-13) is not ready, risk R2 happened; review comments from Mehmet Balcı | İsmail Esat Uluöz |
| 2026-12-05 | v0.5 meeting days and times (section 10), stacked-branch rule (section 4), documentation-only CI exception removed because HD-13 is merged (In Progress, Review, pull rules, Definition of Done, decision 4) | Regular meeting rhythm; branch dependency of HD-13 and HD-15; HD-13 done. Review comments from Ahmet Hakan Yıldırım and Mehmet Balcı: Ready entry allows stacked dependencies, document-only cards go through a PR, first flow review on 2026-12-11 | Mehmet Balcı, Ahmet Hakan Yıldırım, Tufan Sengel, İbrahim As, İsmail Esat Uluöz (confirmed in the team chat on 2026-12-05) |
| 2026-12-11 | v0.6 narrow Ready rule (section 3, Backlog), backup reviewer (section 3, Review), Done rule and no move back from Done (section 3, Done), decisions 7 to 9 | Flow review 1: the bottleneck is the Review column and the single-reviewer chain; the HD-44 move back from Done caused the Review breach of 2026-12-10 (`docs/meetings/2026-12-11-flow-review-1.md`) | Mehmet Balcı, Tufan Sengel, İbrahim As, Ahmet Hakan Yıldırım, İsmail Esat Uluöz (D3: İbrahim As preferred allowing a move back to Review with a reason) |
| 2026-12-26 | v0.7 refill rule for Ready (section 3, Backlog), changes requested (section 3, Review), backup hand-over (section 3, Review), the person who merges moves the card (section 3, Done; section 4), decisions D1 to D6 with their dates (section 12) | Flow review 2: the refill trial worked; the two versions of the changes-requested rule had been open since flow review 1; HD-68 was merged in the morning but stayed in Review until the afternoon (`docs/meetings/2026-12-25-flow-review-2.md`) | Mehmet Balcı, Tufan Sengel, İbrahim As, Ahmet Hakan Yıldırım, İsmail Esat Uluöz (D6: Mehmet Balcı and İbrahim As in writing on 2026-12-26) |
