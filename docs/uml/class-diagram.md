# Domain Class Diagram (HD-19)

Source: `docs/requirements/requirements-register-v0.2-proposed.md` (including SR-14 and Q12 from HD-20) and `ready-stories-v0.2-proposed.md` on `main` @ `35d6e58` (since HD-32 these are `requirements-register.md` and `ready-stories.md`); use case diagram `use-case-diagram.puml` (HD-18).
Files: `class-diagram.puml` (source), `class-diagram.svg` and `class-diagram.png` (rendered with PlantUML 1.2026.10, `smetana` layout, so no Graphviz is needed).

Names follow the code on `main` (HD-5): "Priority" is `TicketPriority` and "Category" is `TicketCategory`.

## Classes and where they come from

| Class | Kind | Requirements |
|---|---|---|
| Ticket | entity | SR-01, SR-02, SR-13 |
| ResponseDeadline | value: the response deadline of the current cycle, with the overdue and the escalation rule | SR-07, SR-16 |
| SlaTracker.Breach | value: a missed deadline of one response cycle | SR-07 |
| ticket_escalations | database table, not a domain class: the escalation record of one response cycle | SR-16 |
| User | entity: the person who acts, with a role; requester and creator of a ticket | SR-06, SR-11, SR-17 |
| Technician | entity: a technician id with the categories they are qualified for | SR-10, SR-15 |
| Role | enum: REQUESTER, TECHNICIAN, IT_MANAGER | stakeholders, SR-06 |
| TicketCategory | enum: NETWORK, ACCOUNT, HARDWARE, SOFTWARE, PRINTER, OTHER | Interview 01 answer 4, SR-01 |
| TicketStatus | enum: 6 statuses | SR-05 |
| TicketPriority | enum: P1–P4, static `from(impact, urgency)` = SR-03 matrix (in code since HD-5) | SR-03, SR-07 |
| TicketImpact / TicketUrgency | enums (3 values each) | SR-03 decision table |
| StatusHistory | entity (part of Ticket) | SR-09, SR-04 and SR-15 (reason) |
| ChangeType | enum: STATUS, PRIORITY, CATEGORY, ASSIGNMENT, CREATION | SR-09, SR-15, SR-17 |
| Comment | entity (part of Ticket) | **SR-14** (role-player follow-up 3, HD-20) |
| StatusTransitionRule | rule: `allows(from, to, reason)` | SR-05 (İsmail, HD-7) |
| TransitionReason | enum: STANDARD, CATEGORY_CHANGE | SR-05, SR-15 |
| AssignmentPolicy | rule: `decide(ticket, candidate, candidateActiveTickets)` | SR-10 (Tufan, HD-6, HD-46) |
| AssignmentDecision / AssignmentRejection | result of the assignment rule: accepted, or rejected with a reason (NOT_QUALIFIED, CAPACITY_REACHED, SAME_TECHNICIAN, OWN_TICKET) | SR-10 |

## Multiplicities
- Ticket `0..*` → `1` User (requester); Ticket `0..*` → `1` User (creator); Ticket `0..*` → `0..1` Technician (assignee).
- Requester and creator are the same user, unless the IT manager creates the ticket for another user (SR-17).
- Ticket `0..*` → `1` TicketCategory.
- Ticket `1` ◆ `1` ResponseDeadline: only the current cycle; a reopen replaces it.
- Ticket `1` ◆ `0..*` SlaTracker.Breach and Ticket `1` ◆ `0..*` escalation record: at most one of each for a response cycle. The primary key (`ticket_id`, `cycle_started_at`) of both tables enforces this.
- User `0..*` → `1` Role.
- **Technician `0..*` → `0..*` TicketCategory (`categories`)** (SR-10, answer 10).
- Technician and User are not linked by an association: the same person has the same id in both, and the role of the User is TECHNICIAN (note in the diagram).
- Ticket `1` ◆ `0..*` StatusHistory; Ticket `1` ◆ `0..*` Comment (composition: neither exists without the ticket).
- Comment `0..*` → `1` User (author).
- StatusHistory `0..*` → `0..1` User (`changedBy`; empty = SYSTEM).
- `oldValue` and `newValue` are optional: a first assignment has no old value, and a reopen that clears the assignee has no new value.

## Design choices
1. **Technician is a separate class, not a subclass of User** (changed in HD-63, as in the code since HD-6). `User` answers who acts and with which role (permission rule, HD-8); `Technician` answers which categories a person is qualified for (assignment rule). The shared id connects them. The draft of HD-19 had one `User` class for both; then every actor would carry categories that only the assignment rule needs.
2. **"StatusHistory" also stores priority and assignment changes** (SR-09) via `ChangeType`. Name kept from the team plan; alternative name `TicketHistory`.
3. **TicketCategory as an enum.** Values are fixed in v0.2. Alternative: entity table if the manager must add categories later (no requirement).
4. **Rules as small classes** (`StatusTransitionRule`, `AssignmentPolicy`; the priority matrix already lives in `TicketPriority.from`, HD-5) so each TDD card has its own unit; `AssignmentPolicy` gets the limit from configuration, not hard-coded. The caller counts the active tickets, so the set of active statuses is not part of the policy. `AssignmentDecision` holds the result: accepted, or rejected with an `AssignmentRejection`.

## Comment (SR-14)
- Comment entered the MVP after role-player follow-up 3 (F8) and is in the register as SR-14 (HD-20, PR #11).
- The requester, the currently assigned technician and the IT manager can add and view comments; nobody else sees them. Author and time are stored. On a CLOSED ticket adding a comment is rejected, but these users can still view existing comments; adding is allowed again after a reopen. No effect on status or the SLA deadline. No edit, delete or attachments.
- Only the currently assigned technician has access; technicians who were assigned earlier cannot view or add comments (Q12, confirmed in customer review 1, answer 21).

## Not in the diagram
- Comment edit/delete/attachments (excluded by SR-14).
- JPA entities and mappers (repository layer, plain hand-written mappers). Dashboard read models (service layer).

## What changed and why (CR-01)

| | Before CR-01 | After CR-01 |
|---|---|---|
| Rule | The diagram had only the start of the response cycle, in `Ticket` | `ResponseDeadline` has the overdue rule (`isOverdue`) and the escalation rule (`isEscalated`: overdue and P1 or P2) |
| Record | None | One row in `ticket_escalations` for each response cycle in which the ticket was escalated |

- **Reason:** critical tickets that miss the response deadline must not go unnoticed (CR-01 in `docs/requirements/change-log.md`, SR-16).
- **What stays the same:** escalation does not change the priority, status, assignee or response deadline. The mark is calculated and not stored in `Ticket`, and there is no new `TicketStatus`, so the state diagram is unchanged.
- `ResponseDeadline` and `SlaTracker.Breach` are older than CR-01 (HD-9, HD-35). They are drawn now because the escalation rule builds on them.

## What changed and why (CR-02)

| | Before CR-02 | After CR-02 |
|---|---|---|
| Creator | Not stored; the requester was always the creator | Own association `creator` from `Ticket` to `User` (ID and role), next to `requester` |
| History | Started with the first change | Starts with a `CREATION` entry: who created the ticket and when |
| Assignment rule | A technician could get a ticket of which they are the requester | Rejected with `OWN_TICKET`, which is checked before the other reasons |

- **Reason:** requests by phone or in person must not get lost, and it must stay visible who created a ticket (CR-02 in `docs/requirements/change-log.md`, SR-17). A technician does not work on a ticket of their own (SR-10).
- **The requester is recognised by the user ID, not by the role.** A technician or the IT manager can be the requester of a ticket and then has the rights of a requester. Creating a ticket for another user gives no requester rights.
- **The `CREATION` entry is built when the history is read** (`TicketReadService.get`), from the stored creator and the creation time. It is not stored in `ticket_history`, so there is no second copy that could differ.
- **What stays the same:** there is no new `TicketStatus` and no new transition. The state diagram only names who can create a ticket.

## Alignment with code (2026-12-28, `main` @ `70ae3ec`)
- HD-5 (PR #9) introduced `Ticket` (record), `TicketCategory`, `TicketImpact`, `TicketUrgency`, `TicketPriority` (with `from`), `TicketStatus`, `TicketValidationException`. The diagram uses these names.
- The code stores references as ids: `requesterId` and `assigneeId` in `Ticket`. The diagram shows them as associations.
- The diagram uses the id types `TicketId` and `UserId`; the code uses `UUID` for a ticket and `String` for a user.
- In code, but in another class than in the diagram: `reopenCount` and `closedAt` are in `ReopenHistory` (HD-10). The closing time is stored in `tickets.closed_at` since HD-57.
- The escalation record has no domain class: `EscalationRepository` writes it to the table `ticket_escalations` (HD-67). The diagram shows the table outside the domain package.
- In code, but not in the diagram: `StatusChangePermission` (HD-8), `ReopenPolicy` with `ReopenResult` and `ReopenRejection` (HD-10), `SlaTracker` (HD-35) and the exception classes.
- `Comment` is in the code since HD-33 (`text`, `author`, `createdAt`). `CommentRepository` stores it in the table `ticket_comments` with the ticket id; `Ticket` holds no list of comments. The composition in the diagram is the foreign key of that table.
- `CommentPermission` (HD-33) is in the code, but not in the diagram, like the other permission rule.
- The creator is not a field of the `Ticket` record. HD-73 stores it in `tickets.creator_id` and `tickets.creator_role` (V9); `TicketRepository.creatorOf` reads it. For tickets from before V9 the creator is the requester.
- `OWN_TICKET` and closing or reopening by user ID without the role are in the code since HD-74. `TicketAssignmentService` checks the status of the ticket before it asks `AssignmentPolicy`, so a finished ticket is rejected for its status and not with `OWN_TICKET`.
- Not in code yet (target model): `resolvedAt` (HD-51), the `name` of a User.
- The limit of 4 active tickets and the active statuses are in `application.properties` (HD-62, HD-61). `AssignmentPolicy` takes the limit as a constructor argument.

## Change log
- 2026-12-28 (HD-88): the title has no draft label any more; multiplicities and labels moved away from the lines and arrow heads. The classes and associations did not change.
- 2026-12-26 (HD-76): added the association `creator`, `ChangeType.CREATION` and `AssignmentRejection.OWN_TICKET` with notes (SR-17, SR-10, CR-02). The associations are in another order and some labels have extra spaces, only to keep the multiplicities readable. Source: `main` @ `129a3b0`.
- 2026-12-25 (HD-33): the alignment section names `Comment` and `CommentPermission`, which are in the code now. The diagram itself did not change.
- 2026-12-23 (HD-68): added `ResponseDeadline` with `isEscalated`, the SLA breach record and the escalation record (SR-16, CR-01; SR-07). `responseCycleStart` moved from `Ticket` to `ResponseDeadline.cycleStartedAt`, as in the code. The alignment section names the changes of HD-57 and HD-62. Source: `main` @ `5bd1b56`.
- 2026-12-22 (HD-63): names aligned with the code: `StatusTransitionRule.allows` (was `TicketStateMachine.canTransition`), `AssignmentPolicy.decide` with `AssignmentDecision` (was `check` with `AssignmentResult`), without the set of active statuses. `Technician` is a class of its own and holds the assignee and category associations. `oldValue` and `newValue` of `StatusHistory` are optional, as in HD-45. The Comment note no longer calls Q12 pending: customer review 1 answered it. Source: `main` @ `bac442c`.
- 2026-12-16 (HD-47): `ChangeType` has the new value `CATEGORY`; the `StatusHistory` note now says that category changes are stored and that a priority override (SR-04) and a category change (SR-15) store a reason (SR-09). `ChangeType` is not in the code yet: HD-45 (ticket history) adds it, so this diagram is the target for that card. No other changes. Source: `docs/requirements/requirements-register.md` on `main` @ `76079b2`.

## How to re-render

```
java -jar plantuml.jar -tsvg docs/uml/class-diagram.puml
java -jar plantuml.jar -tpng docs/uml/class-diagram.puml
```

Use two commands: with both options in one command, PlantUML 1.2026.10 writes only the PNG. Re-render both files after every change of the `.puml`; the source and the images stay side by side.
