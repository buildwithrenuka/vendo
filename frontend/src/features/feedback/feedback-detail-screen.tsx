"use client"

import { ErrorState, LoadingRows } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { Alert } from "@/components/ui/alert"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { commentOnFeedback, getFeedback, getFeedbackAnalysis, getTriageJob, triageFeedback } from "@/lib/api/endpoints/feedback"
import { createPlan } from "@/lib/api/endpoints/work"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { customerStatus, humanize } from "@/lib/constants/status"
import { zodResolver } from "@hookform/resolvers/zod"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import Link from "next/link"
import { useParams, useRouter } from "next/navigation"
import { useForm } from "react-hook-form"
import { z } from "zod"

const planSchema = z.object({
  summary: z.string().trim().min(10, "Summarize what will be implemented."),
  technicalSteps: z.string().optional(),
  affectedFiles: z.string().optional(),
  apiImpact: z.string().optional(),
  databaseImpact: z.string().optional(),
  risks: z.string().optional(),
  testingStrategy: z.string().optional(),
})

const commentSchema = z.object({
  body: z.string().trim().min(1, "Write a comment.").max(8000),
})

export function FeedbackDetailScreen() {
  const params = useParams<{ feedbackId: string }>()
  const feedbackId = params.feedbackId
  const router = useRouter()
  const queryClient = useQueryClient()
  const feedback = useQuery({
    queryKey: queryKeys.feedback.detail(feedbackId),
    queryFn: ({ signal }) => getFeedback(feedbackId, signal),
  })
  const planForm = useForm<z.infer<typeof planSchema>>({
    resolver: zodResolver(planSchema),
    defaultValues: { summary: "", technicalSteps: "", affectedFiles: "", apiImpact: "", databaseImpact: "", risks: "", testingStrategy: "" },
  })
  const commentForm = useForm<z.infer<typeof commentSchema>>({ resolver: zodResolver(commentSchema), defaultValues: { body: "" } })
  const triageJob = useQuery({
    queryKey: queryKeys.feedback.triage(feedbackId),
    queryFn: ({ signal }) => getTriageJob(feedbackId, signal),
    retry: false,
    refetchInterval: (query) => {
      const status = query.state.data?.data.status
      if (!status || status === "COMPLETED" || status === "FAILED" || status === "CANCELLED") return false
      return 2000
    },
  })
  const analysis = useQuery({
    queryKey: queryKeys.feedback.analysis(feedbackId),
    queryFn: ({ signal }) => getFeedbackAnalysis(feedbackId, signal),
    enabled: triageJob.data?.data.status === "COMPLETED",
    retry: false,
  })
  const triage = useMutation({
    mutationFn: () => triageFeedback(feedbackId),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.feedback.triage(feedbackId) })
    },
  })
  const comment = useMutation({
    mutationFn: (values: z.infer<typeof commentSchema>) => commentOnFeedback(feedbackId, values),
    onSuccess: async () => {
      commentForm.reset()
      await queryClient.invalidateQueries({ queryKey: queryKeys.feedback.detail(feedbackId) })
    },
  })
  const plan = useMutation({
    mutationFn: (values: z.infer<typeof planSchema>) => createPlan(feedbackId, values),
    onSuccess: async (result) => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.feedback.detail(feedbackId) })
      router.push(`/plans/${result.data.id}`)
    },
  })

  if (feedback.isPending) return <LoadingRows />
  if (feedback.isError) return <ErrorState error={feedback.error} onRetry={() => feedback.refetch()} />

  const item = feedback.data.data
  const status = customerStatus(item.status)

  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <PageHeading
        eyebrow={item.referenceCode}
        title={item.title}
        description={status.detail ? `${status.label}. ${status.detail}.` : status.label}
        action={<Badge>{humanize(item.type)}</Badge>}
      />
      <p className="text-sm leading-6">{item.description}</p>
      <p className="text-xs text-muted-foreground">Priority {humanize(item.priority)}</p>
      <section className="rounded-xl border border-border bg-card p-5">
        <h2 className="text-base font-medium">Clarification</h2>
        <form className="mt-3 grid gap-3" onSubmit={commentForm.handleSubmit((values) => comment.mutate(values))}>
          <Label htmlFor="comment">Add a comment</Label>
          <Textarea id="comment" {...commentForm.register("body")} />
          {comment.isSuccess ? <Alert>Comment saved.</Alert> : null}
          {comment.isError ? <Alert>{comment.error instanceof ApiError ? comment.error.message : "The comment could not be saved."}</Alert> : null}
          <Button type="submit" disabled={comment.isPending}>
            Save comment
          </Button>
        </form>
      </section>
      <section className="rounded-xl border border-border bg-card p-5">
        <h2 className="text-base font-medium">Triage</h2>
        <p className="mt-2 text-sm text-muted-foreground">Triage can classify and suggest. It is not an approved plan, and it does not start coding.</p>
        <Button type="button" className="mt-3" variant="outline" onClick={() => triage.mutate()} disabled={triage.isPending}>
          {triage.isPending ? "Starting triage" : "Run triage"}
        </Button>
        {triage.isError ? (
          <Alert className="mt-3">{triage.error instanceof ApiError ? triage.error.message : "Triage could not be started."}</Alert>
        ) : null}
        {triageJob.data && (triageJob.data.data.status === "PENDING" || triageJob.data.data.status === "RUNNING") ? (
          <p className="mt-3 text-sm">Triage is {humanize(triageJob.data.data.status)}.</p>
        ) : null}
        {triageJob.data?.data.status === "FAILED" ? (
          <Alert className="mt-3">{triageJob.data.data.errorMessage ?? "Triage failed."}</Alert>
        ) : null}
        {analysis.data ? (
          <div className="mt-4 grid gap-2 text-sm">
            <p className="text-xs text-muted-foreground">Suggestion only. This does not approve a plan or start coding.</p>
            <p>{analysis.data.data.summary}</p>
            <p className="text-xs text-muted-foreground">
              {humanize(analysis.data.data.category)} · suggested priority {humanize(analysis.data.data.suggestedPriority)}
            </p>
            {analysis.data.data.clarificationQuestions.length > 0 ? (
              <ul className="list-disc pl-5">
                {analysis.data.data.clarificationQuestions.map((question) => (
                  <li key={question}>{question}</li>
                ))}
              </ul>
            ) : null}
          </div>
        ) : null}
      </section>
      <section className="rounded-xl border border-border bg-card p-5">
        <h2 className="text-xl font-semibold tracking-tight">Implementation plan</h2>
        <p className="mt-2 text-sm text-muted-foreground">
          Write what will be built. Approval happens on the plan, after you can read it. Execution stays locked until then.
        </p>
        <form className="mt-4 grid gap-3" onSubmit={planForm.handleSubmit((values) => plan.mutate(values))}>
          {(
            [
              ["summary", "Summary"],
              ["technicalSteps", "Technical steps"],
              ["affectedFiles", "Affected files"],
              ["apiImpact", "API impact"],
              ["databaseImpact", "Database impact"],
              ["risks", "Risks"],
              ["testingStrategy", "Testing strategy"],
            ] as const
          ).map(([name, label]) => (
            <div key={name} className="grid gap-1.5">
              <Label htmlFor={name}>{label}</Label>
              <Textarea id={name} {...planForm.register(name)} />
              {planForm.formState.errors[name] ? (
                <p className="text-xs text-destructive">{planForm.formState.errors[name]?.message}</p>
              ) : null}
            </div>
          ))}
          {plan.isError ? <Alert>{plan.error instanceof ApiError ? plan.error.message : "The plan could not be saved."}</Alert> : null}
          <Button type="submit" disabled={plan.isPending}>
            {plan.isPending ? "Saving plan" : "Save plan for review"}
          </Button>
        </form>
        <p className="mt-4 text-sm">
          <Link href={`/projects/${item.projectId}/ai-workbench`} className="text-primary">
            Back to the workbench
          </Link>
        </p>
      </section>
    </div>
  )
}
