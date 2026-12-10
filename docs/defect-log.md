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
| Prevention action or lesson | Use named `ResultSet` access for JDBC columns and `Locale.ROOT` when application code normalizes locale-neutral identifiers. The team will bring a separate `tr-TR` CI proposal to Monday replenishment. |
