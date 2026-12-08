# CodeRobo
## Complete Backend & Frontend Software Design Document

**Product:** CodeRobo — AI-powered Engineering Workflow Platform  
**Tagline:** Bridge the Gap  
**Document Version:** 1.0  
**Status:** Approved Design Baseline  
**Architecture:** Modular Monolith  
**Frontend:** Next.js + TypeScript  
**Backend:** Java + Spring Boot  
**Database:** PostgreSQL  

---

# PART 1 — PRODUCT AND SYSTEM OVERVIEW

## 1. Product Vision

CodeRobo is an AI-powered software engineering platform that bridges the gap between customers reporting software problems and developers implementing solutions.

The platform transforms customer feedback into:
- Structured engineering requirements.
- AI-generated technical analysis.
- Implementation plans.
- AI-assisted code changes.
- GitHub pull requests.
- Code review findings.
- Verified deployment updates.

Developers remain in control of engineering decisions, code changes and production releases.

## 1.1 Primary User Groups

| User | Responsibilities |
|---|---|
| Workspace Owner | Creates and manages workspace |
| Workspace Admin | Manages workspace members and settings |
| Project Admin | Manages project, repositories and access |
| Developer | Reviews feedback, approves plans, edits code and manages PRs |
| Customer | Submits feedback and tracks progress |

## 1.2 Core Product Principles

1. AI assists; humans retain control.
2. Every project has isolated authorization.
3. AI-generated code executes in an isolated environment.
4. Developers approve implementation plans before execution.
5. Developers approve pull request merging.
6. Deployment success is based on verified CI/CD events.
7. Customers receive simplified progress updates.
8. Technical workflows remain transparent to developers.

---

# PART 2 — TECHNOLOGY ARCHITECTURE

## 2. Technology Stack

### Frontend

| Technology | Responsibility |
|---|---|
| Next.js | Application framework |
| TypeScript | Type safety |
| React | UI rendering |
| Tailwind CSS | Styling |
| shadcn/ui | Component foundation |
| Framer Motion | Animations |
| Lucide React | Icons |
| TanStack Query | Server-state management |
| React Hook Form | Form management |
| Zod | Client-side validation |
| Monaco Editor | Code editor |
| Recharts | Dashboard charts |

### Backend

| Technology | Responsibility |
|---|---|
| Java | Backend language |
| Spring Boot | Application framework |
| Spring Security | Backend security |
| Spring Data JPA | Database access |
| Hibernate | ORM |
| PostgreSQL | Primary database |
| Flyway | Database migrations |
| Bean Validation | Request validation |
| OpenAI API | AI models |
| MCP | Agent-to-tool integration |
| GitHub API | Repository and PR operations |

### Infrastructure

- Isolated cloud execution environments.
- GitHub App integration.
- GitHub webhooks.
- GitHub Actions or supported CI/CD providers.
- Secure secret management.
- Background job processing.
- Structured application logging.

---

# PART 3 — HIGH-LEVEL SYSTEM ARCHITECTURE

## 3. System Components

```text
                    USERS
          Customer / Developer / Admin
                       |
                       v
               NEXT.JS FRONTEND
                       |
                       v
                BETTER AUTH
                       |
                       v
                NEXT.JS BFF
                       |
                       v
              SPRING BOOT API
                       |
          +------------+------------+
          |            |            |
          v            v            v
      PostgreSQL    AI ORCHESTRATOR  GitHub Integration
                       |
             +---------+---------+
             |         |         |
             v         v         v
           Triage   Planning   Execution
             Agent    Agent      Agent
                                  |
                                  v
                            MCP TOOL LAYER
                                  |
                     +------------+-----------+
                     |            |           |
                     v            v           v
                  GitHub     Execution     External
                            Workspace      Services
```

## 3.1 Architectural Style

CodeRobo will use a modular monolith.

All backend business modules initially run within one Spring Boot deployment.

Benefits:
- Easier development.
- Easier debugging.
- Clear module boundaries.
- Simplified deployment.
- Database transactions across related business operations.

Microservices are not required for the MVP.

## 3.2 Frontend and Backend Responsibilities

Frontend responsibilities:
- Render user interfaces.
- Handle navigation and forms.
- Display data from APIs.
- Maintain UI state.
- Handle loading, error and empty states.
- Provide visual feedback for AI jobs.
- Render code editing interfaces.

Backend responsibilities:
- Authenticate trusted requests.
- Enforce authorization.
- Apply business rules.
- Manage database transactions.
- Orchestrate AI agents.
- Manage background execution.
- Integrate GitHub and CI/CD.
- Maintain audit history.
- Validate external events.

The frontend must never be treated as the authority for permissions or business rules.

---

# PART 4 — BACKEND DESIGN

## 4. Backend Architecture

The backend will follow a layered modular architecture.

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
Database
```

Cross-cutting concerns:
- Security.
- Validation.
- Exception handling.
- Logging.
- Transaction management.
- Audit logging.

## 4.1 Backend Package Structure

```text
backend/
  src/main/java/com/coderobo/

    common/
      config/
      exception/
      response/
      validation/
      logging/

    security/
      config/
      filter/
      token/
      authorization/

    user/
      controller/
      service/
      repository/
      entity/
      dto/

    workspace/
    project/
    membership/
    invitation/
    accessrequest/

    repository/
      controller/
      service/
      entity/
      integration/

    feedback/
      controller/
      service/
      repository/
      entity/
      dto/

    triage/
    planning/
    execution/
    editor/

    ai/
      orchestrator/
      agent/
      prompt/
      model/
      guardrail/

    mcp/
      server/
      tools/
      security/

    github/
      client/
      service/
      webhook/

    pullrequest/
    codereview/
    deployment/
    notification/
    audit/

  src/main/resources/
    application.yml
    db/migration/
```

Each module should own its business logic and persistence responsibilities.

Modules should communicate through explicit service interfaces rather than accessing each other's repositories directly.

---

## 5. Backend Module Specifications

### 5.1 User Module

Responsibilities:
- Maintain CodeRobo user profile.
- Link Better Auth identity to domain user.
- Manage profile information.
- Retrieve accessible workspaces and projects.

Important fields:

```text
UserProfile
-----------
id
better_auth_user_id
display_name
email
avatar_url
created_at
updated_at
```

`better_auth_user_id` must uniquely identify the external authentication identity.

No duplicate password hash will be maintained.

### 5.2 Workspace Module

Responsibilities:
- Create workspace.
- Update workspace details.
- List accessible workspaces.
- Manage workspace ownership.
- Manage workspace-level settings.

Entity:

```text
Workspace
---------
id
name
slug
owner_user_id
created_at
updated_at
```

### 5.3 Project Module

Responsibilities:
- Create project.
- Update project details.
- Associate project with workspace.
- Manage project configuration.
- Retrieve project members and repositories.

Entity:

```text
Project
-------
id
workspace_id
name
description
status
created_by
created_at
updated_at
```

Relationship:

One workspace has multiple projects.

### 5.4 Membership Module

Responsibilities:
- Workspace membership.
- Project membership.
- Role assignment.
- Permission validation.
- Membership revocation.

Workspace roles:

- WORKSPACE_OWNER
- WORKSPACE_ADMIN

Project roles:

- PROJECT_ADMIN
- DEVELOPER
- CUSTOMER

Important constraints:
- One user should have only one active membership record per workspace.
- One user should have only one active membership record per project.
- Project authorization must be checked independently.
- Workspace membership must not automatically grant project access.

### 5.5 Invitation Module

Responsibilities:
- Invite developers.
- Generate invitation tokens.
- Validate invitations.
- Accept or reject invitations.
- Expire or revoke invitations.

Invitation fields:

```text
Invitation
----------
id
project_id
email
role
token_hash
invited_by
expires_at
accepted_at
status
created_at
```

Invitation tokens must:
- Be cryptographically random.
- Be stored as hashes.
- Be one-time use.
- Be linked to an email, project and role.
- Have an expiry date.

### 5.6 Access Request Module

Responsibilities:
- Customer project access request.
- Admin approval.
- Admin rejection.
- Request status tracking.

Statuses:

- PENDING
- APPROVED
- REJECTED
- CANCELLED

A customer account does not automatically grant project membership.

### 5.7 Repository Module

Responsibilities:
- Connect GitHub repositories.
- Retrieve repository information.
- Maintain project-repository mapping.
- Validate repository access.
- Disconnect repositories.

Entity:

```text
RepositoryConnection
--------------------
id
project_id
provider
external_repository_id
owner
repository_name
default_branch
installation_reference
connection_status
created_at
updated_at
```

A project can have multiple repositories.

Use GitHub App installation permissions rather than unrestricted personal access tokens wherever practical.

### 5.8 Feedback Module

Responsibilities:
- Submit customer feedback.
- Upload attachments.
- Retrieve feedback details.
- Update feedback status.
- Manage comments and clarifications.
- Maintain feedback history.

Entity:

```text
Feedback
--------
id
project_id
submitted_by
title
description
type
priority
status
created_at
updated_at
```

Feedback types:

- BUG
- FEATURE_REQUEST

Feedback statuses:

- SUBMITTED
- UNDER_REVIEW
- INFORMATION_REQUIRED
- APPROVED_FOR_DEVELOPMENT
- IN_DEVELOPMENT
- IN_REVIEW
- APPROVED_FOR_RELEASE
- DEPLOYMENT_IN_PROGRESS
- DEPLOYED
- CLOSED

The backend must validate allowed state transitions.

### 5.9 Triage Module

Responsibilities:
- Trigger Feedback Triage Agent.
- Store AI analysis.
- Detect possible duplicate feedback.
- Generate clarification questions.
- Store suggested priority.
- Allow developer correction.

Triage result:

```text
FeedbackAnalysis
----------------
id
feedback_id
category
summary
suggested_priority
duplicate_candidates
missing_information
clarification_questions
confidence
created_at
```

AI-generated priority and duplicate detection are suggestions, not unquestionable decisions.

### 5.10 Planning Module

Responsibilities:
- Generate technical implementation plans.
- Retrieve repository context.
- Identify affected files and modules.
- Identify API and database impact.
- Record risks and testing strategy.
- Manage approval and rejection.

Entity:

```text
ImplementationPlan
------------------
id
feedback_id
version
summary
technical_steps
affected_files
api_impact
database_impact
risks
testing_strategy
status
created_by_ai
approved_by
approved_at
created_at
```

Statuses:

- GENERATING
- PENDING_APPROVAL
- APPROVED
- REJECTED
- SUPERSEDED

A plan must be approved before implementation begins.

Plan changes after approval must create a new version or require renewed approval.

### 5.11 Execution Module

Responsibilities:
- Create AI execution jobs.
- Provision isolated workspaces.
- Manage branches.
- Track job state.
- Capture logs.
- Apply execution limits.
- Cancel or retry jobs.
- Preserve developer changes.

Entity:

```text
AIExecution
-----------
id
plan_id
repository_id
branch_name
workspace_reference
status
started_at
completed_at
created_at
```

Execution statuses:

- PENDING
- PROVISIONING
- RUNNING
- TESTING
- WAITING_FOR_DEVELOPER
- COMPLETED
- FAILED
- CANCELLED

Each execution must be associated with an approved plan and authorized repository.

### 5.12 Editor Module

Responsibilities:
- Retrieve workspace files.
- Save developer changes.
- Retrieve file diffs.
- Track modifications.
- Synchronize changes with the execution branch.

Developer changes must not be overwritten by subsequent AI operations without explicit approval.

### 5.13 GitHub Module

Responsibilities:
- Repository access.
- Branch creation.
- File operations.
- Commit creation.
- Pull request creation.
- Webhook processing.
- PR status synchronization.

All GitHub operations must use authorized repository connections.

### 5.14 Pull Request Module

Responsibilities:
- Create and track pull requests.
- Retrieve PR metadata.
- Associate PRs with executions.
- Store review status.
- Synchronize merge status.

AI must not merge pull requests.

Human approval and merge permissions are enforced through GitHub.

### 5.15 Code Review Module

Responsibilities:
- Trigger Code Review Agent.
- Analyze code diff.
- Identify possible defects.
- Report security concerns.
- Suggest missing tests.
- Store review findings.

Review findings:

```text
CodeReviewFinding
-----------------
id
pull_request_id
severity
file_path
line_number
category
description
suggestion
created_at
```

Severity:

- CRITICAL
- HIGH
- MEDIUM
- LOW
- INFORMATIONAL

### 5.16 Deployment Module

Responsibilities:
- Receive CI/CD events.
- Verify webhook signatures.
- Prevent duplicate event processing.
- Associate deployment with project and commit.
- Update deployment state.
- Notify users.

Entity:

```text
Deployment
----------
id
project_id
repository_id
commit_sha
environment
status
provider
external_deployment_id
deployed_at
created_at
```

Deployment status must be based on verified external events.

### 5.17 Notification Module

Responsibilities:
- Notify users about feedback updates.
- Notify developers about approvals.
- Notify customers about clarification requests.
- Notify users about PR and deployment changes.

Notification channels:
- In-app notifications initially.
- Email notifications as an additional integration.

### 5.18 Audit Module

Record:
- User identity.
- Workspace and project context.
- Action.
- Resource.
- Timestamp.
- Relevant metadata.
- Result.

Important operations:
- Role changes.
- Access approvals.
- Repository connections.
- Plan approvals.
- AI execution starts.
- Developer edits.
- PR approval actions.
- Integration changes.

Sensitive tokens, credentials and secrets must never be written into logs.

---

# PART 5 — AI AND MCP ARCHITECTURE

## 6. AI Orchestration

Four specialized agents will be coordinated by an AI orchestrator.

### Agent 1: Feedback Triage Agent

Input:
- Feedback title.
- Feedback description.
- Project context.
- Existing feedback summaries.

Tasks:
- Classify feedback.
- Summarize the problem.
- Detect possible duplicates.
- Suggest priority.
- Identify missing information.
- Generate clarification questions.

Output must follow a validated structured schema.

### Agent 2: Implementation Planning Agent

Input:
- Approved feedback.
- Repository metadata.
- Relevant repository files.
- Project configuration.

Tasks:
- Analyze relevant code.
- Identify affected files.
- Identify API and database impact.
- Create implementation steps.
- Identify risks.
- Suggest tests.

Output:
- Technical plan.
- Affected modules.
- File references.
- Dependencies.
- Risks.
- Test strategy.

Developer approval is mandatory.

### Agent 3: Code Implementation Agent

Input:
- Approved plan.
- Repository context.
- Execution environment.

Tasks:
- Create branch.
- Read relevant files.
- Implement code.
- Run tests.
- Capture logs.
- Report errors.
- Prepare changes for developer review.

Restrictions:
- No production access.
- No unrestricted host access.
- No direct merge.
- Limited execution time.
- Limited retry count.
- Restricted network access.
- Explicit tool permissions.

### Agent 4: Code Review Agent

Input:
- Pull request.
- Code diff.
- Approved implementation plan.

Tasks:
- Inspect implementation.
- Identify bugs.
- Check security issues.
- Check missing tests.
- Compare changes against approved plan.
- Generate review findings.

Human review remains mandatory.

## 6.1 Agent Orchestrator

The orchestrator manages:
- Agent selection.
- Task lifecycle.
- Context passing.
- Structured output validation.
- Tool authorization.
- Retry policies.
- Job persistence.
- Error handling.
- Audit events.

AI execution must not rely on in-memory state alone.

## 6.2 MCP Architecture

MCP provides controlled access to tools.

Tool groups:

| Group | Capabilities |
|---|---|
| Feedback | Read feedback and update analysis |
| Repository | Inspect authorized repositories |
| Planning | Retrieve code and project context |
| Development | Read/write files and run tests |
| GitHub | Create branches and PRs |
| Deployment | Read verified deployment information |

MCP tool calls must validate identity, project authorization, repository access and permitted operations.

Agents must never receive unrestricted access to all tools.

---

# PART 6 — DATABASE DESIGN

## 7. Database Strategy

PostgreSQL will be the primary relational database.

Better Auth manages authentication-related tables.

CodeRobo manages its own domain tables.

For the MVP, both can use the same PostgreSQL database with logically separated table ownership and migration responsibilities.

CodeRobo must not duplicate Better Auth password hashes or sessions.

## 7.1 Better Auth Tables

Managed through Better Auth:
- User.
- Session.
- Account.
- Verification.
- Additional enabled authentication feature tables.

Use the exact schema and migrations supported by the chosen Better Auth version.

## 7.2 CodeRobo Domain Tables

Core tables:

1. user_profiles
2. workspaces
3. workspace_members
4. projects
5. project_members
6. invitations
7. access_requests
8. repository_connections
9. feedback
10. feedback_attachments
11. feedback_comments
12. feedback_ai_analysis
13. implementation_plans
14. ai_executions
15. execution_logs
16. code_review_findings
17. pull_requests
18. deployments
19. notifications
20. audit_logs
21. webhook_events

## 7.3 Core Relationships

```text
User
 |
 +---- User Profile
 |
 +---- Workspace Memberships
 |
 +---- Project Memberships
 |
 +---- Invitations

Workspace
 |
 +---- Workspace Members
 |
 +---- Projects
         |
         +---- Project Members
         |
         +---- Repositories
         |
         +---- Feedback
                 |
                 +---- AI Analysis
                 |
                 +---- Implementation Plans
                         |
                         +---- AI Executions
                                 |
                                 +---- Execution Logs
                                 |
                                 +---- Pull Requests
                                         |
                                         +---- Code Reviews
                                         |
                                         +---- Deployments
```

## 7.4 Database Standards

- UUID primary keys.
- Foreign key constraints.
- Unique constraints for memberships.
- Index frequently queried columns.
- Use UTC timestamps.
- Use database transactions for multi-record business operations.
- Use optimistic locking for concurrently edited resources.
- Use pagination for large datasets.
- Avoid unnecessary data duplication.
- Store AI outputs in versioned records where appropriate.
- Define retention policies for execution logs and temporary artifacts.

---

# PART 7 — API DESIGN

## 8. API Standards

Base URL:

```text
/api/v1
```

Standards:
- REST conventions.
- JSON request and response.
- DTO-based API contracts.
- Bean Validation.
- Consistent error responses.
- Pagination.
- Authentication through trusted BFF requests.
- Server-side authorization.

Example error:

```json
{
  "code": "PROJECT_ACCESS_DENIED",
  "message": "You do not have access to this project.",
  "timestamp": "2026-12-07T10:00:00Z"
}
```

## 8.1 Workspace APIs

| Method | Endpoint |
|---|---|
| POST | /workspaces |
| GET | /workspaces |
| GET | /workspaces/{id} |
| PATCH | /workspaces/{id} |
| GET | /workspaces/{id}/members |

## 8.2 Project APIs

| Method | Endpoint |
|---|---|
| POST | /workspaces/{id}/projects |
| GET | /projects |
| GET | /projects/{id} |
| PATCH | /projects/{id} |
| GET | /projects/{id}/members |

## 8.3 Invitation and Access APIs

| Method | Endpoint |
|---|---|
| POST | /projects/{id}/invitations |
| GET | /invitations/{token} |
| POST | /invitations/{token}/accept |
| POST | /projects/{id}/access-requests |
| GET | /projects/{id}/access-requests |
| POST | /access-requests/{id}/approve |
| POST | /access-requests/{id}/reject |

## 8.4 Repository APIs

| Method | Endpoint |
|---|---|
| POST | /projects/{id}/repositories |
| GET | /projects/{id}/repositories |
| GET | /repositories/{id} |
| DELETE | /repositories/{id} |

## 8.5 Feedback APIs

| Method | Endpoint |
|---|---|
| POST | /projects/{id}/feedback |
| GET | /projects/{id}/feedback |
| GET | /feedback/{id} |
| PATCH | /feedback/{id} |
| POST | /feedback/{id}/comments |
| POST | /feedback/{id}/triage |
| POST | /feedback/{id}/clarifications |

## 8.6 Planning APIs

| Method | Endpoint |
|---|---|
| POST | /feedback/{id}/plans |
| GET | /plans/{id} |
| POST | /plans/{id}/approve |
| POST | /plans/{id}/reject |
| GET | /plans/{id}/versions |

## 8.7 Execution APIs

| Method | Endpoint |
|---|---|
| POST | /plans/{id}/executions |
| GET | /executions/{id} |
| GET | /executions/{id}/logs |
| POST | /executions/{id}/cancel |
| POST | /executions/{id}/retry |

## 8.8 Editor APIs

| Method | Endpoint |
|---|---|
| GET | /executions/{id}/files |
| GET | /executions/{id}/files/content |
| PUT | /executions/{id}/files/content |
| GET | /executions/{id}/diff |

## 8.9 Pull Request APIs

| Method | Endpoint |
|---|---|
| GET | /projects/{id}/pull-requests |
| GET | /pull-requests/{id} |
| POST | /pull-requests/{id}/review |
| GET | /pull-requests/{id}/reviews |

## 8.10 Deployment APIs

| Method | Endpoint |
|---|---|
| GET | /projects/{id}/deployments |
| GET | /deployments/{id} |
| POST | /webhooks/github |
| POST | /webhooks/deployments |

Webhook routes must be independently authenticated using provider signatures.

---

# PART 8 — AUTHENTICATION AND SECURITY

## 9. Authentication Strategy

MVP authentication uses Better Auth.

Better Auth responsibilities:
- Registration.
- Login.
- Password handling.
- Session management.
- Email verification.
- Enabled authentication features.

CodeRobo responsibilities:
- User profile.
- Workspace roles.
- Project roles.
- Resource-level authorization.

## 9.1 Frontend-to-Backend Authentication

Preferred architecture:

```text
Browser
   |
   v
Next.js Server / BFF
   |
   v
Validate Better Auth Session
   |
   v
Create Short-lived Signed Internal Token
   |
   v
Spring Security
   |
   v
Validate Token and Authorization
```

The internal token must:
- Be signed using a securely managed key.
- Have short expiry.
- Include a trusted subject.
- Include issuer and audience.
- Be validated by Spring Security.
- Never expose signing credentials to the browser.

The backend must not trust user IDs or roles supplied by client requests.

The exact Better Auth integration and token issuance mechanism must be verified through a proof of concept before production implementation.

## 9.2 Authorization

Authorization is enforced on the backend.

Example:

```text
User requests Project A
        |
        v
Validate Identity
        |
        v
Check Project Membership
        |
        v
Check Required Permission
        |
        v
Allow or Deny
```

Every protected endpoint must verify resource ownership and project access.

## 9.3 Security Requirements

- Secure cookies.
- CSRF protection where applicable.
- Rate limiting.
- Input validation.
- Output encoding.
- Secure credential storage.
- Webhook signature verification.
- Project-level access isolation.
- Audit logging.
- Restricted AI tools.
- Execution sandboxing.
- No production credentials in execution workspaces.
- No secrets in prompts or logs.

---

# PART 9 — FRONTEND DESIGN

## 10. Frontend Architecture

Frontend uses Next.js App Router with TypeScript.

The application will separate:
- Public marketing pages.
- Authentication pages.
- Authenticated workspace application.
- Shared components.
- Feature-specific modules.

## 10.1 Frontend Folder Structure

```text
frontend/
  src/

    app/

      (marketing)/
        page.tsx
        product/
        how-it-works/
        security/

      (auth)/
        login/
        signup/
        verify-email/
        accept-invitation/

      (onboarding)/
        create-workspace/
        request-project-access/

      (workspace)/
        layout.tsx
        dashboard/
        projects/
        feedback/
        ai-workbench/
        code-studio/
        pull-requests/
        deployments/
        settings/

    components/

      ui/
      layout/
      navigation/
      forms/
      feedback/
      agents/
      editor/
      charts/
      mascot/

    features/

      authentication/
      workspace/
      project/
      membership/
      invitation/
      repository/
      feedback/
      triage/
      planning/
      execution/
      editor/
      pull-request/
      deployment/
      notification/

    lib/

      auth/
      api/
      validation/
      utils/
      constants/

    hooks/
    providers/
    types/
    styles/
```

## 10.2 State Management

TanStack Query:
- Server data.
- API caching.
- Background refetch.
- Mutation management.
- Pagination.

React state:
- Dialog state.
- Sidebar state.
- Tabs.
- Local component interactions.

Forms:
- React Hook Form.
- Zod validation.

The frontend must not duplicate backend business rules as its source of truth.

## 10.3 Data Fetching Strategy

- Use server-side rendering where it benefits public pages and initial page loads.
- Use server-side session validation for protected routes.
- Use TanStack Query for interactive authenticated application data.
- Keep authentication cookies HTTP-only.
- Avoid storing session secrets in localStorage.
- Invalidate or refresh relevant queries after mutations.

---

# PART 10 — FRONTEND DESIGN SYSTEM

## 11. Visual Identity

**Brand:** CodeRobo  
**Mascot:** Robo  
**Design personality:** Premium Industrial AI  
**Navigation:** Sidebar  
**Theme:** Light and Dark  
**Primary accent:** Champagne Gold

### 11.1 Dark Theme

```css
--background: #111416;
--foreground: #F1F1EE;

--card: #1A1D20;
--card-foreground: #F1F1EE;

--primary: #B99A62;
--primary-foreground: #171717;

--secondary: #282C2F;
--muted: #222629;
--muted-foreground: #9A9D9E;

--border: #34383A;
--ring: #B99A62;
```

### 11.2 Light Theme

```css
--background: #F6F5F1;
--foreground: #252724;

--card: #FFFFFF;
--card-foreground: #252724;

--primary: #967746;
--primary-foreground: #FFFFFF;

--secondary: #E9E7E1;
--muted: #EFEEE9;
--muted-foreground: #727570;

--border: #E1DFD7;
--ring: #967746;
```

All colors must be mapped to semantic theme tokens.

Avoid hardcoding theme-specific colors inside reusable components.

## 11.3 Typography

Recommended typography:
- Primary: Inter.
- Technical/editorial: JetBrains Mono.

Hierarchy:
- Page title: 28–32px.
- Section title: 20–24px.
- Card title: 15–17px.
- Body: 14–16px.
- Metadata: 12–13px.

Use consistent spacing and readable contrast.

## 11.4 Component Foundation

Use shadcn/ui components:

- Button.
- Card.
- Badge.
- Input.
- Textarea.
- Select.
- Dropdown Menu.
- Dialog.
- Sheet.
- Tabs.
- Table.
- Tooltip.
- Popover.
- Command.
- Progress.
- Skeleton.
- Alert.
- Form.

Create CodeRobo-specific wrappers for components that require consistent product styling.

---

# PART 11 — ROBO MASCOT AND ANIMATION SYSTEM

## 12. Robo Identity

Robo is the official CodeRobo mascot and contextual AI companion.

Character identity:
- White metallic body.
- Champagne-gold detailing.
- Dark expressive digital face.
- Friendly personality.
- Consistent proportions.
- Consistent visual appearance across animations.

## 12.1 Animation States

| State | Behaviour |
|---|---|
| IDLE | Subtle breathing and blinking |
| WELCOME | Friendly wave |
| THINKING | Hand on chin |
| SCANNING | Focused scanning expression |
| WORKING | Laptop working animation |
| WAITING | Attention-seeking expression |
| SUCCESS | Thumbs-up / celebration |
| ERROR | Concerned expression |
| HELP | Friendly assistant interaction |

## 12.2 Robo Component

```text
RoboAssistant
  |
  +-- RoboCharacter
  |
  +-- RoboAnimation
  |
  +-- RoboMessage
  |
  +-- RoboAction
  |
  +-- RoboDismiss
```

Example conceptual usage:

```tsx
<RoboAssistant
  state="working"
  message="Implementing the approved plan"
  dismissible
/>
```

The animation state must come from actual application state, not randomly selected decorative effects.

## 12.3 Animation Technology

- Framer Motion for UI transitions.
- Lottie or optimized animated assets for Robo.
- CSS for subtle decorative motion.
- SVG for scalable static illustrations.

Avoid large continuously running animations.

Respect `prefers-reduced-motion`.

---

# PART 12 — SCREEN-BY-SCREEN FRONTEND DESIGN

## 13. Public Landing Page

Route:

```text
/
```

Purpose:
Explain CodeRobo and convert visitors into users.

Sections:

1. Navigation.
2. Hero section.
3. Product introduction.
4. How CodeRobo works.
5. Four AI agents.
6. Developer control and approval.
7. Product dashboard preview.
8. Integrations.
9. Security.
10. Final CTA.
11. Footer.

Hero headline:

"From customer feedback to production-ready code."

Supporting message:

"Your AI engineering team handles the repetitive work. Your developers stay in control."

CTA:
- Get Started.
- Explore Platform.

Robo appears as the main brand illustration, with subtle interactive animation.

The landing page must be responsive, accessible and performance optimized.

## 14. Authentication Screens

Routes:

```text
/login
/signup
/verify-email
/accept-invitation
```

Login:
- Email.
- Password.
- Sign in.
- Forgot password.
- Signup link.

Customer signup:
- Name.
- Work email.
- Password.
- Confirm password.
- Email verification.

Developer onboarding:
- Invitation validation.
- Existing account login or new account registration.
- Invitation acceptance.

There is no role selector on the login page.

## 15. Workspace Onboarding

Route:

```text
/onboarding/create-workspace
```

First workspace owner:
1. Registers.
2. Verifies email.
3. Creates workspace.
4. Becomes WORKSPACE_OWNER.

Customers:
1. Register.
2. Search project or use access link.
3. Submit project access request.
4. Wait for approval.

## 16. Command Center

Route:

```text
/workspaces/{workspaceId}/dashboard
```

Purpose:
Give users a concise overview of engineering activity.

Components:
- Workspace selector.
- Project summary.
- Feedback overview.
- Active AI jobs.
- Agent status.
- Recent activity.
- Pending approvals.
- Deployment summary.
- Contextual Robo.

Dashboard should show role-appropriate information.

Avoid excessive metrics and unnecessary charts.

## 17. Projects

Routes:

```text
/projects
/projects/{projectId}
```

Project overview:
- Project information.
- Repository connections.
- Members.
- Feedback summary.
- Active AI executions.
- Pull requests.
- Deployment history.

Project settings:
- General settings.
- Repositories.
- Members.
- Access requests.
- Integrations.

## 18. Feedback Hub

Routes:

```text
/projects/{projectId}/feedback
/feedback/{feedbackId}
```

Customer experience:
- Submit feedback.
- Upload attachments.
- View own submissions.
- Add clarification.
- Track progress.

Developer experience:
- Feedback inbox.
- Filters.
- Priority.
- Feedback details.
- AI triage summary.
- Duplicate suggestions.
- Clarification questions.
- Status history.

## 19. AI Workbench

Routes:

```text
/projects/{projectId}/ai-workbench
/plans/{planId}
```

The central AI engineering workspace.

Main areas:

1. AI Agent Overview.
2. Triage Analysis.
3. Planning Agent.
4. Implementation Plan.
5. Plan Approval.
6. Execution Progress.
7. Execution Logs.
8. Review Findings.

Developer must see exactly what will be implemented before approving the plan.

## 20. Code Studio

Routes:

```text
/executions/{executionId}/editor
```

Layout:

```text
+------------------------------------------------------+
| Project / Repository / Branch / Execution Status     |
+------------------------------------------------------+
| File Explorer | Monaco Editor       | AI Summary     |
|               |                     |                |
|               |                     | Execution Logs |
+------------------------------------------------------+
| Diff Viewer / Changes / Tests                        |
+------------------------------------------------------+
```

Features:
- File explorer.
- Monaco Editor.
- File search.
- Code editing.
- Diff viewer.
- Execution logs.
- Test results.
- Developer changes.
- Save changes.

All edits must be validated by the backend and restricted to the authorized execution workspace.

## 21. Pull Requests

Routes:

```text
/projects/{projectId}/pull-requests
/pull-requests/{pullRequestId}
```

Features:
- PR list.
- PR details.
- Code changes.
- AI review findings.
- Review severity.
- Test status.
- GitHub link.
- Merge status.

Merging is performed through GitHub with human authorization.

## 22. Deployments

Routes:

```text
/projects/{projectId}/deployments
/deployments/{deploymentId}
```

Features:
- Deployment history.
- Environment.
- Commit reference.
- CI/CD status.
- Deployment time.
- Failure details.
- Associated PR.

Only verified provider events update deployment status.

## 23. Settings

Sections:

- Profile.
- Workspace.
- Workspace members.
- Projects.
- Project members.
- Invitations.
- Repository integrations.
- GitHub integration.
- Notification preferences.
- Appearance.
- Account security.

Users only see settings they are authorized to manage.

---

# PART 13 — ASYNCHRONOUS WORKFLOWS

## 24. Background Job Architecture

AI triage, planning, execution and code review must run asynchronously.

The backend creates persistent jobs and returns a job identifier.

Example:

```text
POST /feedback/{id}/triage
        |
        v
Create Persistent Job
        |
        v
Return Job ID
        |
        v
Background Processing
        |
        v
Persist Progress
        |
        v
Frontend Polling / SSE
        |
        v
Display Updated Status
```

Initial MVP can use persistent job records with a controlled background worker.

A durable job queue can be introduced as execution volume grows.

Job state must survive backend restarts.

## 24.1 Job Statuses

- PENDING
- RUNNING
- WAITING_FOR_APPROVAL
- COMPLETED
- FAILED
- CANCELLED

Every job must have:
- Job ID.
- Resource reference.
- Initiating user.
- Project.
- Status.
- Created timestamp.
- Started timestamp.
- Completed timestamp.
- Error information where applicable.

---

# PART 14 — FRONTEND AND BACKEND INTEGRATION

## 25. API Integration

Frontend uses a centralized API client.

Responsibilities:
- Attach trusted authentication context through the BFF.
- Handle errors consistently.
- Handle pagination.
- Handle request cancellation.
- Avoid duplicated API logic.

Suggested structure:

```text
lib/
  api/
    client.ts
    endpoints/
    errors.ts
    query-keys.ts
```

The browser should not receive internal signing keys or privileged integration credentials.

## 25.1 API Response

Success:

```json
{
  "data": {
    "id": "resource-id",
    "status": "COMPLETED"
  },
  "meta": {
    "requestId": "request-id"
  }
}
```

Paginated response:

```json
{
  "data": [],
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  }
}
```

Errors must use consistent codes and user-safe messages.

## 25.2 Loading, Error and Empty States

Every major screen must support:
- Initial loading.
- Background refresh.
- Empty results.
- Validation errors.
- Permission errors.
- Network errors.
- Retry actions.
- Partial data where appropriate.

Skeleton components should be reused.

---

# PART 15 — SECURITY AND RELIABILITY

## 26. Security Boundaries

### Frontend
- No privileged secrets.
- Secure session handling.
- Protected routes.
- Input validation.
- Safe rendering.
- Reduced exposure of sensitive data.

### Backend
- Identity validation.
- Authorization.
- Resource ownership checks.
- Transaction boundaries.
- Rate limits.
- Audit events.
- Secure exception handling.

### AI Execution
- Isolated workspaces.
- Restricted filesystem.
- Restricted network.
- Limited CPU and memory.
- Timeouts.
- Tool permissions.
- No production access.
- Explicit developer approval.

### Integrations
- Secure GitHub installation.
- Webhook signature verification.
- Secret rotation.
- Idempotent event processing.
- Least-privilege permissions.

## 26.1 Reliability

The platform must handle:
- OpenAI failures.
- GitHub rate limits.
- Repository access failures.
- Execution timeouts.
- Test failures.
- Duplicate webhooks.
- Background worker restarts.
- Database transaction failures.

Important operations must be retry-safe.

Never report an operation as successful if the external system has not confirmed it.

---

# PART 16 — TESTING STRATEGY

## 27. Backend Testing

- Unit tests with JUnit 5.
- Mockito for service dependencies.
- Spring Boot integration tests.
- Testcontainers for PostgreSQL integration.
- API security tests.
- Authorization tests.
- Transaction tests.
- Webhook signature tests.
- AI output validation tests.
- MCP tool authorization tests.

Critical cases:
- Customer cannot access another customer's feedback.
- Developer cannot access unauthorized projects.
- Unapproved plans cannot start execution.
- AI cannot merge a PR.
- Invalid webhook signatures are rejected.
- Duplicate webhook events do not create duplicate deployments.

## 27.1 Frontend Testing

- Component tests with React Testing Library.
- Unit tests with Vitest.
- End-to-end tests with Playwright.
- Form validation tests.
- Theme tests.
- Accessibility tests.
- Responsive layout tests.
- Role-based navigation tests.
- AI execution state tests.

## 27.2 End-to-End Workflow

Test the complete journey:

1. Workspace Owner signs up.
2. Owner creates workspace.
3. Owner creates project.
4. Project Admin connects repository.
5. Developer joins through invitation.
6. Customer registers.
7. Customer requests project access.
8. Admin approves access.
9. Customer submits feedback.
10. Triage Agent analyzes feedback.
11. Planning Agent generates a plan.
12. Developer approves the plan.
13. Implementation Agent executes changes.
14. Developer edits and reviews code.
15. CodeRobo creates GitHub PR.
16. Review Agent inspects PR.
17. Developer merges through GitHub.
18. Verified CI/CD event updates deployment status.
19. Customer sees the final status.

---

# PART 17 — DEPLOYMENT AND ENVIRONMENTS

## 28. Environments

- Local Development.
- Testing.
- Staging.
- Production.

Each environment must use independent credentials and configuration.

## 28.1 Configuration

Frontend environment:
- Backend/BFF configuration.
- Better Auth configuration.
- Public application URL.
- Non-secret public feature flags.

Backend environment:
- PostgreSQL connection.
- Token verification configuration.
- OpenAI credentials.
- GitHub App credentials.
- Webhook secrets.
- Execution provider configuration.

Secrets must be injected through a secure environment or secret manager.

## 28.2 Observability

- Structured logs.
- Request IDs.
- Job IDs.
- Agent execution IDs.
- Error tracking.
- Metrics.
- Health endpoints.
- Audit history.

Avoid logging passwords, session cookies, tokens, secrets or sensitive repository contents.

---

# PART 18 — IMPLEMENTATION ROADMAP

## 29. Phase 1: Foundation

Backend:
- Spring Boot project.
- PostgreSQL.
- Flyway.
- Better Auth integration.
- BFF-to-Spring Security proof of concept.
- User profile.
- Workspace.
- Project.
- Membership.

Frontend:
- Next.js setup.
- TypeScript.
- Tailwind.
- shadcn/ui.
- Theme tokens.
- Light/dark theme.
- Sidebar.
- Header.
- Responsive shell.

## Phase 2: Authentication and Onboarding

Backend:
- Workspace creation.
- Invitation APIs.
- Customer access requests.
- Role and permission enforcement.

Frontend:
- Login.
- Signup.
- Workspace onboarding.
- Invitation acceptance.
- Access request screens.

## Phase 3: Repository and Feedback

Backend:
- GitHub integration.
- Repository management.
- Feedback APIs.
- Attachment handling.

Frontend:
- Projects.
- Repository settings.
- Feedback Hub.
- Feedback details.
- Customer dashboard.

## Phase 4: AI Triage and Planning

Backend:
- AI orchestrator.
- Triage Agent.
- Planning Agent.
- Persistent jobs.
- Approval workflow.

Frontend:
- AI Workbench.
- Triage analysis.
- Planning view.
- Approval controls.
- Agent status UI.

## Phase 5: AI Implementation

Backend:
- Isolated execution environment.
- Branch creation.
- Implementation Agent.
- Execution tracking.
- MCP tools.
- Log persistence.

Frontend:
- Code Studio.
- Monaco Editor.
- Diff viewer.
- Execution logs.
- Robo contextual states.

## Phase 6: Pull Requests and Reviews

Backend:
- PR creation.
- GitHub synchronization.
- Review Agent.
- Review findings.

Frontend:
- PR dashboard.
- PR details.
- AI review display.
- Human review workflow.

## Phase 7: Deployment and Notifications

Backend:
- Webhook integration.
- Deployment tracking.
- Notification service.
- Audit history.

Frontend:
- Deployment dashboard.
- Deployment details.
- Notifications.
- Final customer status.

---

# PART 19 — ACCEPTANCE CRITERIA

## 30. MVP Completion Criteria

The MVP is ready when:

1. Users can register and authenticate securely.
2. Workspace Owner can create a workspace.
3. Workspace can contain multiple projects.
4. Each project can contain multiple repositories.
5. Developers can join through invitations.
6. Customers can request project access.
7. Project Admin can approve or reject access.
8. Users cannot access unauthorized projects.
9. Customers can submit feedback.
10. AI can analyze feedback.
11. AI can generate implementation plans.
12. Developers can approve or reject plans.
13. Approved plans can trigger isolated AI implementation.
14. Developers can edit generated code.
15. CodeRobo can create GitHub pull requests.
16. AI can review pull requests.
17. Human approval is required for merge.
18. Verified deployment events update project status.
19. Customers can track their feedback.
20. Important actions are recorded in audit logs.

---

# PART 20 — FINAL ARCHITECTURE DECISIONS

| Area | Final Decision |
|---|---|
| Architecture | Modular Monolith |
| Frontend | Next.js + TypeScript |
| UI | shadcn/ui + Tailwind |
| Animation | Framer Motion |
| State Management | TanStack Query |
| Forms | React Hook Form + Zod |
| Code Editor | Monaco |
| Backend | Java + Spring Boot |
| Security | Better Auth + Spring Security |
| Database | PostgreSQL |
| Migrations | Flyway for domain schema |
| AI | OpenAI |
| Agents | Four specialized agents |
| Tool Integration | MCP |
| Source Control | GitHub App |
| Execution | Isolated cloud workspace |
| Navigation | Persistent sidebar |
| Theme | Light + Dark |
| Branding | Graphite + Ivory + Champagne Gold |
| Mascot | Robo |
| Mascot Behaviour | Context-aware |
| PR Merge | Human-controlled |
| Deployment Tracking | Verified CI/CD events |

---

# FINAL DESIGN PRINCIPLE

CodeRobo should feel like a premium engineering workspace, not a generic admin dashboard.

Its interface should be clean enough for developers to work in every day.

Its AI should be capable enough to perform repetitive engineering tasks.

Its security should be strong enough to protect repositories and execution environments.

Its mascot, Robo, should give the platform a recognizable and friendly personality without distracting from engineering work.

**CodeRobo — Bridge the Gap.**

**AI handles the repetitive work. Developers own the engineering decisions.**

---

**End of CodeRobo Complete Backend & Frontend Software Design Document v1.0**
