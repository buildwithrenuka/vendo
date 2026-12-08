---
name: coderobo-feedback
description: >-
  Implements CodeRobo customer feedback, CR- IDs, AI triage, the developer
  inbox, and business-friendly customer statuses. Use when adding feedback
  submission, bug reports, feature requests, triage, duplicates, clarification
  questions, the inbox, the customer dashboard, or status notifications.
---

# CodeRobo feedback

Follow the product skill `coderobo` and [the PRD](../coderobo/prd.md) sections 4–6 and 13.

## Records

Customers submit **feature requests** or **bug reports**.

Each submission gets a unique ID such as `CR-1001`.

Store description, category, priority, attachments, submission date, and status.

## AI triage

On submit, the agent may classify the feedback, find possible duplicates, suggest priority, summarise the problem, flag missing information, and suggest clarification questions.

Developers can review and modify those suggestions. Do not treat triage output as an approved implementation plan.

## Developer inbox

Developers can view all customer feedback, filter by category, priority, and status, open one item, and send it to CodeRobo AI for implementation.

Sending an item to AI starts **planning**, not coding. Coding waits for plan approval (`coderobo-execution`).

## Customer status

Show only this lifecycle:

- Request Submitted
- Under Review
- Accepted
- In Development
- Pending Deployment
- Deployed

Notify the customer when a request is updated or deployed.

Do not show MCP calls, execution logs, diffs, or raw AI reasoning on the customer dashboard.

`Deployed` is allowed only after a verified CI/CD event (`coderobo-github`). Do not set it from triage, a merged pull request, or an AI guess.
