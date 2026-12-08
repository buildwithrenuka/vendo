"use client"

import { EmptyState, ErrorState, LoadingRows, RefreshNote } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { RoboAssistant } from "@/components/mascot/robo"
import { Badge } from "@/components/ui/badge"
import { LinkButton } from "@/components/ui/button"
import { useSelection } from "@/features/workspace/selection"
import { listProjects } from "@/lib/api/endpoints/projects"
import { getWorkspace, listWorkspaceMembers } from "@/lib/api/endpoints/workspaces"
import { queryKeys } from "@/lib/api/query-keys"
import { useQuery } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"
import { useEffect } from "react"

export function DashboardScreen() {
  const params = useParams<{ workspaceId: string }>()
  const workspaceId = params.workspaceId
  const { setWorkspaceId, projectId } = useSelection()

  useEffect(() => {
    if (workspaceId) setWorkspaceId(workspaceId)
  }, [workspaceId, setWorkspaceId])

  const workspace = useQuery({
    queryKey: queryKeys.workspaces.detail(workspaceId),
    queryFn: ({ signal }) => getWorkspace(workspaceId, signal),
  })
  const projects = useQuery({
    queryKey: queryKeys.projects.all,
    queryFn: ({ signal }) => listProjects(0, 50, signal),
  })
  const members = useQuery({
    queryKey: queryKeys.workspaces.members(workspaceId),
    queryFn: ({ signal }) => listWorkspaceMembers(workspaceId, 0, 20, signal),
  })

  if (workspace.isPending || projects.isPending) return <LoadingRows />
  if (workspace.isError) return <ErrorState error={workspace.error} onRetry={() => workspace.refetch()} />
  if (projects.isError) return <ErrorState error={projects.error} onRetry={() => projects.refetch()} />

  const rows = projects.data.data.filter((project) => project.workspaceId === workspaceId)
  const refreshing = workspace.isFetching || projects.isFetching || members.isFetching

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeading
        eyebrow="Command center"
        title={workspace.data.data.name}
        description="Projects, membership, and the work waiting on a person."
        action={
          <LinkButton href="/projects">Projects</LinkButton>
        }
      />
      <RefreshNote active={refreshing && !projects.isPending} />
      <div className="mt-4 grid gap-4 lg:grid-cols-[1.4fr_0.8fr]">
        <section className="grid gap-3">
          {rows.length === 0 ? (
            <EmptyState
              title="No projects yet"
              body="Create a project inside this workspace. Connecting a repository and inviting people happens on the project."
              action={<LinkButton href="/projects">Create a project</LinkButton>}
            />
          ) : (
            rows.map((project) => (
              <Link key={project.id} href={`/projects/${project.id}`} className="rounded-xl border border-border bg-card px-5 py-4">
                <div className="flex items-center justify-between gap-3">
                  <h2 className="text-base font-medium">{project.name}</h2>
                  <Badge>{project.status}</Badge>
                </div>
                <p className="mt-1 text-sm text-muted-foreground">{project.description || "No description"}</p>
              </Link>
            ))
          )}
        </section>
        <div className="grid content-start gap-4">
          <RoboAssistant
            state={rows.length === 0 ? "welcome" : "idle"}
            message={
              projectId
                ? "Open the feedback inbox when a request is ready for a plan. Coding waits for approval."
                : "Pick a project to see feedback, plans, and deployments."
            }
          />
          <section className="rounded-xl border border-border bg-card px-5 py-4">
            <h2 className="text-base font-medium">Workspace members</h2>
            {members.isPending ? <p className="mt-2 text-sm text-muted-foreground">Loading members</p> : null}
            {members.isError ? <p className="mt-2 text-sm text-muted-foreground">Members could not be loaded.</p> : null}
            <ul className="mt-3 grid gap-2 text-sm">
              {(members.data?.data ?? []).map((member) => (
                <li key={member.id} className="flex items-center justify-between gap-2">
                  <span>{member.displayName}</span>
                  <span className="text-xs text-muted-foreground">{member.role}</span>
                </li>
              ))}
            </ul>
          </section>
        </div>
      </div>
    </div>
  )
}
