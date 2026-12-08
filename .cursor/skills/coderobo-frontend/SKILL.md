---
name: coderobo-frontend
description: >-
  Implements the CodeRobo Next.js App Router UI: folders, TanStack Query, theme
  tokens, shadcn/ui, Robo, and the approved screens. Use when building or
  changing pages, layout, sidebar, theme, forms, the mascot, or a named
  CodeRobo screen.
---

# CodeRobo frontend

Follow `coderobo-design`. Screen and token text is [design.md](../coderobo-design/design.md) PART 9 through PART 12. Put product UI in `frontend/`. Do not add CodeRobo screens to the legacy Vite app.

The frontend renders, navigates, and displays API data. It is not the authority for permissions or business rules. Hide what the user cannot do; the API still enforces it (`coderobo-api`, `coderobo-security`).

## Stack

Next.js App Router, TypeScript, React, Tailwind, shadcn/ui, Framer Motion, Lucide, TanStack Query, React Hook Form, Zod, Monaco, Recharts.

## Folders

```text
frontend/src/
  app/
    (marketing)/          page.tsx, product/, how-it-works/, security/
    (auth)/               login/, signup/, verify-email/, accept-invitation/
    (onboarding)/         create-workspace/, request-project-access/
    (workspace)/          layout.tsx plus the routes below
  components/{ui,layout,navigation,forms,feedback,agents,editor,charts,mascot}
  features/{authentication,workspace,project,membership,invitation,repository,feedback,triage,planning,execution,editor,pull-request,deployment,notification}
  lib/{auth,api,validation,utils,constants}
  hooks/  providers/  types/  styles/
```

API access goes through `lib/api/` (`client.ts`, `endpoints/`, `errors.ts`, `query-keys.ts`). TanStack Query owns server data, cache, refetch, mutations, and pagination. React state owns dialogs, sidebar, tabs, and local interaction. Do not mirror backend rules in the client as the source of truth.

Protected routes validate the session on the server. Cookies are HTTP-only. Do not put session secrets in localStorage. Invalidate query keys after mutations.

Public pages may use server rendering. The authenticated app uses TanStack Query.

## Shell

Persistent sidebar and header. Light and dark themes. Responsive. Semantic tokens only. Do not hardcode theme colors in reusable components.

Brand: CodeRobo. Personality: premium industrial AI. Accent: champagne gold. Type: Inter for UI, JetBrains Mono for code. Page title 28–32px, section 20–24px, card title 15–17px, body 14–16px, metadata 12–13px.

Dark:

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

Light:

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

shadcn/ui: Button, Card, Badge, Input, Textarea, Select, Dropdown Menu, Dialog, Sheet, Tabs, Table, Tooltip, Popover, Command, Progress, Skeleton, Alert, Form. Wrap product-specific styling instead of restyling primitives ad hoc.

Every major screen: initial loading, background refresh, empty, validation, permission, network, and retry. Reuse skeletons. Show partial data when the API returns it.

## Robo

Robo is the mascot: white metallic body, champagne-gold detail, dark digital face, stable proportions. State comes from real application state.

| State | Behaviour |
| --- | --- |
| IDLE | Subtle breathing and blinking |
| WELCOME | Friendly wave |
| THINKING | Hand on chin |
| SCANNING | Focused scanning expression |
| WORKING | Laptop working animation |
| WAITING | Attention-seeking expression |
| SUCCESS | Thumbs-up / celebration |
| ERROR | Concerned expression |
| HELP | Friendly assistant interaction |

Compose `RoboAssistant` from `RoboCharacter`, `RoboAnimation`, `RoboMessage`, `RoboAction`, and `RoboDismiss`. Framer Motion for UI transitions. Lottie or optimized assets for Robo. CSS for small motion. SVG for static art. Honor `prefers-reduced-motion`. Avoid large always-on animation.

## Routes

| Screen | Route | Build |
| --- | --- | --- |
| Landing | `/` | Nav, hero, product, how it works, four agents, developer control, dashboard preview, integrations, security, CTA, footer. Hero: "From customer feedback to production-ready code." Support: "Your AI engineering team handles the repetitive work. Your developers stay in control." CTAs: Get Started, Explore Platform. |
| Auth | `/login`, `/signup`, `/verify-email`, `/accept-invitation` | Login: email, password, sign in, forgot password, signup link. Customer signup: name, work email, password, confirm password, then email verification. No role picker on login. Invitation: validate, then log in or register, then accept. |
| Onboarding | `/onboarding/create-workspace` | Owner registers, verifies email, creates a workspace, becomes `WORKSPACE_OWNER`. Customer path: register, find a project or open an access link, request access, wait. |
| Command center | `/workspaces/{workspaceId}/dashboard` | Workspace switcher, project summary, feedback, active AI jobs, agent status, recent activity, pending approvals, deployments, Robo. Role-appropriate. Few charts. |
| Projects | `/projects`, `/projects/{projectId}` | Overview: info, repositories, members, feedback summary, executions, pull requests, deployments. Settings: general, repositories, members, access requests, integrations. |
| Feedback | `/projects/{projectId}/feedback`, `/feedback/{feedbackId}` | Customer: submit, attach, see own items, clarify, track progress. Developer: inbox, filters, priority, triage summary, duplicates, questions, history. Customer copy uses `coderobo-feedback` labels. |
| AI workbench | `/projects/{projectId}/ai-workbench`, `/plans/{planId}` | Agent overview, triage, planning, the plan, approval, execution progress, logs, review findings. Show the plan before approval. |
| Code studio | `/executions/{executionId}/editor` | File explorer, Monaco, search, edit, diff, logs, tests, save. Backend validates every edit. |
| Pull requests | `/projects/{projectId}/pull-requests`, `/pull-requests/{pullRequestId}` | List, detail, diff, AI findings, severity, tests, GitHub link, merge status. Merge happens in GitHub. |
| Deployments | `/projects/{projectId}/deployments`, `/deployments/{deploymentId}` | History, environment, commit, CI/CD status, time, failure, related PR. Status only from verified events. |
| Settings | Profile, workspace, members, projects, invitations, repositories, GitHub, notifications, appearance, account security | Show only sections that role can manage. |

There is no role selector that lets a user grant themselves access. Membership comes from workspace creation, invitation acceptance, or an approved access request.

Build the shell in phase 1, auth and onboarding screens in phase 2, then projects and feedback, workbench, code studio, pull requests, and deployments in that order.
