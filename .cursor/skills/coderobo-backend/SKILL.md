---
name: coderobo-backend
description: >-
  Implements the CodeRobo Spring Boot modular monolith: com.coderobo packages,
  domain modules, PostgreSQL tables, Flyway, and module boundaries. Use when
  adding backend modules, entities, migrations, services, repositories, or
  background jobs, or when the user mentions the backend design, schema, or
  package layout.
---

# CodeRobo backend

Follow `coderobo-design`. The approved text is [design.md](../coderobo-design/design.md) PART 4, PART 6, and PART 13. Do not add a package, table, role, or status that this skill and that document do not name.

Put code in `backend/` under `com.coderobo`. The Vite, Hono, and Cloudflare Worker app is the legacy demo.

## Shape

One Spring Boot deployment. Layers are controller, then service, then repository. A module calls another module's service, never its repository.

```text
com.coderobo/
  common/{config,exception,response,validation,logging}
  security/{config,filter,token,authorization}
  user/{controller,service,repository,entity,dto}
  workspace/  project/  membership/  invitation/  accessrequest/
  repository/{controller,service,entity,integration}
  feedback/{controller,service,repository,entity,dto}
  triage/  planning/  execution/  editor/
  ai/{orchestrator,agent,prompt,model,guardrail}
  mcp/{server,tools,security}
  github/{client,service,webhook}
  pullrequest/  codereview/  deployment/  notification/  audit/
```

Migrations live in `src/main/resources/db/migration/`. Flyway owns the domain schema. Better Auth owns its user, session, account, and verification tables in the same PostgreSQL database. Do not copy password hashes or sessions into CodeRobo tables.

## Data rules

- UUID primary keys. UTC timestamps. Foreign keys. Unique memberships.
- Index columns used to authorize or list records.
- Transactions for multi-row business operations. Optimistic locking on concurrently edited resources.
- Paginate large reads. Version AI outputs. Do not duplicate data the source row already holds.
- Define retention for execution logs and temporary artifacts.

Domain tables, in order: `user_profiles`, `workspaces`, `workspace_members`, `projects`, `project_members`, `invitations`, `access_requests`, `repository_connections`, `feedback`, `feedback_attachments`, `feedback_comments`, `feedback_ai_analysis`, `implementation_plans`, `ai_executions`, `execution_logs`, `code_review_findings`, `pull_requests`, `deployments`, `notifications`, `audit_logs`, `webhook_events`.

## Modules

Each module owns its rules and rows.

| Module | Owns | Record |
| --- | --- | --- |
| User | Profile linked to Better Auth. No password hash. | `id`, `better_auth_user_id` (unique), `display_name`, `email`, `avatar_url`, `created_at`, `updated_at` |
| Workspace | Create, update, list accessible workspaces, ownership, settings | `id`, `name`, `slug`, `owner_user_id`, `created_at`, `updated_at` |
| Project | Workspace's projects, configuration, members, repositories | `id`, `workspace_id`, `name`, `description`, `status`, `created_by`, `created_at`, `updated_at`. One workspace, many projects. |
| Membership | Workspace and project roles, permission checks, revocation | Workspace: `WORKSPACE_OWNER`, `WORKSPACE_ADMIN`. Project: `PROJECT_ADMIN`, `DEVELOPER`, `CUSTOMER`. |
| Invitation | Developer invites. Accept, reject, expire, revoke. | `id`, `project_id`, `email`, `role`, `token_hash`, `invited_by`, `expires_at`, `accepted_at`, `status`, `created_at` |
| Access request | Customer asks to join a project. Admin approves or rejects. | `PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`. A customer account is not a membership. |
| Repository | GitHub connection, mapping, access check, disconnect | `id`, `project_id`, `provider`, `external_repository_id`, `owner`, `repository_name`, `default_branch`, `installation_reference`, `connection_status`, `created_at`, `updated_at`. Many repos per project. GitHub App installation permissions. |
| Feedback | Submit, attachments, comments, clarifications, history | `id`, `project_id`, `submitted_by`, `title`, `description`, `type`, `priority`, `status`, `created_at`, `updated_at` |
| Triage | Store analysis. Suggestions only. | `id`, `feedback_id`, `category`, `summary`, `suggested_priority`, `duplicate_candidates`, `missing_information`, `clarification_questions`, `confidence`, `created_at` |
| Planning | Plans, versions, approval and rejection | See statuses below. Approved before any execution. A change after approval is a new version or needs approval again. |
| Execution | Jobs, sandbox, branch, logs, limits, cancel, retry. Keep developer edits. | Tied to an approved plan and an authorized repository. |
| Editor | Files, saves, diffs. Later AI writes do not overwrite developer edits without explicit approval. | |
| GitHub | Branch, files, commits, pull requests, webhooks, PR sync. Authorized connections only. | |
| Pull request | Track PRs, metadata, execution link, review and merge sync. AI must not merge. | |
| Code review | Findings on the diff versus the approved plan. | Severities: `CRITICAL`, `HIGH`, `MEDIUM`, `LOW`, `INFORMATIONAL` |
| Deployment | Verify CI/CD signatures, ignore duplicate events, store state, notify. Status comes only from verified events. | `id`, `project_id`, `repository_id`, `commit_sha`, `environment`, `status`, `provider`, `external_deployment_id`, `deployed_at`, `created_at` |
| Notification | In-app first. Email is a later channel. Feedback, approvals, clarifications, PRs, deployments. | |
| Audit | Identity, workspace, project, action, resource, time, metadata, result. Never store tokens, credentials, or secrets. | Role changes, access approvals, repository connections, plan approvals, execution starts, developer edits, PR approval actions, integration changes. |

## Membership constraints

- One active membership per user per workspace, and one per project.
- Check project access on its own. Workspace membership does not grant project access.

## Statuses

Feedback `type`: `BUG`, `FEATURE_REQUEST`.

Feedback `status`: `SUBMITTED`, `UNDER_REVIEW`, `INFORMATION_REQUIRED`, `APPROVED_FOR_DEVELOPMENT`, `IN_DEVELOPMENT`, `IN_REVIEW`, `APPROVED_FOR_RELEASE`, `DEPLOYMENT_IN_PROGRESS`, `DEPLOYED`, `CLOSED`. Reject any other transition. Customer-facing words stay in `coderobo-feedback`; stored status uses this list.

Plan `status`: `GENERATING`, `PENDING_APPROVAL`, `APPROVED`, `REJECTED`, `SUPERSEDED`.

Execution `status`: `PENDING`, `PROVISIONING`, `RUNNING`, `TESTING`, `WAITING_FOR_DEVELOPER`, `COMPLETED`, `FAILED`, `CANCELLED`.

Review finding fields: `id`, `pull_request_id`, `severity`, `file_path`, `line_number`, `category`, `description`, `suggestion`, `created_at`.

Plan fields: `id`, `feedback_id`, `version`, `summary`, `technical_steps`, `affected_files`, `api_impact`, `database_impact`, `risks`, `testing_strategy`, `status`, `created_by_ai`, `approved_by`, `approved_at`, `created_at`.

Execution fields: `id`, `plan_id`, `repository_id`, `branch_name`, `workspace_reference`, `status`, `started_at`, `completed_at`, `created_at`.

## Invitation tokens

Cryptographically random. Store only the hash. One-time. Bound to email, project, and role. Expiring.

## Jobs

Triage, planning, execution, and code review are asynchronous. Create a persistent job, return its id, then process in the background. State must survive restarts. Do not keep execution state only in memory.

Job `status`: `PENDING`, `RUNNING`, `WAITING_FOR_APPROVAL`, `COMPLETED`, `FAILED`, `CANCELLED`.

Every job stores id, resource, initiating user, project, status, created, started, completed, and error when there is one.

## Build order

Ship backend phases in order unless the user names a slice. Do not skip an earlier gate.

1. Foundation: Spring Boot, PostgreSQL, Flyway, Better Auth link, BFF token proof of concept, user profile, workspace, project, membership.
2. Onboarding: workspace creation, invitations, access requests, permission checks.
3. Repository connections and feedback, including attachments.
4. Orchestrator, triage, planning, persistent jobs, plan approval.
5. Isolated execution, branch, implementation agent, logs, MCP tools.
6. Pull requests, GitHub sync, review agent, findings.
7. Webhooks, deployment tracking, notifications, audit history.

Agents, tool groups, and execution limits are in [design.md](../coderobo-design/design.md) PART 5. API paths are in `coderobo-api`. Identity checks are in `coderobo-security`.
