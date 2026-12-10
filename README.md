# CodeRobo

Bridge the Gap. Customer feedback becomes a reviewed pull request, with a human approving the plan and the merge.

Product code lives in `frontend/` (Next.js) and `backend/` (Spring Boot). Authentication uses Better Auth sessions; the Next.js API proxy signs short-lived tokens for the backend.

## Built

These work against the Spring Boot API and the Next.js screens, using Better Auth identities.

### Verified in the browser

Exercised by hand in the running app (signup through a queued execution).

- [x] App shell: header, workspace selector, light and dark theme, marketing pages, sign out
- [x] Invitation emails: creating an invitation emails the accept link through Resend from the backend. The accept page previews it, and accepting as an existing member returns 409
- [x] Clarification notification: a developer's clarification request saves a notification and emails the submitter
- [x] Better Auth email/password signup, email verification, password reset, and login, with verification and reset emails sent through Resend
- [x] Unverified accounts cannot sign in, and signed-out visitors are redirected to `/login`
- [x] Next.js API proxy validates the session and signs a short-lived internal token. The backend returns 401 without a valid token
- [x] Workspace creation (creator becomes owner) and project creation
- [x] Repository record per project (connect, list). It stores owner and name only
- [x] Feedback: submit with a CR reference, list, detail, comments
- [x] Implementation plans: written by a person, saved for review, approve. Execution returns 409 until the plan is approved
- [x] Execution record: created from an approved plan and a connected repository, with a queued log entry. It stays `PENDING`
- [x] Signed webhooks: GitHub and deployment endpoints return 401 for a missing or invalid signature

### Built, not yet verified in the browser

Implemented in the backend or screens and covered by backend tests only, or not exercised yet.

- [ ] GitHub App install: the project page starts the install, GitHub redirects to `/github/callback`, and the backend verifies the installation, lists the repositories the app can reach, checks the connected repository and its default branch on GitHub, and reports missing app permissions. Needs a real GitHub App (see below). Without any installation, connecting a repository still only records owner and name
- [ ] Accepting an invitation as a new member (granting the role), and customer access requests (submit, approve, reject). Deployment and access-approved notification emails are sent by the same code path but not exercised yet
- [ ] Role checks so a customer only reads their own feedback and staff-only actions stay blocked
- [ ] Reject plan, plan versions, execution cancel and retry
- [ ] Attachment metadata and "Run triage"
- [ ] Code studio: file list, save, developer-edit protection, diff API, execution logs
- [ ] Pull request list and detail, filled when a valid signed GitHub webhook arrives
- [ ] Deployment list and detail from a valid signed deployment webhook, with a duplicate delivery creating no second row
- [ ] Customer feedback status moves to deployed only after that verified event
- [ ] Audit rows for plan decisions, execution, repository changes, and deployment ingest
- [ ] Robo on the work screens, with state taken from the current record

## Not yet implemented

- [ ] File upload storage. Attachments save a storage key only
- [ ] Implementation Planning agent. A person types the plan; nothing generates it
- [ ] Durable workers for planning, execution, and code-review jobs. Triage runs asynchronously in-process; pending jobs are not recovered after a restart
- [ ] Isolated cloud workspace, branch creation, and the Code Implementation agent
- [ ] Monaco editor and an in-app diff view. The studio is a plain text area, and the diff API is not shown
- [ ] Creating a GitHub pull request from an execution
- [ ] Code Review agent. "Request review" creates a job; no worker processes it or writes findings
- [ ] Human merge stays in GitHub. CodeRobo does not merge, and there is no merge-approval workflow beyond that
- [ ] Notification inbox. Notices are saved and emailed, with no screen to read them in the app
- [ ] Audit history screen
- [ ] Automated browser-level end-to-end coverage of the full signup-to-deployed journey. The frontend has no test suite, and `npm run lint` currently reports two errors (`theme-toggle.tsx`, `selection.tsx`)

### GitHub App setup

1. On GitHub open Settings > Developer settings > GitHub Apps > New GitHub App.
2. Set the Setup URL to `http://localhost:3000/github/callback` and tick "Redirect on update". Leave the webhook off for now, or point it at the backend `/api/v1/webhooks/github` with `CODEROBO_GITHUB_WEBHOOK_SECRET` as the secret.
3. Repository permissions: Contents read and write, Pull requests read and write, Metadata read.
4. Create the app, then generate a private key (a `.pem` file).
5. In `backend/.env` set `GITHUB_APP_ID`, `GITHUB_APP_SLUG` (the name in the app URL, `github.com/apps/<slug>`), and `GITHUB_APP_PRIVATE_KEY` (the PEM text; `\n` escapes on a single line are accepted).
6. Restart the backend, open a project, and click "Install GitHub App". Only a project admin or workspace owner or admin can start the install.

## Known issues

- Inviting an email that is already a project member still sends the email; the error only appears when accepting
- Executions stay `PENDING` because no worker picks them up, so the code studio has no files, diff, or pull request to show
- Backend `ProductApiTest` fails (expected `COMPLETED`, got `PENDING`)
- After verifying an email, the user is not signed in automatically even though `autoSignInAfterVerification` is on
- The first sign-in after signup returned "Invalid email or password" for a freshly created account; a password reset fixed it
- The feedback form defaults the type to "Bug report" while the dropdown lists "Feature request" first
- In development, signed-out redirects log a Next.js "instant validation" warning. The redirect itself works

## Local authentication setup

Authentication and the Spring Boot API share the PostgreSQL database configured by `backend/docker-compose.yml`.

Use `frontend/.env.local` for frontend settings and `backend/.env` for backend settings. Set `CODEROBO_INTERNAL_TOKEN_SECRET` to the same random value of at least 32 characters in both; the backend rejects API requests without a valid signed token.

1. Start PostgreSQL.
2. In `frontend/.env.local`, set `BETTER_AUTH_DATABASE_URL=postgres://coderobo:coderobo@localhost:5432/coderobo`, `BETTER_AUTH_URL=http://localhost:3000`, and a `BETTER_AUTH_SECRET` of at least 32 characters.
3. Start the backend once so Flyway creates the `coderobo_auth` schema.
4. From `frontend/`, run `npm run auth:migrate` to create Better Auth's tables, then run `npm run dev`.

Verification and password-reset emails are sent through the Resend API. Set `RESEND_API_KEY` to a Resend API key and `AUTH_EMAIL_FROM` to an address on a verified Resend domain in `frontend/.env.local`. During local development only, if `RESEND_API_KEY` is not set, the links are printed to the frontend server output. Production requires both variables.

The backend sends invitation and notification emails the same way. Set `RESEND_API_KEY`, `AUTH_EMAIL_FROM` and `APP_BASE_URL` (default `http://localhost:3000`, used in invitation links) in `backend/.env`. Without `RESEND_API_KEY` the backend only logs the email. Delivery failures are logged and never fail the request.

Without a verified domain, Resend only delivers from `onboarding@resend.dev` (the local default) to the email address of your Resend account. Do not use a placeholder such as `no-reply@yourdomain.com` for `AUTH_EMAIL_FROM`; Resend rejects it with a 403.

If `BETTER_AUTH_DATABASE_URL` points to a remote database such as Neon, start the frontend with `NODE_OPTIONS="--network-family-autoselection-attempt-timeout=5000" npm run dev`. Node 22's default 250 ms connect attempt timeout is shorter than the round trip to a distant host and fails with `ETIMEDOUT`.
