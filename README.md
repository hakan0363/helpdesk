# IT Help Desk and Service Request Workflow

Topic 4 – IT Help Desk and Service Request Workflow. Method: Kanban.

## Working agreements

> Card IDs in the examples below (HD-123, HD-124, ...) are **examples only**, not real Jira cards.

### Branch naming

Every piece of work is a Jira card. Branch names follow `type/HD-<id>-short-description`:

```
feature/HD-123-short-description    new feature
fix/HD-124-short-description        bug fix
docs/HD-125-short-description       documentation only
ci/HD-126-short-description         pipeline / infrastructure
```

Use lowercase letters and hyphens only.

### Commit messages

Start with the card ID, followed by a short description in the imperative mood:

```
HD-123: Add 7-day limit test for reopen
```

In TDD cycles, mark the step:

```
HD-123: [RED] Add test: third reopen must be rejected
HD-123: [GREEN] Add reopen counter
HD-123: [REFACTOR] Extract reopen check into its own method
```

### Pull request workflow

1. No direct pushes to `main`.
2. Create a branch from the card, commit, open a PR and fill in the template.
3. CI must be green.
4. At least 1 approving review is required. "LGTM" is not enough; leave at least one meaningful comment on behaviour, tests or requirements.
5. Delete the branch after merging.

Move the card to **In Progress** when you start, to **Review** when the PR is open and CI is green, and to **Done** when it is merged — at that moment, not later.

### AI assistance

If Claude or another AI tool was used, record it in the **AI assistance** section of the PR description: what it was used for and which output was adopted.

### Data and secrets

No real personal data, passwords or tokens in the repository. Use synthetic data and example configs.

## Build and test

Requirements: JDK 21. Maven is not needed; the Maven Wrapper downloads it.

```
./mvnw verify        # Linux / macOS / Git Bash
mvnw.cmd verify      # Windows
```

`verify` compiles the code and runs all tests. If `JAVA_HOME` points to another JDK, set it to JDK 21 first.

### Domain test coverage

Run the Maven Wrapper `verify` command above with JDK 21 to generate the JaCoCo report.
Open `target/site/jacoco/index.html` for line coverage. In GitHub Actions, download
`jacoco-report` from the PR's CI run in the **Artifacts** section.

The report covers production classes in `com.ithelpdesk.domain` and its subpackages.
Other packages and test classes are outside the measurement scope. There are no
exclusions within the domain package. The [test strategy](docs/test-strategy.md)
sets an 80% line coverage target. The build records coverage without enforcing
a minimum percentage.

## Create a ticket locally

Create an empty PostgreSQL database and set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`
and `SPRING_DATASOURCE_PASSWORD` for it. Start the app with `mvnw.cmd spring-boot:run` on Windows or
`./mvnw spring-boot:run` on macOS and Linux. Flyway creates the ticket table at startup.
The Maven tests use an in-memory database by default.

Send JSON to `POST /api/tickets` with `Content-Type: application/json`.

```json
{
  "requesterId": "student-1",
  "title": "Network unavailable",
  "description": "Cannot connect to the lab network",
  "category": "Network",
  "impact": "Single user",
  "urgency": "High"
}
```

The API returns `201 Created` with the ticket ID, status `OPEN`, priority `P3` and creation time.
Hardware and Printer requests require `location`. Invalid requests return `400 Bad Request` with
the field and message in `errors`. Supply a synthetic `requesterId` for local testing.

## Project structure

Base package: `com.ithelpdesk`. Layers: `controller → service → domain ← repository`.

```
src/main/java/com/ithelpdesk/
├─ config/       shared beans (ClockConfig: the single java.time.Clock)
├─ controller/   REST endpoints and DTOs, no business rules
├─ service/      use cases and transactions
├─ domain/       Ticket, TicketStatus and the business rules, plain Java 21
└─ repository/   JPA entities, Spring Data repositories, plain Java mappers
src/test/java/com/ithelpdesk/
├─ architecture/ DomainPurityTest (ArchUnit)
└─ ...           unit tests mirror the main packages
docs/            team documents (requirements, Kanban policies, UML in docs/uml/)
```

Rules:

- The `domain` package does not import Spring, JPA, Jakarta, Hibernate, Lombok or Jackson, and does not use the outer layers. `DomainPurityTest` fails the build if it does.
- Domain code never calls `now()`. Time comes from the shared `Clock` bean, so tests can use `Clock.fixed(...)`.
- Domain objects and JPA entities are mapped by hand-written mappers in `repository` (no mapping library).
