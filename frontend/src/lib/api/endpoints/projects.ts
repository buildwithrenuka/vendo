import type { AccessRequest, InvitationPreview, Member } from "../models"
import { apiRequest, pageQuery } from "../client"

export type Project = {
  id: string
  workspaceId: string
  name: string
  description: string | null
  status: string
  createdBy: string
  createdAt: string
  updatedAt: string
}

export function listProjects(page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<Project[]>(`/projects?${pageQuery(page, size)}`, { signal })
}

export function getProject(id: string, signal?: AbortSignal) {
  return apiRequest<Project>(`/projects/${id}`, { signal })
}

export function createProject(workspaceId: string, body: { name: string; description?: string }) {
  return apiRequest<Project>(`/workspaces/${workspaceId}/projects`, { body })
}

export function updateProject(id: string, body: { name?: string; description?: string }) {
  return apiRequest<Project>(`/projects/${id}`, { method: "PATCH", body })
}

export function listProjectMembers(id: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<Member[]>(`/projects/${id}/members?${pageQuery(page, size)}`, { signal })
}

export function createInvitation(projectId: string, body: { email: string; role: "PROJECT_ADMIN" | "DEVELOPER" | "CUSTOMER" }) {
  return apiRequest<{ id: string; token: string; email: string; role: string; status: string; expiresAt: string }>(
    `/projects/${projectId}/invitations`,
    { body },
  )
}

export function getInvitation(token: string, signal?: AbortSignal) {
  return apiRequest<InvitationPreview>(`/invitations/${encodeURIComponent(token)}`, { signal })
}

export function acceptInvitation(token: string) {
  return apiRequest<{ invitationId: string; projectId: string; userId: string; role: string; status: string }>(
    `/invitations/${encodeURIComponent(token)}/accept`,
    { body: {} },
  )
}

export function createAccessRequest(projectId: string, body: { message?: string } = {}) {
  return apiRequest<AccessRequest>(`/projects/${projectId}/access-requests`, { body })
}

export function listAccessRequests(projectId: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<AccessRequest[]>(`/projects/${projectId}/access-requests?${pageQuery(page, size)}`, { signal })
}

export function approveAccessRequest(id: string) {
  return apiRequest<AccessRequest>(`/access-requests/${id}/approve`, { body: {} })
}

export function rejectAccessRequest(id: string) {
  return apiRequest<AccessRequest>(`/access-requests/${id}/reject`, { body: {} })
}
