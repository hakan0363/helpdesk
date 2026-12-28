# Ticket State Diagram (HD-38)

Source: `docs/requirements/requirements-register.md` v0.2 (SR-05, SR-06, SR-15) and [`docs/architecture/status-transition-decision-table.md`](../architecture/status-transition-decision-table.md) (HD-7) on `main` @ `192bacc`.
Files: `state-diagram.puml` (source), `state-diagram.svg` and `state-diagram.png` (rendered with PlantUML 1.2026.10, `smetana` layout, so no Graphviz is needed).

![Ticket state diagram](state-diagram.svg)

Status names follow `com.ithelpdesk.domain.TicketStatus`. The rule itself lives in `StatusTransitionRule` (HD-7); `TransitionReason.CATEGORY_CHANGE` marks transitions 10 and 11.

## Transitions

The numbers are the same as in the decision table. The diagram shows exactly these 11 transitions; every other combination is rejected and the status stays unchanged (SR-05).

| # | From | To | Action | Actor (SR-06) | Other rule |
|---|---|---|---|---|---|
| 1 | OPEN | ASSIGNED | assign | IT manager | qualification and capacity (SR-10, HD-6) |
| 2 | ASSIGNED | ASSIGNED | reassign | IT manager | same technician is rejected (SR-10) |
| 3 | ASSIGNED | IN_PROGRESS | start work | assigned technician | – |
| 4 | IN_PROGRESS | ASSIGNED | reassign | IT manager | same technician is rejected (SR-10) |
| 5 | IN_PROGRESS | RESOLVED | resolve | assigned technician | – |
| 6 | RESOLVED | CLOSED | close | original requester; SYSTEM after 120 h | auto-close (SR-08) |
| 7 | RESOLVED | REOPENED | reopen | original requester | at most 2 reopens in total, together with 8 (SR-13, HD-10) |
| 8 | CLOSED | REOPENED | reopen | original requester | within 240 h, at most 2 reopens in total, together with 7 (SR-13, HD-10) |
| 9 | REOPENED | ASSIGNED | assign | IT manager | SR-10 |
| 10 | ASSIGNED | OPEN | category change only (dashed) | IT manager | only if the assigned technician is not qualified for the new category; the assignment is removed (SR-15, HD-34) |
| 11 | IN_PROGRESS | OPEN | category change only (dashed) | IT manager | only if the assigned technician is not qualified for the new category; the assignment is removed (SR-15, HD-34) |

The arrow from the start point to OPEN is ticket creation (SR-02), not a transition. Every user can create a ticket for themselves; only the IT manager can create one for another user (SR-17). CLOSED has no end arrow because a closed ticket can still be reopened (8).

**Not in v1.0:** the automatic close by SYSTEM in transition 6 (HD-51), and transitions 10 and 11, because the category change has no endpoint (HD-34). The transition table in the code already allows all 11.

## What the diagram does not show

- **Who may do it** is checked by the permission rule (SR-06, HD-8); the actor on each arrow is the allowed role, not part of the transition rule.
- **Limits and times** (capacity of 4, same technician, 2 reopens, 240 h, 120 h) belong to HD-6, HD-10 and SR-08; the arrows only name them.
- **History**: every allowed transition is stored in the ticket history (SR-09, HD-45).
- A category change on an OPEN or REOPENED ticket keeps the status, so it is not a transition. The same holds on an ASSIGNED or IN_PROGRESS ticket when the assigned technician is qualified for the new category.

## Design choice

The state machine lives in code as one transition table in the pure `domain` package, not in the database, so it is unit-tested and versioned with the code. This diagram is a picture of that table: if the table changes, the diagram and this file change in the same PR.
