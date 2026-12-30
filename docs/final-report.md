# Final Report

| | |
|---|---|
| Project | Topic 4: IT Help Desk and Service Request Workflow |
| Method | Kanban, team of five |
| Card | [HD-87](https://ithelpdesk-proje.atlassian.net/browse/HD-87) |
| State | Final for version 1.0. The tag and the final deployment follow with [HD-78](https://ithelpdesk-proje.atlassian.net/browse/HD-78) |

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

### 1.1 Scope

The client is the IT Support Unit of a university engineering faculty (simulated). Requests got lost and nobody could say how long a request had been waiting. Version 1.0 records a ticket, derives its priority, assigns it to a qualified technician, moves it through a controlled lifecycle with a history, and lets the people involved write comments. A dashboard shows waiting, overdue and escalated tickets. The full scope is in the [SRS](requirements/srs.md), section 1.2.

### 1.2 Requirements

The [requirements register](requirements/requirements-register.md) has 6 user requirements, 17 system requirements and 4 non-functional requirements. The first version came from public help desk documents. A role-player from another project team played the IT manager and answered in writing: one interview with follow-up questions and two customer reviews. We stored every answer as received and did not decide an open customer value ourselves.

The [traceability matrix](requirements/traceability-matrix.md) connects each requirement with its source, card, design, tests and CI run. 18 of the 27 requirements are fully covered, 8 partly and 1 is not covered.

### 1.3 Requirement changes

| Change | What changed |
| --- | --- |
| CR-00 (2026-12-08) | From the first baseline to v0.2, after the interview and customer review 1. For example, a technician may have 4 active tickets, not 5. |
| CR-01 (2026-12-19) | Overdue P1 and P2 tickets are escalated automatically and shown to the IT manager in a separate list. This was the change challenge of the course. The reason: critical tickets that miss the response deadline must not go unnoticed. Before, an overdue ticket was only marked, and the manager had to follow it by hand. |
| CR-02 (2026-12-24) | The IT manager can create a ticket for a user who calls or comes in person. The customer asked for this, so that these requests do not get lost. Requester and creator are stored separately. Only the real requester can close or reopen the ticket, also when the IT manager created it. A technician can create a ticket for their own problem, but it cannot be assigned to them. |

CR-01 and CR-02 changed the register, the models, the code and the tests. The details are in the [change log](requirements/change-log.md).

### 1.4 What is not done

On 2026-12-21 the team set a code freeze for 2026-12-29 and reduced the scope ([replenishment record](meetings/2026-12-21-replenishment.md), decision D4). I proposed the cards to leave out. The remaining time went first to what a ticket needs from creation to closing: assignment, status changes, the ticket list and reopening, and to the escalation of CR-01. Three requirements are not complete, and they are also the reason for the other partly covered ones:

- **SR-04, priority override (Should):** the rule works in the service, but there is no endpoint. The card was still waiting for the ticket history (HD-45) on that day. Every ticket gets a priority from impact and urgency without it.
- **SR-15, category change (Should):** only the rule for the return to OPEN exists. This card was also waiting for HD-45. The customer had called it important, but not required for the core workflow ([customer review 1](meetings/2026-12-07-customer-review-1.md)).
- **SR-08, automatic closing after 120 hours (Could):** not implemented. It had the lowest priority of the three, and the requester can close a resolved ticket by hand.

On 2026-12-24 we told the customer what was left out. The customer needed the SLA breach list and comments most, and both were added before the freeze.

There is no login. The web page shows only the SLA breaches of the dashboard; the other numbers are available through the API. The details are in the [SRS](requirements/srs.md), sections 6.7 and 8.

### 1.5 Customer acceptance

After customer review 2, the role-player looked at the system two more times, through screenshots and in writing. In the check of 2026-12-26 they asked for two changes: hide the Close and Reopen buttons when they are not possible, and show the SLA breach list on the page of the IT manager. Both were done before the code freeze (HD-93, HD-94).

On 2026-12-30 the role-player knew the open limitations and accepted version 1.0 within the MVP scope. For the next version they want the priority override with a reason first (SR-04, HD-50), one of the functions we had left out. The answers are in the [acceptance record](meetings/2026-12-30-customer-acceptance.md).

## 2. Architecture and decisions

The help desk is one Spring Boot application with a REST API, a static web page and a PostgreSQL database. We chose one application because the scope is small. The code has the packages `controller`, `service`, `domain`, `repository` and `config`; the business rules are in `domain`. The [architecture overview](architecture/architecture-overview.md) describes the layers, and the [UML models](uml/) show the use cases, classes, statuses and two sequences.

Three decisions shaped the design. The full records are in the [architecture decisions](architecture/architecture-decisions.md).

| Decision | Reason | Price |
|---|---|---|
| **AD-1:** The user is known only by the headers `X-Actor-Id` and `X-Actor-Role` | Many rules depend on who acts, but no requirement asks for a login | This is not authentication: a client can send any ID and role |
| **AD-2:** The business rules are plain Java, without Spring or JPA | The rules can be tested fast and without a database; an ArchUnit test fails the build if a framework enters `domain` | The mapping between domain objects and database entities is written by hand |
| **AD-3:** All time rules use one shared clock | Tests can set the time and check exact limits, for example one second after a deadline | Every class with a time rule must receive the clock |

The two requirement changes show how the design worked. For the escalation (CR-01), the deadline rule was already in one domain class, so the new rule could build on it; the status table did not change. CR-02 (tickets for another user) was harder: the code had treated "requester" as a role, but it is a relation between a user and a ticket. The permission rules had to be corrected, but they were in a few domain classes. Outside the domain, the visibility query in `TicketRepository` also changed, because a technician now also sees the tickets of which they are the requester.

**Limits of the architecture**

- There is no login, and the system does not check whether a requester exists.
- Most automated tests use H2 in PostgreSQL mode. PostgreSQL itself is used in the CI smoke test and in the NFR-01 measurement, so differences between the two can stay hidden.
- ArchUnit checks only the `domain` package. The other layer rules are kept by code review.
- Some permission checks for the IT manager are in the controller or the services, not in `domain`. Which tickets a user may see is decided by the query in `TicketRepository`, so a change of this rule is a change outside `domain`, as in CR-02.
- What the web page does in the browser was checked by hand and with AI tools; the automated test only checks that the page is delivered. The web page shows only the SLA breaches of the dashboard; the other numbers are available through the API.

## 3. Testing results

### 3.1 Test levels

Every push runs all tests in CI, first under the Turkish locale and then under the default one. At the code freeze (`70ae3ec`) all 365 tests passed ([CI #555](https://github.com/hakan0363/helpdesk/actions/runs/51990862686)). The levels, the scenario table and one Red-Green-Refactor cycle for each member are in the [test strategy](test-strategy.md).

| Level | Tests | What they check |
|---|---|---|
| Domain, plain Java | 137 | The rules and their limits, without Spring or a database |
| API and database, Spring Boot with H2 | 225 | Status codes, stored data, and that a rejected request changes nothing |
| Architecture and one service unit test | 3 | The domain does not depend on Spring; the time of a comment |

Three of the API tests run the [usage scenarios](requirements/scenarios.md) from start to end. A CI smoke test also starts the system with PostgreSQL in Docker Compose.

### 3.2 Coverage and fault injection

The line coverage of the domain package is 99.1% (217 of 219 lines); the goal was 80%. Coverage alone does not show that the tests find mistakes. We therefore changed the SLA rule on purpose, so that a ticket was overdue exactly at its deadline instead of after it. 12 of the 365 tests failed. After we restored the rule, all of them passed (DEF-04 in the [defect log](defect-log.md)).

### 3.3 Non-functional requirements

| Requirement | Limit | Result |
|---|---|---|
| NFR-01, ticket queue with 10,000 tickets | 500 ms (95th percentile) | [22.957 ms](nfr-01-queue.md) |
| NFR-02, first-time users create a ticket | 120 s, 3 of 3 users | [63 s, 57 s and 48 s](nfr-02-usability.md) |
| NFR-03, actions that are not permitted | 403 and no change | Met for all five ticket-changing endpoints ([SRS 6.4](requirements/srs.md)) |
| NFR-04, start with Docker Compose | 60 s | 18 s for the start itself; 112 s for the first start with downloads and build ([SRS 6.5](requirements/srs.md)) |

### 3.4 Important defects

| Defect | How it was found | What we learned |
|---|---|---|
| DEF-01: a test failed on Turkish Windows | A member ran the build locally | CI now also runs the tests under the Turkish locale |
| DEF-02: lowering the priority of an overdue ticket lost the SLA breach | Review of PR #45 | Check the rule with the old value first; the new test covers all four priorities |
| DEF-03: a comment could look older than the reopen that allowed it | Review of PR #68 | Read the time after the lock |

DEF-02 and DEF-03 were found in review while all tests were green. Both were fixed before the merge, each with a failing test first.

## 4. CI, deployment and release

**Pipeline.** Every push and every pull request to `main` runs the [CI workflow](../.github/workflows/ci.yml). The first job runs all tests under the `tr-TR` locale and then the full build with the default locale. The second job starts only if the first one passed: it builds the Docker image, starts it with PostgreSQL in Docker Compose, checks the health endpoint and prints the seed ticket counts. On `main` it also pushes the image to GHCR, tagged with the commit SHA. Branch protection requires green CI and one approval before a merge.

**Deployment and rollback.** There is no separate server; the test environment is Docker Compose on a local computer with the image from GHCR. On 2026-12-23 we deployed v0.2, went back to an earlier commit and returned to v0.2. All 15 seed tickets were still there after each step. The steps and results are in [release-and-deployment.md](release-and-deployment.md).

**Problems in CI.**

| Problem | What we did |
|---|---|
| CI was not ready for the first pull requests, so they were merged without it | A written exception for documents, which ended when HD-13 was merged on 2026-12-04 |
| An indentation mistake made the workflow file invalid ([CI #103](https://github.com/hakan0363/helpdesk/actions/runs/47950955214)) | Fixed on the branch before the merge; explained in the [evidence index](evidence-index.md#a-genuine-failed-run) |
| CI ran only with an English locale and did not find a defect that appeared on Turkish computers ([DEF-01](defect-log.md)) | Since [PR #46](https://github.com/hakan0363/helpdesk/pull/46) all tests also run under `tr-TR` |
| Docker Hub errors failed the image check although the code was correct | The same PR added retries and a mirror. A long outage can still fail the check |

**Release v1.0.** The code was frozen on 2026-12-28 at 70ae3ec; after that only documents changed. On 2026-12-29 we rehearsed the release on the test environment with the candidate 2c84d54: we deployed it over v0.2, went back to v0.2 and returned to the candidate. The database went from schema V6 to V10 and stayed at V10 during the rollback. v0.2 worked with the newer schema: it showed a ticket created on the candidate and accepted a new one. After the return, both tickets and a comment were still there. Each start took 12 to 17 seconds until the system was healthy. The tag v1.0 is set after all documents are merged; the final deployment is recorded in [release-and-deployment.md](release-and-deployment.md) on main after the tag.

## 5. Process, metrics and risks

### 5.1 How we worked

We chose Kanban because we expected the requirements to change and wanted to be able to change the order of the cards at any time. This happened: CR-02 came in week 4. The customer sent the request on 2026-12-23, it was agreed on 2026-12-24, and the first card went into development on 2026-12-25.

We used one Kanban board with the columns Backlog, Ready, In Progress, Review and Done. The limits were 6 cards in Ready, 4 in In Progress and 2 in Review, and they stayed the same for the whole project. Every piece of work had a card, a branch and a pull request, and every pull request needed an approval from the review chain and, since HD-13 (2026-12-04), green CI. The rules are in the [Kanban policies](kanban-policies.md). They changed only when the team agreed, and each version is in the change log of that document.

Most meetings were held in writing in the team chat: the Flow Lead sent numbered questions and every member answered them. The records are in [docs/meetings](meetings/).

### 5.2 Flow metrics

The numbers come from the Jira history of the cards. The definitions are in sections 8 and 9 of the Kanban policies.

| | Week 1 | Week 2 | Week 3 | Week 4 | Week 5 |
|---|---|---|---|---|---|
| Cards that reached Done | 15 | 13 | 6 | 22 | 30 |
| Cycle time, median | 1.05 h | 19.58 h | 36.70 h | 17.02 h | 5.01 h |
| Cycle time, 85th percentile | 3.35 h | 68.62 h | 166.05 h | 47.60 h | 12.68 h |
| WIP limit breaches | 2 | 1 | 1 | 1 | 1 |
| Review column full | not measured | 8 times, 12.4 h | 6 times, 60.4 h | 19 times, 38.9 h | 18 times, 18.2 h |
| Summary | [week 1](metrics/2026-W1-summary.md) | [week 2](metrics/2026-W2-summary.md) | [week 3](metrics/2026-W3-summary.md) | [week 4](metrics/2026-W4-summary.md) | [week 5](metrics/2026-W5-summary.md) |

Week 1 is not comparable with the other weeks, because most of its cards were short set-up and document cards. Week 5 is counted until 2026-12-30, 12:55; HD-78, HD-87 and HD-90 finished later and are not included. The six breaches were short and are listed in [wip-breaches.csv](metrics/wip-breaches.csv).

### 5.3 The bottleneck and what we changed

The bottleneck was the Review column. In week 2, HD-42 waited 52.8 hours in Review, and the column was full eight times. The reason was that each pull request had exactly one reviewer.

| Change | Decided | What the data shows |
|---|---|---|
| Backup reviewer after 24 hours | [Flow review 1](meetings/2026-12-11-flow-review-1.md) | In week 3, three cards were in Review for more than 24 hours. No card that entered Review in week 4 waited longer than 24 hours; the longest was 17.0 hours. In week 5 the longest was 12.1 hours |
| A card goes to Done only when all its pull requests are merged, and it is not moved back | Flow review 1 | HD-44 was moved back from Done in week 2 and caused a breach. This did not happen again in weeks 3 to 5 |
| A new card is pulled into Ready when Ready drops to 2 | Trial from the [replenishment of 2026-12-21](meetings/2026-12-21-replenishment.md), kept at [flow review 2](meetings/2026-12-25-flow-review-2.md) | Cards entered Ready without waiting for the Monday meeting. 22 cards were finished in week 4 and 30 in week 5 |

The bottleneck became smaller but did not disappear. In week 4 the Review column was still full 19 times, for 38.9 hours in total, because many more cards went through it. In week 5 it was full for 18.2 hours. We also cannot say that the new rules alone caused the better cycle times: the cards of week 4 were different from those of week 3, and many cards of week 5 were small document cards.

### 5.4 Deviations from the plan

- **Scope.** On 2026-12-21 the team left out six cards and set a code freeze for 2026-12-29. When no code card was open any more, the team moved the freeze forward to 2026-12-28 (`70ae3ec`). HD-37, HD-52 and HD-53 came back later and were finished. HD-34, HD-50 and HD-51 were not done; section 1 gives the reasons.
- **Meetings.** The policies plan three board walks a week. The repository has records of fewer board walks, and these were held in writing in the team chat.
- **Moving cards.** Some cards skipped Ready or passed through several columns in the same minute. Each weekly summary lists these cases under "Policy deviations".
- **TDD.** In HD-5 the test and the code were in the same commit. After that the Red and Green steps of the rules were committed separately. The page changes HD-80, HD-93 and HD-94 were checked by hand.

### 5.5 Risks

The [risk register](risk-register.md) had 18 risks. All of them have a final status. Ten of them happened at least once:

| Risk | What happened | Reaction |
|---|---|---|
| R1: pull requests pile up in Review | The Review column was the bottleneck, most of all in weeks 2 to 4 | Backup reviewer, Done rule |
| R2: CI is not ready in time | The first pull requests were merged without CI | A written exception until HD-13 was merged on 2026-12-04 |
| R3: TDD evidence is missing | HD-5 had test and code in one commit | Separate commits for every step |
| R4: the Jira data does not show the real flow | A few cards passed several columns in the same minute | The cases are listed in the weekly summaries; the metrics were not edited |
| R5: cards keep old values | The card HD-51 kept an old text after the customer had answered | The card was corrected; no code was affected |
| R6: cards are too large | HD-7 and HD-56 were in In Progress a little longer than 3 days. HD-83 and HD-87 were also longer, because they waited for the customer acceptance and for other cards | The cards are in the weekly metrics |
| R7: cards wait for other cards | Five cards waited for HD-7 in week 2 | Cards that others wait for were started first |
| R10: entries missing in the log | Four entries were missing | They were added |
| R12: merge conflicts | Several branches added rows to the same document at the same time | Every row was kept; branches take `main` before the merge |
| R18: an external service is not available | Docker Hub returned errors and the image check failed three times; later Maven Central refused downloads in two runs | HD-54 added retries and a mirror; the jobs passed after a re-run or in the next run |

The other eight risks are closed. The register gives the reason for each of them.

## 6. Open limitations

**Functions**

- The IT manager cannot change a derived priority or the category of a ticket, because there are no endpoints for it (SR-04, SR-15; [SRS 8.3](requirements/srs.md)).
- Resolved tickets are not closed automatically after 120 hours (SR-08; [SRS 8.3](requirements/srs.md)).
- There is no login: any client can send any user ID and role, and the system does not check whether a requester exists ([SRS 6.7](requirements/srs.md), AD-1 in the [architecture decisions](architecture/architecture-decisions.md)).
- The web page shows only the SLA breaches of the dashboard; the other numbers are available through the API ([SRS 8.3](requirements/srs.md)).

**Testing**

- The functions of the ticket page have no automated tests. They were checked by hand and with AI tools ([PR #73](https://github.com/hakan0363/helpdesk/pull/73)).
- The automated tests use H2. PostgreSQL is covered only by the smoke test and the timing step in CI.
- NFR-01 was measured with one client and the first page only ([details](nfr-01-queue.md)).
- NFR-02 was checked with three users and one task ([details](nfr-02-usability.md)).
- NFR-04 does not say whether downloads and the build count. The team reads the 60 s as the time of the start itself. With this reading the limit is met. The first start with downloads and build took 112 s in the [setup trial](setup-trial.md).

**Deployment**

- A rollback changes only the application, not the database schema. The rehearsal of 2026-12-29 showed that v0.2 runs on the schema of v1.0 (V10), but reversing a migration is not supported ([details](release-and-deployment.md)).
- The system was deployed only on a local computer, not on a server.
- CI depends on external services such as Docker Hub and Maven Central ([R18](risk-register.md)).

**Customer**

- The customer was one role-player, not a real IT support unit ([client and stakeholders](requirements/client-and-stakeholders.md)).

The limits of the architecture are in section 2.

## 7. Contributions and learning

### Mehmet Balcı (Service Request Manager)

**Contribution.** I held the interview and the customer reviews, kept the register, the change log and the traceability matrix, and wrote the SRS, the usage scenarios and the form-based specifications. I ordered the backlog and approved cards for Ready.

I also worked on code: the rule for who may change the status in one TDD cycle ([PR #35](https://github.com/hakan0363/helpdesk/pull/35)), the status endpoint ([PR #50](https://github.com/hakan0363/helpdesk/pull/50)) and the acceptance tests for the three usage scenarios ([PR #74](https://github.com/hakan0363/helpdesk/pull/74)). I reviewed the pull requests of İsmail Esat Uluöz, for example [PR #65](https://github.com/hakan0363/helpdesk/pull/65). There, a user ID with a space made a ticket invisible for its requester; it was fixed with a new test. In [PR #39](https://github.com/hakan0363/helpdesk/pull/39) I found a wrong Review time for HD-27: 48.4 hours instead of 25.1 at the end of week 3.

**What was difficult.** The hardest part for me was deciding which features to leave out before the code freeze. I had to balance customer expectations, dependencies between cards and the time the team had left to finish the main workflow.

**What I learned.** I learned that asking customers to review a working example can reveal details I missed during the interview. In [customer review 2](meetings/2026-12-24-customer-review-2.md), the customer looked at screenshots and noticed that the ticket history did not show who created the ticket and when. Next time, I would use working examples earlier in the requirements process.

**What I would do differently.** The initial review was usually quick, but follow-up reviews after corrections sometimes took longer than expected. Next time, I would agree on a follow-up review time when requesting the initial review.

### Tufan Sengel (Architecture and Design Lead)

**Contribution.** I was responsible for the architecture and the UML models: the repository skeleton (HD-15), the technology decision (HD-17), the architecture decisions and the API list (HD-56), and the use case, class and state diagrams with their updates (HD-18, HD-19, HD-38, HD-47, HD-63, HD-68, HD-76, HD-88). My code cards were the assignment rules (HD-6, HD-46), storing technicians and the assignee (HD-61), the assignment endpoint (HD-62) and the comments (HD-33). I also did the setup trial with the quick-start guide (HD-85) and reviewed pull requests, most of them on the requirements.

**Requirements.** In the review of [PR #4](https://github.com/hakan0363/helpdesk/pull/4) I noticed that reassigning a ticket to the technician who already holds it was not defined. The customer answered this, and SR-10 now rejects it.

**Reviews.** I reviewed the pull requests of Mehmet Balcı. In [PR #41](https://github.com/hakan0363/helpdesk/pull/41) I found that a late P1 ticket could enter IN_PROGRESS without an escalation record; SR-16 now requires this record.

**What was difficult.** Keeping the diagrams in line with the project. The requirements and the code kept changing, and I had to update the class diagram five times after its first version. CR-02 was the hardest change for the design: we had treated the requester as a role, but it is a relation between a user and one ticket.

**What I learned.** Green tests do not mean that a rule is complete. In [PR #32](https://github.com/hakan0363/helpdesk/pull/32) a ticket could be assigned to an empty technician ID, and in [PR #68](https://github.com/hakan0363/helpdesk/pull/68) a comment could get a time from before the reopen that allowed it. All tests were green both times; İbrahim As found the problems in review.

**What I would do differently.** I would update the diagram in the same card as the code, not in a separate card later. I would also ask early for each rule whether it depends on the role of a user or on their relation to the ticket.

### İbrahim As (Test and Quality Lead)

**Contribution.** I was responsible for the test strategy, the coverage report, the defect log and the test evidence (HD-21, HD-22, HD-23, HD-84). My code cards were ticket creation (HD-5), the response deadline and SLA breaches (HD-9, HD-35, HD-41), the ticket history (HD-45), access by role (HD-49), the queue timing test (HD-52), escalation (HD-67), the dashboard (HD-36, HD-37) and the ticket page (HD-71, HD-80, HD-93, HD-94). I was also responsible for the sequence diagrams (HD-39, HD-77) and the Kanban policies v0.7 (HD-89), and I reviewed the pull requests of Tufan Sengel. I also rehearsed the customer demo on PostgreSQL (HD-92) and repeated the changed steps on the frozen version (HD-95).

**Requirements.** Tufan Sengel and I proposed testing NFR-01 with 10,000 tickets, and the team agreed. In [PR #23](https://github.com/hakan0363/helpdesk/pull/23) I asked for a clearer wording of D-12 so that it matched SR-06.

**Reviews.** I reviewed the pull requests of Tufan Sengel, and two of Mehmet Balcı ([PR #70](https://github.com/hakan0363/helpdesk/pull/70) and [PR #74](https://github.com/hakan0363/helpdesk/pull/74)). In [PR #32](https://github.com/hakan0363/helpdesk/pull/32) I found that a ticket could be assigned to an empty technician ID, and it was fixed with regression tests before the merge.

**What was difficult.** This was the first time I worked test-first for most of my features, so I had to approach the development differently. Before I could write some of the tests, I had to talk to my teammates and settle the exact rules with them. Setting the response deadline of a ticket was one of the hard parts. In the end, the soft skills were harder for me than the development itself.

**What I would do differently.** I would make a much better plan at the start and keep the communication in the team strong from the first day.

### Ahmet Hakan Yıldırım (DevOps and CI Lead)

**Contribution.** I set up the branch and pull request rules (HD-12, HD-14), the CI pipeline (HD-13), the Docker image and the seed data (HD-40), the Turkish locale test run and the retries (HD-54), and the deployment and rollback (HD-65), and I am responsible for the release of v1.0 (HD-78). My code cards were the reopen rules (HD-10, HD-55) and the reopen endpoint (HD-64). I also fixed the locale defect in the seed data test (HD-44), observed the usability check (HD-53) and wrote the evidence index (HD-86).

**Requirements.** For SR-13 I asked in [PR #12](https://github.com/hakan0363/helpdesk/pull/12) for the exact limit in the test strategy: reopening is accepted 240:00:00 after closing and rejected at 240:00:01. I then built the reopen rules with these limits (HD-10).

**Reviews.** I reviewed the pull requests of İbrahim As. In [PR #45](https://github.com/hakan0363/helpdesk/pull/45) I found that the SLA breach was lost when the priority of an overdue ticket was lowered (SR-07); he fixed it before the merge.

**What was difficult.** Three things took the most effort:

- Docker Hub errors made the check red although the code was correct, so I first had to find out whether the problem was ours or came from outside.
- In HD-44 a test passed in CI but failed on the computers of İsmail and Mehmet. The cause was the Turkish letters "i" and "ı", which is hard to see from the error message.
- Everyone added rows to the same AI assistance log, so our pull requests conflicted again and again, and I had to take `main` into my branches many times.

**What I learned.**

- A green pipeline only proves what it really tests: ours was green while the tests failed on Turkish computers.
- Check the current branch before every commit. In HD-64 I made my first commit on my local `main` and had to move it to a branch.
- Agree on the rules of a test before it starts. In HD-53 the first attempts did not count, because the users had almost the same prepared text, and I had to repeat the check with new people.
- A card is Done only when all its criteria are met. I moved HD-44 to Done too early, and it had to go back to Review ([flow review 1](meetings/2026-12-11-flow-review-1.md)).

### İsmail Esat Uluöz (Service Delivery Manager, Flow Lead)

**Contribution.** I was responsible for the board, the Kanban policies, the weekly metrics, the meeting records and the risk register (HD-4, HD-16, HD-24, HD-31, HD-43, HD-59, HD-60, HD-66, HD-75, HD-90) and put this report together (HD-87). I also had four code cards: the status transition rules (HD-7), taking the requester from the header (HD-69), creating a ticket for another user (HD-73) and the requester rules for technicians and the IT manager (HD-74).

**Requirements.** For SR-05 I added the decision table with all 36 status pairs to the project and noted which category changes are not a status transition. For CR-02 I proposed to split the work into two cards (HD-73 and HD-74), so that the first part could be merged before the code freeze.

**Reviews.** I reviewed the pull requests of Ahmet Hakan Yıldırım, for example [PR #62](https://github.com/hakan0363/helpdesk/pull/62), [PR #66](https://github.com/hakan0363/helpdesk/pull/66) and [PR #77](https://github.com/hakan0363/helpdesk/pull/77). In [PR #66](https://github.com/hakan0363/helpdesk/pull/66) I asked him to state that the three users of the usability check were from outside the team and used the system for the first time.

**What was difficult.** The Review column was full very often, and by our own rule nobody should start new work then. Following pull requests and reviews that were waiting took a lot of attention. It was also hard to coordinate the team and work on my own code cards at the same time.

**What I would do differently.** I would set clearer review rules from the start, so that work does not pile up in the Review column. I would also split the cards into smaller and more independent parts, so that they move faster.

## 8. Use of AI tools

Every use is recorded in the [AI assistance log](ai-assistance-log.md).

**Mehmet Balcı:** I used Claude Code to draft documents, tests, code and this report section, to compare documents with the code, and to prepare my reviews. In PR #65 it found the problem with the space while it tried the branch. The answers of the customer were never generated. I made the decisions, checked the drafts before I committed them, and sent the reviews myself.

**Tufan Sengel:** I used Claude Code to draft tests, code, diagrams and document texts for my cards, to compare documents with the code, and to prepare my reviews. In the setup trial it also ran the steps while I watched. I made the design decisions with the team and approved the plan of the larger cards before the work started. For my code cards from HD-46 on, I ran the failing tests myself before the code was written. In HD-88 the tool compared the diagrams with the code, and I looked at the corrected diagrams before the commit. I checked the diagrams against the register, and the review of İbrahim As still found mistakes that the tool and I had missed.

**İbrahim As:** The log lists OpenAI Codex for 15 of my 23 cards and Claude for 7. Codex helped to turn the acceptance criteria into tests, to write code and to draft documents and diagrams. Claude helped with the last ticket page changes, the test evidence, the Kanban policies, my reviews and this report section. My part was to choose and agree the scope of the cards, check the acceptance criteria and CI results, decide on review comments and try the ticket page myself. The log says for each card what I checked and what the tool checked.

**Ahmet Hakan Yıldırım:** I used Claude Code to draft the CI workflow, the Docker and deployment files, tests and code for my cards, documents, pull request texts and review comments, and this report section. I ran the builds, the deployment and the rollback myself, and the usability check was done with real people.

**İsmail Esat Uluöz:** I used Claude to calculate the weekly metrics from the Jira history, to turn the written answers of the members into meeting records, and to draft the policies, the risk register and my parts of this report. For my code cards it drafted the failing tests and gave me hints and skeletons with blanks; I wrote the code for the Green steps, and for HD-73 I also had it checked with OpenAI Codex. In HD-74 Claude also made the changes to the ticket page. I ran the tests myself and made the commits myself.
