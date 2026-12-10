import { apiRequest } from "../client"

export type GithubInstallation = {
  id: string
  projectId: string
  installationId: number
  accountLogin: string
  accountType: string
  createdAt: string
  permissions: Record<string, string> | null
  missingPermissions: string[] | null
}

export type GithubRepository = {
  id: number
  owner: string
  name: string
  defaultBranch: string
  isPrivate: boolean
  installationId: number
}

export function getGithubInstallUrl(projectId: string) {
  return apiRequest<{ url: string }>(`/projects/${projectId}/github/install-url`)
}

export function completeGithubInstall(body: { installationId: number; state: string }) {
  return apiRequest<GithubInstallation>(`/github/installations/complete`, { body })
}

export function listGithubInstallations(projectId: string, signal?: AbortSignal) {
  return apiRequest<GithubInstallation[]>(`/projects/${projectId}/github/installations`, { signal })
}

export function listGithubRepositories(projectId: string, signal?: AbortSignal) {
  return apiRequest<GithubRepository[]>(`/projects/${projectId}/github/repositories`, { signal })
}
