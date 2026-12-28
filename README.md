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
A database created this way has no demo technicians or tickets, so no ticket can be assigned. Use Docker Compose (next section) for the whole workflow.

Send JSON to `POST /api/tickets` with `Content-Type: application/json` and the actor headers `X-Actor-Id: student-1` and `X-Actor-Role: REQUESTER` (AD-1).

```json
{
  "title": "Network unavailable",
  "description": "Cannot connect to the lab network",
  "category": "Network",
  "impact": "Single user",
  "urgency": "High"
}
```

The API returns `201 Created` with the ticket ID, status `OPEN`, priority `P3`, creation time and
`responseDeadlineAt` (24 calendar hours after creation for this P3 example).
Hardware and Printer requests require `location`. Invalid requests return `400 Bad Request` with
the field and message in `errors`. The requester is the `X-Actor-Id` value; a body that contains `requesterId` is rejected with `400`. Use a synthetic ID such as `student-1` for local testing.

## Run with Docker Compose

Requirements: Git and Docker Desktop (or Docker Engine with Compose v2). JDK and Maven are not needed; the image is built inside Docker.

On a new Windows computer, Docker Desktop also needs WSL 2. Run `wsl --install --no-distribution` in PowerShell as administrator, restart the computer, start Docker Desktop and wait until it shows that the engine is running.

Clone the repository and create the settings file:

```
git clone https://github.com/hakan0363/helpdesk.git
cd helpdesk
```

```
cp .env.example .env              # Linux / macOS / Git Bash
Copy-Item .env.example .env       # Windows PowerShell
```

Set your own `POSTGRES_PASSWORD` in `.env`. The file is ignored by Git; never commit it.

```
docker compose up -d --build --wait
```

This builds the application image, starts PostgreSQL 17 and the application, and waits until both are healthy. The first start also downloads the base images and libraries; it took about 2 minutes in the [setup trial](docs/setup-trial.md). Once the image is built, both must be healthy within 60 s (NFR-04). Flyway creates the schema and loads 5 synthetic demo technicians and 15 synthetic demo tickets, three of them assigned, from `src/main/resources/db/seed/`. The seed covers every category and every priority, and some tickets are already past their response deadline. It contains no real people or data. It is loaded only in this environment; the Maven tests do not use it, except `SeedDataTests`, which checks it against the domain rules.

- Health: `http://localhost:8080/actuator/health` (the only exposed Actuator endpoint)
- API: `POST http://localhost:8080/api/tickets` (see "Create a ticket locally")
- Change the port with `APP_PORT` in `.env`.

```
docker compose logs app           # application logs
docker compose down               # stop and keep the data
docker compose down -v            # stop and delete the database volume
```

In Windows PowerShell 5.1, call the API with `Invoke-RestMethod` instead of `curl.exe`, because PowerShell breaks the quotes in the JSON body.

## Ticket workspace (HD-71, HD-80)

Open [the ticket page](http://localhost:8080/) after starting Compose. Use your configured port if it differs.
The [quick-start guide](docs/quick-start.md) explains the main steps for each role.
The top-right user switcher sends the selected ID and role with each API request. These are simulated identities for local testing only.

1. Switch to Requester (`demo-requester-01`) and create a Network ticket.
2. Switch to IT manager (`demo-manager`), select the ticket and assign `demo-technician-01`.
3. Switch to Technician (`demo-technician-01`), start work and resolve the ticket.
4. Return to the original requester to close the ticket and check its history.
5. Reopen the ticket as the same requester, then add a comment under **Comments**. A closed ticket accepts no comments.
6. As IT manager, enter `demo-requester-02` in **Create for another user** when creating a ticket. That user becomes the requester and the history shows the IT manager as the creator.

The API controls visibility and reports errors. The page searches and filters the full list returned for the selected identity.

## Continuous integration

`.github/workflows/ci.yml` runs on every push and on every PR to `main`.

| Job | What it does |
| --- | --- |
| `build-and-test` | Runs the tests under the `tr-TR` locale, then `./mvnw -B clean verify` with JDK 21, and publishes the JUnit results and the JaCoCo report as artifacts. Required by branch protection. |
| `docker-image` | Runs only if `build-and-test` passed. Builds the Docker image tagged with the commit SHA (label `org.opencontainers.image.revision`), starts it with Docker Compose, checks that the health endpoint is UP within 60 s and prints the seed ticket counts. Docker Hub pulls are retried. On `main` it pushes the image to `ghcr.io/hakan0363/helpdesk:<commit SHA>`. Required by branch protection. |

## Release and deployment

A release is a tagged `main` commit whose GHCR image was deployed and checked. The steps, the rollback and the results are in [docs/release-and-deployment.md](docs/release-and-deployment.md); the script is `deploy/deploy.ps1`.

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
