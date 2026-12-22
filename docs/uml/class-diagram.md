# Domain Class Diagram (HD-19, draft v0.1)

Source: `docs/requirements/requirements-register-v0.2-proposed.md` (including SR-14 and Q12 from HD-20) and `ready-stories-v0.2-proposed.md` on `main` @ `35d6e58` (since HD-32 these are `requirements-register.md` and `ready-stories.md`); use case diagram `use-case-diagram.puml` (HD-18).
Files: `class-diagram.puml` (source), `class-diagram.svg` and `class-diagram.png` (rendered with PlantUML 1.2026.10, `smetana` layout, so no Graphviz is needed).

Names follow the code on `main` (HD-5): "Priority" is `TicketPriority` and "Category" is `TicketCategory`.

## Classes and where they come from

| Class | Kind | Requirements |
|---|---|---|
| Ticket | entity | SR-01, SR-02, SR-07, SR-13 |
| User | entity: the person who acts, with a role | SR-06, SR-11 |
| Technician | entity: a technician id with the categories they are qualified for | SR-10, SR-15 |
| Role | enum: REQUESTER, TECHNICIAN, IT_MANAGER | stakeholders, SR-06 |
| TicketCategory | enum: NETWORK, ACCOUNT, HARDWARE, SOFTWARE, PRINTER, OTHER | Interview 01 answer 4, SR-01 |
| TicketStatus | enum: 6 statuses | SR-05 |
| TicketPriority | enum: P1–P4, static `from(impact, urgency)` = SR-03 matrix (in code since HD-5) | SR-03, SR-07 |
| TicketImpact / TicketUrgency | enums (3 values each) | SR-03 decision table |
| StatusHistory | entity (part of Ticket) | SR-09, SR-04 and SR-15 (reason) |
| ChangeType | enum: STATUS, PRIORITY, CATEGORY, ASSIGNMENT | SR-09, SR-15 |
| Comment | entity (part of Ticket) | **SR-14** (role-player follow-up 3, HD-20) |
| StatusTransitionRule | rule: `allows(from, to, reason)` | SR-05 (İsmail, HD-7) |
| TransitionReason | enum: STANDARD, CATEGORY_CHANGE | SR-05, SR-15 |
| AssignmentPolicy | rule: `decide(ticket, candidate, candidateActiveTickets)` | SR-10 (Tufan, HD-6, HD-46) |
| AssignmentDecision / AssignmentRejection | result of the assignment rule: accepted, or rejected with a reason | SR-10 |

## Multiplicities
- Ticket `0..*` → `1` User (requester); Ticket `0..*` → `0..1` Technician (assignee).
- Ticket `0..*` → `1` TicketCategory.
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
- Escalation fields (CR-01, week 3). JPA entities and mappers (repository layer, plain hand-written mappers). Dashboard read models (service layer).

## Alignment with code (2026-12-22, `main` @ `bac442c`)
- HD-5 (PR #9) introduced `Ticket` (record), `TicketCategory`, `TicketImpact`, `TicketUrgency`, `TicketPriority` (with `from`), `TicketStatus`, `TicketValidationException`. The diagram uses these names.
- The code stores references as ids: `requesterId` and `assigneeId` in `Ticket`. The diagram shows them as associations.
- The diagram uses the id types `TicketId` and `UserId`; the code uses `UUID` for a ticket and `String` for a user.
- In code, but in another class than in the diagram: `reopenCount` and `closedAt` are in `ReopenHistory` (HD-10), and the start of the response cycle is in `ResponseDeadline` (HD-9).
- In code, but not in the diagram: `StatusChangePermission` (HD-8), `ReopenPolicy` (HD-10) and `SlaTracker` (HD-35).
- Not in code yet (target model): Comment (HD-33), `resolvedAt` (HD-51), the `name` of a User.
- Not in configuration yet: the limit of 4 active tickets. `AssignmentPolicy` takes it as a constructor argument; the property comes with the assignment endpoint (HD-62). The active statuses are already in `application.properties`.

## Change log
- 2026-12-22 (HD-63): names aligned with the code: `StatusTransitionRule.allows` (was `TicketStateMachine.canTransition`), `AssignmentPolicy.decide` with `AssignmentDecision` (was `check` with `AssignmentResult`), without the set of active statuses. `Technician` is a class of its own and holds the assignee and category associations. `oldValue` and `newValue` of `StatusHistory` are optional, as in HD-45. The Comment note no longer calls Q12 pending: customer review 1 answered it. Source: `main` @ `bac442c`.
- 2026-12-16 (HD-47): `ChangeType` has the new value `CATEGORY`; the `StatusHistory` note now says that category changes are stored and that a priority override (SR-04) and a category change (SR-15) store a reason (SR-09). `ChangeType` is not in the code yet: HD-45 (ticket history) adds it, so this diagram is the target for that card. No other changes. Source: `docs/requirements/requirements-register.md` on `main` @ `76079b2`.

## How to re-render

```
java -jar plantuml.jar -tsvg -tpng docs/uml/class-diagram.puml
```

Re-render both files after every change of the `.puml`; the source and the images stay side by side.
