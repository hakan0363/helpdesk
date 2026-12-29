# Use Case Diagram (HD-18)

Source: `docs/requirements/requirements-register-v0.2-proposed.md`, `ready-stories-v0.2-proposed.md`, `client-and-stakeholders.md` on `main` @ `c073932` (PR #4 merged).
Files: `use-case-diagram.puml` (source), `use-case-diagram.svg` and `use-case-diagram.png` (rendered with PlantUML 1.2026.10, `smetana` layout, so no Graphviz is needed).

## Actors

| Actor | Why | Source |
|---|---|---|
| Requester | Submits, follows, closes and reopens own tickets | Stakeholders, UR-01/02/05, SR-17 |
| Technician | Starts and resolves assigned tickets; is also a requester for own tickets (generalization) | Stakeholders, UR-04, SR-06, SR-17 |
| IT Manager | Assigns/reassigns, overrides priority, changes category, dashboard; creates tickets for other users; is also a requester for own tickets (generalization) | Stakeholders, UR-03/06, SR-04/10/15, SR-17 |
| SYSTEM (time-based) | Auto-close after 120 h; overdue marking; escalation | SR-08 (actor named in SR-06), SR-07, SR-16 |
| *Department Head* | **Not in the diagram:** does not use the system (stakeholder table) | Stakeholders |

## Use cases and requirement coverage

| UC | Use case | Actor | Requirements | MVP capability | Story |
|---|---|---|---|---|---|
| UC01 | Submit service request | Requester (every user, for themselves) | UR-01, SR-01, SR-02, SR-17 | 1 Create | HD-5, HD-73 |
| UC02 | Derive priority (include) | — | SR-03 | 2 Classification/priority | HD-5 |
| UC03 | Override priority with reason | IT Manager | SR-04 | 2 | HD-50, not in v1.0 |
| UC04 | Assign ticket | IT Manager | UR-03, SR-10 | 3 Assignment | HD-6, HD-46, HD-62 |
| UC05 | Reassign ticket | IT Manager | SR-05, SR-10 | 3 | HD-6, HD-7, HD-46, HD-62 |
| UC06 | Check technician eligibility: category, capacity, not the requester of the ticket (include) | — | SR-10 | 3 | HD-6, HD-74 |
| UC07 | Start work on ticket | Technician | SR-05, SR-06 | 4 Status | HD-7, HD-8 |
| UC08 | Resolve ticket | Technician | UR-04, SR-06 | 4 | HD-7, HD-8 |
| UC09 | Close resolved ticket | Requester | UR-05, SR-06 | 4 | HD-8, HD-57, HD-74 |
| UC10 | Reopen ticket | Requester | UR-05, SR-13 | 4 | HD-10, HD-64, HD-74 |
| UC11 | Auto-close after 120 h | SYSTEM | SR-08 | 4 | HD-51, not in v1.0 |
| UC12 | Change status: validate transition + record history (include) | — | SR-05, SR-09 | 4 | HD-7, HD-45 |
| UC13 | View tickets and history | all three | UR-02, SR-11 | 5 Dashboard/visibility | HD-49, HD-74 |
| UC14 | View service dashboard | IT Manager | UR-06, SR-12 | 5 | HD-36, HD-37 |
| UC15 | Mark overdue tickets | SYSTEM | SR-07 | 5 | HD-9 |
| UC16 | Add comment (add and view) | Requester, Technician (currently assigned only), IT Manager | SR-14 | (MVP, follow-up 3) | HD-20, HD-33 |
| UC17 | Change ticket category with reason (includes UC18; extended by UC12) | IT Manager | SR-15, SR-09, SR-05 | 2 Classification/priority | HD-34, not in v1.0 |
| UC18 | Check assignee is qualified for the new category (include) | — | SR-15, SR-10 (category part only) | 2 | HD-34, not in v1.0 |
| UC19 | Escalate overdue P1 or P2 ticket (extends UC15) | SYSTEM | SR-16 (list on the dashboard of SR-12) | 5 | HD-67, HD-36 (dashboard list) |
| UC20 | Create ticket for another user (extends UC01) | IT Manager | SR-17, SR-02 | 1 Create | HD-73 |

Every UR (01–06) and every functional SR (01–17) appears at least once (SR-15 since HD-47, SR-16 since HD-68, SR-17 since HD-76). SR-14 enters the register via HD-20 (PR #11), which is merged before this diagram.

**Not in v1.0:** the diagram shows the full model. UC03 (HD-50), UC11 (HD-51), and UC17 with UC18 (HD-34) cannot be used in v1.0.

## Design choices
1. **Role checks are not separate use cases.** "Who may do it" (SR-06, HD-8, NFR-03) is shown by which actor is connected; rejected attempts belong in sequence diagram 2 (week 2).
2. **UC12 as a shared include** so that transition validation (İsmail, SR-05) and history (SR-09) are visible once instead of on every arrow.
3. **SYSTEM marks overdue (UC15).** SR-07 does not name an actor; we model it as time-based system behaviour. Alternative: no actor, only visible through the dashboard.
4. **One "View tickets and history" use case** for all actors with a visibility note (SR-11) instead of three near-identical use cases.
5. **Escalation (UC19) extends UC15.** Every overdue ticket is marked; only a P1 or P2 ticket is escalated as well, so the priority is the condition of the extension. The dashboard (UC14) only shows the result, so there is no arrow between UC14 and UC19; the note names the connection.
6. **Technician and IT Manager are generalized to Requester** (SR-17). Both can create a ticket for themselves and then follow, comment on, close and reopen it like any requester. The alternative was a separate arrow from both actors to every requester use case. The arrows of both actors to UC13 and UC16 stay, because they stand for the wider access of these roles (assigned tickets, all tickets), not for the own ticket.
7. **"Create ticket for another user" (UC20) extends UC01.** The mandatory fields, the priority and the SLA rules are the same for every ticket; only the named user is added. The condition of the extension is that the IT manager names another user.

## What changed and why (CR-01)

| | Before CR-01 | After CR-01 |
|---|---|---|
| Overdue P1 or P2 ticket | Only marked as overdue (UC15), like every other ticket | Also escalated by SYSTEM (UC19) |
| IT Manager | Sees overdue tickets on the dashboard (UC14) | Also sees a separate list of escalated tickets there |
| Technician | No special mark | Sees the mark on the assigned ticket (UC13) |

- **Reason:** critical tickets that miss the response deadline must not go unnoticed (CR-01 in `docs/requirements/change-log.md`, SR-16).
- **What stays the same:** the actors and all earlier use cases. Escalation does not change the priority, status, assignee or response deadline of a ticket, so the state diagram is unchanged.

## What changed and why (CR-02)

| | Before CR-02 | After CR-02 |
|---|---|---|
| Creating a ticket | Only the requester, for themselves (UC01) | Every user for themselves (UC01); the IT manager also for another user (UC20) |
| Requester and creator | The same person, only the requester stored | Stored separately: the named user is the requester, the IT manager is the creator |
| Technician and IT manager with an own problem | Not in the diagram | Requesters of their own tickets, with the same rights (UC09, UC10, UC13, UC16) |
| Assigning a ticket (UC06) | Checks the category and the number of active tickets | Also checks that the technician is not the requester of the ticket (SR-10) |
| Technician in UC13 | Sees only currently assigned tickets | Also sees the tickets of which they are the requester (SR-11) |

- **Reason:** requests by phone or in person must not get lost, and it must stay visible who created a ticket (CR-02 in `docs/requirements/change-log.md`, SR-17).
- **Requester rights:** closing and reopening belong to the stored requester, not to the creator. The requester is recognised by the user ID, not by the role.
- **State of the code:** everything in this section is on `main` @ `129a3b0`: creating for another user (HD-73); closing and reopening by user ID, the view of a technician on the own tickets and the check in UC06 (HD-74).
- **What stays the same:** the ticket lifecycle; there is no new status and no new transition. The state diagram only names who can create a ticket.

## Change log
- 2026-12-26 (HD-76): added UC20 "Create ticket for another user" (SR-17, CR-02) for the IT Manager; it extends UC01. Technician and IT Manager are generalized to Requester. The visibility note names the own tickets of a technician (SR-11). UC06 names the rule that a ticket is never assigned to its own requester (SR-10), and the UC19 note says "assigned ticket" instead of "own ticket" (review of PR #69). Source: register v0.4 on `main` @ `129a3b0`.
- 2026-12-23 (HD-68): added UC19 "Escalate overdue P1 or P2 ticket" (SR-16, CR-01) for SYSTEM; it extends UC15. UC16 no longer calls Q12 pending: only the currently assigned technician can add and view comments (customer review 1, answer 21). Source: `main` @ `5bd1b56`.
- 2026-12-16 (HD-47): added UC17 "Change ticket category with reason" (SR-15) for the IT Manager. It includes UC06 (eligibility of the assigned technician for the new category) and UC12 (the ticket returns to OPEN through the SR-05 transitions ASSIGNED→OPEN or IN_PROGRESS→OPEN, and the change is recorded, SR-09). The note lists the limits of SR-15: only OPEN, ASSIGNED, IN_PROGRESS or REOPENED tickets; reason required; Hardware and Printer need a location; the response deadline is not restarted. Source: `docs/requirements/requirements-register.md` on `main` @ `76079b2`.
- 2026-12-16 (HD-47, review of PR #34): UC17 no longer includes UC06, because UC06 also checks capacity and SR-15 checks only whether the current assignee is qualified for the new category. The new include UC18 "Check assignee is qualified for the new category" does only that check. This replaces "includes UC06" in the HD-47 acceptance criteria. UC12 now **extends** UC17 with the condition "assignee not qualified": the status change to OPEN happens only then. The note says that every successful category change is stored in the history with its reason (SR-09), also when the status does not change.

## Not in the diagram (on purpose)
- E-mail, LDAP/SSO, asset inventory: deferred / out of scope.

## How to re-render

```
java -jar plantuml.jar -tsvg docs/uml/use-case-diagram.puml
java -jar plantuml.jar -tpng docs/uml/use-case-diagram.puml
```

Use two commands: with both options in one command, PlantUML 1.2026.10 writes only the PNG. Re-render both files after every change of the `.puml`; the source and the images stay side by side.
