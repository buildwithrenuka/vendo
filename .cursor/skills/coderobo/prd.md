# CodeRobo — Product Requirements Document

**Tagline:** Bridge the Gap.

## 1. Product Overview

CodeRobo is an AI-powered engineering workflow platform that connects customer feedback with software development.

Customers submit feature requests or bug reports. Developers review the feedback, use AI to plan and implement changes, review the generated code, and manage deployment through GitHub integration.

## 2. User Roles

### Customer
- Submit feature requests and bug reports.
- View submitted requests.
- Track progress through business-friendly status updates.
- Receive notifications when requests are updated or deployed.

### Developer
- Manage projects and connected GitHub repositories.
- Review and prioritise customer feedback.
- Send selected feedback to the AI agent.
- Review and approve AI implementation plans.
- Edit AI-generated code inside CodeRobo.
- Review AI-generated pull requests.
- Approve changes before merging.
- Monitor deployment status.

## 3. Project and Repository Management

- A project can connect to multiple GitHub repositories.
- Developers can configure repository access.
- CodeRobo maintains project and repository context.
- GitHub integration supports branch creation, code changes, pull requests and webhooks.

## 4. Customer Feedback

Customers can submit:

- Feature requests.
- Bug reports.

Each submission receives a unique ID, such as CR-1001.

Feedback records include description, category, priority, attachments, submission date and status.

## 5. AI Triage

When feedback is submitted, the AI agent can:

- Classify the feedback.
- Identify potential duplicate requests.
- Suggest priority.
- Summarise the problem.
- Identify missing information.
- Suggest clarification questions.

Developers can review and modify AI suggestions.

## 6. Developer Feedback Inbox

Developers can:
- View all customer feedback.
- Filter by category, priority and status.
- Select a feedback item.
- Send it to CodeRobo AI for implementation.

## 7. AI Implementation Planning

Before coding begins, the AI agent:

1. Analyses the selected feedback.
2. Inspects relevant GitHub repositories.
3. Identifies affected modules and files.
4. Identifies API and database dependencies.
5. Creates an implementation plan.
6. Identifies risks and required tests.

**Mandatory approval:** The developer must review and approve the implementation plan before the AI agent starts coding.

## 8. AI Code Implementation

After plan approval:

- AI creates an isolated working environment in the cloud.
- It retrieves the relevant repository code.
- It creates a dedicated working branch.
- It implements the approved changes.
- It runs relevant tests.
- It reports failures and bounded retry attempts.
- It prepares changes for developer review.

Each execution uses an isolated cloud workspace with restricted permissions. AI cannot directly modify the production environment or merge into the main branch.

## 9. Code Editor Inside CodeRobo

Developers can inspect and edit AI-generated code directly inside CodeRobo.

The interface should support:
- File explorer.
- Code editor.
- Change highlighting and diff view.
- AI-generated change summaries.
- Developer modifications.
- Test execution results.

Developer edits must be preserved and included in the final GitHub changes.

## 10. MCP and AI Agent Integration

CodeRobo will expose controlled MCP tools for agent workflows.

Initial tool groups:

**Feedback tools**
- Create feedback.
- Get feedback details.
- Update feedback status.

**Repository tools**
- List connected repositories.
- Read repository files.
- Inspect branches and changes.

**Planning tools**
- Create implementation plan.
- Retrieve implementation plan.
- Update plan status.

**Development tools**
- Create working branch.
- Read and modify files.
- Run tests.
- Retrieve execution results.

**GitHub tools**
- Create pull request.
- Retrieve pull request details.
- Retrieve review information.

**Deployment tools**
- Get deployment status.
- Get deployment history.
- Get deployment details.

All tools must enforce backend authentication, role-based permissions and audit logging.

## 11. GitHub Pull Request and AI Review

Once implementation is complete:

- CodeRobo creates a GitHub pull request.
- The PR references the original customer feedback.
- It includes a change summary and test results.
- AI reviews the changes against the approved implementation plan.
- AI identifies potential bugs, missing requirements and risks.

A human developer must approve the changes before merging.

**AI must never automatically merge a pull request.**

## 12. Deployment Tracking

CodeRobo integrates with GitHub Actions or another supported CI/CD pipeline.

Deployment events are received through webhooks and processed by the backend.

Deployment statuses:

- Pending Deployment
- Deployment Scheduled
- Deploying
- Deployed
- Deployment Failed

Developers can enter an expected deployment date.

Actual deployment status and date must come from verified CI/CD events. CodeRobo must never claim a feature is deployed based only on an AI prediction.

## 13. Customer Dashboard

Customers see simplified, business-friendly updates.

Example lifecycle:

- Request Submitted
- Under Review
- Accepted
- In Development
- Pending Deployment
- Deployed

Customers do not see internal MCP calls, technical execution logs or raw AI reasoning.

## 14. Developer Dashboard

The developer dashboard includes:

- Engineering Overview
- Feedback Inbox
- AI Execution
- Implementation Plans
- Code Editor
- Pull Requests
- Deployment Monitor
- Project Settings

The AI Execution view provides technical execution details, tool activity, files changed, test results and errors.

## 15. Technology Architecture

**Frontend**
- Next.js
- TypeScript
- Tailwind CSS
- shadcn/ui

**Backend**
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- PostgreSQL

**AI**
- OpenAI
- AI agent orchestration
- MCP tool integration

**External integrations**
- GitHub API
- GitHub webhooks
- GitHub Actions / CI/CD

**Execution infrastructure**
- Cloud-based isolated execution environments
- Restricted container permissions
- Dedicated workspace per execution

## 16. Security and Reliability

- Role-based access control.
- Secure GitHub authentication.
- Repository access restrictions.
- Isolated code execution.
- No direct production access for AI.
- Human approval before merging.
- Execution audit logs.
- Secure webhook verification.
- Error handling and execution limits.

## 17. MVP Scope

The first release should include:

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

## 18. Product Principles

- Human developers remain in control.
- AI must work from approved requirements.
- AI-generated code must be reviewable and editable.
- Every execution must be traceable.
- Customer-facing updates must be understandable.
- Deployment claims must be backed by actual CI/CD events.
- Multiple repositories must be supported per project.
