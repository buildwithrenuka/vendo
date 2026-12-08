---
name: coderobo-github
description: >-
  Implements CodeRobo GitHub repositories, pull requests, AI review, human
  merge approval, webhooks, and CI/CD deployment tracking. Use when connecting
  repositories, creating branches or pull requests, reviewing generated code,
  merging, handling GitHub webhooks, or showing deployment status and history.
---

# CodeRobo GitHub and deployment

Follow the product skill `coderobo` and [the PRD](../coderobo/prd.md) sections 3, 11, and 12.

## Repositories

A project can connect to multiple GitHub repositories. Developers configure repository access. Keep project context and per-repository context.

GitHub integration supports branch creation, code changes, pull requests, and webhooks. Verify webhook signatures before trusting a payload.

## Pull request

Create a pull request only after an approved plan has been implemented (`coderobo-execution`).

The pull request must:

- Reference the original customer feedback ID (for example `CR-1001`).
- Include a change summary and test results.
- Include any developer edits made in the CodeRobo editor.

Then AI reviews the changes against the approved implementation plan and reports potential bugs, missing requirements, and risks.

A human developer must approve the changes before merging.

**AI must never automatically merge a pull request.** Do not add an auto-merge path, even behind a flag, unless the user explicitly changes this rule.

## Deployment

Ingest GitHub Actions or another supported CI/CD pipeline through webhooks.

Deployment statuses:

- Pending Deployment
- Deployment Scheduled
- Deploying
- Deployed
- Deployment Failed

Developers may enter an expected deployment date. That date is not a status.

Actual deployment status and date must come from verified CI/CD events. CodeRobo must never claim a feature is deployed based only on an AI prediction.

MCP deployment tools: get deployment status, get deployment history, get deployment details. They read stored webhook results. They do not invent a deployment.

MCP GitHub tools: create pull request, retrieve pull request details, retrieve review information. They use the same auth, role, and audit rules as the other CodeRobo tools.
