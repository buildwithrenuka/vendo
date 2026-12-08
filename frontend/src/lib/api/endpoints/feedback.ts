import type { FeedbackItem } from "../models"
import { apiRequest, pageQuery } from "../client"

export function listFeedback(projectId: string, page = 0, size = 20, signal?: AbortSignal) {
  return apiRequest<FeedbackItem[]>(`/projects/${projectId}/feedback?${pageQuery(page, size)}`, { signal })
}

export function createFeedback(
  projectId: string,
  body: { title: string; description: string; type: "BUG" | "FEATURE_REQUEST"; priority: "LOW" | "MEDIUM" | "HIGH" | "CRITICAL" },
) {
  return apiRequest<FeedbackItem>(`/projects/${projectId}/feedback`, { body })
}

export function getFeedback(id: string, signal?: AbortSignal) {
  return apiRequest<FeedbackItem>(`/feedback/${id}`, { signal })
}

export function updateFeedback(id: string, body: { title?: string; description?: string; priority?: string; status?: string }) {
  return apiRequest<FeedbackItem>(`/feedback/${id}`, { method: "PATCH", body })
}

export function commentOnFeedback(id: string, body: { body: string }) {
  return apiRequest<unknown>(`/feedback/${id}/comments`, { body })
}

export type TriageJob = { id: string; status: string; errorMessage: string | null }

export type FeedbackAnalysis = {
  id: string
  feedbackId: string
  category: string
  summary: string
  suggestedPriority: string
  duplicateCandidates: string[]
  missingInformation: string[]
  clarificationQuestions: string[]
  confidence: number
}

export function triageFeedback(id: string) {
  return apiRequest<TriageJob>(`/feedback/${id}/triage`, { body: {} })
}

export function getTriageJob(id: string, signal?: AbortSignal) {
  return apiRequest<TriageJob>(`/feedback/${id}/triage`, { signal })
}

export function getFeedbackAnalysis(id: string, signal?: AbortSignal) {
  return apiRequest<FeedbackAnalysis>(`/feedback/${id}/analysis`, { signal })
}

export function requestClarification(id: string, questions: string[]) {
  return apiRequest<unknown>(`/feedback/${id}/clarifications`, { body: { questions } })
}
