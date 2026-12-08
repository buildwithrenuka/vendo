export type Member = {
  id: string
  userId: string
  displayName: string
  email: string
  role: string
  status: string
  createdAt: string
}

export type InvitationPreview = {
  id: string
  projectId: string
  email: string
  role: string
  status: string
  expiresAt: string
}

export type AccessRequest = {
  id: string
  projectId: string
  requesterUserId: string
  message: string | null
  status: string
  resolvedBy: string | null
  resolvedAt: string | null
  createdAt: string
}

export type RepositoryConnection = {
  id: string
  projectId: string
  provider: string
  externalRepositoryId: string | null
  owner: string
  repositoryName: string
  defaultBranch: string | null
  installationReference: string | null
  connectionStatus: string
  createdAt: string
  updatedAt: string
}

export type FeedbackItem = {
  id: string
  projectId: string
  submittedBy: string
  referenceCode: string
  title: string
  description: string
  type: "BUG" | "FEATURE_REQUEST" | string
  priority: string
  status: string
  createdAt: string
  updatedAt: string
}

export type Plan = {
  id: string
  jobId: string | null
  feedbackId: string
  version: number
  summary: string
  technicalSteps: string | null
  affectedFiles: string | null
  apiImpact: string | null
  databaseImpact: string | null
  risks: string | null
  testingStrategy: string | null
  status: string
  createdByAi: boolean
  approvedBy: string | null
  approvedAt: string | null
  createdAt: string
}

export type Execution = {
  id: string
  jobId: string | null
  planId: string
  repositoryId: string
  branchName: string | null
  workspaceReference: string | null
  status: string
  startedAt: string | null
  completedAt: string | null
  createdAt: string
}

export type ExecutionFile = {
  path: string
  developerEdited: boolean
  updatedAt: string
}

export type ExecutionFileContent = {
  path: string
  content: string
  developerEdited: boolean
  updatedAt: string
}

export type ExecutionLog = {
  id: string
  level: string
  message: string
  createdAt: string
}

export type PullRequest = {
  id: string
  projectId: string
  repositoryId: string
  externalNumber: number
  title: string
  url: string
  headBranch: string
  baseBranch: string
  state: string
  createdAt: string
  updatedAt: string
}

export type ReviewFinding = {
  id: string
  severity: string
  filePath: string | null
  lineNumber: number | null
  category: string
  description: string
  suggestion: string | null
  createdAt: string
}

export type Deployment = {
  id: string
  projectId: string
  repositoryId: string
  commitSha: string
  environment: string
  status: string
  provider: string
  externalDeploymentId: string | null
  deployedAt: string | null
  createdAt: string
}
