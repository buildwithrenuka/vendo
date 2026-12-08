"use client"

import { EmptyState, ErrorState, LoadingRows } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { Badge } from "@/components/ui/badge"
import { getDeployment, listDeployments } from "@/lib/api/endpoints/delivery"
import { queryKeys } from "@/lib/api/query-keys"
import { humanize } from "@/lib/constants/status"
import { useQuery } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"

export function DeploymentListScreen() {
  const projectId = useParams<{ projectId: string }>().projectId
  const deployments = useQuery({
    queryKey: queryKeys.projects.deployments(projectId),
    queryFn: ({ signal }) => listDeployments(projectId, 0, 50, signal),
  })
  if (deployments.isPending) return <LoadingRows />
  if (deployments.isError) return <ErrorState error={deployments.error} onRetry={() => deployments.refetch()} />
  return (
    <div className="mx-auto max-w-5xl">
      <PageHeading title="Deployments" description="Status and time come from verified CI/CD events. A merged pull request is not a deployment." />
      {deployments.data.data.length === 0 ? (
        <EmptyState title="No deployments" body="When the pipeline reports an event, it shows up here with the environment and commit." />
      ) : (
        <div className="grid gap-3">
          {deployments.data.data.map((item) => (
            <Link key={item.id} href={`/deployments/${item.id}`} className="rounded-xl border border-border bg-card px-5 py-4">
              <div className="flex items-center justify-between gap-3">
                <h2 className="text-base font-medium">{item.environment}</h2>
                <Badge>{humanize(item.status)}</Badge>
              </div>
              <p className="mt-1 font-mono text-xs text-muted-foreground">{item.commitSha}</p>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}

export function DeploymentDetailScreen() {
  const id = useParams<{ deploymentId: string }>().deploymentId
  const deployment = useQuery({
    queryKey: queryKeys.deployments.detail(id),
    queryFn: ({ signal }) => getDeployment(id, signal),
  })
  if (deployment.isPending) return <LoadingRows />
  if (deployment.isError) return <ErrorState error={deployment.error} onRetry={() => deployment.refetch()} />
  const record = deployment.data.data
  return (
    <div className="mx-auto max-w-3xl">
      <PageHeading title={record.environment} description="This record exists because a provider event was accepted." action={<Badge>{humanize(record.status)}</Badge>} />
      <dl className="grid gap-3 rounded-xl border border-border bg-card p-5 text-sm">
        <div>
          <dt className="text-xs text-muted-foreground">Commit</dt>
          <dd className="mt-1 font-mono">{record.commitSha}</dd>
        </div>
        <div>
          <dt className="text-xs text-muted-foreground">Provider</dt>
          <dd className="mt-1">{record.provider}</dd>
        </div>
        <div>
          <dt className="text-xs text-muted-foreground">Deployed</dt>
          <dd className="mt-1">{record.deployedAt ? new Date(record.deployedAt).toLocaleString() : "Not recorded"}</dd>
        </div>
        <div>
          <dt className="text-xs text-muted-foreground">External id</dt>
          <dd className="mt-1">{record.externalDeploymentId || "None"}</dd>
        </div>
      </dl>
    </div>
  )
}
