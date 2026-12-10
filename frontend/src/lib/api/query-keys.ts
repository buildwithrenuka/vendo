export const queryKeys = {
  workspaces: {
    all: ["workspaces"] as const,
    detail: (id: string) => ["workspaces", id] as const,
    members: (id: string) => ["workspaces", id, "members"] as const,
  },
  projects: {
    all: ["projects"] as const,
    detail: (id: string) => ["projects", id] as const,
    members: (id: string) => ["projects", id, "members"] as const,
    invitations: (id: string) => ["projects", id, "invitations"] as const,
    accessRequests: (id: string) => ["projects", id, "access-requests"] as const,
    repositories: (id: string) => ["projects", id, "repositories"] as const,
    github: (id: string) => ["projects", id, "github"] as const,
    feedback: (id: string) => ["projects", id, "feedback"] as const,
    pullRequests: (id: string) => ["projects", id, "pull-requests"] as const,
    deployments: (id: string) => ["projects", id, "deployments"] as const,
  },
  feedback: {
    detail: (id: string) => ["feedback", id] as const,
    triage: (id: string) => ["feedback", id, "triage"] as const,
    analysis: (id: string) => ["feedback", id, "analysis"] as const,
  },
  plans: {
    detail: (id: string) => ["plans", id] as const,
    versions: (id: string) => ["plans", id, "versions"] as const,
  },
  executions: {
    detail: (id: string) => ["executions", id] as const,
    logs: (id: string) => ["executions", id, "logs"] as const,
    files: (id: string) => ["executions", id, "files"] as const,
    diff: (id: string) => ["executions", id, "diff"] as const,
  },
  pullRequests: {
    detail: (id: string) => ["pull-requests", id] as const,
    reviews: (id: string) => ["pull-requests", id, "reviews"] as const,
  },
  deployments: {
    detail: (id: string) => ["deployments", id] as const,
  },
}

export const mutationInvalidations = {
  createWorkspace: [queryKeys.workspaces.all],
  updateWorkspace: (id: string) => [queryKeys.workspaces.all, queryKeys.workspaces.detail(id)],
  createProject: [queryKeys.projects.all],
  updateProject: (id: string) => [queryKeys.projects.all, queryKeys.projects.detail(id)],
  acceptInvitation: [queryKeys.projects.all],
  resolveAccessRequest: (projectId: string) => [queryKeys.projects.accessRequests(projectId), queryKeys.projects.members(projectId)],
  connectRepository: (projectId: string) => [queryKeys.projects.repositories(projectId)],
  createFeedback: (projectId: string) => [queryKeys.projects.feedback(projectId)],
  updateFeedback: (projectId: string, id: string) => [queryKeys.projects.feedback(projectId), queryKeys.feedback.detail(id)],
  createPlan: (feedbackId: string) => [queryKeys.feedback.detail(feedbackId)],
  decidePlan: (id: string) => [queryKeys.plans.detail(id), queryKeys.plans.versions(id)],
  startExecution: (planId: string) => [queryKeys.plans.detail(planId)],
  changeExecution: (id: string) => [queryKeys.executions.detail(id), queryKeys.executions.logs(id)],
  saveFile: (executionId: string) => [queryKeys.executions.files(executionId), queryKeys.executions.diff(executionId)],
  requestReview: (id: string) => [queryKeys.pullRequests.reviews(id)],
}
