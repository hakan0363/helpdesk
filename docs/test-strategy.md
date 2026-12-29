# IT Help Desk Test Strategy

Version for v1.0, 2026-12-26 · [HD-21](https://ithelpdesk-proje.atlassian.net/browse/HD-21) (first version), [HD-84](https://ithelpdesk-proje.atlassian.net/browse/HD-84) (this version), [HD-95](https://ithelpdesk-proje.atlassian.net/browse/HD-95) (rows of HD-93 and HD-94). The states below describe `main` at `73c1027`; the rows of HD-93 and HD-94 describe the frozen version `70ae3ec`.

## Scope

Verify the MVP workflow from ticket submission and automatic priority through assignment, status changes, and the service dashboard. Cover successful requests, invalid input, authorization, allowed and rejected transitions, and time boundaries. Use synthetic tickets and accounts. The [requirements register](requirements/requirements-register.md) (baseline v0.4) provides the values. When a value changes, link the approved decision to the relevant Jira card and update its acceptance criteria and tests.

## Test levels and tools

| Level | How we test | What we check |
| --- | --- | --- |
| Domain unit | JUnit 5 and AssertJ in plain Java. Use parameterized tests for rules with multiple inputs. | Required fields, priority combinations, technician capacity, transition and authorization rules, and time boundaries. Rejections must preserve the relevant state. |
| API and persistence integration | Spring Boot, MockMvc, Flyway, and database assertions. The `test` profile uses H2 in PostgreSQL mode for the default Maven run. | Request binding, HTTP status and field errors, stored values, and absence of writes after rejection. Exercise PostgreSQL separately for migrations and database-specific behavior. |
| Workflow acceptance | Use MockMvc to exercise the API for a named Jira scenario with documented starting state, actor, and expected outcome. Use a deployed instance for delivery and smoke checks. | Cover a successful lifecycle, rejected submissions, and attempts to change a ticket without permission. Link each scenario to its requirement and test evidence. |

Keep at least three integration tests and three acceptance scenarios for the MVP. The three acceptance scenarios are in [scenarios.md](requirements/scenarios.md) and run in `UsageScenarioTests` (HD-79). Track architecture checks separately. ArchUnit enforces the domain's independence from Spring and the outer layers.

## Requirements and scenario coverage

| Work item and requirements | Test or scenario | Status |
| --- | --- | --- |
| [HD-5](https://ithelpdesk-proje.atlassian.net/browse/HD-5), [HD-69](https://ithelpdesk-proje.atlassian.net/browse/HD-69), [HD-73](https://ithelpdesk-proje.atlassian.net/browse/HD-73) · UR-01, SR-01–SR-03, SR-17 | A valid Single user / High Network request without a location returns a unique ticket ID, `OPEN` and `P3`. All nine priority combinations, stored requester, creator and creation time, and field errors with no insert. Only the IT manager creates a ticket for another user. | Automated: `TicketCreationTests`, `TicketTest`, `TicketCreatorMigrationTests` |
| [HD-6](https://ithelpdesk-proje.atlassian.net/browse/HD-6), [HD-46](https://ithelpdesk-proje.atlassian.net/browse/HD-46), [HD-61](https://ithelpdesk-proje.atlassian.net/browse/HD-61), [HD-62](https://ithelpdesk-proje.atlassian.net/browse/HD-62), [HD-74](https://ithelpdesk-proje.atlassian.net/browse/HD-74) · SR-10 | A qualified technician with three active tickets can receive an assignment. Wrong category, four active tickets, the same technician and the ticket's own requester are rejected without changing the ticket or its history. Two assignments at the same time do not exceed the limit. | Automated: `AssignmentPolicyTest`, `TicketAssignmentTests`, `TicketAssignmentConcurrencyTests`, `TicketAssignmentConfigurationTests`, `ActiveTicketCountTests` |
| [HD-7](https://ithelpdesk-proje.atlassian.net/browse/HD-7), [HD-8](https://ithelpdesk-proje.atlassian.net/browse/HD-8), [HD-57](https://ithelpdesk-proje.atlassian.net/browse/HD-57) · SR-05, SR-06, NFR-03 | All 36 status pairs against the decision table. A transition that is not allowed, such as `OPEN` to `CLOSED`, and an allowed transition by the wrong user are rejected, with unchanged status and history. | Automated: `StatusTransitionRuleTest`, `TicketStatusChangeTest`, `StatusChangePermissionTest`, `TicketStatusEndpointTests` |
| [HD-9](https://ithelpdesk-proje.atlassian.net/browse/HD-9), [HD-35](https://ithelpdesk-proje.atlassian.net/browse/HD-35), [HD-41](https://ithelpdesk-proje.atlassian.net/browse/HD-41) · SR-07 | With a fixed clock, a P2 ticket is not overdue one second before and exactly at the six-hour deadline, and overdue one second after it. Deadlines of all priorities, timely response, restart on reopen, priority change before and after the response, and one stored breach per missed cycle. | Automated: `ResponseDeadlineTest`, `SlaBreachTest`, `SlaBreachPersistenceTests`, `TicketResponseLifecycleTests` |
| [HD-10](https://ithelpdesk-proje.atlassian.net/browse/HD-10), [HD-55](https://ithelpdesk-proje.atlassian.net/browse/HD-55), [HD-64](https://ithelpdesk-proje.atlassian.net/browse/HD-64) · SR-06, SR-13 | The requester reopens a `RESOLVED` or `CLOSED` ticket. A closed ticket is accepted at `240:00:00` and rejected at `240:00:01`. Success clears the assignee and starts a new deadline. A third reopen or another user is rejected and nothing changes. | Automated: `ReopenPolicyTest`, `TicketReopenEndpointTests` |
| [HD-45](https://ithelpdesk-proje.atlassian.net/browse/HD-45) · SR-09 | Status, assignment and priority changes are stored with user and time. The creation entry comes first. | Automated: `TicketResponseLifecycleTests`, `TicketReadTests`, `TicketCreationTests`. Category changes: not in this release (SR-15) |
| [HD-49](https://ithelpdesk-proje.atlassian.net/browse/HD-49), [HD-74](https://ithelpdesk-proje.atlassian.net/browse/HD-74) · UR-02, SR-11 | Each user sees only the tickets of their scope. After a reassignment the earlier technician loses access. | Automated: `TicketReadTests` |
| [HD-36](https://ithelpdesk-proje.atlassian.net/browse/HD-36), [HD-37](https://ithelpdesk-proje.atlassian.net/browse/HD-37) · UR-06, SR-12 | Known statuses, assignments and times give the expected counts, overdue and escalated lists, breach totals and oldest-first waiting tickets. Only the IT manager may read the dashboard. | Automated: `DashboardTests` |
| [HD-33](https://ithelpdesk-proje.atlassian.net/browse/HD-33) · SR-14 | Who may add and read comments, 1000 and 1001 characters, blank text, and no new comment on a closed ticket. | Automated: `CommentTest`, `CommentPermissionTest`, `CommentServiceTest`, `TicketCommentTests` |
| [HD-67](https://ithelpdesk-proje.atlassian.net/browse/HD-67) · SR-16 | Only P1 and P2 are escalated, strictly after the deadline, with one record per cycle that also survives a priority override. | Automated: `EscalationTest`, `EscalationPersistenceTests` |
| [HD-67](https://ithelpdesk-proje.atlassian.net/browse/HD-67) · SR-04 | Priority override with a reason, only by the IT manager. | Rule automated at service level: `EscalationPersistenceTests`, `TicketResponseLifecycleTests`. No endpoint in this release (HD-50 is out of scope) |
| [HD-79](https://ithelpdesk-proje.atlassian.net/browse/HD-79) · UR-01–UR-05 | The three usage scenarios through the API, each with rejected steps that change nothing. | Automated: `UsageScenarioTests` |
| [HD-71](https://ithelpdesk-proje.atlassian.net/browse/HD-71), [HD-80](https://ithelpdesk-proje.atlassian.net/browse/HD-80) · UR-05 | The ticket page: list, detail, comments, reopening and tickets for another user. | `TicketPageTests` checks only that the page and its files are served. The functions were checked by hand (PR [#73](https://github.com/hakan0363/helpdesk/pull/73)) |
| [HD-93](https://ithelpdesk-proje.atlassian.net/browse/HD-93) · SR-05, SR-13 | The requester sees **Close ticket** only on a `RESOLVED` ticket and **Reopen ticket** only on a `RESOLVED` or `CLOSED` ticket. | No automated test of the buttons. Checked by hand in all six statuses: on H2 (PR [#82](https://github.com/hakan0363/helpdesk/pull/82)) and again on PostgreSQL with the frozen version ([demo-rehearsal.md](demo-rehearsal.md#repeat-on-the-frozen-version-hd-95)). The server rules did not change and stay covered by the tests of HD-7, HD-8 and HD-10 |
| [HD-94](https://ithelpdesk-proje.atlassian.net/browse/HD-94) · UR-06, SR-12 | Only the IT manager sees the SLA breach list, with the same total and tickets as `GET /api/dashboard`. | No automated test of the list. Checked by hand on PostgreSQL (PR [#83](https://github.com/hakan0363/helpdesk/pull/83)) and again with the frozen version ([demo-rehearsal.md](demo-rehearsal.md#repeat-on-the-frozen-version-hd-95)). The values of the API are covered by `DashboardTests` |
| [HD-51](https://ithelpdesk-proje.atlassian.net/browse/HD-51) · SR-08 | Automatic closing after 120 hours. | Planned, not in this release |
| [HD-34](https://ithelpdesk-proje.atlassian.net/browse/HD-34) · SR-15 | Change of the category. | Planned, not in this release. The status rule for it is already tested in `StatusTransitionRuleTest` and `StatusChangePermissionTest` |

The acceptance set covers these API journeys:

1. **Normal lifecycle.** Created, assigned, resolved and closed by the requester: `UsageScenarioTests.aRequestIsCreatedSolvedAndClosed`.
2. **Assignment and reassignment.** Including a full and an unqualified technician: `aTicketIsAssignedAndReassigned`.
3. **Reopening with comments.** Including both sides of the 240-hour limit: `aClosedTicketIsReopened`.
4. **Invalid submission.** A Hardware request without a location gets a field error and creates no record: `TicketCreationTests.requiresLocationForPhysicalDevices`.
5. **Unauthorized action.** Another technician tries to resolve an assigned ticket and nothing changes: `TicketStatusEndpointTests.userWithoutPermissionGetsForbiddenAndNothingChanges`.

Use the shared application `Clock` for time-dependent behavior. In tests, supply a fixed clock with explicit instants so deadlines are independent of machine time and time zone.

## Running tests and measuring coverage

Use JDK 21 and run the Maven Wrapper from the repository root:

| Environment | Command |
| --- | --- |
| Windows PowerShell | `./mvnw.cmd clean verify` |
| macOS, Linux or Git Bash | `./mvnw clean verify` |

The GitHub Actions workflow runs the tests under the `tr-TR` locale, then Maven verification under the default locale, and publishes the JUnit results and the JaCoCo report. A second job builds the image and checks it with PostgreSQL in Docker Compose. Local JUnit XML is under `target/surefire-reports/`. To check against PostgreSQL, use an empty disposable database and set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for the test run. Record the database version with the result.

The target is **at least 80% JaCoCo line coverage in `com.ithelpdesk.domain`**. Controllers, services, repositories, configuration, and test sources are outside that measurement scope. No production domain classes are excluded.

**Result: 99.1%** (217 of 219 lines), so the goal of 80% is met. It was measured on 2026-12-26 with `mvnw.cmd clean verify` at [`73c1027`](https://github.com/hakan0363/helpdesk/commit/73c1027), JDK 21 on Windows. [CI #500](https://github.com/hakan0363/helpdesk/actions/runs/51916876222) ran the same commit and has the report as the artifact `jacoco-report`. The two lines that are not covered are in `ResponseDeadline` and `StatusHistory`.

Review critical behavior and assertion quality alongside the percentage.

### Non-functional requirements

| ID | Check | Result |
| --- | --- | --- |
| NFR-01 | Timing step in CI with 10,000 tickets, 100 sequential requests | 95th percentile 22.957 ms, limit 500 ms ([nfr-01-queue.md](nfr-01-queue.md)) |
| NFR-02 | Three first-time users, observed | 63 s, 57 s and 48 s, limit 120 s ([nfr-02-usability.md](nfr-02-usability.md)) |
| NFR-03 | 403 tests of every ticket-changing endpoint, with the check that nothing changed | Passing in every CI run ([SRS 6.4](requirements/srs.md)) |
| NFR-04 | Docker Compose smoke test in CI | Health UP 18 s after the start, limit 60 s ([SRS 6.5](requirements/srs.md)) |

Keep the environment, dataset, method and observed result together when a measurement is repeated.

## Red-Green-Refactor cycles

One cycle for each member. In every cycle the Red commit was pushed on its own and failed in CI, and the tests passed with the Green commit.

| Owner | Card and rule | Behaviour | Red | Green | Refactor |
| --- | --- | --- | --- | --- | --- |
| Tufan Sengel | HD-6, PR #20 · SR-10 | Category and capacity of a technician | [`b1adcc0`](https://github.com/hakan0363/helpdesk/commit/b1adcc0)<br>[CI #92](https://github.com/hakan0363/helpdesk/actions/runs/47824381933): 5 of 39 failed | [`dc3bb1a`](https://github.com/hakan0363/helpdesk/commit/dc3bb1a)<br>[CI #94](https://github.com/hakan0363/helpdesk/actions/runs/47828685353): 39 passed | [`cd1da1b`](https://github.com/hakan0363/helpdesk/commit/cd1da1b)<br>[CI #95](https://github.com/hakan0363/helpdesk/actions/runs/47830263185): 39 passed |
| İsmail Esat Uluöz | HD-7, PR #27 · SR-05 | All 36 status pairs of the decision table | [`e009b08`](https://github.com/hakan0363/helpdesk/commit/e009b08)<br>[CI #156](https://github.com/hakan0363/helpdesk/actions/runs/48388620407): 6 of 97 failed | [`c49a386`](https://github.com/hakan0363/helpdesk/commit/c49a386)<br>[CI #157](https://github.com/hakan0363/helpdesk/actions/runs/48391866498): 97 passed | [`f48b412`](https://github.com/hakan0363/helpdesk/commit/f48b412)<br>[CI #158](https://github.com/hakan0363/helpdesk/actions/runs/48402284129): 97 passed |
| Ahmet Hakan Yıldırım | HD-10, PR #33 · SR-13 | Reopen limits: twice and 240 hours | [`79404aa`](https://github.com/hakan0363/helpdesk/commit/79404aa)<br>[CI #201](https://github.com/hakan0363/helpdesk/actions/runs/49505800038): 10 of 113 failed | [`91144a6`](https://github.com/hakan0363/helpdesk/commit/91144a6)<br>[CI #202](https://github.com/hakan0363/helpdesk/actions/runs/49506650316): 113 passed | [`5a999d2`](https://github.com/hakan0363/helpdesk/commit/5a999d2)<br>[CI #209](https://github.com/hakan0363/helpdesk/actions/runs/49538152558): no run of its own; passed with the later PR head `9e16c92` |
| Mehmet Balcı | HD-8, PR #35 · SR-06 | Who may change the status | [`7b33751`](https://github.com/hakan0363/helpdesk/commit/7b33751)<br>[CI #218](https://github.com/hakan0363/helpdesk/actions/runs/49760105568): 16 of 140 failed | [`bf772f6`](https://github.com/hakan0363/helpdesk/commit/bf772f6)<br>[CI #219](https://github.com/hakan0363/helpdesk/actions/runs/49760750783): 140 passed | [`9ea7900`](https://github.com/hakan0363/helpdesk/commit/9ea7900)<br>[CI #220](https://github.com/hakan0363/helpdesk/actions/runs/49762011620): 140 passed |
| İbrahim As | HD-67, PR #45 · SR-16 | Stored escalation, one record per cycle | [`dd22efe`](https://github.com/hakan0363/helpdesk/commit/dd22efe)<br>[CI #288](https://github.com/hakan0363/helpdesk/actions/runs/51027371876): 7 of 160 failed | [`0f6d184`](https://github.com/hakan0363/helpdesk/commit/0f6d184)<br>[CI #289](https://github.com/hakan0363/helpdesk/actions/runs/51027811394): 160 passed | [`a136002`](https://github.com/hakan0363/helpdesk/commit/a136002)<br>[CI #290](https://github.com/hakan0363/helpdesk/actions/runs/51028071037): 161 passed |

HD-5 is not counted, because its tests and implementation were committed together. HD-79 is not counted either: its tests check existing behaviour.

## Evidence and defect learning

- Link the requirement and acceptance scenario to the Jira card, the test class or method, the PR, and the CI run or saved local output. Record the tested revision and environment. Use the PR template's testing and AI assistance sections.
- Write and run the test first, commit and push the Red revision, and link the failing branch CI run for that exact SHA in the PR. Verify that the run failed for the expected behavior. Implement the rule and link passing output to the Green commit. Record a separate Refactor commit when a meaningful refactor is made. If none is needed, explain why. Use a merge commit to retain these revisions, or tag the evidence revisions before squashing with tags such as `tdd/HD-<id>-red` and push those tags.
- When using AI on a TDD card, keep the test and implementation steps separate and record what was adopted.
- For an approved rule change, retain the previous and revised criteria, identify tests that were replaced, and save the regression results. For the course fault-injection exercise, make a small isolated rule change, capture the test that detects it, restore the rule, and capture the passing result. The exercise for v1.0 is DEF-04 in the [defect log](defect-log.md).
- Record significant defects and clearly labeled diagnostic exercises in the [defect log](defect-log.md). Link the fix and regression evidence and capture the prevention lesson.
