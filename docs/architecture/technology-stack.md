# Technology Stack

| | |
|---|---|
| Card | HD-17, HD-71 (ticket page), HD-88 (state of v1.0) |
| Owner | Tufan Sengel (Architecture & Design Lead) |
| Status | Accepted in review (PR #7, 2026-12-04) |
| Date | 2026-12-04, updated 2026-12-28 |
| Checked | `pom.xml`, `compose.yaml` and the CI workflow on `main` at `70ae3ec` |

## Context

Six-week course project, five students, Kanban. The MVP has five capabilities: create a ticket, classification and priority, assignment, status changes, and a simple dashboard. Business rules (assignment, transitions, permissions, SLA, reopen) are developed with TDD and need fast unit tests. Relevant requirements: NFR-01 (list response time), NFR-04 (system starts with `docker compose up` within 60 s), ODR-01 (every change to `main` passes CI and review).

## Decision

| Area | Choice | Main reason |
|---|---|---|
| Language | Java 21 (LTS) | Long-term support, records and pattern matching, known by the whole team |
| Framework | Spring Boot 3.5.x | REST, dependency injection and test support out of the box |
| Ticket page (HD-71) | Static HTML and CSS with plain JavaScript served by Spring Boot | Same-origin fetch requests send the AD-1 actor headers and JSON bodies required by the API |
| Build | Maven + Maven Wrapper | Standard layout, same Maven version locally and in CI |
| Database | PostgreSQL 17 | Real relational database, easy to run in Docker |
| Schema changes | Flyway | Versioned SQL migrations, reviewable in PRs |
| Unit tests | JUnit 5 + AssertJ | Standard for Spring Boot, included in the test starter |
| Architecture tests | ArchUnit | Checks that `domain` stays free of frameworks |
| API and repository tests | H2 in PostgreSQL mode, with the same Flyway migrations | Runs with `mvnw verify` without Docker. Testcontainers was planned, see "Changed since week 1" |
| Check against PostgreSQL | Smoke test with Docker Compose in CI | Starts the packaged application with the real database (NFR-04) |
| Coverage | JaCoCo | Line coverage of the `domain` package; the report is an artifact of every CI run |
| Local run | Docker Compose | One command to start app + database (NFR-04) |
| CI | GitHub Actions | Repository is on GitHub; runs on every push and every PR (ODR-01) |
| Container image | Docker image in GitHub Container Registry | Built in CI and pushed from `main` with the commit SHA as tag |
| Diagrams | PlantUML (+ .svg/.png) | Text diagrams can be reviewed in PRs |

## Rationale and alternatives

**Java 21 vs Java 17.** Both are LTS. Java 21 adds record patterns and pattern matching for `switch`, which keep domain code short. Everyone on the team has JDK 21.

**Spring Boot vs Jakarta EE / Quarkus.** Spring Boot gives REST, configuration and testing support with little setup and is what the team knows. Quarkus would mean learning a new framework in a six-week project.

**Maven vs Gradle.** Gradle builds are faster but its scripts are code, which is harder to review for a mixed team. Maven's fixed layout is easier to read, and the wrapper removes the need to install Maven.

**PostgreSQL vs MySQL or H2 only.** PostgreSQL and MySQL would both work; PostgreSQL has a small official Docker image. Using only H2 would hide differences in SQL behaviour until late, so CI also starts the application with PostgreSQL.

**H2 vs Testcontainers for API and repository tests.** H2 in PostgreSQL mode needs no Docker, but it is a different database. Testcontainers would run the tests on the real PostgreSQL. The tests use H2; the price is in "Consequences". Domain rules do not need a database at all.

**Flyway vs JPA auto DDL.** `ddl-auto=update` is convenient but changes the schema silently. Flyway migrations are versioned files that are reviewed like code.

**ArchUnit vs a written rule only.** A rule in the README can be forgotten. ArchUnit fails the build when `domain` imports Spring, JPA, Jakarta, Hibernate, Lombok or Jackson, or depends on an outer layer.

**Docker Compose vs manual setup.** NFR-04 asks for one command on a clean machine. Compose starts the database and the application together and is also used for the week-5 setup trial.

**GitHub Actions vs other CI.** The repository is on GitHub, so Actions needs no extra account and shows the result on the PR page.

**PlantUML vs draw.io.** draw.io files are hard to diff. PlantUML sources change line by line in a PR; rendered .svg and .png files sit next to them for reading on GitHub and in reports.

## Changed since week 1

- **Testcontainers** was chosen on 2026-12-04, marked "to confirm", and was not added. The tests run on H2 in PostgreSQL mode, and PostgreSQL is used in the CI smoke test and in the measurement of the ticket queue ([nfr-01-queue.md](../nfr-01-queue.md)).
- **The ticket page** (HD-71, HD-80, HD-93, HD-94) was added in week 4 and week 5 as static files, without a frontend framework.

## Not used, and why

- **MapStruct / ModelMapper:** the few domain ↔ JPA mappings are written by hand (in `TicketEntity` and the repositories). No annotation processor, easy to read and debug.
- **Lombok:** generated code is hidden and it must not appear in `domain`. Java records cover most of the boilerplate.
- **SPA frameworks (React, Angular):** one ticket page can use browser APIs without a second build pipeline.
- **Server-rendered forms:** native form submissions cannot supply `X-Actor-Id` and `X-Actor-Role`. The static page uses `fetch` and displays API validation results. The API enforces permissions and workflow rules. The demo identity selector does not authenticate users.

## Consequences

- The domain can be unit tested without Spring, which keeps TDD cycles fast and makes the coverage target on `domain` realistic.
- We write a little more code for mapping between domain objects and JPA entities.
- The tests need no Docker. The local setup with Docker Compose does.
- Differences between H2 and PostgreSQL can stay hidden. The smoke test checks the migrations, the start and the health check on PostgreSQL, but not every query. The test of two assignments at the same time (`TicketAssignmentConcurrencyTests`) runs on H2.

## How the tools are connected

| From | To | Connection |
|---|---|---|
| Jira card | Branch, commits, pull request | The card ID (`HD-<id>`) is in the branch name, in the commit messages and in the pull request. Written by hand; there is no automatic integration |
| Pull request | Jira card | The link of the pull request is added to the card as a comment, by hand |
| Push or pull request on GitHub | GitHub Actions | `.github/workflows/ci.yml` starts automatically on every push and on every pull request to `main` |
| GitHub Actions | Maven, JUnit, ArchUnit, JaCoCo | The job `build-and-test` runs the Maven Wrapper: all tests under `tr-TR`, then `clean verify` |
| JUnit and JaCoCo reports | Pull request and CI run | The test results are published as a check; both reports are artifacts of the run |
| `build-and-test` | `docker-image` | The image is built only when all tests passed |
| `docker-image` | Docker Compose, PostgreSQL, Flyway | The image is started with PostgreSQL; Flyway creates the schema; then the health endpoint is checked, the seed ticket counts are printed and the ticket queue is measured |
| CI on `main` | GitHub Container Registry | The image is pushed with the commit SHA as tag |
| GitHub Container Registry | Local test environment | `deploy/deploy.ps1` pulls the image of one commit and starts it with Docker Compose ([release-and-deployment.md](../release-and-deployment.md)) |
| CI result | Merge into `main` | Branch protection requires both jobs to be green |
| PlantUML source | Images in `docs/uml/` | Rendered on the computer of the author and committed together with the source |

## Licences

Read on 2026-12-26 from the package records (Maven POM files) of the versions in the build, and from the licence files of the tools.

**Libraries in the application**

| Library | Version | Licence |
|---|---|---|
| Spring Boot | 3.5.16 | Apache 2.0 |
| Spring Framework | 6.2.19 | Apache 2.0 |
| Spring Data JPA | 3.5.13 | Apache 2.0 |
| Tomcat (embedded) | 10.1.55 | Apache 2.0 |
| Jackson | 2.21.4 | Apache 2.0 |
| Hibernate ORM | 6.6.53 | LGPL 2.1 or later |
| HikariCP | 6.3.3 | Apache 2.0 |
| Flyway (with the PostgreSQL module) | 11.7.2 | Apache 2.0 |
| PostgreSQL JDBC driver | 42.7.11 | BSD 2-Clause |
| Micrometer | 1.15.12 | Apache 2.0 |
| Logback | 1.5.34 | EPL 2.0 or LGPL 2.1 |
| SLF4J | 2.0.18 | MIT |

The other libraries come with these. Their licences are Apache 2.0, BSD 2-Clause and 3-Clause, EPL 2.0, EDL 1.0, GPL 2 with Classpath Exception (as an alternative to EPL 2.0) and CC0. The ticket page uses no external library or font file.

**Only for the build and the tests**

| Tool | Version | Licence |
|---|---|---|
| Maven | 3.10.2 | Apache 2.0 |
| JUnit 5 | 5.12.2 | EPL 2.0 |
| AssertJ | 3.27.7 | Apache 2.0 |
| Mockito | 5.17.0 | MIT |
| ArchUnit | 1.5.1 | Apache 2.0 and BSD |
| H2 | 2.3.232 | MPL 2.0 or EPL 1.0 |
| JaCoCo | 0.8.16 | EPL 2.0 |
| PlantUML (use case, class and state diagrams) | 1.2026.10, MIT edition | MIT |

**Images and CI**

| Tool | Licence |
|---|---|
| Eclipse Temurin 21 (JDK for the build, JRE in the image) | GPL 2 with Classpath Exception |
| PostgreSQL 17 (`postgres:17-alpine`) | PostgreSQL Licence; the other packages in the image have their own licences |
| Docker Compose, BuildKit | Apache 2.0 |
| `actions/checkout`, `actions/setup-java`, `actions/upload-artifact` | MIT |
| `docker/setup-buildx-action`, `docker/build-push-action`, `docker/login-action`, `mikepenz/action-junit-report` | Apache 2.0 |

Jira, GitHub and Docker Desktop are used under the terms of their providers and are not part of the application. The repository has no licence file; it is a course project.

## Related requirements

NFR-01, NFR-04, ODR-01.
