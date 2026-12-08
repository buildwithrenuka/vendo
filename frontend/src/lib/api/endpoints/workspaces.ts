import type { Member } from "../models"
import { apiRequest, pageQuery } from "../client"

export type Workspace = {
  id: string
  name: string
  slug: string
  ownerUserId: string
  createdAt: string
  updatedAt: string
}

export function listWorkspaces(page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<Workspace[]>(`/workspaces?${pageQuery(page, size)}`, { signal })
}

export function getWorkspace(id: string, signal?: AbortSignal) {
  return apiRequest<Workspace>(`/workspaces/${id}`, { signal })
}

export function createWorkspace(body: { name: string; slug?: string }) {
  return apiRequest<Workspace>("/workspaces", { body })
}

export function updateWorkspace(id: string, body: { name?: string; slug?: string }) {
  return apiRequest<Workspace>(`/workspaces/${id}`, { method: "PATCH", body })
}

export function listWorkspaceMembers(id: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<Member[]>(`/workspaces/${id}/members?${pageQuery(page, size)}`, { signal })
}
