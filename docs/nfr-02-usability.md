# NFR-02 usability check (HD-53)

NFR-02: 3 first-time users from outside the team shall each create a valid ticket in ≤ 120 seconds (inclusive) without help (3/3 success).

On 25 December 2026, three users created a valid ticket in 63, 57 and 48 seconds. The observer reported no help and no hesitation. The limit was met by 3 of 3 users.

| Item | Value |
| --- | --- |
| Observer | Ahmet Hakan Yıldırım |
| Revision | [c27ae16](https://github.com/hakan0363/helpdesk/commit/c27ae16) |
| Environment | Docker Compose on the observer's Windows computer, Chrome, ticket page (HD-71) |
| Task, read aloud in Turkish | "You are in the library and the internet connection of your computer keeps dropping. Create a support ticket for this problem on this page. Do not enter your real name or phone number." |
| Participants | P1, P2 and P3 are three different people from outside the team. None of them had used the page before, and none was present at another participant's session (reported by the observer) |
| Setup | Page open, requester identity already selected by the observer, "New ticket" form closed |
| Start and end | From "start" by the observer until the page shows "Ticket #... created." |
| Measurement | By hand with a stopwatch, whole seconds |

## Results

| User | Time | Ticket | Stored at (UTC+3) | Valid ticket | Help | Hesitation |
| --- | --- | --- | --- | --- | --- | --- |
| P1 | 63 s | `#0181394F` | 22:15:01 | yes | no | none reported |
| P2 | 57 s | `#7291C304` | 22:17:16 | yes | no | none reported |
| P3 | 48 s | `#3960CF9A` | 22:18:47 | yes | no | none reported |

The tickets were looked up in the local database after each session. All three are Network, Single user, Medium, P4, with a location and without a phone number.

## Attempts that are not counted

| Attempt on the same day | Reason |
| --- | --- |
| Seven automated runs of the page | Browser automation by AI tools, no human user. They only showed that the page works. |
| `#19DE3692` (106.25 s), `#D52DB03E` (no time noted), `#3966426E` (about 45 s) | The three tickets have almost the same prepared text, so they do not show that a user can fill in the form without help. |

## Limits

- The times and the conditions (outside the team, first use, separate sessions, own text, no help) are based on the observer's record. The database shows only the content and the time of each ticket, not who typed it. There is no recording.
- Three users and one task. The result says nothing about the other pages or roles.
- The labels of the page are English and the users wrote in Turkish.
- The observer selected the identity, so switching the demo user was not part of the measured task.
