\# IT Help Desk and Service Request Workflow



Topic 4 – IT Help Desk and Service Request Workflow. Method: Kanban.



\## Working agreements



\### Branch naming



Every piece of work is a Jira card. Branch names start with a type and the card ID:



```

feature/HD-12-short-description    new feature

fix/HD-15-short-description        bug fix

docs/HD-20-short-description       documentation only

ci/HD-3-short-description          pipeline / infrastructure

```



Use lowercase letters and hyphens only.



\### Commit messages



Start with the card ID, followed by a short description in the imperative mood:



```

HD-12: Add 7-day limit test for reopen

```



In TDD cycles, mark the step:



```

HD-12: \[RED] Add test: third reopen must be rejected

HD-12: \[GREEN] Add reopen counter

HD-12: \[REFACTOR] Extract reopen check into its own method

```



\### Pull request workflow



1\. No direct pushes to `main`.

2\. Create a branch from the card, commit, open a PR and fill in the template.

3\. CI must be green.

4\. At least 1 approving review is required. "LGTM" is not enough; leave at least one meaningful comment on behaviour, tests or requirements.

5\. Delete the branch after merging.



Move the card to \*\*In Progress\*\* when you start, to \*\*Review\*\* when you open the PR, and to \*\*Done\*\* when it is merged — at that moment, not later.



\### Data and secrets



No real personal data, passwords or tokens in the repository. Use synthetic data and example configs.

