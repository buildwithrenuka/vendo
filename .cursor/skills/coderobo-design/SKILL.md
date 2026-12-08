---
name: coderobo-design
description: >-
  Applies the CodeRobo v1.0 approved software design baseline: modular monolith,
  Next.js and Spring Boot layout, domain modules, REST APIs, Better Auth with
  Spring Security, PostgreSQL, four AI agents, MCP tool boundaries, screens, and
  theme tokens. Use when designing, implementing, or reviewing CodeRobo backend,
  frontend, database, APIs, agents, security, or screens, or when the user
  mentions the software design document, architecture, modules, or design baseline.
---

# CodeRobo software design

**Document:** Complete Backend & Frontend Software Design Document v1.0. **Status:** Approved design baseline.

The full document is [design.md](design.md). Read the part that matches the task before writing code. Also follow `coderobo` and [the PRD](../coderobo/prd.md) for product behavior this design does not replace. Where architecture, roles, packages, schema, endpoints, or screens differ, this design wins.

Area skills carry the working rules. Domain skills still apply inside their scope: `coderobo-feedback`, `coderobo-execution`, `coderobo-github`.

| Work | Skill | design.md |
| --- | --- | --- |
| Packages, modules, tables, jobs | `coderobo-backend` | PART 4, PART 6, PART 13 |
| Routes, DTOs, envelopes, webhooks | `coderobo-api` | PART 7, PART 14 |
| App Router, tokens, screens, Robo | `coderobo-frontend` | PART 9 through PART 12 |
| Sessions, tokens, roles, boundaries | `coderobo-security` | PART 8, PART 15 |

## How to apply it

1. Name the module, endpoint, screen, or roadmap phase, then read that area skill.
2. Read the matching part of [design.md](design.md) before adding a field, status, package, or route the skill does not list. Do not invent a parallel stack, package, role, table, or route.
3. Put new product code in `frontend/` (Next.js App Router) and `backend/` (`com.coderobo`). The Vite, Hono, and Cloudflare Worker app is the legacy demo.
4. If the change would let AI code, merge, or mark a deployment successful without the required human or verified CI/CD gate, stop and implement the gate first.

## Decisions

| Area | Decision |
| --- | --- |
| Architecture | Modular monolith. One Spring Boot deployment. |
| Layers | Controller, then service, then repository. Modules call each other's services, not repositories. |
| Frontend | Next.js, TypeScript, React, Tailwind, shadcn/ui, Framer Motion, TanStack Query, React Hook Form, Zod, Monaco, Recharts |
| Backend | Java, Spring Boot, Spring Security, Spring Data JPA, Hibernate, Bean Validation, Flyway |
| Database | PostgreSQL. UUID primary keys. UTC timestamps. Same database as Better Auth, separate table ownership. |
| Auth | Better Auth owns registration, passwords, and sessions. CodeRobo stores `user_profiles.better_auth_user_id` only. No second password hash. |
| BFF | Browser to Next.js BFF to a short-lived signed internal token to Spring Security. The browser never receives the signing key. The backend never trusts client-supplied user IDs or roles. Verify the token flow with a proof of concept before production use. |
| Source control | GitHub App installation permissions. |
| AI | OpenAI. Orchestrator plus Feedback Triage, Implementation Planning, Code Implementation, and Code Review agents. |
| Tools | MCP. Each agent gets only its permitted tool group. |
| Execution | Isolated cloud workspace. Persistent jobs. State must survive restarts. |
| Merge | Human approval through GitHub. AI must not merge. |
| Deployment | Status comes only from verified CI/CD events. Duplicate webhooks must not create duplicate deployments. |
| Navigation | Persistent sidebar. Light and dark themes. Semantic tokens only. |
| Mascot | Robo. Animation state comes from real application state. Honor `prefers-reduced-motion`. |

## Authorization

Workspace roles: `WORKSPACE_OWNER`, `WORKSPACE_ADMIN`.

Project roles: `PROJECT_ADMIN`, `DEVELOPER`, `CUSTOMER`.

- One active membership per user per workspace, and one per project.
- Workspace membership does not grant project access.
- A customer account does not grant project membership. Access is `PENDING`, `APPROVED`, `REJECTED`, or `CANCELLED`.
- Every protected endpoint checks identity, project membership, and the required permission.
- Invitation tokens are cryptographically random, stored as hashes, one-time, bound to email, project, and role, and expiring.

## Gates

- Feedback state changes must follow the allowed transitions in [design.md](design.md) Part 5.8.
- Triage priority and duplicate detection are suggestions.
- An implementation plan must be `APPROVED` before execution. A change after approval is a new version or needs approval again.
- Each execution belongs to an approved plan and an authorized repository.
- Later AI writes must not overwrite developer edits without explicit approval.
- Never log tokens, credentials, secrets, or sensitive repository contents. Never put secrets in prompts.

## Agents and MCP

| Agent | May do | Must not do |
| --- | --- | --- |
| Feedback Triage | Classify, summarize, suggest duplicates, priority, and clarification questions | Treat output as an approved plan |
| Implementation Planning | Produce a structured plan with files, API and database impact, risks, and tests | Start implementation |
| Code Implementation | Branch, edit, test, and log inside the sandbox | Production access, unrestricted host or network, or merge |
| Code Review | Findings on the diff versus the approved plan | Replace human review |

Tool groups: Feedback, Repository, Planning, Development, GitHub, Deployment. Every call checks identity, project authorization, repository access, and the permitted operation.

Structured agent output must validate against a schema. Persist jobs. Do not keep execution state only in memory.

## API contract

Base path: `/api/v1`. JSON DTOs. Pagination. Consistent errors.

```json
{ "code": "PROJECT_ACCESS_DENIED", "message": "You do not have access to this project.", "timestamp": "2026-12-07T10:00:00Z" }
```

Success body is `{ "data": {}, "meta": { "requestId": "request-id" } }`. Paginated `meta` includes `page`, `size`, `totalElements`, and `totalPages`.

Webhook routes (`POST /webhooks/github`, `POST /webhooks/deployments`) authenticate with provider signatures, not the user session.

Endpoint tables, entities, and frontend routes are in [design.md](design.md). Use those paths. Do not add a second client that calls Spring Boot with a browser-held secret.

Frontend API client lives at `lib/api/` (`client.ts`, `endpoints/`, `errors.ts`, `query-keys.ts`). Invalidate relevant TanStack Query keys after mutations. Every major screen needs loading, refresh, empty, validation, permission, network, and retry states.

## Where to read

Use the area skill first. Open [design.md](design.md) when the task needs the full wording.

| Task | design.md |
| --- | --- |
| Product vision and principles | PART 1 |
| Stack and system shape | PART 2 and PART 3 |
| Package or module behavior | PART 4 |
| Agents and MCP | PART 5 |
| Tables and relationships | PART 6 |
| Endpoint | PART 7 |
| Auth and security boundaries | PART 8 and PART 15 |
| App Router, state, fetching | PART 9 |
| Theme, type, shadcn/ui | PART 10 |
| Robo | PART 11 |
| A screen | PART 12 |
| Background jobs | PART 13 |
| Response envelopes | PART 14 |
| Tests that must exist | PART 16 |
| Environments and logs | PART 17 |
| Build order | PART 18 |
| MVP completion | PART 19 |
| Final decisions | PART 20 |

Build in the PART 18 phase order unless the user names a slice. Do not start a later phase's feature by skipping an earlier gate (auth, membership, repository connection, feedback, plan approval, isolated execution).

## Tests that must stay true

- A customer cannot read another customer's feedback.
- A developer cannot open an unauthorized project.
- An unapproved plan cannot start execution.
- AI cannot merge a pull request.
- An invalid webhook signature is rejected.
- A duplicate webhook does not create a second deployment.
- The end-to-end journey in Part 16.2 still holds: signup, workspace, project, repository, invitation, access approval, feedback, triage, plan, approval, execution, edit, pull request, review, human merge, verified deployment, customer status.
