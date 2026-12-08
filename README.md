# CodeRobo

Bridge the Gap. Customer feedback becomes a reviewed pull request, with a human approving the plan and the merge.

Product code lives in `frontend/` (Next.js) and `backend/` (Spring Boot). The app currently runs on a local development identity.

## Built

These work against the Spring Boot API and the Next.js screens, using the local development identity.

- [x] App shell: sidebar, header, light and dark theme, marketing pages
- [x] Electric-blue theme, animated Robo mark, favicon, and landing-page motion
- [x] Sign out, which clears the saved workspace and returns to the sign-in page
- [x] Workspace, project, and membership APIs and screens
- [x] Invitations (create, preview, accept) and customer access requests (submit, approve, reject)
- [x] Role checks so a customer only reads their own feedback and staff-only actions stay blocked
- [x] Multiple repository records per project (connect, list, disconnect)
- [x] Feedback: submit, list, detail, comments, clarifications, attachment metadata, CR reference
- [x] Implementation plans: create, versions, approve, reject. Execution is blocked until the plan is approved
- [x] Execution records: start, logs, cancel, retry, tied to an approved plan and a connected repository
- [x] Code studio: file list, save, developer-edit protection, diff API, execution logs
- [x] Pull request list and detail, filled when a signed GitHub webhook arrives
- [x] Deployment list and detail. Status is stored only from a signed deployment webhook, and a duplicate delivery does not create a second row
- [x] Customer feedback status moves to deployed only after that verified event
- [x] Audit rows for plan decisions, execution, repository changes, and deployment ingest
- [x] Robo on the work screens, with state taken from the current record

## Pending

- [ ] Better Auth: real signup, login, email verification, password reset, and sessions. The forms exist; they do not create an account
- [ ] Browser to Next.js to signed internal token, proven end to end. The token signer exists; the app still uses the local development identity
- [ ] Invitation and notification email
- [ ] GitHub App install. Connecting a repo stores owner and name; it does not call GitHub
- [ ] File upload storage. Attachments save a storage key only
- [ ] Feedback Triage agent. "Run triage" creates a job and stops
- [ ] Implementation Planning agent. A person types the plan; nothing generates it
- [ ] Background workers that pick up triage, plan, execution, and review jobs
- [ ] Isolated cloud workspace, branch creation, and the Code Implementation agent
- [ ] MCP tools with per-agent permissions
- [ ] Monaco editor and an in-app diff view. The studio is a plain text area, and the diff API is not shown
- [ ] Creating a GitHub pull request from an execution
- [ ] Code Review agent. "Request review" creates a job; findings are never written
- [ ] Human merge stays in GitHub. CodeRobo does not merge, and there is no merge-approval workflow beyond that
- [ ] Notification inbox. Clarification and deployment notices are saved, with no screen to read them
- [ ] Audit history screen
- [ ] The acceptance-test set: unauthorized access, unapproved execution, invalid webhook signature, duplicate deployment, and the full signup-to-deployed journey

The next slice is authentication: Better Auth, then the internal token, then replace the local development identity.
