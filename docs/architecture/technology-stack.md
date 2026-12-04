# Technology Stack

| | |
|---|---|
| Card | HD-17 |
| Owner | Tufan Sengel (Architecture & Design Lead) |
| Status | Proposed, to be accepted in review |
| Date | 2026-12-04 |

## Context

Six-week course project, five students, Kanban. The MVP has five capabilities: create a ticket, classification and priority, assignment, status changes, and a simple dashboard. Business rules (assignment, transitions, permissions, SLA, reopen) are developed with TDD and need fast unit tests. Relevant requirements: NFR-01 (list response time), NFR-04 (system starts with `docker compose up` within 60 s), ODR-01 (every change to `main` passes CI and review).

## Decision

| Area | Choice | Main reason |
|---|---|---|
| Language | Java 21 (LTS) | Long-term support, records and pattern matching, known by the whole team |
| Framework | Spring Boot 3.5.x | REST, dependency injection and test support out of the box |
| Build | Maven + Maven Wrapper | Standard layout, same Maven version locally and in CI |
| Database | PostgreSQL | Real relational database, easy to run in Docker |
| Schema changes | Flyway | Versioned SQL migrations, reviewable in PRs |
| Unit tests | JUnit 5 + AssertJ | Standard for Spring Boot, included in the test starter |
| Architecture tests | ArchUnit | Checks that `domain` stays free of frameworks |
| Repository tests | Testcontainers (PostgreSQL) | Same database as production *(to confirm with İbrahim and Ahmet Hakan)* |
| Coverage | JaCoCo | Coverage target on `domain` *(owned by İbrahim)* |
| Local run | Docker Compose | One command to start app + database (NFR-04) |
| CI | GitHub Actions | Repository is on GitHub; runs on every PR (ODR-01) |
| Diagrams | PlantUML (+ .svg/.png) | Text diagrams can be reviewed in PRs |

## Rationale and alternatives

**Java 21 vs Java 17.** Both are LTS. Java 21 adds record patterns and pattern matching for `switch`, which keep domain code short. Everyone on the team has JDK 21.

**Spring Boot vs Jakarta EE / Quarkus.** Spring Boot gives REST, configuration and testing support with little setup and is what the team knows. Quarkus would mean learning a new framework in a six-week project.

**Maven vs Gradle.** Gradle builds are faster but its scripts are code, which is harder to review for a mixed team. Maven's fixed layout is easier to read, and the wrapper removes the need to install Maven.

**PostgreSQL vs MySQL or H2 only.** PostgreSQL and MySQL would both work; PostgreSQL has a small official Docker image and good Testcontainers support. Using only H2 would hide differences in SQL behaviour until late.

**Testcontainers vs H2 for repository tests.** H2 is faster, but it is a different database. Testcontainers runs the real PostgreSQL in tests, at the cost of needing Docker in CI. Domain rules do not need a database at all, so most tests stay fast either way.

**Flyway vs JPA auto DDL.** `ddl-auto=update` is convenient but changes the schema silently. Flyway migrations are versioned files that are reviewed like code.

**ArchUnit vs a written rule only.** A rule in the README can be forgotten. ArchUnit fails the build when `domain` imports Spring, JPA, Jakarta, Hibernate, Lombok or Jackson, or depends on an outer layer.

**Docker Compose vs manual setup.** NFR-04 asks for one command on a clean machine. Compose starts the database and the application together and is also used for the week-5 setup trial.

**GitHub Actions vs other CI.** The repository is on GitHub, so Actions needs no extra account and shows the result on the PR page.

**PlantUML vs draw.io.** draw.io files are hard to diff. PlantUML sources change line by line in a PR; rendered .svg and .png files sit next to them for reading on GitHub and in reports.

## Not used, and why

- **MapStruct / ModelMapper:** the few domain ↔ JPA mappings are written by hand (`toDomain` / `toEntity`). No annotation processor, easy to read and debug.
- **Lombok:** generated code is hidden and it must not appear in `domain`. Java records cover most of the boilerplate.
- **SPA frontend (React, Angular):** the MVP dashboard is simple. A REST API plus a simple server-rendered page avoids a second build and test pipeline.

## Consequences

- The domain can be unit tested without Spring, which keeps TDD cycles fast and makes the coverage target on `domain` realistic.
- We write a little more code for mapping between domain objects and JPA entities.
- Repository tests and the local setup need Docker.

## Related requirements

NFR-01, NFR-04, ODR-01.
