# NFR-01 queue performance (HD-52)

On 24 December 2026, the 95th percentile was **22.957 ms**, meeting the agreed limit of **500 ms**.

| Evidence | Value |
| --- | --- |
| Revision | [8360f5845becabcadaba7df6c5e19284552c1c93](https://github.com/hakan0363/helpdesk/commit/8360f5845becabcadaba7df6c5e19284552c1c93) |
| CI | [Docker Compose measurement](https://github.com/hakan0363/helpdesk/actions/runs/51540727034/job/159289410480), step “Measure the ticket queue (NFR-01)” |
| Environment | GitHub Actions Ubuntu 26.04.1 LTS, Docker Compose, Temurin 21, PostgreSQL 17 Alpine |
| Dataset | 15 demo tickets and 9,985 additional synthetic P3 network tickets. Total 10,000 (9,997 OPEN, 2 ASSIGNED, 1 IN_PROGRESS). |
| Request | IT manager, `GET /api/tickets?status=OPEN`, first 50 items, through the published port on the runner |
| Method | 100 sequential requests, no discarded warm-up. The 95th smallest elapsed time includes reading the entire body and excludes JSON checks. Each response must be HTTP 200 with 50 distinct OPEN tickets. |

## Repeat the measurement

Run the CI workflow on a branch push. After the smoke test, the separate timing step
loads [queue.sql](../scripts/performance/queue.sql) in the disposable database and
runs [queue.mjs](../scripts/performance/queue.mjs) from the runner.
The script uses Node.js 20 or later with no package dependencies.
Check the job log for the commit and p95. A warning above 500 ms does not fail
the normal build. A missing measurement is inconclusive even if CI is green.

This measures the first page on a single runner with one client. It does not
establish throughput under concurrent load or latency for later pages.
