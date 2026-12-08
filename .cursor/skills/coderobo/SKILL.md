---
name: coderobo
description: >-
  Applies the CodeRobo product requirements: customer and developer roles,
  Next.js plus Spring Boot architecture, and human-approval rules. Use when
  building, reviewing, or planning CodeRobo, Code Robo, feedback-to-PR
  workflow, customer or developer portals, or this repository's product behavior.
---

# CodeRobo

**Tagline:** Bridge the Gap.

Canonical product name is **CodeRobo**. The current UI may still say "Code Robo"; new product copy uses CodeRobo.

The full PRD is [prd.md](prd.md). Read it before adding a feature. The approved software design baseline is `coderobo-design`; read it before adding architecture, APIs, schema, or screens. Related skills: `coderobo-design`, `coderobo-backend`, `coderobo-api`, `coderobo-frontend`, `coderobo-security`, `coderobo-feedback`, `coderobo-execution`, `coderobo-github`.

## Stack for new work

| Layer | Use |
| --- | --- |
| Frontend | Next.js, TypeScript, Tailwind CSS, shadcn/ui |
| Backend | Java, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL |
| AI | OpenAI, agent orchestration, MCP tools |
| Integrations | GitHub API, GitHub webhooks, GitHub Actions or another CI/CD pipeline |
| Execution | Isolated cloud workspace per run, restricted container permissions |

The Vite, Hono, and Cloudflare Worker app in this repo is the legacy demo. Do not add CodeRobo MVP features there. New product code follows the table above.

## Roles

- **Customer** — submit feature requests and bug reports, view them, track business-friendly status, get notified when a request is updated or deployed.
- **Developer** — projects and GitHub repos, inbox, send feedback to the AI agent, approve plans, edit generated code, review pull requests, approve merges, monitor deployment.

Enforce role-based access on every API and MCP tool. Customers do not see internal MCP calls, technical execution logs, or raw AI reasoning.

## Non-negotiable rules

- A project can connect to multiple GitHub repositories.
- The developer must review and approve the implementation plan before the AI agent starts coding.
- Each execution uses an isolated cloud workspace with restricted permissions. AI cannot directly modify the production environment or merge into the main branch.
- Developer edits must be preserved and included in the final GitHub changes.
- A human developer must approve the changes before merging. **AI must never automatically merge a pull request.**
- Actual deployment status and date must come from verified CI/CD events. CodeRobo must never claim a feature is deployed based only on an AI prediction.
- All MCP tools must enforce backend authentication, role-based permissions, and audit logging.

## MVP order

Ship in this order unless the user names a different slice:

1. Authentication and role-based access.
2. Customer and developer portals.
3. Project and multiple repository management.
4. Feedback submission and tracking.
5. AI triage.
6. AI implementation planning.
7. Developer plan approval.
8. Cloud-based AI code execution.
9. Code editor inside CodeRobo.
10. GitHub pull request creation.
11. AI code review.
12. Human approval and merge workflow.
13. Deployment tracking through webhooks.
14. Customer status updates.

## When implementing

1. Identify the role, the MVP item, and which related skill applies. For packages, schema, endpoints, and screens, follow `coderobo-design`.
2. Keep customer status language separate from deployment status language. See [prd.md](prd.md) sections 12 and 13.
3. Record an audit event for plan approval, code execution, pull request creation, merge, and deployment webhook handling.
4. If a request would let AI code, merge, or mark a feature deployed without the required human or CI/CD gate, stop and implement the gate first.
