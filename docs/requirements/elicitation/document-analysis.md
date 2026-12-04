# Document Analysis

Technique 2 of 2 (technique 1 is Interview 01). We read three published university IT service documents to see which fields and rules are common practice before talking to the client.

| Source | What it says | Candidates derived |
| --- | --- | --- |
| [UIUC Service Request Management Standards](https://answers.uillinois.edu/116322) | Every request is logged whatever the channel. Required fields include request ID, submitted and closed time, initial response time, status, requester, responsible group and title. Status is updated as work progresses, duplicates are linked, reports track time to assignment, time to closure and SLA compliance. No numeric targets, no reopening rules. | UR-01, UR-02, UR-06, SR-01, SR-02, SR-09, SR-12 |
| [Duke OIT Incident Management Guide](https://oit.duke.edu/help/articles/kb0014613) | New incidents start in "New". Priority comes from impact and urgency (levels 1–4); a priority change needs an explanatory note. Assignment goes to a group, optionally a person. Resolved incidents close automatically after 10 days without activity. Requester-visible messages are kept apart from internal work notes. | UR-03, UR-04, SR-03, SR-04, SR-08, SR-10, SR-11 |
| [University of Alaska Priority Matrix](https://service.alaska.edu/TDClient/36/Portal/KB/Article/564/Enterprise-Service-Management-Priority-Matrix) | Priority = impact × urgency. Each organization defines its own response and resolution times per priority. | SR-03, SR-07 |

## Findings

1. Priority is derived from impact and urgency rather than chosen freely. This gives us the decision table in SR-03.
2. Resolved and Closed are separate states, and closing after a period of inactivity is common (Duke uses 10 days).
3. None of the sources gives response times we can copy; they are organization-specific. Our values in SR-07 are assumptions until the client gives his own.
4. None of the sources limits reopening. SR-13 is a domain rule from our team and needs the client's agreement.
5. Separating public comments from internal notes is useful but not needed for the MVP; we keep it as a deferred idea.

## What the documents could not answer

Response times, reopen limit and window, maximum workload per technician, and whether department requests get special treatment. These are the open questions Q1–Q10 in `requirements-register.md`, and they are the focus of Interview 01.
