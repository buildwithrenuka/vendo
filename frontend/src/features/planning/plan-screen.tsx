"use client"

import { ErrorState, LoadingRows, RefreshNote } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { RoboAssistant } from "@/components/mascot/robo"
import { Alert } from "@/components/ui/alert"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import { Label } from "@/components/ui/label"
import { listRepositories } from "@/lib/api/endpoints/repositories"
import { getFeedback } from "@/lib/api/endpoints/feedback"
import { approvePlan, getPlan, listPlanVersions, rejectPlan, startExecution } from "@/lib/api/endpoints/work"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { humanize } from "@/lib/constants/status"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"
import { useState } from "react"

export function PlanScreen() {
  const params = useParams<{ planId: string }>()
  const planId = params.planId
  const queryClient = useQueryClient()
  const [repositoryId, setRepositoryId] = useState("")
  const plan = useQuery({
    queryKey: queryKeys.plans.detail(planId),
    queryFn: ({ signal }) => getPlan(planId, signal),
  })
  const versions = useQuery({
    queryKey: queryKeys.plans.versions(planId),
    queryFn: ({ signal }) => listPlanVersions(planId, signal),
  })
  const feedbackId = plan.data?.data.feedbackId
  const feedback = useQuery({
    queryKey: queryKeys.feedback.detail(feedbackId ?? "none"),
    queryFn: ({ signal }) => getFeedback(feedbackId as string, signal),
    enabled: Boolean(feedbackId),
  })
  const projectId = feedback.data?.data.projectId
  const repositories = useQuery({
    queryKey: queryKeys.projects.repositories(projectId ?? "none"),
    queryFn: ({ signal }) => listRepositories(projectId as string, 0, 50, signal),
    enabled: Boolean(projectId),
  })

  const refresh = async () => {
    await queryClient.invalidateQueries({ queryKey: queryKeys.plans.detail(planId) })
    await queryClient.invalidateQueries({ queryKey: queryKeys.plans.versions(planId) })
  }
  const approve = useMutation({ mutationFn: () => approvePlan(planId), onSuccess: refresh })
  const reject = useMutation({ mutationFn: () => rejectPlan(planId), onSuccess: refresh })
  const execute = useMutation({
    mutationFn: () => startExecution(planId, repositoryId),
    onSuccess: refresh,
  })

  if (plan.isPending) return <LoadingRows />
  if (plan.isError) return <ErrorState error={plan.error} onRetry={() => plan.refetch()} />

  const record = plan.data.data
  const pending = record.status === "PENDING_APPROVAL"
  const approved = record.status === "APPROVED"
  const error = approve.error ?? reject.error ?? execute.error

  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <PageHeading
        eyebrow={`Version ${record.version}`}
        title="Implementation plan"
        description="Read this before approving. A change after approval needs a new decision."
        action={<Badge>{humanize(record.status)}</Badge>}
      />
      <RefreshNote active={plan.isFetching && !plan.isPending} />
      <RoboAssistant
        state={pending ? "waiting" : approved ? "success" : "thinking"}
        message={
          pending
            ? "This plan is waiting for a developer."
            : approved
              ? "Approved. Execution can start in an isolated workspace. Merging still happens in GitHub."
              : `This plan is ${humanize(record.status).toLowerCase()}.`
        }
      />
      <dl className="grid gap-4 rounded-xl border border-border bg-card p-5 text-sm">
        {(
          [
            ["Summary", record.summary],
            ["Technical steps", record.technicalSteps],
            ["Affected files", record.affectedFiles],
            ["API impact", record.apiImpact],
            ["Database impact", record.databaseImpact],
            ["Risks", record.risks],
            ["Testing strategy", record.testingStrategy],
          ] as const
        ).map(([label, value]) => (
          <div key={label}>
            <dt className="text-xs text-muted-foreground">{label}</dt>
            <dd className="mt-1 whitespace-pre-wrap">{value || "Not specified"}</dd>
          </div>
        ))}
      </dl>
      {error ? <Alert>{error instanceof ApiError ? error.message : "The plan could not be updated."}</Alert> : null}
      {pending ? (
        <div className="flex flex-wrap gap-2">
          <Button type="button" onClick={() => approve.mutate()} disabled={approve.isPending}>
            Approve plan
          </Button>
          <Button type="button" variant="outline" onClick={() => reject.mutate()} disabled={reject.isPending}>
            Reject plan
          </Button>
        </div>
      ) : null}
      {approved ? (
        <section className="rounded-xl border border-border bg-card p-5">
          <h2 className="text-base font-medium">Start execution</h2>
          <p className="mt-2 text-sm text-muted-foreground">Choose an authorized repository. The run stays isolated and cannot merge.</p>
          <div className="mt-3 grid gap-1.5">
            <Label htmlFor="repository">Repository</Label>
            <select
              id="repository"
              className="h-9 rounded-lg border border-input bg-background px-3 text-sm"
              value={repositoryId}
              onChange={(event) => setRepositoryId(event.target.value)}
            >
              <option value="">Select</option>
              {(repositories.data?.data ?? []).map((repo) => (
                <option key={repo.id} value={repo.id}>
                  {repo.owner}/{repo.repositoryName}
                </option>
              ))}
            </select>
          </div>
          <Button type="button" className="mt-3" disabled={!repositoryId || execute.isPending} onClick={() => execute.mutate()}>
            {execute.isPending ? "Starting" : "Start execution"}
          </Button>
          {execute.data ? (
            <p className="mt-3 text-sm">
              <Link className="text-primary" href={`/executions/${execute.data.data.id}/editor`}>
                Open code studio
              </Link>
            </p>
          ) : null}
        </section>
      ) : null}
      <section>
        <h2 className="text-base font-medium">Versions</h2>
        <ul className="mt-2 grid gap-2 text-sm">
          {(versions.data?.data ?? []).map((version) => (
            <li key={version.id} className="rounded-lg border border-border px-3 py-2">
              Version {version.version} · {humanize(version.status)}
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}
