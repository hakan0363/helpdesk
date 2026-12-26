# Defect Log

Use this log to record significant defects and completed controlled diagnostic exercises for the IT Help Desk MVP. Keep it with the [test strategy](test-strategy.md) so teammates can trace findings to requirements, tests, fixes and verification results. [HD-23](https://ithelpdesk-proje.atlassian.net/browse/HD-23)

## Recording a finding

1. Copy the entry template for each finding. Choose **Observed defect** for a problem found in normal development, review, testing or CI. Choose **Controlled diagnostic exercise** for a deliberately introduced fault in an isolated working copy. Record an exercise after it has been performed and label it clearly. Track risks that have yet to occur in the [risk register](risk-register.md).
2. State what should have happened, what actually happened and how the issue was found. Include the environment and revision when they affect reproduction. Use synthetic data and remove credentials or personal information from evidence.
3. Classify the cause, for example requirement ambiguity, logic, boundary, integration, configuration or concurrency. Explain severity in terms of the affected workflow or delivery impact. If the root cause is still under investigation, record what is known so far and update the entry when the cause is confirmed.
4. Link the corrective change and the regression check that verifies it. For a controlled exercise, save the result that detected the injected fault and the passing result after restoring the rule. If a defect is deferred, record the reason and link the tracking card.
5. Record a prevention action that addresses the cause. For example, link an added boundary test, a clarified requirement, a review policy update or a pipeline change. The project report should analyze at least three significant defects or controlled diagnostic exercises and show at least one lesson applied in practice.

## Entry template

Copy the table under a heading with the entry ID and a short title.

| Field | What to record |
| --- | --- |
| Defect or exercise ID | Stable identifier and short title. |
| Type | Observed defect or controlled diagnostic exercise. |
| Date, owner and status | Discovery date, person tracking the entry and current status. |
| Affected behavior and symptom | Workflow or requirement affected, expected result and observed result. |
| Discovery method and reproduction | Test, review, CI run or other discovery method. Include steps, environment, revision and relevant synthetic inputs. |
| Classification and severity | Cause category, impact on users or delivery, and severity. |
| Root cause | Underlying reason and the evidence that supports it. |
| Corrective action | Fix, restoration after an exercise, or reason for deferral. |
| Regression evidence | Test name or steps, tested revision, and the result after correction. For an exercise, link the failing and restored runs. |
| Related links | Jira, requirement, test, PR or commit, and CI or other evidence as applicable. |
| Prevention action or lesson | What changed and how it reduces the chance of recurrence. Link the change when available. |

## Recorded entries

### DEF-01 SeedDataTests fails on a Turkish locale

| Field | What to record |
| --- | --- |
| Defect or exercise ID | DEF-01 SeedDataTests fails on a Turkish locale |
| Type | Observed defect |
| Date, owner and status | Discovered on 2026-12-08. Log owner: İbrahim As. Fix owner: Ahmet Hakan Yıldırım. The team agreed to the exception at the 2026-12-09 board walk. **Fixed** on 2026-12-09 when PR #26 merged into `main`. |
| Affected behavior and symptom | `mvnw.cmd -B verify` should pass in both JVM locales. On Windows with `tr-TR`, `SeedDataTests.everySeedTicketFollowsTheDomainRules` fails with `NullPointerException: Name is null` in `TicketImpact.valueOf`. The failure blocks local verification. |
| Discovery method and reproduction | İsmail Esat Uluöz found the failure when running the full build locally. Mehmet Balcı reproduced it. On [baseline `1535a05`](https://github.com/hakan0363/helpdesk/commit/1535a05f9989fb5633f03a58d7ac889d33004483), set `JAVA_TOOL_OPTIONS` to `-Duser.language=tr -Duser.country=TR` and run `mvnw.cmd -B verify`. The same revision passes under `en-US`. |
| Classification and severity | Configuration (locale-dependent test code). Medium because it breaks the local build on `tr-TR` and can block contributors from verifying their changes. The failure is in the seed-data test. |
| Root cause | The case-insensitive map used by `JdbcTemplate.queryForList` normalizes column labels using the default locale. Under `tr-TR`, the label `IMPACT` normalizes to `ımpact`, while the lookup key `impact` retains its dotted `i`. The lookup returns `null`, which the test passes to `TicketImpact.valueOf`. Introduced by [HD-40 PR #21](https://github.com/hakan0363/helpdesk/pull/21). |
| Corrective action | [Fix commit `695271f`](https://github.com/hakan0363/helpdesk/commit/695271fb211ccd8750d439f81efcb50d03ffe1ec) reads named columns through `ResultSet.getString(...)` in `SeedDataTests`, avoiding locale-sensitive map lookup. |
| Regression evidence | Hakan's four Windows build results were reproduced locally on 2026-12-08. Baseline `1535a05`: `tr-TR` gave 52 tests, 0 failures and 1 error (`Name is null`), and `en-US` gave 52 passing tests. Fix `695271f`: all 52 tests passed under `tr-TR` and under `en-US`. İsmail Esat Uluöz independently reported that `SeedDataTests` passed on Turkish Windows with no `JAVA_TOOL_OPTIONS` override (3 tests, 0 errors). The final [PR CI #149](https://github.com/hakan0363/helpdesk/actions/runs/48378941333) and post-merge [main CI #150](https://github.com/hakan0363/helpdesk/actions/runs/48383609759) passed, including the Docker smoke check. |
| Related links | [HD-44](https://ithelpdesk-proje.atlassian.net/browse/HD-44), [fix PR #26](https://github.com/hakan0363/helpdesk/pull/26), [HD-40](https://ithelpdesk-proje.atlassian.net/browse/HD-40), [HD-40 PR #21](https://github.com/hakan0363/helpdesk/pull/21). |
| Prevention action or lesson | Use named `ResultSet` access for JDBC columns and `Locale.ROOT` when application code normalizes locale-neutral identifiers. **Lesson applied in the pipeline:** since [HD-54](https://ithelpdesk-proje.atlassian.net/browse/HD-54) ([PR #46](https://github.com/hakan0363/helpdesk/pull/46), merged on 2026-12-23) every CI run also runs the tests under `tr-TR`, so this kind of defect now fails the build. |

### DEF-02 A late priority override loses the SLA breach

| Field | What to record |
| --- | --- |
| Defect or exercise ID | DEF-02 A late priority override loses the SLA breach |
| Type | Observed defect, found in review before the merge |
| Date, owner and status | Discovered on 2026-12-22 by Ahmet Hakan Yıldırım. Fix owner: İbrahim As. **Fixed** on the same day before [PR #45](https://github.com/hakan0363/helpdesk/pull/45) was merged; it was never on `main`. |
| Affected behavior and symptom | SR-07 requires one breach record for every missed response cycle. When the IT manager lowered the priority of a ticket that was already overdue, no breach was stored. Expected: 1 breach. Observed: 0 breaches and 1 escalation record. |
| Discovery method and reproduction | Review of [PR #45](https://github.com/hakan0363/helpdesk/pull/45) at [`a136002`](https://github.com/hakan0363/helpdesk/commit/a136002), tried locally by the reviewer: create a P1 ticket, wait 2 hours (fixed clock), lower it to P3 and count the breach records. All 161 tests passed at this revision ([CI #290](https://github.com/hakan0363/helpdesk/actions/runs/51028071037)), so the tests did not cover this case. |
| Classification and severity | Logic: missing step in a state change. High, because a missed deadline would disappear without a trace and the breach total on the dashboard (SR-12) would be too low. |
| Root cause | `EscalationService.overridePriority` stored the escalation of the old deadline, but did not evaluate the SLA breach. The new priority moves the deadline into the future (P1 to P3: from 1 hour to 24 hours), so a later check no longer sees the missed one. |
| Corrective action | [`7a7c668`](https://github.com/hakan0363/helpdesk/commit/7a7c668) calls `SlaBreachService.evaluate` with the original deadline before the new priority is applied, in the same transaction and for all priorities. |
| Regression evidence | `EscalationPersistenceTests.lateOverrideKeepsExactlyOneBreachOfTheOriginalDeadline`, for P1 to P4. Red [`3bfd30c`](https://github.com/hakan0363/helpdesk/commit/3bfd30c): 4 of 172 tests failed ([CI #296](https://github.com/hakan0363/helpdesk/actions/runs/51044218145)). Green [`7a7c668`](https://github.com/hakan0363/helpdesk/commit/7a7c668): 172 passed ([CI #298](https://github.com/hakan0363/helpdesk/actions/runs/51044568059)). After the merge: [CI #301](https://github.com/hakan0363/helpdesk/actions/runs/51048019320) on `main` passed. |
| Related links | [HD-67](https://ithelpdesk-proje.atlassian.net/browse/HD-67), SR-07, SR-16, [PR #45](https://github.com/hakan0363/helpdesk/pull/45) |
| Prevention action or lesson | **Lesson applied in the tests:** when an action replaces a value that a rule depends on, evaluate the rule with the old value first. The new test runs this case for all four priorities, not only for the P1 case that was found. |

### DEF-03 A comment can look older than the reopen that allowed it

| Field | What to record |
| --- | --- |
| Defect or exercise ID | DEF-03 A comment can look older than the reopen that allowed it |
| Type | Observed defect, found in review before the merge |
| Date, owner and status | Discovered on 2026-12-25 in the review by İbrahim As, with the help of Claude. Fix owner: Tufan Sengel. **Fixed** on the same day before [PR #68](https://github.com/hakan0363/helpdesk/pull/68) was merged; it was never on `main`. |
| Affected behavior and symptom | SR-14 stores the time of a comment and allows no new comment on a CLOSED ticket. A comment that waited for a reopen to finish was accepted, but its time was earlier than the reopen. It looked as if it was written while the ticket was closed. |
| Discovery method and reproduction | Reading `CommentService.add` in [PR #68](https://github.com/hakan0363/helpdesk/pull/68) at `4df7abd` and comparing it with the assignment and status services. All 340 tests passed at this revision. The case needs two requests at the same time; the test simulates the wait with a clock that moves on while the ticket lock is taken. |
| Classification and severity | Concurrency: order of reading the clock and taking the lock. Low, because it is rare and changes only the displayed time; no comment is lost and no rule is bypassed. |
| Root cause | The service read `clock.instant()` before `findForUpdate`. The time therefore belonged to the arrival of the request and not to the moment when the ticket was checked and the comment accepted. |
| Corrective action | [`e238351`](https://github.com/hakan0363/helpdesk/commit/e238351) checks the text first and reads the clock after the lock, the permission check and the closed check. |
| Regression evidence | `CommentServiceTest.commentGetsTheTimeAfterTheTicketLock`. Red [`ea63cf4`](https://github.com/hakan0363/helpdesk/commit/ea63cf4): 1 of 341 tests failed ([CI #448](https://github.com/hakan0363/helpdesk/actions/runs/51843804291)). Green [`e238351`](https://github.com/hakan0363/helpdesk/commit/e238351): 341 passed ([CI #450](https://github.com/hakan0363/helpdesk/actions/runs/51844024262)). After the merge: [CI #459](https://github.com/hakan0363/helpdesk/actions/runs/51847177797) on `main` passed. |
| Related links | [HD-33](https://ithelpdesk-proje.atlassian.net/browse/HD-33), SR-14, [PR #68](https://github.com/hakan0363/helpdesk/pull/68) |
| Prevention action or lesson | Read the shared clock after the lock when the time is stored. The assignment and status services already did this; the comment service now follows the same order, and a test keeps it. |

### DEF-04 Exercise: a ticket is overdue exactly at the deadline

| Field | What to record |
| --- | --- |
| Defect or exercise ID | DEF-04 Exercise: a ticket is overdue exactly at the deadline |
| Type | **Controlled diagnostic exercise** (fault injection). The fault was put in on purpose; it was never in the product. |
| Date, owner and status | 2026-12-26, İbrahim As. **Finished**, the rule is restored. |
| Affected behavior and symptom | SR-07: a ticket is overdue strictly after its deadline. With the fault it is already overdue at the deadline, so an answer in the last second counts as an SLA breach, and P1 and P2 tickets are escalated too early (SR-16). |
| Discovery method and reproduction | In a separate Git worktree of [`73c1027`](https://github.com/hakan0363/helpdesk/commit/73c1027), change `ResponseDeadline.isOverdue` from `clock.instant().isAfter(deadlineAt)` to `!clock.instant().isBefore(deadlineAt)` and run `mvnw.cmd -B clean test`. Environment: Windows 11, Temurin 21.0.13. The fault was not committed or pushed. |
| Classification and severity | Boundary. It would be high in the product: wrong breaches in the dashboard total and wrong escalations. |
| Root cause | Injected: "at or after" instead of "after". This is an easy mistake, because both versions differ only at one instant. |
| Corrective action | The worktree was reset to `73c1027`; `git diff` was empty afterwards. |
| Regression evidence | All 365 tests were run three times. Before: 365 passed. With the fault: **12 failed**. Restored: 365 passed. The direct check is `ResponseDeadlineTest.p2BecomesOverdueOnlyAfterItsSixHourDeadline`, which failed only for the case exactly at the deadline (`P2 overdue at 2026-12-05T16:00:00Z`). The other failures are in `ResponseDeadlineTest` (1), `EscalationTest` (2), `SlaBreachTest` (2), `SlaBreachPersistenceTests` (2), `DashboardTests` (2), `TicketReadTests` (1) and `TicketResponseLifecycleTests` (1). |
| Related links | [HD-84](https://ithelpdesk-proje.atlassian.net/browse/HD-84), [HD-9](https://ithelpdesk-proje.atlassian.net/browse/HD-9) (rule), SR-07, SR-16 |
| Prevention action or lesson | No change was needed: the tests check one second before, exactly at and one second after the limit, and the fault was found at the domain, database and API level. Keep these three cases for every time limit. |
