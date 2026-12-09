# Status transition decision table (HD-7)

Source: SR-05, SR-06 and SR-15 in requirements register v0.2 (baseline after CR-00, HD-32).
The state diagram (HD-38, Tufan Sengel) must show the same transitions.

## Matrix

✓ = allowed, ✓* = allowed only as the result of a category change (SR-15), ✗ = rejected, status unchanged.

| From \ To | OPEN | ASSIGNED | IN_PROGRESS | RESOLVED | CLOSED | REOPENED |
|---|---|---|---|---|---|---|
| OPEN | ✗ | ✓ (1) | ✗ | ✗ | ✗ | ✗ |
| ASSIGNED | ✓* (10) | ✓ (2) | ✓ (3) | ✗ | ✗ | ✗ |
| IN_PROGRESS | ✓* (11) | ✓ (4) | ✗ | ✓ (5) | ✗ | ✗ |
| RESOLVED | ✗ | ✗ | ✗ | ✗ | ✓ (6) | ✓ (7) |
| CLOSED | ✗ | ✗ | ✗ | ✗ | ✗ | ✓ (8) |
| REOPENED | ✗ | ✓ (9) | ✗ | ✗ | ✗ | ✗ |

36 combinations: 11 allowed, 25 rejected.

## Allowed transitions

| # | From | To | Condition checked by HD-7 | Who may do it (SR-06, tested in HD-8) | Other rules (other cards) |
|---|---|---|---|---|---|
| 1 | OPEN | ASSIGNED | – | IT manager | Qualification and capacity (SR-10, HD-6) |
| 2 | ASSIGNED | ASSIGNED | Reassignment | IT manager | Same technician is rejected (SR-10, HD-6) |
| 3 | ASSIGNED | IN_PROGRESS | – | Assigned technician | – |
| 4 | IN_PROGRESS | ASSIGNED | Reassignment | IT manager | SR-10, HD-6 |
| 5 | IN_PROGRESS | RESOLVED | – | Assigned technician | – |
| 6 | RESOLVED | CLOSED | – | Original requester; SYSTEM auto-close (SR-08) | – |
| 7 | RESOLVED | REOPENED | – | Original requester | Reopen limit (SR-13, HD-10) |
| 8 | CLOSED | REOPENED | – | Original requester | Reopen limit and 240 h window (SR-13, HD-10) |
| 9 | REOPENED | ASSIGNED | – | IT manager | SR-10, HD-6 |
| 10 | ASSIGNED | OPEN | Only as the result of a category change | IT manager | Assignment removed (SR-15, HD-34) |
| 11 | IN_PROGRESS | OPEN | Only as the result of a category change | IT manager | Assignment removed (SR-15, HD-34) |

## Rules

- Every combination that is not in the table above is rejected and the status stays unchanged (SR-05).
- Every allowed transition is stored in the ticket history (SR-09).
- HD-7 decides only whether a transition from one status to another is allowed. Who may do it is HD-8; limits and times are HD-6 and HD-10; the category change itself is HD-34.
- A category change on an OPEN or REOPENED ticket does not change its status, so it is not a transition and HD-34 must not call this rule for it. Only ASSIGNED→OPEN and IN_PROGRESS→OPEN use `CATEGORY_CHANGE`.