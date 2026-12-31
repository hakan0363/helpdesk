# Evidence Index

| | |
|---|---|
| Card | [HD-86](https://ithelpdesk-proje.atlassian.net/browse/HD-86), [HD-78](https://ithelpdesk-proje.atlassian.net/browse/HD-78) (release) |
| Owner | Ahmet Hakan Yıldırım (DevOps and CI Lead) |
| Requirement | ODR-01 |
| State | After the release of v1.0 on 2026-12-31 |

This page is the starting point for the final submission. It only links the evidence; the content stays in the linked documents.

## Release

| Evidence | Value |
|---|---|
| Release tag | [v1.0](https://github.com/hakan0363/helpdesk/releases/tag/v1.0) |
| Source revision | [`e2656733a64dbe8386fb50b90b935610a95f1505`](https://github.com/hakan0363/helpdesk/commit/e2656733a64dbe8386fb50b90b935610a95f1505) |
| CI run of the release | [CI #584](https://github.com/hakan0363/helpdesk/actions/runs/52848908263), both jobs green |
| Evidence archive | `helpdesk-v1.0-evidence.zip` in the [GitHub Release v1.0](https://github.com/hakan0363/helpdesk/releases/tag/v1.0); the content is listed in [release-and-deployment.md](release-and-deployment.md#evidence-archive) |
| Final report | [final-report.md](final-report.md) |

The tag, the revision and the archive were added on `main` after the tag v1.0, because a commit cannot contain its own tag and revision. The copy of this page in the tag and in the archive therefore still shows them as open.

## Repository and board

| Evidence | Link | Access |
|---|---|---|
| Repository | [hakan0363/helpdesk](https://github.com/hakan0363/helpdesk) | Public. The logs and artifacts of a CI run need a GitHub login |
| Kanban board | [HD board in Jira](https://ithelpdesk-proje.atlassian.net/jira/software/projects/HD/boards/2) | Not public. It opens only for accounts that were invited to the Jira site |
| Instructor access to the board | Account registered on the Jira site | Checked by İsmail Esat Uluöz on 2026-12-26 |

## Requirements and client

| Evidence | Link |
|---|---|
| Software requirements specification (SRS) | [srs.md](requirements/srs.md) |
| Requirements register (baseline) | [requirements-register.md](requirements/requirements-register.md) |
| Client, scope and stakeholders | [client-and-stakeholders.md](requirements/client-and-stakeholders.md) |
| Interview with the client (role-player) | [interview-01-notes.md](requirements/elicitation/interview-01-notes.md) |
| Client feedback | [Customer review 1](meetings/2026-12-07-customer-review-1.md), [customer review 2](meetings/2026-12-24-customer-review-2.md) |
| Customer acceptance of v1.0 | [customer-acceptance.md](meetings/2026-12-30-customer-acceptance.md) |
| Requirement changes (CR-00, CR-01, CR-02) | [change-log.md](requirements/change-log.md) |
| Ready stories and usage scenarios | [ready-stories.md](requirements/ready-stories.md), [scenarios.md](requirements/scenarios.md) |
| Form specifications | [create-ticket.md](requirements/specs/create-ticket.md), [escalate-ticket.md](requirements/specs/escalate-ticket.md) |
| Traceability from requirement to test and CI | [traceability-matrix.md](requirements/traceability-matrix.md) |

## Design and decisions

| Evidence | Link |
|---|---|
| Decision records (AD-1 to AD-3) | [architecture-decisions.md](architecture/architecture-decisions.md) |
| Architecture overview and technology | [architecture-overview.md](architecture/architecture-overview.md), [technology-stack.md](architecture/technology-stack.md) |
| API endpoints | [api-endpoints.md](architecture/api-endpoints.md) |
| Status transitions | [status-transition-decision-table.md](architecture/status-transition-decision-table.md) |
| UML diagrams | [Use case](uml/use-case-diagram.md), [class](uml/class-diagram.md), [sequence](uml/sequence-diagrams.md), [state](uml/state-diagram.md) |

## Tests and defects

| Evidence | Link |
|---|---|
| Test strategy, domain coverage and NFR results | [test-strategy.md](test-strategy.md) |
| TDD examples, one cycle for each member | [Red-Green-Refactor cycles](test-strategy.md#red-green-refactor-cycles) |
| Test reports | Artifacts `junit-reports` and `jacoco-report` of each CI run, for the release [CI #584](https://github.com/hakan0363/helpdesk/actions/runs/52848908263) (365 tests passed). They are also in the evidence archive |
| Response time of the ticket queue (NFR-01) | [nfr-01-queue.md](nfr-01-queue.md) |
| Usability check with first-time users (NFR-02) | [nfr-02-usability.md](nfr-02-usability.md) |
| Demo rehearsal on PostgreSQL with screenshots (HD-92), changed steps repeated on the frozen version (HD-95) | [demo-rehearsal.md](demo-rehearsal.md) |
| Defect log | [defect-log.md](defect-log.md) |

## CI history

| Evidence | Link |
|---|---|
| All CI runs | [GitHub Actions](https://github.com/hakan0363/helpdesk/actions/workflows/ci.yml) |
| Workflow file | [ci.yml](../.github/workflows/ci.yml) |
| What each job does | [README, Continuous integration](../README.md#continuous-integration) |

### A genuine failed run

Most failed runs in the history are the planned Red steps of TDD cycles. The run below was a real mistake in the pipeline.

| | |
|---|---|
| Failed run | [CI #103](https://github.com/hakan0363/helpdesk/actions/runs/47950955214) at [`226ec91`](https://github.com/hakan0363/helpdesk/commit/226ec91), 2026-12-08, HD-40, branch `ci/HD-40-docker-image-seed-data` |
| Symptom | GitHub reported "Invalid workflow file" for `ci.yml`. No job started, so neither the tests nor the new image build ran |
| Cause | The new `docker-image` job was indented with three spaces instead of two. It was not on the same level as `build-and-test`, so the YAML file was not valid |
| Corrective change | [`60ca766`](https://github.com/hakan0363/helpdesk/commit/60ca766) sets the indentation to two spaces |
| Result | [CI #104](https://github.com/hakan0363/helpdesk/actions/runs/47951894051) passed. The mistake was fixed on the branch before [PR #21](https://github.com/hakan0363/helpdesk/pull/21) was merged |

One failed run on `main` had an external cause: in [CI #409](https://github.com/hakan0363/helpdesk/actions/runs/51768403858) Maven Central refused a plugin download with HTTP status 429 (too many requests). The tests under `tr-TR` had already passed in the same run. No code was changed for it.

## Deployment

| Evidence | Link |
|---|---|
| Local setup and demo steps | [README, Run with Docker Compose](../README.md#run-with-docker-compose) |
| Quick-start guide for each role | [quick-start.md](quick-start.md) |
| Setup trial from a clean clone (NFR-04) | [setup-trial.md](setup-trial.md) |
| Release steps, rollback and final deployment | [release-and-deployment.md](release-and-deployment.md) |
| Deployment script | [deploy.ps1](../deploy/deploy.ps1) |
| Images, one for each `main` commit | [helpdesk in GHCR](https://github.com/hakan0363/helpdesk/pkgs/container/helpdesk) |

## Process and contributions

| Evidence | Link |
|---|---|
| Roles of the members | [Kickoff record](meetings/2026-11-28-kickoff.md) |
| Merged pull requests with reviews | [Merged PRs](https://github.com/hakan0363/helpdesk/pulls?q=is%3Apr+is%3Amerged) |
| Commits of each member | [Commit history](https://github.com/hakan0363/helpdesk/commits/main). İbrahim As also commits with the GitHub name `zteplez` |
| Use of AI tools | [ai-assistance-log.md](ai-assistance-log.md) |
| Kanban policies | [kanban-policies.md](kanban-policies.md) |
| Flow metrics | [Week 1](metrics/2026-W1-summary.md), [week 2](metrics/2026-W2-summary.md), [week 3](metrics/2026-W3-summary.md), [week 4](metrics/2026-W4-summary.md), [week 5](metrics/2026-W5-summary.md), [WIP limit breaches](metrics/wip-breaches.csv) |
| Meeting records | [meetings](meetings/) |
| Risk register | [risk-register.md](risk-register.md) |
