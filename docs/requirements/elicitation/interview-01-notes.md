# Interview 01 – IT Manager (role-player)

| Field | Value |
| --- | --- |
| Date | 2026-12-03 |
| Medium | Written answers to the interview questions (text file sent by the role-player) |
| Participants | Mehmet Balcı (interviewer), İbrahim As (note-taker), role-player (IT Manager; student from another project team) |
| Technique | Interview questions answered in writing, followed by one round of written follow-up questions |
| Original answers | `interview-01-answers-tr.txt` and `interview-01-followup-tr.txt` (Turkish, as received); summarized in English below |
| Read-back | Done in writing on 2026-12-03: the role-player confirmed the English summary and the 9-cell priority table, and changed none of the earlier answers |

The role-player noted that the answers are given within the simulated client role and do not describe a real organization.

## Questions and answers

Each question lists the requirements and open questions it affects (see `requirements-register.md`).

### Current process

**1. How do requests reach you today, and which channel is the most common?** (context)
> Mostly e-mail. Phone for urgent cases, and some people walk into the office. Requests from all channels should be recorded in one system.

**2. What goes wrong most often with the current way of handling requests?** (problem statement, UR-06)
> Requests are forgotten, two technicians sometimes work on the same issue and it is unclear who is responsible. Waiting times cannot be tracked.

**3. What information do you need from the requester before a technician can start?** (SR-01)
> Title, description, category, number of people affected and urgency. Location should also be mandatory for physical device or lab failures. Phone should not be mandatory.

### Classification and priority

**4. Which request categories do you use?** (SR-01, SR-10)
> Network, account, hardware, software, printer and other.

**5. Who decides the priority and based on what?** (SR-03, Q6)
> Priority should be set automatically from impact and urgency; the manager has the final say. If a lab is completely down it is P1; if one person's work is blocked it is usually P3.

**6. Should the requester choose the priority or only describe the problem?** (Q6)
> The requester should not choose priority directly; they report impact and urgency.

**7. Are there cases where you change the priority later? Why?** (SR-04)
> Yes. If the number of affected people grows, or a time-critical activity such as a lecture is blocked, the manager must be able to change the priority. The reason must be recorded.

### Assignment

**8. Who assigns a request to a technician? Can technicians take requests themselves?** (SR-10)
> The manager assigns. Technicians should not take work themselves; the manager can reassign if needed.

**9. How many open requests can one technician handle at the same time?** (Q3, Q9)
> At most 4 active tickets per technician. ASSIGNED and IN_PROGRESS count; reopened tickets that are not yet assigned do not count.

**10. Can every technician handle every category?** (SR-10)
> No. Each technician is assigned only to categories in their area of expertise. A technician can have more than one area.

### Lifecycle and closure

**11. When is a request "solved" and when is it "finished"? Who decides each?** (SR-05, SR-06, Q7)
> The assigned technician sets RESOLVED when the fix is done. It becomes CLOSED when the requester confirms. The manager should not close tickets through the normal path.

**12. If the requester says the problem is still there, what happens? Any limit?** (SR-13, Q4)
> The requester can reopen if the same problem continues. At most twice, within 10 calendar days after closing. After that a new request must be opened.

**13. If the requester never answers after a fix, what should happen? After how long?** (SR-08, Q5)
> Close automatically if there is no response 5 calendar days after resolution. The history should show this as a system action.

### Response time

**14. How fast should each type of request get a response? What counts as a "response"?** (SR-07, Q1, Q2, Q10)
> P1 1 hour, P2 6 hours, P3 24 hours, P4 72 hours, in calendar hours. These are simulation targets, not a 24/7 staffing guarantee. Response means the technician moves the ticket to IN_PROGRESS. The clock restarts when a ticket is reopened.

**15. What should happen when a request waits longer than that?** (SR-07, later CR-01 escalation)
> Mark it as overdue on the dashboard. The manager reviews it and, if needed, manually reassigns or changes the priority. Automatic escalation is not required for now.

### Reporting and access

**16. What do you want to see every morning when you open the system?** (UR-06, SR-12)
> Ticket counts by status, overdue tickets, active tickets per technician and the tickets that have waited longest.

**17. Who may see which requests? Should a student see other people's requests?** (SR-11)
> Requesters see only their own tickets. Technicians see only tickets assigned to them. The manager sees all tickets.

### Affected stakeholders

**18. Do department heads or labs ask for faster handling? How do you deal with that?** (Q8, Department Head conflict)
> Labs and department heads sometimes ask for priority. Decisions should be based on the number of affected people and urgency, not on title.

## Summary

**Key findings**

- One central register for all channels; clear ownership; visible waiting times.
- Priority is derived from impact and urgency; the manager can override with a recorded reason.
- Only the manager assigns; assignment is limited by category expertise and a workload limit of 4.
- Only the requester confirms closure; auto-close after 5 days is the only other way to close.

**Requirement candidates changed (IDs)**

- UR-06, SR-01, SR-06, SR-07, SR-08, SR-10, SR-11, SR-12, SR-13 (see `../requirements-register.md`, baseline v0.2, and CR-00 in `../change-log.md`).

**Conflicts or ambiguities found**

- Requester urgency vs. derived priority (answer 5, 6, 18): resolved by deriving priority; manager override with reason.
- Privacy vs. technician visibility (answer 17): technicians see only their own assigned tickets; confirmed by F5.
- Manager reassignment (answers 8, 15) is not covered by the transitions in SR-05. → resolved by F1
- "Physical device or lab failure" (answer 3) is not yet mapped to a rule the system can check. → resolved by F2
- "10 calendar days" and "5 calendar days" (answers 12, 13): date-based or exact hours is not defined. → resolved by F3

**Decisions made**

- Workload limit 4 (ASSIGNED + IN_PROGRESS); P2 response time 6 h; response clock restarts on reopen; auto-close after 120 h with SYSTEM as actor; reopen at most twice within 240 h; no special queue for departments; priority table confirmed (F6).

**Follow-up questions and answers (written, 2026-12-03)**

| # | Question | Answer | Affects |
| --- | --- | --- | --- |
| F1 | Can an ASSIGNED or IN_PROGRESS ticket be moved to another technician? What status does it get? | Yes, from both statuses. The ticket returns to ASSIGNED. The new technician must meet the category and 4-active-ticket rules. The change is stored in the history. | SR-05, SR-06, SR-09, SR-10 |
| F2 | Is location required exactly when the category is hardware or printer? | Yes. For the MVP, location is mandatory for Hardware and Printer and optional for other categories. | SR-01 |
| F3 | Are the 10-day and 5-day limits counted in calendar dates or exact hours? | Exact hours: reopen window 240 h, auto-close 120 h. Reopening exactly at 240 h is allowed; auto-close may happen at 120 h. | SR-08, SR-13 |
| F4 | When the manager changes the priority, is the response deadline recalculated? | Yes, with the new priority's target, but counted from creation or the latest reopen, not from the moment of the change. If the ticket has already been responded to, the SLA does not restart. | SR-04, SR-07 |
| F5 | Should a technician still see a ticket they worked on after it is reopened and unassigned? | No. Technicians see only tickets currently assigned to them. A reopened, unassigned ticket is visible only to the requester and the IT manager; access returns if the technician is assigned again. | SR-11 |
| F6 | Is every cell of the 9-cell priority table correct? | Yes, all 9 cells confirmed. | SR-03 |

**Follow-up 2 (written, 2026-12-04)** – original answer in `followup-02-tr.txt`

| # | Question | Answer | Affects |
| --- | --- | --- | --- |
| F7 | The IT manager tries to reassign a ticket to the technician who already holds it. Is it rejected, or accepted and stored in the history? Does it count against the 4-ticket limit? | Rejected. Status, assignee and assignment history stay unchanged. It is not a capacity breach, because no new ticket is added; the reason for rejection is the same-technician reassignment, not the limit. | SR-10, HD-6 |

**Follow-up 3 (written, 2026-12-04)** – original answer in `followup-03-tr.txt`

| # | Question | Answer | Affects |
| --- | --- | --- | --- |
| F8 | Should users be able to add comments or notes to a ticket (for example, the technician notes the work done, the requester adds information)? If yes, who may write and who may read them? If not, comments stay out of the MVP. | Yes, comments are in the MVP. The requester, the assigned technician and the IT manager may write comments, and only these three may see them. Each comment stores its author and time. No new comments on CLOSED tickets; comments are allowed again after a reopen. Adding a comment does not change the ticket status or the SLA time. Private notes, editing, deleting and attachments are not needed in the MVP. | SR-14, NFR-03, HD-20 |

**Open questions**

- None from the role-player. The NFR-01 data size is an internal question for the team (agree with İbrahim).
- F8 says "atanmış teknisyen" (assigned technician). SR-14 reads this as the technician currently assigned, in line with SR-11 and F5. To be confirmed at customer review 1 (Q12, HD-25).

**Read-back done and confirmed by role-player:** yes, in writing, 2026-12-03
