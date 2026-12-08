import type { RepositoryConnection } from "../models"
import { apiRequest, pageQuery } from "../client"

export function listRepositories(projectId: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<RepositoryConnection[]>(`/projects/${projectId}/repositories?${pageQuery(page, size)}`, { signal })
}

export function connectRepository(
  projectId: string,
  body: {
    provider?: string
    externalRepositoryId?: string
    owner: string
    repositoryName: string
    defaultBranch?: string
    installationReference?: string
  },
) {
  return apiRequest<RepositoryConnection>(`/projects/${projectId}/repositories`, { body })
}

export function getRepository(id: string, signal?: AbortSignal) {
  return apiRequest<RepositoryConnection>(`/repositories/${id}`, { signal })
}

export function disconnectRepository(id: string) {
  return apiRequest<unknown>(`/repositories/${id}`, { method: "DELETE" })
}
