# Release and deployment

| | |
|---|---|
| Card | HD-65 |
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

A rollback changes the application only. Flyway does not undo migrations, so the older application runs on the newer schema. This is why migrations are kept backward compatible (R16): they add tables or nullable columns and do not remove or rename what an older version uses.

## Releases

| Version | Date | Commit | CI | Content |
|---|---|---|---|---|
| v0.2 | 2026-12-23 | `bfd3b35cce636b11070541cd75ab2390fdd4cba4` | [#319](https://github.com/hakan0363/helpdesk/actions/runs/51170010362) | First test deployment |

## Test deployment and rollback rehearsal, 2026-12-23

| Step | Commit | Running revision | Image pull | Healthy after | Health | `GET /api/tickets` as IT manager | Tickets | Schema |
|---|---|---|---|---|---|---|---|---|
| Deploy v0.2 | `bfd3b35` | `bfd3b35` | 7 s | 17 s | UP | 200 | 15 | V6 |
| Rollback | `a7175cc` | `a7175cc` | 7 s | 12 s | UP | 405 | 15 | V6 |
| Return to v0.2 | `bfd3b35` | `bfd3b35` | 1 s | 12 s | UP | 200 | 15 | V6 |

- The 405 is expected: `a7175cc` does not have the ticket list (HD-49) yet, so it shows that the older version was running.
- The commit directly before v0.2 (`4da977d`) differs only in CI and documentation. A rollback to it would not show a change, so `a7175cc` was used.
- **Limit:** both versions use schema V6. A rollback across a database migration was not rehearsed.
