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
