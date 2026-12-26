# Setup trial from a clean clone (HD-85)

NFR-04: After `docker compose up` on a clean machine, the health endpoint shall report UP within 60 s.

On 26 December 2026 the system was started from a clean clone in a new folder with an empty database, using the steps of the README. It started without errors: in 112 s the first time, with the downloads and the build, and in 18.2 s with the image already built. The README had four unclear points, which are corrected with this card.

| Item | Value |
| --- | --- |
| Member | Tufan Sengel. The Docker Compose guide was written by Ahmet Hakan Yıldırım; about 12 lines of the other setup sections of the README are by Tufan Sengel |
| Who did what | Tufan Sengel led the trial on his computer, installed Docker Desktop and WSL, watched the steps on the web page and checked the results. Claude Code was the tool that typed the commands, clicked through the page and measured the times |
| Revision | [5424b63](https://github.com/hakan0363/helpdesk/commit/5424b63) |
| Computer | Windows 11, 16 logical processors, 32 GB memory; no Docker, images or volumes before the trial |
| Docker | Docker Desktop 4.103.0, Engine 29.10.2, Compose 5.8.1 |

## Results

| Step | Time | Result |
| --- | --- | --- |
| Install Docker Desktop (591 MB download) | about 5 min | Installed, but the engine did not start: WSL was missing |
| Install WSL, restart Windows and start Docker Desktop | about 5 min (Windows event log) | Engine running |
| Clone the repository | 1.7 s | |
| First `docker compose up -d --build --wait` | 112 s | Both containers healthy; the time includes the downloads and the build |
| `docker compose down -v`, then a start with the built image and an empty database | 18.2 s | Both containers healthy; limit 60 s |
| Health endpoint, ticket page and demo data | | `UP`; page delivered; 15 demo tickets |
| Steps 1 to 6 of "Ticket workspace" in the README, sent to the API | | All steps gave the expected result; a comment on the closed ticket was rejected |
| The same steps on the web page | about 1.5 min | All steps gave the expected result; the page showed "This ticket is closed. Reopen it to add a comment." for the comment on the closed ticket |

## Unclear steps

| What was unclear | Correction |
| --- | --- |
| The README asked only for Docker Desktop. A new Windows computer also needs WSL 2 and a restart | Added to the requirements |
| The step to clone the repository was missing | Added |
| "Healthy (NFR-04: within 60 s)" could be read as the time of the first start, which took 112 s | The README now separates the first start from the limit |
| The local start without Docker Compose loads no demo technicians, so no ticket can be assigned | Named in "Create a ticket locally". Found by reading the configuration, not tried |

## Limits

- The requirement does not say whether downloads and the build count. The first start with both took longer than 60 s. The limit is met for the start itself, which is also what the CI smoke test measures ([SRS 6.5](requirements/srs.md#65-nfr-04-startup-time)).
- One computer and one internet connection. The time of the first start depends on both.
- The steps on the web page were done by an AI tool that already knew the page, so the time does not show how long a new user needs. The check with first-time users is in [NFR-02](nfr-02-usability.md).
- The setup without Docker Compose was not part of the trial.
