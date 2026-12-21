# Domain Class Diagram (HD-19, draft v0.1)

Source: `docs/requirements/requirements-register-v0.2-proposed.md` (including SR-14 and Q12 from HD-20) and `ready-stories-v0.2-proposed.md` on `main` @ `35d6e58` (since HD-32 these are `requirements-register.md` and `ready-stories.md`); use case diagram `use-case-diagram.puml` (HD-18).
Files: `class-diagram.puml` (source), `class-diagram.svg` and `class-diagram.png` (rendered with PlantUML 1.2026.10, `smetana` layout, so no Graphviz is needed).

Names follow the code on `main` (HD-5): "Priority" is `TicketPriority` and "Category" is `TicketCategory`.

## Classes and where they come from

| Class | Kind | Requirements |
|---|---|---|
| Ticket | entity | SR-01, SR-02, SR-07, SR-13 |
| User | entity | SR-06, SR-10, SR-11 |
| Role | enum: REQUESTER, TECHNICIAN, IT_MANAGER | stakeholders, SR-06 |
| TicketCategory | enum: NETWORK, ACCOUNT, HARDWARE, SOFTWARE, PRINTER, OTHER | Interview 01 answer 4, SR-01 |
| TicketStatus | enum: 6 statuses | SR-05 |
| TicketPriority | enum: P1–P4, static `from(impact, urgency)` = SR-03 matrix (in code since HD-5) | SR-03, SR-07 |
| TicketImpact / TicketUrgency | enums (3 values each) | SR-03 decision table |
| StatusHistory | entity (part of Ticket) | SR-09, SR-04 and SR-15 (reason) |
| ChangeType | enum: STATUS, PRIORITY, CATEGORY, ASSIGNMENT | SR-09, SR-15 |
| Comment | entity (part of Ticket) | **SR-14** (role-player follow-up 3, HD-20) |
| TicketStateMachine | rule | SR-05 (İsmail, HD-7) |
| AssignmentPolicy | rule | SR-10 (Tufan, HD-6) |

## Multiplicities
- Ticket `0..*` → `1` User (requester); Ticket `0..*` → `0..1` User (assignee).
- Ticket `0..*` → `1` TicketCategory.
- User `0..*` → `1` Role.
- **User (technician) `0..*` — `0..*` TicketCategory (`qualifiedFor`)**, constraint: only TECHNICIAN (SR-10, answer 10).
- Ticket `1` ◆ `0..*` StatusHistory; Ticket `1` ◆ `0..*` Comment (composition: neither exists without the ticket).
- Comment `0..*` → `1` User (author).
- StatusHistory `0..*` → `0..1` User (`changedBy`; empty = SYSTEM).

## Design choices
1. **Technician is a User with role TECHNICIAN, not a subclass.** Simpler mapping and role checks (HD-8) work on one type. Alternative: `Technician extends User` with `Set<TicketCategory>` — clearer type, but a user's role could not change.
2. **"StatusHistory" also stores priority and assignment changes** (SR-09) via `ChangeType`. Name kept from the team plan; alternative name `TicketHistory`.
3. **TicketCategory as an enum.** Values are fixed in v0.2. Alternative: entity table if the manager must add categories later (no requirement).
4. **Rules as small classes** (`TicketStateMachine`, `AssignmentPolicy`; the priority matrix already lives in `TicketPriority.from`, HD-5) so each TDD card has its own unit; `AssignmentPolicy` gets N and the active set from configuration, not hard-coded. `AssignmentResult` (accepted / rejected + reason) is still to be designed in HD-6.

## Comment (SR-14)
- Comment entered the MVP after role-player follow-up 3 (F8) and is in the register as SR-14 (HD-20, PR #11).
- The requester, the currently assigned technician and the IT manager can add and view comments; nobody else sees them. Author and time are stored. On a CLOSED ticket adding a comment is rejected, but these users can still view existing comments; adding is allowed again after a reopen. No effect on status or the SLA deadline. No edit, delete or attachments.
- "Currently assigned technician" is pending confirmation (Q12, customer review 1), as in UC16 in `use-case-diagram.puml` (HD-18).

## Not in the diagram
- Comment edit/delete/attachments (excluded by SR-14).
- Escalation fields (CR-01, week 3). JPA entities and mappers (repository layer, plain hand-written mappers). Dashboard read models (service layer).

## Alignment with code (2026-12-05)
- HD-5 (PR #9) introduced `Ticket` (record), `TicketCategory`, `TicketImpact`, `TicketUrgency`, `TicketPriority` (with `from`), `TicketStatus`, `TicketValidationException`. The diagram uses these names.
- Code today stores the requester as `requesterId : String` (no `User` class yet). The diagram keeps the target association Ticket → User (requester); `User` comes with HD-6/HD-8.
- Not in code yet (target model): User, Role, StatusHistory, ChangeType, Comment, assignee, reopenCount, resolvedAt/closedAt, TicketStateMachine, AssignmentPolicy.

## Change log
- 2026-12-16 (HD-47): `ChangeType` has the new value `CATEGORY`; the `StatusHistory` note now says that category changes are stored and that a priority override (SR-04) and a category change (SR-15) store a reason (SR-09). `ChangeType` is not in the code yet: HD-45 (ticket history) adds it, so this diagram is the target for that card. No other changes. Source: `docs/requirements/requirements-register.md` on `main` @ `76079b2`.

## How to re-render

```
java -jar plantuml.jar -tsvg -tpng docs/uml/class-diagram.puml
```

Re-render both files after every change of the `.puml`; the source and the images stay side by side.
