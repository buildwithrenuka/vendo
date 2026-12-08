"use client"

import { EmptyState, ErrorState, LoadingRows, RefreshNote } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { Alert } from "@/components/ui/alert"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import { Dialog } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { useSelection } from "@/features/workspace/selection"
import { createFeedback, listFeedback } from "@/lib/api/endpoints/feedback"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { customerStatus, humanize } from "@/lib/constants/status"
import { zodResolver } from "@hookform/resolvers/zod"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"
import { useEffect, useState } from "react"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z.object({
  title: z.string().trim().min(3, "Enter a title.").max(200),
  description: z.string().trim().min(10, "Describe the request.").max(8000),
  type: z.enum(["BUG", "FEATURE_REQUEST"]),
  priority: z.enum(["LOW", "MEDIUM", "HIGH", "CRITICAL"]),
})

type Values = z.infer<typeof schema>

export function FeedbackListScreen() {
  const params = useParams<{ projectId: string }>()
  const projectId = params.projectId
  const { setProjectId } = useSelection()
  const [open, setOpen] = useState(false)
  const [type, setType] = useState("ALL")
  const [priority, setPriority] = useState("ALL")
  const queryClient = useQueryClient()

  useEffect(() => {
    if (projectId) setProjectId(projectId)
  }, [projectId, setProjectId])

  const feedback = useQuery({
    queryKey: queryKeys.projects.feedback(projectId),
    queryFn: ({ signal }) => listFeedback(projectId, 0, 50, signal),
  })
  const form = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: { title: "", description: "", type: "FEATURE_REQUEST", priority: "MEDIUM" },
  })
  const mutation = useMutation({
    mutationFn: (values: Values) => createFeedback(projectId, values),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.feedback(projectId) })
      setOpen(false)
      form.reset()
    },
  })

  if (feedback.isPending) return <LoadingRows />
  if (feedback.isError) return <ErrorState error={feedback.error} onRetry={() => feedback.refetch()} />

  const rows = feedback.data.data.filter((item) => (type === "ALL" || item.type === type) && (priority === "ALL" || item.priority === priority))

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeading
        title="Feedback"
        description="Customers see a business status. Developers use the same list to send work into planning."
        action={
          <Button type="button" onClick={() => setOpen(true)}>
            New feedback
          </Button>
        }
      />
      <RefreshNote active={feedback.isFetching && !feedback.isPending} />
      <div className="mb-4 flex flex-wrap gap-2">
        <select className="h-8 rounded-lg border border-border bg-card px-2 text-sm" value={type} aria-label="Type" onChange={(event) => setType(event.target.value)}>
          <option value="ALL">All types</option>
          <option value="BUG">Bug</option>
          <option value="FEATURE_REQUEST">Feature request</option>
        </select>
        <select className="h-8 rounded-lg border border-border bg-card px-2 text-sm" value={priority} aria-label="Priority" onChange={(event) => setPriority(event.target.value)}>
          <option value="ALL">All priorities</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="CRITICAL">Critical</option>
        </select>
      </div>
      {rows.length === 0 ? (
        <EmptyState title="Nothing in the inbox" body="Submit a feature request or bug report. It receives a CR reference and a customer status." />
      ) : (
        <div className="grid gap-3">
          {rows.map((item) => {
            const status = customerStatus(item.status)
            return (
              <Link key={item.id} href={`/feedback/${item.id}`} className="rounded-xl border border-border bg-card px-5 py-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-mono text-xs text-muted-foreground">{item.referenceCode}</span>
                  <Badge>{status.label}</Badge>
                </div>
                <h2 className="mt-2 text-base font-medium">{item.title}</h2>
                <p className="mt-1 text-xs text-muted-foreground">
                  {humanize(item.type)} · {humanize(item.priority)}
                  {status.detail ? ` · ${status.detail}` : ""}
                </p>
              </Link>
            )
          })}
        </div>
      )}
      <Dialog open={open} title="New feedback" onClose={() => setOpen(false)}>
        <form className="grid gap-4" onSubmit={form.handleSubmit((values) => mutation.mutate(values))}>
          <div className="grid gap-1.5">
            <Label htmlFor="title">Title</Label>
            <Input id="title" {...form.register("title")} />
            {form.formState.errors.title ? <p className="text-xs text-destructive">{form.formState.errors.title.message}</p> : null}
          </div>
          <div className="grid gap-1.5">
            <Label htmlFor="description">Description</Label>
            <Textarea id="description" {...form.register("description")} />
            {form.formState.errors.description ? (
              <p className="text-xs text-destructive">{form.formState.errors.description.message}</p>
            ) : null}
          </div>
          <div className="grid gap-3 sm:grid-cols-2">
            <div className="grid gap-1.5">
              <Label htmlFor="type">Type</Label>
              <select id="type" className="h-9 rounded-lg border border-input bg-background px-3 text-sm" {...form.register("type")}>
                <option value="FEATURE_REQUEST">Feature request</option>
                <option value="BUG">Bug report</option>
              </select>
            </div>
            <div className="grid gap-1.5">
              <Label htmlFor="priority">Priority</Label>
              <select id="priority" className="h-9 rounded-lg border border-input bg-background px-3 text-sm" {...form.register("priority")}>
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="CRITICAL">Critical</option>
              </select>
            </div>
          </div>
          {mutation.isError ? (
            <Alert>{mutation.error instanceof ApiError ? mutation.error.message : "The feedback could not be saved."}</Alert>
          ) : null}
          <Button type="submit" disabled={mutation.isPending}>
            {mutation.isPending ? "Saving" : "Submit"}
          </Button>
        </form>
      </Dialog>
    </div>
  )
}
