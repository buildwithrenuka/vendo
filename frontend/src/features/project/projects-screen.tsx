"use client"

import { EmptyState, ErrorState, LoadingRows, RefreshNote } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { Alert } from "@/components/ui/alert"
import { Button, LinkButton } from "@/components/ui/button"
import { Dialog } from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { useSelection } from "@/features/workspace/selection"
import { createProject, listProjects } from "@/lib/api/endpoints/projects"
import { listWorkspaces } from "@/lib/api/endpoints/workspaces"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { zodResolver } from "@hookform/resolvers/zod"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import Link from "next/link"
import { useState } from "react"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z.object({
  name: z.string().trim().min(2, "Enter a project name.").max(120),
  description: z.string().max(2000).optional(),
})

type Values = z.infer<typeof schema>

export function ProjectsScreen() {
  const { workspaceId, setWorkspaceId, setProjectId } = useSelection()
  const [open, setOpen] = useState(false)
  const queryClient = useQueryClient()
  const workspaces = useQuery({
    queryKey: queryKeys.workspaces.all,
    queryFn: ({ signal }) => listWorkspaces(0, 50, signal),
  })
  const projects = useQuery({
    queryKey: queryKeys.projects.all,
    queryFn: ({ signal }) => listProjects(0, 50, signal),
  })
  const form = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { name: "", description: "" } })
  const activeWorkspace = workspaceId || workspaces.data?.data[0]?.id || ""
  const mutation = useMutation({
    mutationFn: (values: Values) => createProject(activeWorkspace, { name: values.name, description: values.description || undefined }),
    onSuccess: async (result) => {
      setWorkspaceId(result.data.workspaceId)
      setProjectId(result.data.id)
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.all })
      setOpen(false)
      form.reset()
    },
  })

  if (projects.isPending || workspaces.isPending) return <LoadingRows />
  if (projects.isError) return <ErrorState error={projects.error} onRetry={() => projects.refetch()} />

  const rows = projects.data.data

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeading
        title="Projects"
        description="A project holds repositories, members, feedback, and the approval path to a pull request."
        action={
          <Button type="button" onClick={() => setOpen(true)} disabled={!activeWorkspace}>
            New project
          </Button>
        }
      />
      <RefreshNote active={projects.isFetching && !projects.isPending} />
      {!activeWorkspace ? (
        <EmptyState
          title="Create a workspace first"
          body="Projects belong to a workspace. The person who creates it becomes the workspace owner."
          action={<LinkButton href="/onboarding/create-workspace">Create workspace</LinkButton>}
        />
      ) : rows.length === 0 ? (
        <EmptyState title="No projects" body="Create the first project for this account." />
      ) : (
        <div className="grid gap-3">
          {rows.map((project) => (
            <Link
              key={project.id}
              href={`/projects/${project.id}`}
              onClick={() => setProjectId(project.id)}
              className="rounded-xl border border-border bg-card px-5 py-4"
            >
              <h2 className="text-base font-medium">{project.name}</h2>
              <p className="mt-1 text-sm text-muted-foreground">{project.description || "No description"}</p>
            </Link>
          ))}
        </div>
      )}
      <Dialog open={open} title="New project" onClose={() => setOpen(false)}>
        <form className="grid gap-4" onSubmit={form.handleSubmit((values) => mutation.mutate(values))}>
          <div className="grid gap-1.5">
            <Label htmlFor="project-name">Name</Label>
            <Input id="project-name" {...form.register("name")} />
            {form.formState.errors.name ? <p className="text-xs text-destructive">{form.formState.errors.name.message}</p> : null}
          </div>
          <div className="grid gap-1.5">
            <Label htmlFor="project-description">Description</Label>
            <Textarea id="project-description" {...form.register("description")} />
          </div>
          {mutation.isError ? (
            <Alert>{mutation.error instanceof ApiError ? mutation.error.message : "The project could not be created."}</Alert>
          ) : null}
          <Button type="submit" disabled={mutation.isPending}>
            {mutation.isPending ? "Creating" : "Create project"}
          </Button>
        </form>
      </Dialog>
    </div>
  )
}
