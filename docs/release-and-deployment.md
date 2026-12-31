# Release and deployment

| | |
|---|---|
| Card | HD-65 (steps, v0.2), HD-78 (v1.0) |
| Owner | Ahmet Hakan Yıldırım (DevOps and CI Lead) |
| Related | NFR-04, risk R16 |
| Environment | Local test environment: Docker Compose with PostgreSQL 17 and the image from GHCR. There is no separate server. |

## Code complete and release ready

These are two different states. A card can be Done although its commit is not a release yet.

| State | Meaning |
|---|---|
| Code complete | The card meets the Definition of Done (Kanban policies, section 7) and is merged into `main`. |
| Release ready | One `main` commit is chosen, both CI jobs are green on it, its image is in GHCR, it was deployed with the steps below and all checks passed. |

## Release steps

1. Choose a `main` commit with a green CI run. CI has pushed its image as `ghcr.io/hakan0363/helpdesk:<commit SHA>`.
2. Deploy that image. Docker must be running and `.env` must exist (see the README):

   ```powershell
   powershell -ExecutionPolicy Bypass -File deploy\deploy.ps1 -Sha <full commit SHA> -Label "Deploy <version>"
   ```

3. Check the result that the script prints: the running revision is the chosen SHA, health is `UP`, and the seed tickets are in the database.
4. Tag the same commit and push the tag:

   ```powershell
   git tag -a <version> <full commit SHA> -m "HD-<id>: <version> <short description>"
   git push origin <version>
   ```

The script uses its own Compose project (`helpdesk-test`), so it does not touch the database of a local `docker compose up`. It adds its results to `deploy/evidence.txt`, which Git ignores; the results we keep are in this document.

## Rollback

Run the deploy script again with the SHA of an earlier `main` commit. The database volume stays, so the tickets are kept.

A rollback changes the application only. Flyway does not undo migrations, so the older application runs on the newer schema. This is why migrations are kept backward compatible (R16): they add tables, or columns that are nullable or have a default value, and do not remove or rename what an older version uses.

## Releases

| Version | Date | Commit | CI | Content |
|---|---|---|---|---|
| v0.2 | 2026-12-23 | `bfd3b35cce636b11070541cd75ab2390fdd4cba4` | [#319](https://github.com/hakan0363/helpdesk/actions/runs/51170010362) | First test deployment |
| [v1.0](https://github.com/hakan0363/helpdesk/releases/tag/v1.0) | 2026-12-31 | `e2656733a64dbe8386fb50b90b935610a95f1505` | [#584](https://github.com/hakan0363/helpdesk/actions/runs/52848908263) | Final release. The code was frozen on 2026-12-28 at `70ae3ec`; after that only documents and the README changed |

## Test deployment and rollback rehearsal, 2026-12-23

| Step | Commit | Running revision | Image pull | Healthy after | Health | `GET /api/tickets` as IT manager | Tickets | Schema |
|---|---|---|---|---|---|---|---|---|
| Deploy v0.2 | `bfd3b35` | `bfd3b35` | 7 s | 17 s | UP | 200 | 15 | V6 |
| Rollback | `a7175cc` | `a7175cc` | 7 s | 12 s | UP | 405 | 15 | V6 |
| Return to v0.2 | `bfd3b35` | `bfd3b35` | 1 s | 12 s | UP | 200 | 15 | V6 |

- The 405 is expected: `a7175cc` does not have the ticket list (HD-49) yet, so it shows that the older version was running.
- The commit directly before v0.2 (`4da977d`) differs only in CI and documentation. A rollback to it would not show a change, so `a7175cc` was used.
- **Limit:** both versions use schema V6. A rollback across a database migration was not rehearsed. That was done on 2026-12-29, see below.

## Rehearsal of v1.0 with a rollback across migrations, 2026-12-29

The candidate was `2c84d54` (`2c84d54c4d3d7999a09ee356cde5ce40f60a16ff`), the newest `main` commit at that time. The database of the test environment still had schema V6 from v0.2.

| Step | Commit | Running revision | Image pull | Healthy after | Health | `GET /api/tickets` as IT manager | Tickets | Schema |
|---|---|---|---|---|---|---|---|---|
| Deploy the v1.0 candidate over v0.2 | `2c84d54` | `2c84d54` | 5 s | 17 s | UP | 200 | 15 | V10 |
| Rollback to v0.2 | `bfd3b35` | `bfd3b35` | 1 s | 12 s | UP | 200 | 16 | V10 |
| Return to the candidate | `2c84d54` | `2c84d54` | 1 s | 12 s | UP | 200 | 17 | V10 |

- Before the rollback a ticket with a comment was created on the page. v0.2 kept the ticket, and a second ticket was created through the API of v0.2.
- After the return, both tickets and the comment were on the page.
- v0.2 has no web page and no comments, so it was checked only through the API.
- **Limit:** the schema stayed at V10 during the rollback. Migrations are not reversed.

## Final deployment of v1.0, 2026-12-31

| Step | Commit | Running revision | Image pull | Healthy after | Health | `GET /api/tickets` as IT manager | Tickets | Schema |
|---|---|---|---|---|---|---|---|---|
| Deploy v1.0 | `e265673` | `e265673` | 3 s | 13 s | UP | 200 | 17 | V10 |

- The 17 tickets are the 15 seed tickets and the two tickets of the rehearsal.
- The tag v1.0 was set on the same commit after this check.

## Evidence archive

The [GitHub Release v1.0](https://github.com/hakan0363/helpdesk/releases/tag/v1.0) has the file `helpdesk-v1.0-evidence.zip`:

| Folder | Content |
|---|---|
| `docs` | The documents of the tagged commit |
| `test-reports` | JUnit and JaCoCo reports of [CI #584](https://github.com/hakan0363/helpdesk/actions/runs/52848908263): 365 tests, no failures |
| `deployment` | Results of the rehearsal and of the final deployment, as printed by the script |
| `jira` | The Jira cards with their status history, exported on 2026-12-31. HD-78 is still In Progress there, because the release is its last step |
