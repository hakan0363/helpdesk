# Client, Scope and Stakeholders

Owner: Mehmet Balcı (Service Request Manager) · Version 0.3 · Status: checked in Interview 01 and customer review 1, validated by the team in HD-32 (baseline v0.2); updated for baseline v0.4 (CR-01, CR-02) in HD-81

## Client (simulated)

The client is the IT Support Unit of a university engineering faculty. It is a simulated client; no statement in our documents comes from a real organization. The role of the IT Manager is played by a role-player (student from another project team).

- **Operating context:** 3 technicians and 1 IT manager support students, academic staff and administrative staff: lab computers, network access, user accounts, printers and software installation.
- **Current practice (Interview 01, answer 1):** requests arrive mostly by e-mail, by phone for urgent cases, and as walk-ins. The client wants requests from all channels recorded in one system.
- **Problem:** requests get lost, two technicians sometimes work on the same issue, nobody owns a request clearly, and nobody can say how long a request has been waiting.
- **Intended outcome:** every request is recorded, classified, assigned to one technician and moved through a controlled lifecycle; the IT manager sees overdue requests.

## Scope

| | |
| --- | --- |
| **MVP capabilities** | 1. Create a ticket · 2. Classification and priority · 3. Assignment · 4. Status changes with history · 5. Basic service dashboard · 6. Comments on a ticket (SR-14, added in follow-up 3, D-21). Category change (SR-15) is a Should requirement from customer review 1 (D-22). Escalation of overdue P1 and P2 tickets (SR-16, CR-01) and tickets created for another user (SR-17, CR-02) are Should requirements added later. |
| **Deferred** | E-mail notifications, automatic diagnosis, integration with external systems (LDAP/SSO, asset inventory) |
| **Out of scope** | Mobile app, real university accounts or data |
| **Interfaces** | Web UI and REST API; PostgreSQL for persistence; e-mail and identity are simulated |
| **Data** | Synthetic seed data only |

## Stakeholders

| Role | Uses the system? | Goals | Conflicts | Decision authority | Contact |
| --- | --- | --- | --- | --- | --- |
| Requester (student, academic or administrative staff) | Yes: creates and follows tickets, confirms the fix | Quick fix; knows the status at any time | Sees every request as urgent; may reopen tickets the technician considers done | Confirms or rejects a resolution | A team member acts as requester in usability checks |
| Technician | Yes: works on tickets daily | A clear queue with tickets they can solve; manageable workload | Own workload vs. requesters' urgency; prefers less data entry and soft deadlines | Moves own tickets to In Progress and Resolved | Questions included in Interview 01 |
| IT Manager | Yes: assigns, prioritizes, monitors | No lost requests; deadlines met; fair workload | Wants detailed records, technicians want less typing | Sets priority, assigns and reassigns, changes the category (SR-15), resolves disputes. Creates a ticket for a user who calls or comes in person (SR-17, CR-02). Overdue P1 and P2 tickets are escalated by the system and shown in a separate list (SR-16, CR-01) | Role-player (primary client contact), weekly feedback |
| Department Head | No, but affected by outages in labs and offices | Teaching and lab work not interrupted | Wants department requests to jump the queue; IT Manager wants one fair rule | None in the system; can influence the priority policy | Represented through question 18 of Interview 01: no special queue; impact and urgency decide (Q8) |

The IT Manager role is the decision point for requirement questions. When the role-player cannot answer, we log the question and the assumption we use in `requirements-register.md` instead of inventing an answer.
