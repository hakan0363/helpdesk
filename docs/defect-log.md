# Defect Log

Use this log to record significant defects and completed controlled diagnostic exercises for the IT Help Desk MVP. Keep it with the [test strategy](test-strategy.md) so teammates can trace findings to requirements, tests, fixes and verification results. [HD-23](https://ithelpdesk-proje.atlassian.net/browse/HD-23)

## Recording a finding

1. Copy the entry template for each finding. Choose **Observed defect** for a problem found in normal development, review, testing or CI. Choose **Controlled diagnostic exercise** for a deliberately introduced fault in an isolated working copy. Record an exercise after it has been performed and label it clearly. Track risks that have yet to occur in the [risk register](risk-register.md).
2. State what should have happened, what actually happened and how the issue was found. Include the environment and revision when they affect reproduction. Use synthetic data and remove credentials or personal information from evidence.
3. Classify the cause, for example requirement ambiguity, logic, boundary, integration, configuration or concurrency. Explain severity in terms of the affected workflow or delivery impact. If the root cause is still under investigation, record what is known so far and update the entry when the cause is confirmed.
4. Link the corrective change and the regression check that verifies it. For a controlled exercise, save the result that detected the injected fault and the passing result after restoring the rule. If a defect is deferred, record the reason and link the tracking card.
5. Record a prevention action that addresses the cause. For example, link an added boundary test, a clarified requirement, a review policy update or a pipeline change. The project report should analyze at least three significant defects or controlled diagnostic exercises and show at least one lesson applied in practice.

## Entry template

Copy the table under a heading with the entry ID and a short title.

| Field | What to record |
| --- | --- |
| Defect or exercise ID | Stable identifier and short title. |
| Type | Observed defect or controlled diagnostic exercise. |
| Date, owner and status | Discovery date, person tracking the entry and current status. |
| Affected behavior and symptom | Workflow or requirement affected, expected result and observed result. |
| Discovery method and reproduction | Test, review, CI run or other discovery method. Include steps, environment, revision and relevant synthetic inputs. |
| Classification and severity | Cause category, impact on users or delivery, and severity. |
| Root cause | Underlying reason and the evidence that supports it. |
| Corrective action | Fix, restoration after an exercise, or reason for deferral. |
| Regression evidence | Test name or steps, tested revision, and the result after correction. For an exercise, link the failing and restored runs. |
| Related links | Jira, requirement, test, PR or commit, and CI or other evidence as applicable. |
| Prevention action or lesson | What changed and how it reduces the chance of recurrence. Link the change when available. |

## Recorded entries

No findings recorded yet.
