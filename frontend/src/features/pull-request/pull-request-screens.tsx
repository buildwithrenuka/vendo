"use client"

import { EmptyState, ErrorState, LoadingRows } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { Badge } from "@/components/ui/badge"
import { Button, LinkButton } from "@/components/ui/button"
import { getPullRequest, listPullRequestReviews, listPullRequests, requestPullRequestReview } from "@/lib/api/endpoints/delivery"
import { queryKeys } from "@/lib/api/query-keys"
import { humanize } from "@/lib/constants/status"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import Link from "next/link"
import { useParams } from "next/navigation"

export function PullRequestListScreen() {
  const projectId = useParams<{ projectId: string }>().projectId
  const pullRequests = useQuery({
    queryKey: queryKeys.projects.pullRequests(projectId),
    queryFn: ({ signal }) => listPullRequests(projectId, 0, 50, signal),
  })
  if (pullRequests.isPending) return <LoadingRows />
  if (pullRequests.isError) return <ErrorState error={pullRequests.error} onRetry={() => pullRequests.refetch()} />
  return (
    <div className="mx-auto max-w-5xl">
      <PageHeading title="Pull requests" description="Review findings here. Merging happens in GitHub, by a person. CodeRobo does not merge." />
      {pullRequests.data.data.length === 0 ? (
        <EmptyState title="No pull requests" body="A pull request appears after an approved execution opens one on GitHub." />
      ) : (
        <div className="grid gap-3">
          {pullRequests.data.data.map((item) => (
            <Link key={item.id} href={`/pull-requests/${item.id}`} className="rounded-xl border border-border bg-card px-5 py-4">
              <div className="flex items-center justify-between gap-3">
                <h2 className="text-base font-medium">#{item.externalNumber} {item.title}</h2>
                <Badge>{humanize(item.state)}</Badge>
              </div>
              <p className="mt-1 text-xs text-muted-foreground">
                {item.headBranch} → {item.baseBranch}
              </p>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}

export function PullRequestDetailScreen() {
  const id = useParams<{ pullRequestId: string }>().pullRequestId
  const queryClient = useQueryClient()
  const pullRequest = useQuery({
    queryKey: queryKeys.pullRequests.detail(id),
    queryFn: ({ signal }) => getPullRequest(id, signal),
  })
  const reviews = useQuery({
    queryKey: queryKeys.pullRequests.reviews(id),
    queryFn: ({ signal }) => listPullRequestReviews(id, 0, 50, signal),
  })
  const review = useMutation({
    mutationFn: () => requestPullRequestReview(id),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.pullRequests.reviews(id) })
    },
  })
  if (pullRequest.isPending) return <LoadingRows />
  if (pullRequest.isError) return <ErrorState error={pullRequest.error} onRetry={() => pullRequest.refetch()} />
  const record = pullRequest.data.data
  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <PageHeading eyebrow={`#${record.externalNumber}`} title={record.title} description={`${record.headBranch} into ${record.baseBranch}. Merge status comes from GitHub.`} action={<Badge>{humanize(record.state)}</Badge>} />
      <p className="text-sm text-muted-foreground">A human approves and merges in GitHub. This screen does not merge.</p>
      <LinkButton href={record.url} variant="outline" external>
        Open in GitHub
      </LinkButton>
      <section className="rounded-xl border border-border bg-card p-5">
        <div className="flex items-center justify-between gap-3">
          <h2 className="text-base font-medium">AI review findings</h2>
          <Button type="button" size="sm" onClick={() => review.mutate()} disabled={review.isPending}>
            Request review
          </Button>
        </div>
        {reviews.isPending ? <p className="mt-3 text-sm text-muted-foreground">Loading findings</p> : null}
        {(reviews.data?.data ?? []).length === 0 ? (
          <p className="mt-3 text-sm text-muted-foreground">No findings yet. A review checks the diff against the approved plan.</p>
        ) : (
          <ul className="mt-3 grid gap-3">
            {(reviews.data?.data ?? []).map((finding) => (
              <li key={finding.id} className="text-sm">
                <p className="font-medium">{humanize(finding.severity)} · {finding.category}</p>
                <p className="mt-1">{finding.description}</p>
                {finding.suggestion ? <p className="mt-1 text-muted-foreground">{finding.suggestion}</p> : null}
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}
