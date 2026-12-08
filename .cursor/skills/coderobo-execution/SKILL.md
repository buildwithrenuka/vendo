---
name: coderobo-execution
description: >-
  Implements CodeRobo AI implementation plans, plan approval, isolated cloud
  code execution, the in-app code editor, and MCP tools. Use when building
  plans, plan approval, code generation, the file explorer or diff editor,
  test runs, execution logs, or MCP feedback, repository, planning, or
  development tools.
---

# CodeRobo execution

Follow the product skill `coderobo` and [the PRD](../coderobo/prd.md) sections 7–10.

## Plan before code

Before coding, the agent must:

1. Analyse the selected feedback.
2. Inspect the relevant GitHub repositories.
3. Identify affected modules and files.
4. Identify API and database dependencies.
5. Create an implementation plan.
6. Identify risks and required tests.

**Mandatory approval:** The developer must review and approve the implementation plan before the AI agent starts coding.

Do not create a branch, edit files, or run the code agent until that approval is stored.

## Isolated execution

After approval:

- Create an isolated cloud workspace with restricted permissions, one workspace per execution.
- Retrieve the relevant repository code.
- Create a dedicated working branch.
- Implement only the approved changes.
- Run relevant tests.
- Report failures and bounded retry attempts.
- Prepare the result for developer review.

AI cannot directly modify the production environment or merge into the main branch.

Persist tool activity, files changed, test results, and errors for the developer **AI Execution** view.

## Editor

The in-app editor includes a file explorer, code editor, change highlighting and diff view, AI change summaries, developer modifications, and test results.

Developer edits must be preserved and included in the final GitHub changes. Do not overwrite them with a later AI write.

## MCP tools

Expose only these initial groups: feedback, repository, planning, development, GitHub, deployment. The GitHub and deployment groups are specified in `coderobo-github`.

Feedback: create feedback, get feedback details, update feedback status.

Repository: list connected repositories, read repository files, inspect branches and changes.

Planning: create implementation plan, retrieve implementation plan, update plan status.

Development: create working branch, read and modify files, run tests, retrieve execution results.

Every tool checks backend authentication, role-based permissions, and writes an audit log. Development tools refuse to run when the plan is not approved.
