import type { Execution, ExecutionFile, ExecutionFileContent, ExecutionLog, Plan } from "../models"
import { apiRequest } from "../client"

export function createPlan(
  feedbackId: string,
  body: {
    summary: string
    technicalSteps?: string
    affectedFiles?: string
    apiImpact?: string
    databaseImpact?: string
    risks?: string
    testingStrategy?: string
  },
) {
  return apiRequest<Plan>(`/feedback/${feedbackId}/plans`, { body })
}

export function getPlan(id: string, signal?: AbortSignal) {
  return apiRequest<Plan>(`/plans/${id}`, { signal })
}

export function approvePlan(id: string) {
  return apiRequest<Plan>(`/plans/${id}/approve`, { body: {} })
}

export function rejectPlan(id: string) {
  return apiRequest<Plan>(`/plans/${id}/reject`, { body: {} })
}

export function listPlanVersions(id: string, signal?: AbortSignal) {
  return apiRequest<Plan[]>(`/plans/${id}/versions`, { signal })
}

export function startExecution(planId: string, repositoryId: string) {
  return apiRequest<Execution>(`/plans/${planId}/executions`, { body: { repositoryId } })
}

export function getExecution(id: string, signal?: AbortSignal) {
  return apiRequest<Execution>(`/executions/${id}`, { signal })
}

export function listExecutionLogs(id: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<ExecutionLog[]>(`/executions/${id}/logs?page=${page}&size=${size}`, { signal })
}

export function cancelExecution(id: string) {
  return apiRequest<unknown>(`/executions/${id}/cancel`, { body: {} })
}

export function retryExecution(id: string) {
  return apiRequest<unknown>(`/executions/${id}/retry`, { body: {} })
}

export function listExecutionFiles(id: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<ExecutionFile[]>(`/executions/${id}/files?page=${page}&size=${size}`, { signal })
}

export function getFileContent(id: string, path: string, signal?: AbortSignal) {
  return apiRequest<ExecutionFileContent>(`/executions/${id}/files/content?path=${encodeURIComponent(path)}`, { signal })
}

export function saveFileContent(id: string, path: string, content: string) {
  return apiRequest<ExecutionFileContent>(`/executions/${id}/files/content`, { method: "PUT", body: { path, content } })
}

export function getExecutionDiff(id: string, path?: string, signal?: AbortSignal) {
  const query = path ? `?path=${encodeURIComponent(path)}` : ""
  return apiRequest<unknown[]>(`/executions/${id}/diff${query}`, { signal })
}
