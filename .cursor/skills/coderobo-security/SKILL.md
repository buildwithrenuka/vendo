---
name: coderobo-security
description: >-
  Enforces CodeRobo authentication and authorization: Better Auth, the Next.js
  BFF internal token, Spring Security, workspace and project roles, and
  security boundaries. Use when implementing login, sessions, tokens, role
  checks, audit, webhooks, or when a change touches access control.
---

# CodeRobo security

Follow `coderobo-design`. The approved text is [design.md](../coderobo-design/design.md) PART 8 and PART 15. If a change would let AI code, merge, or mark a deployment successful without the human or verified CI/CD gate, stop and implement the gate first.

## Who authenticates what

Better Auth owns registration, login, passwords, sessions, email verification, and its other enabled features.

CodeRobo owns the user profile, workspace roles, project roles, and resource authorization. Store `user_profiles.better_auth_user_id` only. Do not store a second password hash or a copy of the session.

```text
Browser
  -> Next.js BFF
  -> validate Better Auth session
  -> short-lived signed internal token
  -> Spring Security validates token and authorization
```

The internal token must:

- Be signed with a key the server holds. The browser never receives that key.
- Expire quickly.
- Carry a trusted subject, issuer, and audience.
- Be checked by Spring Security.

The API must not trust a user id or role sent by the client. Prove the Better Auth session, token issue, and Spring validation with a proof of concept before production use.

Protected browser routes use the server session. Cookies are HTTP-only. CSRF protection applies where cookies authorize a request. The stateless API call from the BFF uses the signed token.

Webhook routes do not use this token. They require the provider signature. Process each delivery once.

## Authorization

On every protected API and MCP tool:

```text
Validate identity
  -> check project membership
  -> check the permission this operation needs
  -> allow or deny
```

Workspace roles: `WORKSPACE_OWNER`, `WORKSPACE_ADMIN`.

Project roles: `PROJECT_ADMIN`, `DEVELOPER`, `CUSTOMER`.

- One active membership per user per workspace, and one per project.
- Workspace membership does not grant project access.
- A customer account does not grant project membership. Access requests are `PENDING`, `APPROVED`, `REJECTED`, or `CANCELLED`.
- Deny with a stable error code. Project denial uses `PROJECT_ACCESS_DENIED`.

Invitation tokens are cryptographically random, stored as hashes, one-time, bound to email, project, and role, and expiring.

## Boundaries

Frontend: no privileged secrets, protected routes, validate input, render safely, show less sensitive data.

Backend: identity, authorization, ownership, transactions, rate limits, audit, safe errors.

AI execution: isolated workspace, restricted filesystem and network, CPU and memory limits, timeouts, tool permissions, no production access, no production credentials, developer approval before implementation. Agents receive only their tool group (`coderobo-backend`). No secrets in prompts or logs.

Integrations: GitHub App installation, webhook signatures, secret rotation, idempotent events, least privilege.

Also required: secure credential storage, input validation, output encoding, project isolation.

## Audit and logs

Audit role changes, access approvals, repository connections, plan approvals, AI execution starts, developer edits, pull request approval actions, and integration changes. Include identity, workspace, project, action, resource, time, metadata, and result.

Structured logs carry request ids, job ids, and agent execution ids. Never log passwords, session cookies, tokens, secrets, or sensitive repository contents.

## Reliability gates

Handle OpenAI failures, GitHub rate limits, repository access failures, execution timeouts, test failures, duplicate webhooks, worker restarts, and transaction failures. Retry-safe operations must not double-apply. Do not report success until the external system has confirmed it.

## Tests that must stay true

- A customer cannot read another customer's feedback.
- A developer cannot open an unauthorized project.
- An unapproved plan cannot start execution.
- AI cannot merge a pull request.
- An invalid webhook signature is rejected.
- A duplicate webhook does not create a second deployment.

Backend tests: JUnit 5, Mockito, Spring Boot integration tests, Testcontainers for PostgreSQL, plus security, authorization, transaction, webhook signature, AI output validation, and MCP authorization tests.

Frontend tests: React Testing Library, Vitest, Playwright, form validation, theme, accessibility, responsive layout, role-based navigation, and AI execution state.

The end-to-end journey in [design.md](../coderobo-design/design.md) PART 16 still holds: signup, workspace, project, repository, invitation, access approval, feedback, triage, plan, approval, execution, edit, pull request, review, human merge, verified deployment, customer status.
