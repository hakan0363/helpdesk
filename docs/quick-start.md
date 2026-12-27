# Quick-start guide (HD-85)

This guide shows the main workflow on the ticket page for each role. Start the system first, as described in the [README](../README.md#run-with-docker-compose), and open [http://localhost:8080/](http://localhost:8080/).

There is no login. The button at the top right switches between demo users; the page opens as IT manager.

| Role | Demo user IDs | Sees |
| --- | --- | --- |
| Requester | `demo-requester-01` to `demo-requester-10` | Their own tickets |
| Technician | `demo-technician-01` to `demo-technician-05` | Tickets assigned to them, and tickets where they are the requester |
| IT manager | `demo-manager` | All tickets |

## Requester

1. Click **New ticket** and fill in the title, description, category, impact and urgency. Hardware and Printer tickets also need a location. The system sets the priority and the response deadline.
2. Select a ticket in the list to see its status, comments and history.
3. When the ticket is resolved, click **Close ticket**, or **Reopen ticket** if the problem is not solved.
4. A closed ticket can be reopened for 10 days. A ticket can be reopened at most twice.
5. Use **Add a comment** for more information. A closed ticket accepts no comments.

## IT manager

1. Select an open ticket, enter a **Technician ID** and click **Assign**. The same field assigns the ticket to another technician later.
2. The technician must cover the category, have fewer than 4 active tickets and not be the requester of the ticket. If a rule is not met, the page shows the reason.
3. To record a request made by phone or in person, click **New ticket** and enter the user in **Create for another user**. That user becomes the requester.
4. Overdue P1 and P2 tickets that nobody has started yet are marked **Escalated**.
5. **SLA breaches** below the ticket list shows the total number of missed response deadlines and the tickets with at least one, with their status, priority and number of breaches. Only the IT manager sees this list. It is updated when you refresh the page.

| Demo technician | Category |
| --- | --- |
| `demo-technician-01` | Network |
| `demo-technician-02` | Account |
| `demo-technician-03` | Hardware, Printer |
| `demo-technician-04` | Software |
| `demo-technician-05` | Other |

## Technician

1. Select a ticket that is assigned to you and click **Start work**.
2. Click **Resolve** when the work is done. The requester then closes the ticket.

## Good to know

- The requester sees **Close ticket** only on a resolved ticket, and **Reopen ticket** only on a resolved or closed ticket.
- The other buttons are also shown when the action is not possible at the moment. The system checks every action and shows a message when it is rejected.
- The page shows only the SLA breaches from the dashboard. The IT manager can read the other numbers through the API: `GET /api/dashboard`.
- `docker compose down -v` deletes all data. The next start loads the demo data again.
