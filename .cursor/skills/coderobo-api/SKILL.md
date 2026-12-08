---
name: coderobo-api
description: >-
  Implements CodeRobo REST APIs under /api/v1: workspace, project, invitation,
  repository, feedback, planning, execution, editor, pull request, and
  deployment endpoints, plus JSON envelopes and errors. Use when designing,
  adding, or changing Spring Boot controllers, DTOs, API routes, webhooks, or
  the Next.js API client.
---

# CodeRobo API

Follow `coderobo-design` and `coderobo-security`. The approved routes are [design.md](../coderobo-design/design.md) PART 7 and PART 14. Use these paths. Do not add a second client that calls Spring Boot with a browser-held secret.

Base path: `/api/v1`.

## Contract

- REST. JSON. DTOs. Bean Validation. Pagination. Server-side authorization.
- Identity arrives as the short-lived signed internal token from the Next.js BFF. Ignore user ids and roles in the body or query.
- Webhooks (`POST /webhooks/github`, `POST /webhooks/deployments`) authenticate with provider signatures, not the user session. Duplicate delivery must not create a second deployment.
- Modules call services, not each other's repositories. Transactions wrap multi-row writes.

Success:

```json
{
  "data": {},
  "meta": { "requestId": "request-id" }
}
```

Paginated `meta` includes `page`, `size`, `totalElements`, and `totalPages`.

Error:

```json
{
  "code": "PROJECT_ACCESS_DENIED",
  "message": "You do not have access to this project.",
  "timestamp": "2026-12-07T10:00:00Z"
}
```

Use stable codes and user-safe messages. Do not put tokens, secrets, or repository contents in the body or logs.

Frontend client: `frontend/src/lib/api/` with `client.ts`, `endpoints/`, `errors.ts`, and `query-keys.ts`. The BFF attaches auth. Invalidate the TanStack Query keys a mutation changes.

## Workspace

| Method | Endpoint |
| --- | --- |
| POST | /workspaces |
| GET | /workspaces |
| GET | /workspaces/{id} |
| PATCH | /workspaces/{id} |
| GET | /workspaces/{id}/members |

Creating a workspace makes that user `WORKSPACE_OWNER`.

## Project

| Method | Endpoint |
| --- | --- |
| POST | /workspaces/{id}/projects |
| GET | /projects |
| GET | /projects/{id} |
| PATCH | /projects/{id} |
| GET | /projects/{id}/members |

`GET /projects` returns projects the caller is a member of. Workspace membership is not enough.

## Invitation and access

| Method | Endpoint |
| --- | --- |
| POST | /projects/{id}/invitations |
| GET | /invitations/{token} |
| POST | /invitations/{token}/accept |
| POST | /projects/{id}/access-requests |
| GET | /projects/{id}/access-requests |
| POST | /access-requests/{id}/approve |
| POST | /access-requests/{id}/reject |

The invitation token in the URL is the secret. Persist only its hash. One-time, bound to email, project, and role, and expiring.

## Repository

| Method | Endpoint |
| --- | --- |
| POST | /projects/{id}/repositories |
| GET | /projects/{id}/repositories |
| GET | /repositories/{id} |
| DELETE | /repositories/{id} |

## Feedback

| Method | Endpoint |
| --- | --- |
| POST | /projects/{id}/feedback |
| GET | /projects/{id}/feedback |
| GET | /feedback/{id} |
| PATCH | /feedback/{id} |
| POST | /feedback/{id}/comments |
| POST | /feedback/{id}/triage |
| POST | /feedback/{id}/clarifications |

A customer reads their own feedback, not another customer's. Triage creates a persistent job and returns the job id. It does not approve a plan.

## Planning

| Method | Endpoint |
| --- | --- |
| POST | /feedback/{id}/plans |
| GET | /plans/{id} |
| POST | /plans/{id}/approve |
| POST | /plans/{id}/reject |
| GET | /plans/{id}/versions |

## Execution

| Method | Endpoint |
| --- | --- |
| POST | /plans/{id}/executions |
| GET | /executions/{id} |
| GET | /executions/{id}/logs |
| POST | /executions/{id}/cancel |
| POST | /executions/{id}/retry |

`POST /plans/{id}/executions` requires plan status `APPROVED` and an authorized repository. Otherwise reject the call.

## Editor

| Method | Endpoint |
| --- | --- |
| GET | /executions/{id}/files |
| GET | /executions/{id}/files/content |
| PUT | /executions/{id}/files/content |
| GET | /executions/{id}/diff |

Edits stay inside that execution workspace. A later AI write must not overwrite them without explicit approval.

## Pull request

| Method | Endpoint |
| --- | --- |
| GET | /projects/{id}/pull-requests |
| GET | /pull-requests/{id} |
| POST | /pull-requests/{id}/review |
| GET | /pull-requests/{id}/reviews |

There is no merge endpoint. Humans merge in GitHub.

## Deployment

| Method | Endpoint |
| --- | --- |
| GET | /projects/{id}/deployments |
| GET | /deployments/{id} |
| POST | /webhooks/github |
| POST | /webhooks/deployments |

Do not mark a deployment successful from an AI prediction. Only a verified provider event updates status.

## Every protected handler

1. Validate the internal token (`coderobo-security`).
2. Load membership for the workspace or project the route names.
3. Check the permission that operation needs.
4. Return `PROJECT_ACCESS_DENIED` when project access fails.

Build these groups in roadmap order: workspace and project, then invitations and access requests, then repositories and feedback, then plans, then executions and editor, then pull requests, then deployment webhooks. Schema and statuses are in `coderobo-backend`.
