"use client"

import { EmptyState, ErrorState, LoadingRows } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { RoboAssistant } from "@/components/mascot/robo"
import { Badge } from "@/components/ui/badge"
import { useSelection } from "@/features/workspace/selection"
import { listFeedback } from "@/lib/api/endpoints/feedback"
import { queryKeys } from "@/lib/api/query-keys"
import { customerStatus } from "@/lib/constants/status"
import { useQuery } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"
import { useEffect } from "react"

const agents = [
  ["Feedback Triage", "Classifies and suggests. Output is not a plan."],
  ["Implementation Planning", "Produces the plan you approve."],
  ["Code Implementation", "Starts only after the plan is approved."],
  ["Code Review", "Reports findings. It does not merge."],
]

export function WorkbenchScreen() {
  const params = useParams<{ projectId: string }>()
  const projectId = params.projectId
  const { setProjectId } = useSelection()
  useEffect(() => {
    if (projectId) setProjectId(projectId)
  }, [projectId, setProjectId])

  const feedback = useQuery({
    queryKey: queryKeys.projects.feedback(projectId),
    queryFn: ({ signal }) => listFeedback(projectId, 0, 50, signal),
  })

  if (feedback.isPending) return <LoadingRows />
  if (feedback.isError) return <ErrorState error={feedback.error} onRetry={() => feedback.refetch()} />

  return (
    <div className="mx-auto grid max-w-5xl gap-6">
      <PageHeading
        title="AI workbench"
        description="Triage, then a plan, then approval. Coding does not start from this page."
      />
      <RoboAssistant state="thinking" message="I can prepare a plan. I wait for a developer before changing code." />
      <div className="grid gap-3 md:grid-cols-2">
        {agents.map(([name, copy]) => (
          <section key={name} className="rounded-xl border border-border bg-card p-5">
            <h2 className="text-base font-medium">{name}</h2>
            <p className="mt-2 text-sm text-muted-foreground">{copy}</p>
          </section>
        ))}
      </div>
      <section>
        <h2 className="text-xl font-semibold tracking-tight">Ready for a plan</h2>
        <div className="mt-3 grid gap-2">
          {feedback.data.data.length === 0 ? (
            <EmptyState title="No feedback to plan" body="Submit feedback first. Each item can be triaged, then turned into a plan you review." />
          ) : (
            feedback.data.data.map((item) => (
              <Link key={item.id} href={`/feedback/${item.id}`} className="flex items-center justify-between gap-3 rounded-xl border border-border bg-card px-4 py-3">
                <span className="text-sm font-medium">{item.title}</span>
                <Badge>{customerStatus(item.status).label}</Badge>
              </Link>
            ))
          )}
        </div>
      </section>
    </div>
  )
}
