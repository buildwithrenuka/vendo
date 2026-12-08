import type { Deployment, PullRequest, ReviewFinding } from "../models"
import { apiRequest, pageQuery } from "../client"

export function listPullRequests(projectId: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<PullRequest[]>(`/projects/${projectId}/pull-requests?${pageQuery(page, size)}`, { signal })
}

export function getPullRequest(id: string, signal?: AbortSignal) {
  return apiRequest<PullRequest>(`/pull-requests/${id}`, { signal })
}

export function requestPullRequestReview(id: string) {
  return apiRequest<unknown>(`/pull-requests/${id}/review`, { body: {} })
}

export function listPullRequestReviews(id: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<ReviewFinding[]>(`/pull-requests/${id}/reviews?${pageQuery(page, size)}`, { signal })
}

export function listDeployments(projectId: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<Deployment[]>(`/projects/${projectId}/deployments?${pageQuery(page, size)}`, { signal })
}

export function getDeployment(id: string, signal?: AbortSignal) {
  return apiRequest<Deployment>(`/deployments/${id}`, { signal })
}
