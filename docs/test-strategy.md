# IT Help Desk Test Strategy

Week 1 draft for team review · [HD-21](https://ithelpdesk-proje.atlassian.net/browse/HD-21)

## Scope

Verify the MVP workflow from ticket submission and automatic priority through assignment, status changes, and the service dashboard. Cover successful requests, invalid input, authorization, allowed and rejected transitions, and time boundaries. Use synthetic tickets and accounts. The [requirements register](requirements/requirements-register.md) (baseline v0.2, validated by the team in HD-32) provides the values. When a value changes, link the approved decision to the relevant Jira card and update its acceptance criteria and tests.

## Test levels and tools

| Level | How we test | What we check |
| --- | --- | --- |
| Domain unit | JUnit 5 and AssertJ in plain Java. Use parameterized tests for rules with multiple inputs. | Required fields, priority combinations, technician capacity, transition and authorization rules, and time boundaries. Rejections must preserve the relevant state. |
| API and persistence integration | Spring Boot, MockMvc, Flyway, and database assertions. The `test` profile uses H2 in PostgreSQL mode for the default Maven run. | Request binding, HTTP status and field errors, stored values, and absence of writes after rejection. Exercise PostgreSQL separately for migrations and database-specific behavior. |
| Workflow acceptance | Use MockMvc to exercise the API for a named Jira scenario with documented starting state, actor, and expected outcome. Use a deployed instance for delivery and smoke checks. | Cover a successful lifecycle, rejected submissions, and attempts to change a ticket without permission. Link each scenario to its requirement and test evidence. |

Keep at least three integration tests and three acceptance scenarios for the MVP. Integration tests already cover successful creation and storage, missing required fields without an insert, and the category-specific location rule. Track architecture checks separately. ArchUnit enforces the domain's independence from Spring and the outer layers.

## Requirements and scenario coverage

| Work item and requirements | Test or scenario | Status |
| --- | --- | --- |
| [HD-5](https://ithelpdesk-proje.atlassian.net/browse/HD-5) · UR-01, SR-01–SR-03 | A valid Single user / High Network request without a location returns a unique ticket ID, `OPEN` and `P3`. Verify persisted requester and creation time, all nine priority combinations, and field errors with no insert for missing category or required location. | Automated in `TicketCreationTests`. `TicketTest` checks blank description in the domain. |
| [HD-6](https://ithelpdesk-proje.atlassian.net/browse/HD-6) · SR-10 | An eligible technician with three active tickets can receive an assignment. Wrong category, four active tickets, and reassignment to the same technician are rejected without changing the ticket or its assignment history. | Planned |
| [HD-7](https://ithelpdesk-proje.atlassian.net/browse/HD-7), [HD-8](https://ithelpdesk-proje.atlassian.net/browse/HD-8) · SR-05, SR-06 | Test permitted transitions from the transition table. Reject an invalid transition such as `OPEN` to `CLOSED` and a valid transition attempted by the wrong actor. Verify unchanged status and history after rejection. | Planned |
| [HD-9](https://ithelpdesk-proje.atlassian.net/browse/HD-9) · SR-07 | With a fixed clock, a P2 ticket still awaiting its first response becomes overdue strictly after the six-hour deadline. Check that the flag is false one second before and exactly at the deadline, and true one second after it. Cover timely entry into `IN_PROGRESS`, restart on reopen, and priority override before and after the first response. Cover the other priority deadlines from the register. | Planned |
| [HD-10](https://ithelpdesk-proje.atlassian.net/browse/HD-10) · SR-06, SR-13 | The original requester can reopen an eligible `RESOLVED` ticket. For an otherwise eligible `CLOSED` ticket, accept at `240:00:00` after closure and reject at `240:00:01`. Success sets the status to `REOPENED`, clears the assignee, and increments the reopen count. Rejection, including a third reopen or an attempt by another requester, preserves status, assignee, and reopen count. | Planned |
| SR-12 | Seed tickets with known statuses, assignments, and creation times. Verify counts, overdue tickets, and oldest-first ordering in the manager view. | Planned |

Proposed ownership for the shared reopen scenario is HD-10 for whether reopening is allowed and which ticket fields change. HD-9 checks that a successful reopen starts a fresh response deadline. Confirm this split with both card owners.

The acceptance set should include these API journeys:

1. **Normal lifecycle.** A requester submits a valid ticket, the manager assigns it, the assigned technician starts and resolves it, and the original requester closes it. Verify the final state and history as those features become available.
2. **Invalid submission.** A Hardware request without a location receives a field-level error and creates no record. This scenario is already covered by HD-5.
3. **Unauthorized action.** A different technician attempts to resolve an assigned ticket. Verify the authorization response and confirm that the ticket status and history are unchanged.

Use the shared application `Clock` for time-dependent behavior. In tests, supply a fixed clock with explicit instants so deadlines are independent of machine time and time zone.

## Running tests and measuring coverage

Use JDK 21 and run the Maven Wrapper from the repository root:

| Environment | Command |
| --- | --- |
| Windows PowerShell | `./mvnw.cmd clean verify` |
| macOS, Linux or Git Bash | `./mvnw clean verify` |

The current GitHub Actions workflow runs Maven verification and publishes JUnit results. Local JUnit XML is under `target/surefire-reports/`. To check against PostgreSQL, use an empty disposable database and set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` for the test run. Record the database version with the result.

The target is **at least 80% JaCoCo line coverage in `com.ithelpdesk.domain`**. Controllers, services, repositories, configuration, and test sources are outside that measurement scope. No production domain classes are excluded in this draft. Report the measured percentage and any agreed exclusions once [HD-22](https://ithelpdesk-proje.atlassian.net/browse/HD-22) configures report generation and CI publication. Review critical behavior and assertion quality alongside the percentage.

Record NFR measurements against the approved thresholds and conditions. For NFR-01, use the agreed 10,000 tickets in Docker Compose. Measure 100 sequential manager requests to `GET /api/tickets?status=OPEN` (50 tickets per response). The nearest-rank p95 must be at most 500 ms. See [HD-52 measurement and procedure](nfr-01-queue.md). The register also specifies first-time user tasks for submission usability, forbidden mutations for authorization, and a clean Docker Compose startup for the health check. Keep the environment, dataset, method, and observed result together.

## Evidence and defect learning

- Link the requirement and acceptance scenario to the Jira card, the test class or method, the PR, and the CI run or saved local output. Record the tested revision and environment. Use the PR template's testing and AI assistance sections.
- Keep at least five representative Red–Green–Refactor cycles for the five-person team, with an attributable contribution from each member. Write and run the test first, commit and push the Red revision, and link the failing branch CI run for that exact SHA in the PR. Verify that the run failed for the expected behavior. Implement the rule and link passing output to the Green commit. Record a separate Refactor commit when a meaningful refactor is made. If none is needed, explain why. Use a merge commit to retain these revisions, or tag the evidence revisions before squashing with tags such as `tdd/HD-<id>-red` and push those tags.
- When using AI on a TDD card, keep the test and implementation steps separate and record what was adopted. [HD-5 PR #9](https://github.com/hakan0363/helpdesk/pull/9) provides functional test evidence. The team excludes it from the reported TDD cycles because the tests and implementation were committed together and no separate Red revision was retained.
- For an approved rule change, retain the previous and revised criteria, identify tests that were replaced, and save the regression results. For the course fault-injection exercise, make a small isolated rule change, capture the test that detects it, restore the rule, and capture the passing result.
- Record significant defects and clearly labeled diagnostic exercises in the defect log planned in [HD-23](https://ithelpdesk-proje.atlassian.net/browse/HD-23). Link the fix and regression evidence and capture the prevention lesson.
