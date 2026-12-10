"use client"

import { EmptyState, ErrorState, LoadingRows, RefreshNote } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { Alert } from "@/components/ui/alert"
import { Badge } from "@/components/ui/badge"
import { Button, LinkButton } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { useSelection } from "@/features/workspace/selection"
import {
  approveAccessRequest,
  createInvitation,
  getProject,
  listAccessRequests,
  listProjectMembers,
  rejectAccessRequest,
} from "@/lib/api/endpoints/projects"
import { getGithubInstallUrl, listGithubInstallations, listGithubRepositories } from "@/lib/api/endpoints/github"
import { connectRepository, listRepositories } from "@/lib/api/endpoints/repositories"
import { listDeployments, listPullRequests } from "@/lib/api/endpoints/delivery"
import { listFeedback } from "@/lib/api/endpoints/feedback"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { customerStatus, humanize } from "@/lib/constants/status"
import { zodResolver } from "@hookform/resolvers/zod"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"
import { useEffect } from "react"
import { useForm } from "react-hook-form"
import { z } from "zod"

const inviteSchema = z.object({
  email: z.email("Enter an email."),
  role: z.enum(["PROJECT_ADMIN", "DEVELOPER", "CUSTOMER"]),
})

const repoSchema = z.object({
  owner: z.string().trim().min(1, "Enter the owner."),
  repositoryName: z.string().trim().min(1, "Enter the repository name."),
  defaultBranch: z.string().trim().optional(),
})

export function ProjectScreen() {
  const params = useParams<{ projectId: string }>()
  const projectId = params.projectId
  const { setProjectId } = useSelection()
  const queryClient = useQueryClient()

  useEffect(() => {
    if (projectId) setProjectId(projectId)
  }, [projectId, setProjectId])

  const project = useQuery({
    queryKey: queryKeys.projects.detail(projectId),
    queryFn: ({ signal }) => getProject(projectId, signal),
  })
  const members = useQuery({
    queryKey: queryKeys.projects.members(projectId),
    queryFn: ({ signal }) => listProjectMembers(projectId, 0, 50, signal),
  })
  const repositories = useQuery({
    queryKey: queryKeys.projects.repositories(projectId),
    queryFn: ({ signal }) => listRepositories(projectId, 0, 50, signal),
  })
  const githubInstallations = useQuery({
    queryKey: [...queryKeys.projects.github(projectId), "installations"],
    queryFn: ({ signal }) => listGithubInstallations(projectId, signal),
    retry: false,
  })
  const installed = (githubInstallations.data?.data.length ?? 0) > 0
  const githubRepositories = useQuery({
    queryKey: [...queryKeys.projects.github(projectId), "repositories"],
    queryFn: ({ signal }) => listGithubRepositories(projectId, signal),
    enabled: installed,
    retry: false,
  })
  const feedback = useQuery({
    queryKey: queryKeys.projects.feedback(projectId),
    queryFn: ({ signal }) => listFeedback(projectId, 0, 5, signal),
  })
  const pullRequests = useQuery({
    queryKey: queryKeys.projects.pullRequests(projectId),
    queryFn: ({ signal }) => listPullRequests(projectId, 0, 5, signal),
  })
  const deployments = useQuery({
    queryKey: queryKeys.projects.deployments(projectId),
    queryFn: ({ signal }) => listDeployments(projectId, 0, 5, signal),
  })
  const access = useQuery({
    queryKey: queryKeys.projects.accessRequests(projectId),
    queryFn: ({ signal }) => listAccessRequests(projectId, 0, 20, signal),
  })

  const inviteForm = useForm<z.infer<typeof inviteSchema>>({
    resolver: zodResolver(inviteSchema),
    defaultValues: { email: "", role: "DEVELOPER" },
  })
  const repoForm = useForm<z.infer<typeof repoSchema>>({
    resolver: zodResolver(repoSchema),
    defaultValues: { owner: "", repositoryName: "", defaultBranch: "main" },
  })

  const invite = useMutation({
    mutationFn: (values: z.infer<typeof inviteSchema>) => createInvitation(projectId, values),
    onSuccess: () => inviteForm.reset(),
  })
  const startInstall = useMutation({
    mutationFn: () => getGithubInstallUrl(projectId),
    onSuccess: (result) => {
      window.location.assign(result.data.url)
    },
  })
  const connect = useMutation({
    mutationFn: (values: z.infer<typeof repoSchema>) =>
      connectRepository(projectId, {
        owner: values.owner,
        repositoryName: values.repositoryName,
        defaultBranch: values.defaultBranch || undefined,
      }),
    onSuccess: async () => {
      repoForm.reset({ owner: "", repositoryName: "", defaultBranch: "main" })
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.repositories(projectId) })
    },
  })
  const resolveAccess = useMutation({
    mutationFn: ({ id, approve }: { id: string; approve: boolean }) =>
      approve ? approveAccessRequest(id) : rejectAccessRequest(id),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.accessRequests(projectId) })
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.members(projectId) })
    },
  })

  if (project.isPending) return <LoadingRows />
  if (project.isError) return <ErrorState error={project.error} onRetry={() => project.refetch()} />

  const record = project.data.data
  const refreshing = [members, repositories, feedback, pullRequests, deployments, access].some((query) => query.isFetching)

  return (
    <div className="mx-auto grid max-w-5xl gap-6">
      <PageHeading
        eyebrow="Project"
        title={record.name}
        description={record.description || "No description yet."}
        action={
          <div className="flex flex-wrap gap-2">
            <LinkButton href={`/projects/${projectId}/feedback`} variant="outline">
              Feedback
            </LinkButton>
            <LinkButton href={`/projects/${projectId}/ai-workbench`}>AI workbench</LinkButton>
          </div>
        }
      />
      <RefreshNote active={refreshing} />
      <div className="grid gap-4 lg:grid-cols-2">
        <section className="rounded-xl border border-border bg-card p-5">
          <h2 className="text-base font-medium">Repositories</h2>
          <ul className="mt-3 grid gap-2 text-sm">
            {(repositories.data?.data ?? []).map((repo) => (
              <li key={repo.id} className="flex items-center justify-between gap-2">
                <span>
                  {repo.owner}/{repo.repositoryName}
                </span>
                <Badge>{humanize(repo.connectionStatus)}</Badge>
              </li>
            ))}
          </ul>
          {repositories.data?.data.length === 0 ? <p className="mt-2 text-sm text-muted-foreground">No repositories connected.</p> : null}
          <div className="mt-4 grid gap-2 rounded-lg border border-border p-3 text-sm">
            <p className="font-medium">GitHub App</p>
            {(githubInstallations.data?.data ?? []).map((installation) => (
              <div key={installation.id} className="grid gap-1">
                <span>
                  Installed on {installation.accountLogin} <Badge>{humanize(installation.accountType)}</Badge>
                </span>
                {installation.missingPermissions && installation.missingPermissions.length > 0 ? (
                  <Alert>Missing permissions: {installation.missingPermissions.join(", ")}. Update the app permissions on GitHub.</Alert>
                ) : null}
              </div>
            ))}
            {githubInstallations.isError ? (
              <p className="text-muted-foreground">You need to be a project admin or workspace owner to manage the GitHub App.</p>
            ) : null}
            {installed ? (
              <label className="grid gap-1.5">
                <span className="text-muted-foreground">Pick a repository the app can access</span>
                <select
                  aria-label="GitHub repository"
                  className="h-9 rounded-md border border-input bg-background px-2"
                  defaultValue=""
                  onChange={(event) => {
                    const repo = githubRepositories.data?.data.find((item) => `${item.owner}/${item.name}` === event.target.value)
                    if (repo) repoForm.reset({ owner: repo.owner, repositoryName: repo.name, defaultBranch: repo.defaultBranch })
                  }}
                >
                  <option value="">Select</option>
                  {(githubRepositories.data?.data ?? []).map((repo) => (
                    <option key={repo.id} value={`${repo.owner}/${repo.name}`}>
                      {repo.owner}/{repo.name}
                    </option>
                  ))}
                </select>
              </label>
            ) : null}
            {startInstall.isError ? (
              <Alert>{startInstall.error instanceof ApiError ? startInstall.error.message : "The GitHub install could not be started."}</Alert>
            ) : null}
            <Button type="button" variant="outline" disabled={startInstall.isPending} onClick={() => startInstall.mutate()}>
              {installed ? "Add or change repositories on GitHub" : "Install GitHub App"}
            </Button>
          </div>
          <form className="mt-4 grid gap-3" onSubmit={repoForm.handleSubmit((values) => connect.mutate(values))}>
            <div className="grid gap-3 sm:grid-cols-2">
              <div className="grid gap-1.5">
                <Label htmlFor="owner">Owner</Label>
                <Input id="owner" {...repoForm.register("owner")} />
              </div>
              <div className="grid gap-1.5">
                <Label htmlFor="repositoryName">Repository</Label>
                <Input id="repositoryName" {...repoForm.register("repositoryName")} />
              </div>
            </div>
            {connect.isError ? (
              <Alert>{connect.error instanceof ApiError ? connect.error.message : "The repository could not be connected."}</Alert>
            ) : null}
            <Button type="submit" disabled={connect.isPending}>
              Connect repository
            </Button>
          </form>
        </section>
        <section className="rounded-xl border border-border bg-card p-5">
          <h2 className="text-base font-medium">Members</h2>
          <ul className="mt-3 grid gap-2 text-sm">
            {(members.data?.data ?? []).map((member) => (
              <li key={member.id} className="flex items-center justify-between gap-2">
                <span>{member.displayName}</span>
                <span className="text-xs text-muted-foreground">{humanize(member.role)}</span>
              </li>
            ))}
          </ul>
          <form className="mt-4 grid gap-3" onSubmit={inviteForm.handleSubmit((values) => invite.mutate(values))}>
            <div className="grid gap-1.5">
              <Label htmlFor="invite-email">Invite by email</Label>
              <Input id="invite-email" type="email" {...inviteForm.register("email")} />
              {inviteForm.formState.errors.email ? (
                <p className="text-xs text-destructive">{inviteForm.formState.errors.email.message}</p>
              ) : null}
            </div>
            <div className="grid gap-1.5">
              <Label htmlFor="invite-role">Role</Label>
              <select id="invite-role" className="h-9 rounded-lg border border-input bg-background px-3 text-sm" {...inviteForm.register("role")}>
                <option value="DEVELOPER">Developer</option>
                <option value="PROJECT_ADMIN">Project admin</option>
                <option value="CUSTOMER">Customer</option>
              </select>
            </div>
            {invite.isError ? (
              <Alert>{invite.error instanceof ApiError ? invite.error.message : "The invitation could not be created."}</Alert>
            ) : null}
            {invite.isSuccess ? (
              <Alert>Invitation created and emailed. If it does not arrive, share this one-time token privately. It is shown once: {invite.data.data.token}</Alert>
            ) : null}
            <Button type="submit" disabled={invite.isPending}>
              Send invitation
            </Button>
          </form>
        </section>
      </div>
      <section className="rounded-xl border border-border bg-card p-5">
        <div className="flex items-center justify-between gap-3">
          <h2 className="text-base font-medium">Access requests</h2>
        </div>
        {(access.data?.data ?? []).length === 0 ? (
          <p className="mt-2 text-sm text-muted-foreground">No requests waiting.</p>
        ) : (
          <ul className="mt-3 grid gap-3">
            {(access.data?.data ?? []).map((request) => (
              <li key={request.id} className="flex flex-wrap items-center justify-between gap-3 text-sm">
                <div>
                  <p>{request.message || "No message"}</p>
                  <p className="text-xs text-muted-foreground">{humanize(request.status)}</p>
                </div>
                {request.status === "PENDING" ? (
                  <div className="flex gap-2">
                    <Button type="button" size="sm" onClick={() => resolveAccess.mutate({ id: request.id, approve: true })}>
                      Approve
                    </Button>
                    <Button type="button" size="sm" variant="outline" onClick={() => resolveAccess.mutate({ id: request.id, approve: false })}>
                      Reject
                    </Button>
                  </div>
                ) : null}
              </li>
            ))}
          </ul>
        )}
      </section>
      <div className="grid gap-4 md:grid-cols-3">
        <Summary title="Feedback" href={`/projects/${projectId}/feedback`} count={feedback.data?.meta.totalElements ?? feedback.data?.data.length} />
        <Summary title="Pull requests" href={`/projects/${projectId}/pull-requests`} count={pullRequests.data?.meta.totalElements ?? pullRequests.data?.data.length} />
        <Summary title="Deployments" href={`/projects/${projectId}/deployments`} count={deployments.data?.meta.totalElements ?? deployments.data?.data.length} />
      </div>
      <section>
        <h2 className="text-xl font-semibold tracking-tight">Recent feedback</h2>
        <div className="mt-3 grid gap-2">
          {(feedback.data?.data ?? []).length === 0 ? (
            <EmptyState title="No feedback yet" body="Customers submit feature requests and bug reports from the feedback page." />
          ) : (
            (feedback.data?.data ?? []).map((item) => (
              <Link key={item.id} href={`/feedback/${item.id}`} className="rounded-xl border border-border bg-card px-4 py-3">
                <div className="flex items-center justify-between gap-3">
                  <span className="text-sm font-medium">{item.referenceCode}</span>
                  <Badge>{customerStatus(item.status).label}</Badge>
                </div>
                <p className="mt-1 text-sm">{item.title}</p>
              </Link>
            ))
          )}
        </div>
      </section>
    </div>
  )
}

function Summary({ title, href, count }: { title: string; href: string; count?: number }) {
  return (
    <Link href={href} className="rounded-xl border border-border bg-card px-4 py-4">
      <p className="text-xs text-muted-foreground">{title}</p>
      <p className="mt-1 text-2xl font-semibold">{count ?? "—"}</p>
    </Link>
  )
}
